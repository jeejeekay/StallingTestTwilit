package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Bosses;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.Timer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Build-only: films. While it rolls, the game goes by the film's clock and not by the wall's: every picture is a sixtieth of a second, three of
 * them are a tick, server and client take their ticks in turn, and Oculus' clock (mixin FilmClock) goes along. So it does not matter how long a
 * picture takes to draw. The pictures go straight into ffmpeg; nothing else is written.
 */
@Mod.EventBusSubscriber(modid = Bosses.MODID, value = Dist.CLIENT)
public final class Film {
    public static final int RATE = 60, PER_TICK = RATE / 20;
    public static volatile boolean rolls;
    /** Which picture it is at. */
    public static int frame;
    private static int frames;
    private static Camera camera;
    private static Process ffmpeg;
    private static OutputStream out;
    private static byte[] bytes;
    private static long began;
    private static final Semaphore TICK = new Semaphore(0), DONE = new Semaphore(0);

    /** Where the lens is and what it looks at, so many seconds into the shot; asked once for every picture, in order. */
    interface Camera {
        Vec3[] at(double seconds, float partial);
    }

    private Film() {
    }

    static void roll(Minecraft mc, String name, double seconds, double fov, Camera way) throws Exception {
        for (var f : Minecraft.class.getDeclaredFields()) if (f.getType() == Timer.class) {
            f.setAccessible(true);
            if (!(f.get(mc) instanceof Clock)) f.set(mc, new Clock());
        }
        mc.options.hideGui = !screen;
        mc.options.bobView().set(false);
        mc.options.framerateLimit().set(260);
        mc.options.fov().set((int) fov);
        mc.options.fovEffectScale().set(0.0);
        var rt = mc.getMainRenderTarget();
        Files.createDirectories(Path.of("film"));
        ffmpeg = new ProcessBuilder("ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgba", "-s", rt.width + "x" + rt.height, "-r", "" + RATE, "-i", "-",
                "-c:v", "libx264", "-preset", "medium", "-crf", "18", "-pix_fmt", "yuv420p", "-movflags", "+faststart", "film/" + name + ".mp4").redirectErrorStream(true).redirectOutput(Path.of("film/" + name + ".log").toFile()).start();
        out = ffmpeg.getOutputStream();
        bytes = new byte[rt.width * rt.height * 4];
        camera = way;
        frame = -1;
        frames = (int) (seconds * RATE);
        TICK.drainPermits();
        DONE.drainPermits();
        began = System.nanoTime();
        rolls = true;
    }

    private static final class Clock extends Timer {
        Clock() {
            super(20, 0);
        }

        @Override
        public int advanceTime(long now) {
            if (!rolls) return super.advanceTime(now);
            super.advanceTime(now);                               // so that it does not run after what it has missed
            frame++;
            partialTick = frame % PER_TICK / (float) PER_TICK;
            tickDelta = 1F / PER_TICK;
            return frame > 0 && frame % PER_TICK == 0 ? 1 : 0;
        }
    }

    @SubscribeEvent
    public static void server(TickEvent.ServerTickEvent event) throws InterruptedException {
        if (event.phase == TickEvent.Phase.START) while (rolls && !TICK.tryAcquire(200, TimeUnit.MILLISECONDS)) ;
        else if (rolls) DONE.release();
    }

    @SubscribeEvent
    public static void client(TickEvent.ClientTickEvent event) throws InterruptedException {
        if (!rolls || event.phase != TickEvent.Phase.START) return;
        TICK.release();
        if (!DONE.tryAcquire(30, TimeUnit.SECONDS)) System.out.println("[film] the server did not come along at " + frame);
    }

