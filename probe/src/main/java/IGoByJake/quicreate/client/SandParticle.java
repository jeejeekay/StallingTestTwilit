package IGoByJake.quicreate.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/**
 * Sandstorm particles, tinted in Mars sand shades. A puff is a big, slow billow drawn with vanilla's campfire smoke
 * sprites; grit is a small fleck seen from afar that fills out the body; a gust is a tiny quick streak near the
 * player, like the airflow streaks off a Create fan. Both stay fairly bright inside rock so the storm doesn't go
 * dark where it passes through the walls.
 */
public class SandParticle extends TextureSheetParticle {

    /** Ad Astra's Mars sand, from its lighter to darker grains. */
    private static final float[][] SHADES = {{0.84F, 0.60F, 0.40F}, {0.80F, 0.56F, 0.37F}, {0.76F, 0.51F, 0.32F}, {0.72F, 0.45F, 0.31F}};

    /** Kinds: a big billow, a small fleck of grit (seen from afar), or a quick wind streak (close by). */
    public enum Kind { PUFF, GRIT, GUST }

    private final Kind kind;
    private final float peakAlpha;

    SandParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, Kind kind) {
        super(level, x, y, z);
        this.kind = kind;
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.hasPhysics = false;
        this.friction = 1.0F;
        this.gravity = 0;
        float[] c = SHADES[random.nextInt(SHADES.length)];
        float v = 0.94F + random.nextFloat() * 0.08F;
        setColor(c[0] * v, c[1] * v, c[2] * v);
        switch (kind) {
            case GUST -> {
                lifetime = 10 + random.nextInt(10);
                quadSize = 0.12F + random.nextFloat() * 0.1F;
                peakAlpha = 0.9F;
            }
            case GRIT -> {
                lifetime = 14 + random.nextInt(12);
                quadSize = 0.4F + random.nextFloat() * 0.6F;
                peakAlpha = 0.9F;
            }
            default -> {
                lifetime = 22 + random.nextInt(22);
                // Small to mid-sized, weighted toward the small end (1 to 2.5).
                float f = random.nextFloat();
                quadSize = 1.0F + 1.5F * f * f;
                peakAlpha = 0.65F + random.nextFloat() * 0.25F;
                roll = oRoll = random.nextFloat() * Mth.TWO_PI;
            }
        }
        int look = IGoByJake.quicreate.caves.SandstormEntity.look;
        if (look == 1) quadSize *= 0.5F;
        if (look == 2) quadSize *= kind == Kind.GUST ? 0.6F : 0.26F;
        if (look == 3) quadSize *= kind == Kind.GUST ? 0.6F : 0.2F;
        if (look == 5) quadSize = 0.05F + random.nextFloat() * 0.06F;
        alpha = 0;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float life = (float) age / lifetime;
        // Snappy fades: in over the first 6% of its life, out over the last fifth.
        alpha = peakAlpha * Math.min(1, Math.min(life * 16, (1 - life) * 5));
        if (kind == Kind.PUFF) {
            oRoll = roll;
            roll += 0.004F;
            quadSize *= 1.004F;
        }
    }

    @Override
    public void render(com.mojang.blaze3d.vertex.VertexConsumer to, net.minecraft.client.Camera camera, float partial) {
        int look = IGoByJake.quicreate.caves.SandstormEntity.look;
        net.minecraft.world.phys.Vec3 eye = camera.getPosition();
        double px = Mth.lerp(partial, xo, x), py = Mth.lerp(partial, yo, y), pz = Mth.lerp(partial, zo, z);
        double far = Math.sqrt(eye.distanceToSqr(px, py, pz));
        if (look == 4) {                                       // as large as it looks good from there: fine grains close by, billows far off
            float was = quadSize, a = alpha;
            quadSize *= (float) Mth.clamp(far / 26, 0.07, 1);
            alpha *= (float) Mth.clamp((far - 0.6) / 2, 0, 1);
            super.render(to, camera, partial);
            quadSize = was;
            alpha = a;
            return;
        }
        if (look != 5) {
            super.render(to, camera, partial);
            return;
        }
        org.joml.Vector3f way = new org.joml.Vector3f((float) xd, (float) yd, (float) zd).normalize(), at = new org.joml.Vector3f((float) (px - eye.x), (float) (py - eye.y), (float) (pz - eye.z));
        org.joml.Vector3f side = new org.joml.Vector3f(at).cross(way).normalize();
        float wide = quadSize * (float) Mth.clamp(far / 14, 0.35, 1.6), length = wide * 11;
        way.mul(length);
        side.mul(wide);
        int light = getLightColor(partial);
        float[][] c = {{-1, -1, getU1(), getV1()}, {-1, 1, getU1(), getV0()}, {1, 1, getU0(), getV0()}, {1, -1, getU0(), getV1()}};
        for (int turn = 0; turn < 2; turn++) for (int k = 0; k < 4; k++) {
            float[] v = c[turn == 0 ? k : 3 - k];
            to.vertex(at.x + way.x * v[0] + side.x * v[1], at.y + way.y * v[0] + side.y * v[1], at.z + way.z * v[0] + side.z * v[1]).uv(v[2], v[3]).color(rCol, gCol, bCol, alpha).uv2(light).endVertex();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partial) {
        int light = super.getLightColor(partial);
        return LightTexture.pack(Math.max(LightTexture.block(light), 12), Math.max(LightTexture.sky(light), 8));
    }

    public record Provider(SpriteSet sprites, Kind kind) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new SandParticle(level, x, y, z, vx, vy, vz, sprites, kind);
        }
    }
}
