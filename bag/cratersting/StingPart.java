package IGoByJake.forlornfossil.cratersting;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

/** A leg, a claw or a stretch of tail that can be hit by itself. */
public class StingPart extends PartEntity<Cratersting> {
    private final EntityDimensions size;
    public final int index;

    public StingPart(Cratersting parent, int index, float width, float height) {
        super(parent);
        this.index = index;
        size = EntityDimensions.scalable(width, height);
        refreshDimensions();
    }

    /** Puts its middle here. */
    void middle(Vec3 p) {
        xo = xOld = getX();
        yo = yOld = getY();
        zo = zOld = getZ();
        setPos(p.x, p.y - getBbHeight() / 2, p.z);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return size == null ? super.getDimensions(pose) : size;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return getParent().hit(index, source, getParent().edge(source, amount));
    }

    @Override
    public boolean isPickable() {
        return getParent().isAlive() && !getParent().asleep();
    }

    @Override
    public boolean is(Entity other) {
        return this == other || getParent() == other;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
