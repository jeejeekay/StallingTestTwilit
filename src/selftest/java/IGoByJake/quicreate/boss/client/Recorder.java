package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Bosses;
import IGoByJake.quicreate.boss.Fight;
import IGoByJake.quicreate.boss.Ghost;
import IGoByJake.quicreate.boss.core.LairBoss;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.entity.Critter;
import IGoByJake.quicreate.boss.entity.Field;
import IGoByJake.quicreate.boss.entity.Prop;
import IGoByJake.quicreate.boss.entity.Ray;
import IGoByJake.quicreate.boss.entity.Shot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

/**
 * Build-only: writes down a boss's moves so that they can be looked at outside the game. For every tick: where each piece of everything
 * that is drawn is; the boxes one can hit; marks, waves, beams; and, by a thousand {@link Ghost}s, which spots of the floor a blow meets.
 * Shapes are written once, by the texture they wear, which is named and not copied; blocks are only written as a colour.
 */
public final class Recorder {
    /** Is this a run that records? */
    public static final boolean ON = List.of(System.getProperty("quicreate.demo", "").split("_")).contains("record");
    private static final int MOST = 300, NONE = Short.MIN_VALUE;
    private static volatile Recorder now;

    /** The one before is not the one that is waited for now. */
    static void next() {
        now = null;
    }

    /** Whether the move being recorded has run out. */
    static boolean over() {
        return now != null && now.done;
    }

    private static final class Mesh {
        String texture;
        boolean glow;
        int colour = -1;
        /** x y z u v, four to a face. */
        final List<float[]> faces = new ArrayList<>();
    }

    private static final class Node {
        int mesh, first;
        final List<short[]> at = new ArrayList<>();
    }

    private record Act(String move, String name, int phase, List<Node> nodes, List<List<double[]>> boxes, List<List<double[]>> shapes, List<int[]> stages, List<double[]> prey, List<int[]> hits, int frames) {
    }

    private static final class Book {
        final List<Mesh> meshes = new ArrayList<>();
        final Map<String, Integer> named = new HashMap<>();
        final List<Act> acts = new ArrayList<>();
        double[] cells;
        int side;
    }

    private static final Map<String, Book> BOOKS = new LinkedHashMap<>();

    private final Stage<?> stage;
    private final Book book;
    private final String move, name;
    private final int phase;
    private final Map<String, Node> nodes = new LinkedHashMap<>();
    private final List<List<double[]>> boxes = new ArrayList<>(), shapes = new ArrayList<>();
    private final List<int[]> stages = new ArrayList<>();
    private final List<double[]> prey = new ArrayList<>();
    /** What time it was on the server at each of these. */
    private final List<Integer> times = new ArrayList<>();
    private int frame, quiet;
    private boolean seen;
    volatile boolean done;

    private Recorder(Stage<?> stage, String name, String move, int phase) {
        this.stage = stage;
        this.name = name;
        this.move = move;
        this.phase = phase;
        book = BOOKS.computeIfAbsent(stage.tag, k -> new Book());
    }

    // ------------------------------------------------------------------ the server's side

