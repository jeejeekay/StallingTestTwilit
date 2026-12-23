package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Everything a boss throws, plants, spawns or sets alight. The solid ones share one model of loose pieces ("things"). */
public final class ThingRenderers {
    private ThingRenderers() {
    }

    private interface Draws<T> {
        void draw(T e, float partial, float age, Pieces.Sink out);
    }

    private static class Thing<T extends Entity> extends LooseRenderer<T> {
        private final Draws<T> how;

        Thing(EntityRendererProvider.Context context, float shadow, Draws<T> how) {
            super(context, ClientSetup.THINGS, "things", shadow);
            this.how = how;
        }

        @Override
        protected void pieces(T e, float partial, float age, Pieces.Sink out) {
            how.draw(e, partial, age, out);
        }

        @Override
        protected RenderType look(T e, ResourceLocation texture) {
            return e instanceof Shot s && s.kind() == Shot.Kind.BUBBLE || e instanceof Prop p && p.kind() == Prop.Kind.ICE ? RenderType.entityTranslucent(texture) : super.look(e, texture);
        }
    }

    public static EntityRenderer<Shot> shot(EntityRendererProvider.Context c) {
        return new Thing<>(c, 0.3F, Shot::draw);
    }

    public static EntityRenderer<Prop> prop(EntityRendererProvider.Context c) {
        return new Thing<>(c, 0.8F, Prop::draw);
    }

    public static EntityRenderer<Critter> critter(EntityRendererProvider.Context c) {
        return new Thing<>(c, 0.4F, Critter::draw);
    }

    private static void v(VertexConsumer out, Matrix4f m, double x, double y, double z, int rgb, double a) {
        out.vertex(m, (float) x, (float) y, (float) z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, (int) (255 * Mth.clamp(a, 0, 1))).endVertex();
    }

    /** Halfway to white. */
    private static int pale(int rgb) {
        return (rgb >> 1 & 0x7F7F7F) + 0x808080;
    }

    public static class Fields extends EntityRenderer<Field> {
        private static final int N = 40;

        public Fields(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(Field e) {
            return LooseRenderer.texture("things");
        }

        @Override
        public void render(Field e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float t = e.done(partial), r = e.reach(), age = e.tickCount + partial, h = e.height();
            int c = e.colour(), p = pale(c);
            Matrix4f m = pose.last().pose();
            double fade = Math.min(1, age / 5) * Math.min(1, (1 - t) * 6);
            switch (e.kind()) {
                case Field.RING -> {
                    VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
                    double in = r * t, a = 0.75 * (1 - t * t);
                    band(glow, m, in - 0.9, 0.06, in, 0.06, c, 0, a);
                    band(glow, m, in, 0.06, in + 0.1, 1.0 * (1 - 0.4 * t), p, a, 0);
                    band(glow, m, in + 0.1, 0.06, in + 0.5, 0.06, c, a * 0.8, 0);
                }
                case Field.MARK -> {
                    VertexConsumer flat = buffers.getBuffer(RenderType.debugQuads());
                    double blink = t > 0.75 ? 0.5 + 0.5 * Math.sin(age * 1.6) : 0;
                    band(flat, m, 0, 0.05, r * t, 0.05, c, 0.16 + 0.2 * blink, 0.34 + 0.2 * blink);
                    band(flat, m, r - 0.16, 0.06, r, 0.06, p, 0.75, 0.75);
                }
                case Field.POOL -> {
                    VertexConsumer flat = buffers.getBuffer(RenderType.debugQuads());
                    double wob = 0.04 * Math.sin(age * 0.15);
                    band(flat, m, 0, 0.05, r * (0.7 + wob), 0.05, p, 0.55 * fade, 0.6 * fade);
                    band(flat, m, r * (0.7 + wob), 0.05, r * (1 - wob * 0.5), 0.05, c, 0.6 * fade, 0.35 * fade);
                }
                default -> {
                    VertexConsumer flat = buffers.getBuffer(RenderType.debugQuads());
                    for (int k = 0; k < 3; k++) {                  // strands climbing round, wider toward the top
                        double turn = age * (0.22 - k * 0.05) + k * 2.1;
                        for (int i = 0; i < 26; i++) {
                            double a = i / 26.0, b = (i + 1) / 26.0, wa = r * (0.45 + 0.75 * a) * (0.8 + 0.12 * k), wb = r * (0.45 + 0.75 * b) * (0.8 + 0.12 * k), aa = turn + a * 9, ab = turn + b * 9, wide = h * 0.13;
                            double al = 0.42 * fade * (1 - 0.6 * a);
                            v(flat, m, Math.cos(aa) * wa, a * h, Math.sin(aa) * wa, k == 1 ? p : c, al);
                            v(flat, m, Math.cos(ab) * wb, b * h, Math.sin(ab) * wb, k == 1 ? p : c, al);
                            v(flat, m, Math.cos(ab) * wb * 1.06, b * h + wide, Math.sin(ab) * wb * 1.06, c, 0);
                            v(flat, m, Math.cos(aa) * wa * 1.06, a * h + wide, Math.sin(aa) * wa * 1.06, c, 0);
                        }
                    }
                    band(flat, m, 0, 0.05, r * 0.9, 0.05, c, 0.3 * fade, 0);
                }
            }
        }

        /** A strip all the way round, from one radius and height to another. */
        private static void band(VertexConsumer out, Matrix4f m, double r0, double y0, double r1, double y1, int rgb, double a0, double a1) {
            r0 = Math.max(0, r0);
            r1 = Math.max(0, r1);
            for (int i = 0; i < N; i++) {
                double a = Math.PI * 2 * i / N, b = Math.PI * 2 * (i + 1) / N;
                v(out, m, Math.cos(a) * r0, y0, Math.sin(a) * r0, rgb, a0);
                v(out, m, Math.cos(b) * r0, y0, Math.sin(b) * r0, rgb, a0);
                v(out, m, Math.cos(b) * r1, y1, Math.sin(b) * r1, rgb, a1);
                v(out, m, Math.cos(a) * r1, y1, Math.sin(a) * r1, rgb, a1);
            }
        }
    }

