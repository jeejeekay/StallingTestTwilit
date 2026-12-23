package IGoByJake.forlornfossil.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.ForgeRegistries;

/** Things that belong to the other mods of the pack, looked up by name, with something of the game's own where that mod is missing. */
public final class Pack {
    private Pack() {
    }

    public static ParticleOptions particle(String id, ParticleOptions or) {
        ParticleType<?> t = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation(id));
        return ForgeRegistries.PARTICLE_TYPES.containsKey(new ResourceLocation(id)) && t instanceof ParticleOptions p ? p : or;
    }

    public static MobEffect effect(String id, MobEffect or) {
        ResourceLocation key = new ResourceLocation(id);
        return ForgeRegistries.MOB_EFFECTS.containsKey(key) ? ForgeRegistries.MOB_EFFECTS.getValue(key) : or;
    }
}