    /** The move has just been started. */
    static void begin(Stage<?> stage, String name, String move, int phase, ServerLevel level) {
        Recorder r = new Recorder(stage, name, move, phase);
        List<Ghost> all = level.getEntitiesOfClass(Ghost.class, box(stage));
        if (all.isEmpty()) {
            int reach = Math.min(17, stage.out);
            r.book.side = reach;
            r.book.cells = new double[(2 * reach + 1) * (2 * reach + 1)];
            java.util.Arrays.fill(r.book.cells, -999);
            for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
                if (Math.hypot(x, z) > reach + 0.4) continue;
                Vec3 at = stage.d(x, 0, z);
                double y = LairBoss.ground(level, at.x, at.z, at.y);
                if (Math.abs(y - at.y) > 3.5 || !level.getBlockState(BlockPos.containing(at.x, y + 0.1, at.z)).getCollisionShape(level, BlockPos.containing(at.x, y + 0.1, at.z)).isEmpty()) continue;
                int i = (x + reach) * (2 * reach + 1) + z + reach;
                r.book.cells[i] = y - at.y;
                level.addFreshEntity(new Ghost(level, i, false, new Vec3(at.x, y, at.z)));
                level.addFreshEntity(new Ghost(level, i, true, new Vec3(at.x, y + 1.2, at.z)));
            }
        }
        // it stays after the one it is meant to be after
        Fight.set(PhasedBoss.class, stage.boss, "after", stage.bait);
        Fight.set(PhasedBoss.class, stage.boss, "afterFor", Integer.MAX_VALUE);
        Ghost.HITS.clear();
        Ghost.time = 0;
        now = r;
    }

    /** Every tick of the server. */
    static void serve(ServerLevel level) {
        Recorder r = now;
        if (r == null || r.done) return;
        Ghost.time++;
        Ghost.shots = !level.getEntitiesOfClass(Shot.class, box(r.stage)).isEmpty();
    }

    private static AABB box(Stage<?> s) {
        return AABB.ofSize(s.d(0, 0, 0), s.out * 2 + 20, 90, s.out * 2 + 20);
    }

    // ------------------------------------------------------------------ the player's side: everything as it is drawn

    /** Every tick of the client. */
    static void tick(Minecraft mc) {
        Recorder r = now;
        if (r == null || r.done || mc.level == null) return;
        r.look(mc);
    }

    private void look(Minecraft mc) {
        Vec3 mid = stage.d(0, 0, 0);
        List<Entity> all = new ArrayList<>();
        PhasedBoss boss = null;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e.isRemoved() || !box(stage).contains(e.position()) || !Bosses.MODID.equals(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getNamespace())) continue;
            all.add(e);
            if (e.getId() == stage.boss.getId()) boss = (PhasedBoss) e;
        }
        if (boss == null) {
            if (seen) finish();
            return;
        }
        if (!seen) {
            if (!boss.doing(move)) {
                if (++quiet > 40) done = true;                                    // it never came to it
                return;
            }
            seen = true;
            quiet = 0;
        }
        int stageNow = boss.doing(move) ? boss.stage().ordinal() : 3;
        if (stages.isEmpty() || stages.get(stages.size() - 1)[0] != stageNow) stages.add(new int[]{stageNow, frame});
        List<double[]> boxed = new ArrayList<>(), shaped = new ArrayList<>();
        for (Entity e : all) {
            String who = e.getId() + "/";
            if (e instanceof Field f) {
                shape(f, mid, shaped);
                if (f.kind() != Field.HEAP && f.kind() != Field.RIPPLE && f.kind() != Field.WAVE) continue;
            } else if (e instanceof Ray ray) {
                Vec3 a = e.position().subtract(mid), b = ray.end().subtract(mid);
                shaped.add(new double[]{6, a.x, a.y, a.z, b.x, b.y, b.z, ray.width(), ray.hot() ? 1 : 0, ray.colour()});
                continue;
            } else if (e instanceof PhasedBoss p) {
                boolean none = p.getParts() == null || p.getParts().length == 0;
                if (none) boxed.add(box(p.getBoundingBox(), mid, 0));
                else for (Entity part : p.getParts()) if (part != null) boxed.add(box(part.getBoundingBox(), mid, 0));
                var orb = p.brews(1);
                if (orb != null) shaped.add(new double[]{7, orb.at().x - mid.x, orb.at().y - mid.y, orb.at().z - mid.z, orb.size(), orb.one()});
            } else if (e instanceof Shot) boxed.add(box(e.getBoundingBox(), mid, 1));
            else if (e instanceof Critter || e instanceof LivingEntity) boxed.add(box(e.getBoundingBox(), mid, 2));
            else if (!(e instanceof Prop)) boxed.add(box(e.getBoundingBox(), mid, 1));
            draw(mc, e, who, mid);
        }
        boxes.add(boxed);
        shapes.add(shaped);
        Entity bait = mc.level.getEntity(stage.bait.getId());
        Vec3 b = bait == null ? Vec3.ZERO : bait.position().subtract(mid);
        prey.add(new double[]{b.x, b.y, b.z});
        times.add(Ghost.time);
        frame++;
        if (stageNow == 3) quiet++;
        if (quiet > 14 || frame >= MOST) finish();
    }

    private void finish() {
        List<int[]> hits;
        synchronized (Ghost.HITS) {
            hits = new ArrayList<>(Ghost.HITS);
        }
        for (int[] h : hits) {
            int i = 0;
            while (i < times.size() - 1 && times.get(i) < h[0]) i++;
            h[0] = i;
        }
        book.acts.add(new Act(move, name, phase, new ArrayList<>(nodes.values()), boxes, shapes, stages, prey, hits, frame));
        Demo.note("RECORDED " + stage.tag + " " + name + " " + move + ": " + frame + " ticks, " + nodes.size() + " pieces, " + hits.size() + " hits");
        done = true;
    }

    private static double[] box(AABB a, Vec3 o, int kind) {
        return new double[]{kind, a.minX - o.x, a.minY - o.y, a.minZ - o.z, a.maxX - o.x, a.maxY - o.y, a.maxZ - o.z};
    }

    /** Spot 0, ring 1, strip 2, slice 3, wall 4, pool 5; beam 6 and ball 7 are added above. */
    private static void shape(Field f, Vec3 mid, List<double[]> to) {
        Vec3 a = f.position().subtract(mid);
        Vector3f s = f.shape();
        double r = f.reach(), done = f.done(1), breaks = f.breaking() ? 1 : 0;
        switch (f.kind()) {
            case Field.MARK -> to.add(new double[]{0, a.x, a.y, a.z, r, done, f.side().ordinal(), breaks});
            case Field.RING, Field.RIPPLE -> to.add(new double[]{1, a.x, a.y, a.z, r * done, f.height()});
            case Field.LANE -> {
                double ticks = f.life() - s.y, age = f.tickCount + 1;
                to.add(new double[]{2, a.x, a.y, a.z, s.x, s.z, r, Math.min(1, age / Math.max(1, ticks)), s.y <= 0 ? 0 : Math.max(0, Math.min(1, (age - ticks) / s.y)), breaks});
            }
            case Field.FAN -> to.add(new double[]{3, a.x, a.y, a.z, r, s.x, s.y, done, s.z, breaks});
            case Field.WAVE -> {
                double off = f.position().dot(new Vec3(s.x, 0, s.z)) - s.y;
                to.add(new double[]{4, a.x, a.y, a.z, s.x, s.z, Math.sqrt(Math.max(0, r * r - off * off)), f.height()});
            }
            case Field.POOL -> to.add(new double[]{5, a.x, a.y, a.z, r});
            default -> {
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void draw(Minecraft mc, Entity e, String who, Vec3 mid) {
        EntityRenderer r = mc.getEntityRenderDispatcher().getRenderer(e);
        Vec3 off = e.position().subtract(mid);
        Map<String, Integer> times = new HashMap<>();
        if (r instanceof LooseRenderer loose) {
            if (!loose.ready(e)) return;
            ModelPart root = (ModelPart) Fight.get(LooseRenderer.class, loose, "root");
            String skin = loose.getTextureLocation(e).toString();
            loose.pieces(e, 1, e.tickCount + 1, (piece, at, forward, up, wide, along, glow) -> {
                String base = piece;
                int tint = 0xFFFFFF, dye = piece.indexOf(';');
                if (dye >= 0) {
                    base = piece.substring(0, dye);
                    tint = Integer.parseInt(piece.substring(dye + 1));
                }
                Vec3 o = at.subtract(mid);
                int mesh;
                Matrix4f m;
                if (base.charAt(0) == '#') {
                    BlockState s = base.length() > 1 ? net.minecraft.world.level.block.Block.stateById(Integer.parseInt(base.substring(1))) : mc.level.getBlockState(BlockPos.containing(at.x, at.y - 0.6, at.z));
                    mesh = block(s, mc);
                    m = turned(o, forward, up, wide, along, wide, false);
                } else if (base.charAt(0) == '@') {
                    mesh = wreck(base.substring(1), mc);
                    m = turned(o, forward, up, 1, 1, 1, false);
                } else {
                    String part = base.charAt(0) == '!' || base.charAt(0) == '~' ? base.substring(1) : base;
                    mesh = part(skin + ";" + part, skin, root.getChild(part));
                    m = LooseRenderer.put(root.getChild(part), o, forward, up, wide, along, 1).at();
                }
                put(who + base + "/" + times.merge(base, 1, Integer::sum), mesh, m, tint);
            });
            return;
        }
        PoseStack pose = new PoseStack();
        pose.translate(off.x, off.y, off.z);
        Map<RenderType, Quads> out = new LinkedHashMap<>();
        MultiBufferSource buffers = type -> out.computeIfAbsent(type, k -> new Quads());
        r.render(e, e.getViewYRot(1), 1, pose, buffers, LightTexture.FULL_BRIGHT);
        out.forEach((type, quads) -> {
            String what = type.toString();
            int i = what.indexOf("quicreate:textures/"), j = i < 0 ? -1 : what.indexOf(".png", i);
            if (j < 0 || what.contains("_glow.png") || what.startsWith("RenderType[eyes")) return;                    // beams and light: written as shapes
            String texture = what.substring(i, j + 4);
            for (int q = 0; q + 24 <= quads.all.size(); q += 24) {
                List<float[]> cube = quads.all.subList(q, q + 24);
                StringBuilder key = new StringBuilder(texture);
                for (int v = 0; v < 24; v += 5) key.append(';').append(Math.round(cube.get(v)[3] * 4096)).append(',').append(Math.round(cube.get(v)[4] * 4096));
                cube(who, key.toString(), texture, cube, times);
            }
        });
    }

    /** Six faces that belong together: the shape of the first one seen, and how it has to be moved, turned and stretched to be this one. */
    private void cube(String who, String key, String texture, List<float[]> v, Map<String, Integer> times) {
        Integer known = book.named.get(key);
        if (known == null) {
            Mesh m = new Mesh();
            m.texture = texture;
            float[] o = v.get(0);
            for (float[] p : v) m.faces.add(new float[]{p[0] - o[0], p[1] - o[1], p[2] - o[2], p[3], p[4]});
            book.named.put(key, known = book.meshes.size());
            book.meshes.add(m);
        }
        Mesh m = book.meshes.get(known);
        Matrix4f a = frame(m.faces), b = frame(v);
        put(who + key + "/" + times.merge(key, 1, Integer::sum), known, b.mul(a.invert(new Matrix4f()), new Matrix4f()), 0xFFFFFF);
    }

    /** Its first corner and three of its edges, the longest in each direction. */
    private static Matrix4f frame(List<float[]> v) {
        Vector3f o = at(v, 0), x = at(v, 1).sub(o), y = at(v, 3).sub(o), z = null;
        for (int i = 4; i < v.size() && z == null; i++) {
            Vector3f d = at(v, i).sub(o);
            Vector3f n = new Vector3f(x).cross(y);
            if (Math.abs(n.dot(d)) > 0.02F * n.length()) z = d;
        }
        if (z == null) z = new Vector3f(x).cross(y).normalize();
        return new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, o.x, o.y, o.z, 1);
    }

    private static Vector3f at(List<float[]> v, int i) {
        return new Vector3f(v.get(i)[0], v.get(i)[1], v.get(i)[2]);
    }

    private void put(String key, int mesh, Matrix4f m, int tint) {
        Node n = nodes.computeIfAbsent(key + "#" + mesh, k -> {
            Node x = new Node();
            x.mesh = mesh;
            x.first = frame;
            return x;
        });
        while (n.at.size() < frame - n.first) n.at.add(null);
        if (n.at.size() > frame - n.first) return;
        float[] f = {m.m00(), m.m01(), m.m02(), m.m10(), m.m11(), m.m12(), m.m20(), m.m21(), m.m22()};
        short[] s = new short[13];
        for (int i = 0; i < 9; i++) s[i] = (short) Math.max(-32000, Math.min(32000, Math.round(f[i] * 4096)));
        float[] t = {m.m30(), m.m31(), m.m32()};
        for (int i = 0; i < 3; i++) s[9 + i] = (short) Math.max(-32000, Math.min(32000, Math.round(t[i] * 256)));
        s[12] = (short) ((tint >> 19 & 31) << 10 | (tint >> 11 & 31) << 5 | tint >> 3 & 31);
        n.at.add(s);
    }

    private static Matrix4f turned(Vec3 at, Vec3 f, Vec3 up, double w, double h, double d, boolean unused) {
        Vec3 l = up.cross(f).normalize(), u = f.cross(l);
        return new Matrix4f((float) (l.x * w), (float) (l.y * w), (float) (l.z * w), 0, (float) (u.x * h), (float) (u.y * h), (float) (u.z * h), 0, (float) (f.x * d), (float) (f.y * d), (float) (f.z * d), 0, (float) at.x, (float) at.y, (float) at.z, 1);
    }

    // ------------------------------------------------------------------ shapes

    private int part(String key, String texture, ModelPart part) {
        Integer known = book.named.get(key);
        if (known != null) return known;
        Mesh m = new Mesh();
        m.texture = texture;
        Quads q = new Quads();
        part.render(new PoseStack(), q, 0, 0);
        m.faces.addAll(q.all);
        book.named.put(key, book.meshes.size());
        book.meshes.add(m);
        return book.meshes.size() - 1;
    }

    private static int colour(BlockState s, Minecraft mc) {
        int c = s.getMapColor(mc.level, BlockPos.ZERO).col;
        return c == 0 ? 0x9A9A9A : c;
    }

    private int block(BlockState s, Minecraft mc) {
        int c = colour(s, mc);
        return book.named.computeIfAbsent("block;" + c, k -> {
            Mesh m = new Mesh();
            m.colour = c;
            cube(m, -0.5F, -0.5F, -0.5F, 63);
            book.meshes.add(m);
            return book.meshes.size() - 1;
        });
    }

    /** One shape for each colour would be more pieces than it is worth: a wreck is written as boxes that carry their colour in place of a spot on a texture. */
    private int wreck(String name, Minecraft mc) {
        Integer known = book.named.get("wreck;" + name);
        if (known != null) return known;
        Mesh m = new Mesh();
        m.colour = -2;
        Map<BlockPos, BlockState> all = new HashMap<>();
        IGoByJake.quicreate.boss.earth.Wrecks.of(name).forEach((p, s) -> all.put(p.immutable(), s));
        all.forEach((p, s) -> {
            int open = 0;
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (!all.containsKey(p.relative(d)) || !all.get(p.relative(d)).canOcclude()) open |= 1 << d.ordinal();
            int from = m.faces.size(), c = colour(s, mc);
            cube(m, p.getX() - 0.5F, p.getY() - 0.5F, p.getZ() - 0.5F, open);
            for (int i = from; i < m.faces.size(); i++) m.faces.get(i)[3] = c;
        });
        book.named.put("wreck;" + name, book.meshes.size());
        book.meshes.add(m);
        return book.meshes.size() - 1;
    }

    private static void cube(Mesh m, float x, float y, float z, int sides) {
        float[][][] f = {{{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}}, {{0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}}, {{1, 0, 0}, {0, 0, 0}, {0, 1, 0}, {1, 1, 0}}, {{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}}, {{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}}, {{1, 0, 1}, {1, 0, 0}, {1, 1, 0}, {1, 1, 1}}};
        for (int s = 0; s < 6; s++) if ((sides >> s & 1) == 1) for (float[] p : f[s]) m.faces.add(new float[]{x + p[0], y + p[1], z + p[2], 0, 0});
    }

    /** Keeps the corners of what is drawn into it. */
    private static final class Quads implements VertexConsumer {
        final List<float[]> all = new ArrayList<>();
        private float[] v;

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            v = new float[]{(float) x, (float) y, (float) z, 0, 0};
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer uv(float s, float t) {
            v[3] = s;
            v[4] = t;
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int s, int t) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int s, int t) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
            all.add(v);
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }

    // ------------------------------------------------------------------ written down

    private static String numbers(double[] a, int digits) {
        StringBuilder s = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) {
            if (i > 0) s.append(',');
            double p = Math.pow(10, digits), r = Math.round(a[i] * p) / p;
            if (r == Math.rint(r)) s.append((long) r);
            else s.append(r);
        }
        return s.append(']').toString();
    }

    private static String lists(List<List<double[]>> all) {
        StringBuilder s = new StringBuilder("[");
        String last = null;
        for (int i = 0; i < all.size(); i++) {
            StringBuilder one = new StringBuilder("[");
            for (int k = 0; k < all.get(i).size(); k++) one.append(k > 0 ? "," : "").append(numbers(all.get(i).get(k), 2));
            String t = one.append(']').toString();
            s.append(i > 0 ? "," : "").append(t.equals(last) ? "0" : t);                       // 0 = as the tick before
            last = t;
        }
        return s.append(']').toString();
    }

    /** All that has been recorded, one file for each boss. */
    static void write(Path to) throws java.io.IOException {
        Files.createDirectories(to);
        for (var b : BOOKS.entrySet()) {
            Book k = b.getValue();
            StringBuilder s = new StringBuilder("{\"format\":1,\"name\":\"" + b.getKey() + "\",\"reach\":" + k.side + ",\"floor\":" + numbers(k.cells, 2) + ",\"meshes\":[");
            for (int i = 0; i < k.meshes.size(); i++) {
                Mesh m = k.meshes.get(i);
                s.append(i > 0 ? "," : "").append("{");
                if (m.texture != null) s.append("\"texture\":\"").append(m.texture).append("\",");
                if (m.colour != -1) s.append("\"colour\":").append(m.colour).append(',');
                double[] all = new double[m.faces.size() * 5];
                for (int v = 0; v < m.faces.size(); v++) for (int c = 0; c < 5; c++) all[v * 5 + c] = m.faces.get(v)[c];
                s.append("\"faces\":").append(numbers(all, 5)).append('}');
            }
            s.append("],\"moves\":[");
            for (int i = 0; i < k.acts.size(); i++) {
                Act a = k.acts.get(i);
                s.append(i > 0 ? "," : "").append("{\"move\":\"").append(a.move).append("\",\"take\":\"").append(a.name).append("\",\"phase\":").append(a.phase).append(",\"ticks\":").append(a.frames).append(",\"stages\":[");
                for (int j = 0; j < a.stages.size(); j++) s.append(j > 0 ? "," : "").append('[').append(a.stages.get(j)[0]).append(',').append(a.stages.get(j)[1]).append(']');
                s.append("],\"prey\":[");
                for (int j = 0; j < a.prey.size(); j++) s.append(j > 0 ? "," : "").append(numbers(a.prey.get(j), 2));
                s.append("],\"hits\":[");
                for (int j = 0; j < a.hits.size(); j++) s.append(j > 0 ? "," : "").append(java.util.Arrays.toString(a.hits.get(j)).replace(" ", ""));
                s.append("],\"boxes\":").append(lists(a.boxes)).append(",\"shapes\":").append(lists(a.shapes)).append(",\"nodes\":[");
                for (int j = 0; j < a.nodes.size(); j++) {
                    Node n = a.nodes.get(j);
                    // column by column, each number as its step from the tick before, so that it packs well
                    int len = n.at.size();
                    byte[] raw = new byte[len * 13 * 2];
                    int at = 0;
                    for (int c = 0; c < 13; c++) {
                        int last = 0;
                        for (int t = 0; t < len; t++) {
                            int v = n.at.get(t) == null ? NONE : n.at.get(t)[c], d = (short) (v - last);
                            last = v;
                            raw[at++] = (byte) d;
                            raw[at++] = (byte) (d >> 8);
                        }
                    }
                    s.append(j > 0 ? "," : "").append("[").append(n.mesh).append(',').append(n.first).append(',').append(len).append(",\"").append(Base64.getEncoder().encodeToString(raw)).append("\"]");
                }
                s.append("]}");
            }
            s.append("]}");
            try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(to.resolve(b.getKey() + ".moves.json.gz"))) {{
                def.setLevel(9);
            }}) {
                out.write(s.toString().getBytes(StandardCharsets.UTF_8));
            }
        }
    }
}
