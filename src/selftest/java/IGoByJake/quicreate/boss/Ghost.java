package IGoByJake.quicreate.boss;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Build-only: one of a thousand people who stand all over the room, take no harm and note down when a blow would have met them. In the air = at the top of a jump. */
public final class Ghost extends Dummy {
    /** Whether anything is flying about: that must not stop at one of these. */
    public static volatile boolean shots;
    /** Ticks since the move began, place, 1 if in the air, how much. */
    public static final List<int[]> HITS = java.util.Collections.synchronizedList(new ArrayList<>());
    public static volatile int time;
    private static final StackWalker WALKER = StackWalker.getInstance();

    private final int place;
    private final boolean air;
    private final Vec3 at;

    public Ghost(Level level, int place, boolean air, Vec3 at) {
        super(level);
        this.place = place;
        this.air = air;
        this.at = at;
        setNoAi(true);
        setInvisible(true);
        setSilent(true);
        moveTo(at.x, at.y, at.z);
    }

    @Override
    public void tick() {
        setPos(at);
        setDeltaMovement(Vec3.ZERO);
        setOnGround(!air);
        invulnerableTime = 0;
        fallDistance = 0;
    }

    @Override
    public boolean isAlive() {
        return super.isAlive() && !(shots && WALKER.walk(s -> s.limit(12).anyMatch(f -> f.getClassName().endsWith("entity.Shot"))));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && amount > 0) HITS.add(new int[]{time, place, air ? 1 : 0, Math.round(amount * 10)});
        return false;
    }

    @Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }
}
