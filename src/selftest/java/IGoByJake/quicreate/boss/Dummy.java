package IGoByJake.quicreate.boss;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.level.Level;

/**
 * Build-only: stands in for a player. As tall and as wide as one, with eyes at the same height, and nothing holds it down: what throws a player
 * throws it as well, it lands where they would, and a fall hurts it. It has five times a player's health, so that a whole fight can be looked at.
 */
public class Dummy extends WanderingTrader {
    public Dummy(Level level) {
        super(EntityType.WANDERING_TRADER, level);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        setHealth(100);
        setPersistenceRequired();
        refreshDimensions();
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(0.6F, 1.8F);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return 1.62F;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
