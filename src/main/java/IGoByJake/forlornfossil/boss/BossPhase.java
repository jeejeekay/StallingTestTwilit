package IGoByJake.forlornfossil.boss;

import java.util.ArrayList;
import java.util.List;

/** A stretch of the fight with its own rules: what the boss does, where it is weak, and how many hits end it. */
public abstract class BossPhase<B extends PhasedBoss> {
    protected final B boss;
    public final String id;
    public final int hitsNeeded;
    private final List<BossMove<?>> moves = new ArrayList<>();

    protected BossPhase(B boss, String id, int hitsNeeded) {
        this.boss = boss;
        this.id = id;
        this.hitsNeeded = hitsNeeded;
    }

    protected final <M extends BossMove<?>> M add(M move) {
        moves.add(move);
        return move;
    }

    public final List<BossMove<?>> moves() {
        return moves;
    }

    /** Also called when a saved boss is loaded in this phase. */
    public void enter() {
    }

    /** Every tick between moves: stalking, circling, waiting. */
    public void idle() {
    }

    /** Every tick, moves or not. */
    public void tick() {
    }

    /** The boxes that can be rammed right now, most important first. */
    public abstract List<RamZone> zones();

    /** Decides what a ram on a zone does. */
    public abstract RamResult rammed(RamZone zone, IGoByJake.forlornfossil.top.GearTopEntity top);

    /** After a hit landed (hits counts from 1). The last one is followed by the next phase's {@link #enter()}. */
    public void onHit(int hits) {
    }

    public void exit() {
    }
}
