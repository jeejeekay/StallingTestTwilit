package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.entity.Mote;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

/** One square of light, shrinking to nothing. */
public class MoteParticle extends TextureSheetParticle {
    private final float full;

    protected MoteParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, Mote m) {
        super(level, x, y, z);
        xd = vx;
        yd = vy;
        zd = vz;
        lifetime = Math.max(1, m.life() + random.nextInt(Math.max(1, m.life() / 3)));
        friction = 0.94F;
        gravity = 0;
        hasPhysics = false;
        full = quadSize = 0.075F * m.size() * (0.8F + random.nextFloat() * 0.4F);
        float dim = 0.72F + 0.28F * random.nextFloat();
        setColor((m.colour() >> 16 & 255) / 255F * dim, (m.colour() >> 8 & 255) / 255F * dim, (m.colour() & 255) / 255F * dim);
    }

    @Override
    public float getQuadSize(float partial) {
        float left = 1 - (age + partial) / lifetime;
        return full * Math.min(1, left * 2.2F);
    }

    @Override
    protected int getLightColor(float partial) {
        return 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<Mote> {
        @Override
        public Particle createParticle(Mote m, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            MoteParticle p = new MoteParticle(level, x, y, z, vx, vy, vz, m);
            p.pickSprite(sprites);
            return p;
        }
    }
}
