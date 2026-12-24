package IGoByJake.forlornfossil.cratersting;

import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** What a move asks of the body this tick; the {@link Rig} works out how to get there. Vectors: left, up, forward. */
public final class Cues {
    /** How high it stands: 1 = walking height, 0.2 = belly on the ground, 1.6 = on tiptoe. */
    public double height;
    /** Blocks it is sunk into the ground. */
    public double sink;
    /** Degrees: nose up, left side up, front turned (+ = right), abdomen curled round. */
    public double pitch, roll, twist, bend;
    /** Moves the body over its feet. */
    public Vec3 shift;
    /** Lifts the abdomen. */
    public double hump;
    /** 1 = legs folded in against it; stagger unfolds them front to back. */
    public double tuck, stagger;
    /** Feet reach round this many degrees ahead of the body (+ = right): the legs wind up a turn before the body makes it. */
    public double lead;
    public double spread;
    /** Length of a step: under 1 is quicker. */
    public double haste;
    /** How smartly the body follows. */
    public double snap;
    /** Off the ground. */
    public boolean air;
    public final Vec3[] hand = new Vec3[2], handWorld = new Vec3[2], handWay = new Vec3[2];
    public final double[] grip = new double[2];
    public double handPull, handDamp;
    public Vec3 tail, sting;
    @Nullable
    public Vec3 tailWorld, tailPinned, stingWorld;
    public double tailPull, tailDamp, arch;
    /** 0 = the star on its back is shut, 1 = wide open. */
    public double bloom;
    public double fangs;

    public Cues() {
        rest();
    }

    /** Standing easy, claws half up, sting over its head. */
    public void rest() {
        height = arch = spread = haste = snap = 1;
        sink = pitch = roll = twist = bend = hump = tuck = stagger = lead = bloom = 0;
        fangs = 0.2;
        shift = Vec3.ZERO;
        air = false;
        for (int i = 0; i < 2; i++) {
            int s = i == 0 ? 1 : -1;
            hand[i] = new Vec3(1.75 * s, 0.1, 3.0);
            handWorld[i] = null;
            handWay[i] = new Vec3(-0.28 * s, -0.12, 1);
            grip[i] = 0.25;
        }
        handPull = 0.3;
        handDamp = 0.5;
        tail = new Vec3(0, 3.9, 0.2);
        sting = new Vec3(0, -0.65, 0.75);
        tailWorld = tailPinned = stingWorld = null;
        tailPull = 0.075;
        tailDamp = 0.78;
    }
}