    @SubscribeEvent
    public static void picture(TickEvent.RenderTickEvent event) throws Exception {
        Minecraft mc = Minecraft.getInstance();
        if (!rolls || mc.player == null) return;
        if (event.phase == TickEvent.Phase.START) {
            for (var e : mc.level.entitiesForRendering()) if (e instanceof net.minecraft.world.entity.npc.WanderingTrader) {      // the stand-in is not in the picture
                e.setPos(e.getX(), -500, e.getZ());
                e.yo = e.yOld = -500;
            }
            Vec3[] w = camera.at(frame / (double) RATE, event.renderTickTime);
            put(mc.player, w[0], w[1]);
            return;
        }
        if (over != null) over(mc, event.renderTickTime);
        try (NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            int[] p = image.getPixelsRGBA();
            ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().put(p);
            out.write(bytes);
        }
        if (frame % 60 == 0) System.out.printf("DEMO film %d of %d, %.0f ms a picture%n", frame, frames, (System.nanoTime() - began) / 1e6 / (frame + 1));
        if (frame + 1 >= frames) {
            rolls = false;
            out.close();
            ffmpeg.waitFor(5, TimeUnit.MINUTES);
            System.out.println("DEMO film done, ffmpeg says " + ffmpeg.exitValue());
            Demo.note(String.format("film: %d pictures, %.0f ms each, ffmpeg says %d", frames, (System.nanoTime() - began) / 1e6 / frames, ffmpeg.exitValue()));
        }
    }

    /** Something drawn over the picture, as the game's own screen would have it; null = nothing. */
    interface Over {
        void draw(net.minecraft.client.gui.GuiGraphics g, float partial, int w, int h);
    }

    static Over over;
    static boolean screen;

    private static void over(Minecraft mc, float partial) {
        var window = mc.getWindow();
        mc.getMainRenderTarget().bindWrite(true);
        com.mojang.blaze3d.systems.RenderSystem.clear(256, false);
        com.mojang.blaze3d.systems.RenderSystem.backupProjectionMatrix();
        com.mojang.blaze3d.systems.RenderSystem.setProjectionMatrix(new org.joml.Matrix4f().setOrtho(0, (float) (window.getWidth() / window.getGuiScale()), (float) (window.getHeight() / window.getGuiScale()), 0, 1000, 21000), com.mojang.blaze3d.vertex.VertexSorting.ORTHOGRAPHIC_Z);
        var stack = com.mojang.blaze3d.systems.RenderSystem.getModelViewStack();
        stack.pushPose();
        stack.setIdentity();
        stack.translate(0, 0, -11000);
        com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
        var g = new net.minecraft.client.gui.GuiGraphics(mc, mc.renderBuffers().bufferSource());
        over.draw(g, partial, window.getGuiScaledWidth(), window.getGuiScaledHeight());
        g.flush();
        stack.popPose();
        com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
        com.mojang.blaze3d.systems.RenderSystem.restoreProjectionMatrix();
    }

    private static void put(LocalPlayer p, Vec3 eye, Vec3 to) {
        Vec3 d = to.subtract(eye);
        double y = eye.y - p.getEyeHeight();
        p.setDeltaMovement(Vec3.ZERO);
        p.setPos(eye.x, y, eye.z);
        p.xo = p.xOld = eye.x;
        p.yo = p.yOld = y;
        p.zo = p.zOld = eye.z;
        p.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
        p.setXRot((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        p.yRotO = p.getYRot();
        p.xRotO = p.getXRot();
        p.yHeadRot = p.yHeadRotO = p.getYRot();
    }

    /** A smooth way through points given as {seconds, x, y, z}. */
    static Vec3 along(double[][] k, double t) {
        int i = 0;
        while (i < k.length - 2 && t > k[i + 1][0]) i++;
        double s = Mth.clamp((t - k[i][0]) / (k[i + 1][0] - k[i][0]), 0, 1), h = k[i + 1][0] - k[i][0];
        double[] r = new double[3];
        for (int c = 1; c < 4; c++) {
            double a = slope(k, i, c) * h, b = slope(k, i + 1, c) * h, s2 = s * s, s3 = s2 * s;
            r[c - 1] = (2 * s3 - 3 * s2 + 1) * k[i][c] + (s3 - 2 * s2 + s) * a + (3 * s2 - 2 * s3) * k[i + 1][c] + (s3 - s2) * b;
        }
        return new Vec3(r[0], r[1], r[2]);
    }

    private static double slope(double[][] k, int i, int c) {
        int a = Math.max(0, i - 1), b = Math.min(k.length - 1, i + 1);
        return (k[b][c] - k[a][c]) / (k[b][0] - k[a][0]);
    }
}