    public static class Rays extends EntityRenderer<Ray> {
        public Rays(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(Ray e) {
            return LooseRenderer.texture("things");
        }

        @Override
        public void render(Ray e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            Vec3 d = e.endO.lerp(e.endN, partial).subtract(e.getPosition(partial));
            if (d.lengthSqr() < 0.01) return;
            Vec3 f = d.normalize(), s = Pieces.square(f, new Vec3(0, 1, 0)), u = f.cross(s);
            float age = e.tickCount + partial;
            VertexConsumer out = buffers.getBuffer(RenderType.lightning());
            Matrix4f m = pose.last().pose();
            if (!e.hot()) {
                double w = 0.03 + 0.03 * e.warmth(partial);
                tube(out, m, d, s, u, w, e.colour(), 0.35 + 0.4 * Math.abs(Math.sin(age * 0.5)));
                return;
            }
            double w = e.width() / 2 * Math.min(1, e.left(partial) / 4) * (1 + 0.12 * Math.sin(age * 2.3));
            tube(out, m, d, s, u, w, e.colour(), 0.35);
            tube(out, m, d, s, u, w * 0.65, e.colour(), 0.55);
            tube(out, m, d, s, u, w * 0.32, 0xFFFFFF, 0.9);
        }

        private static void tube(VertexConsumer out, Matrix4f m, Vec3 d, Vec3 s, Vec3 u, double w, int rgb, double a) {
            for (int i = 0; i < 6; i++) {
                double p = Math.PI * i / 3, q = Math.PI * (i + 1) / 3;
                Vec3 x = s.scale(Math.cos(p) * w).add(u.scale(Math.sin(p) * w)), y = s.scale(Math.cos(q) * w).add(u.scale(Math.sin(q) * w));
                v(out, m, x.x, x.y, x.z, rgb, a);
                v(out, m, y.x, y.y, y.z, rgb, a);
                v(out, m, d.x + y.x, d.y + y.y, d.z + y.z, rgb, a);
                v(out, m, d.x + x.x, d.y + x.y, d.z + x.z, rgb, a);
            }
        }
    }
}
