package IGoByJake.forlornfossil.cratersting;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Turns the move under way into {@link Cues}. Both sides do this every tick, so what you see is what hits you. A move
 * only says where claws, sting and belly want to be; legs, weight and follow-through come out of the {@link Rig}.
 */
public final class Poses {
    public static final int WINDUP = 0, ACTIVE = 1, RECOVER = 2;
    /** Ticks of one jab, and the tick it lands. */
    public static final int JAB = 20, JAB_LANDS = 15;
    /** Ticks into a swipe when the second claw goes. */
    public static final int SECOND = 17;

    private Poses() {
    }

    /**
     * @param move  its id, "" between moves
     * @param stage 0 wind-up, 1 active, 2 recovery
     * @param t     ticks into the stage
     * @param n     how long the stage is
     * @param aim   the spot the move is about
     * @param side  +1 its left, -1 its right (which claw, which way)
     */
    public static void cue(Rig rig, String move, int stage, double t, double n, Vec3 aim, int side, int phase, boolean asleep, double age) {
        Cues c = rig.cues;
        c.rest();
        if (asleep) {
            sleep(c, 1);
            return;
        }
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == WINDUP ? Rig.ease(p) : stage == ACTIVE ? 1 : 1 - Rig.ease(p);
        easy(c, phase, age);
        switch (move) {
            case "wake" -> wake(c, stage, t, p, age);
            case "swipe" -> swipe(c, stage, t, p, side);
            case "maul" -> maul(c, stage, p, aim);
            case "sting" -> sting(c, rig, stage, t, p, aim);
            case "pivot" -> pivot(c, stage, in, side);
            case "scuttle" -> {
                c.height = 1 - 0.22 * in;
                c.haste = 1 - 0.42 * in;
                c.spread = 1.05;
                c.roll = side * 5 * in;
                c.tail = new Vec3(-side * 0.8, 3.7, -1.2);
                hands(c, 1.35, 0.35, 2.4, new Vec3(-0.3, 0.2, 1), 0.1);
            }
            case "vault" -> vault(c, rig, stage, t, p, aim);
            case "hurl" -> {
                double open = stage == WINDUP ? 0 : stage == ACTIVE ? 1 : 1 - Rig.ease(p), shut = stage == WINDUP ? in : 0;
                c.height = 1 - 0.35 * shut + 0.2 * open;
                c.pitch = -6 * shut + 9 * open;
                c.spread = 1 + 0.12 * open;
                hands(c, 1.75 - 0.9 * shut + 1.7 * open, 0.1 + 0.5 * shut + 0.5 * open, 3.0 - 0.6 * shut - 1.3 * open, new Vec3(-0.28 - 0.5 * shut + 1.3 * open, 0.2, 1 - 0.8 * open), 0.9 * open);
                c.handPull = 0.8;
                c.handDamp = 0.2;
                c.tail = new Vec3(0, 3.9 + 0.6 * shut - 2.4 * open, 0.2 + 0.8 * shut - 4.6 * open);
                c.tailPull = 0.3;
                c.snap = 2.6;
            }
            case "pelt" -> {                                      // the sting goes in, out, in, out, beside its own head
                boolean down = stage == ACTIVE && (t % 6 < 2 || t % 6 >= 5);
                c.height = 1 - 0.12 * in;
                c.roll = down ? 5 : -2;
                hands(c, 2.2, 0.4, 2.3, new Vec3(0.2, 0.2, 1), 0.6);
                if (down) {
                    c.tailWorld = aim;
                    c.tailPull = 0.85;
                    c.tailDamp = 0.1;
                    c.hump = 0.4;
                    c.snap = 2.2;
                } else {
                    c.tail = new Vec3(0, 4.4, -0.2);
                    c.tailPull = 0.4;
                    c.tailDamp = 0.4;
                }
                if (stage != RECOVER) c.stingWorld = new Vec3(0, -1, 0);
            }
            case "guard" -> guard(c, stage, t, p, age);
            case "press" -> {
                if (stage == WINDUP) {
                    c.height = 1 + 0.72 * in;
                    c.spread = 1 - 0.2 * in;
                    c.tail = new Vec3(0, 4.6, -0.8);
                    hands(c, 2.5, 0.9, 1.9, new Vec3(0.3, 0.6, 0.7), 0.8);
                } else {
                    c.height = stage == ACTIVE ? 0.26 : 0.26 + 0.74 * Rig.ease(p);
                    c.snap = stage == ACTIVE ? 3.4 : 1;
                    c.spread = 1.1;
                    hands(c, 2.6, stage == ACTIVE ? -0.1 : 0.2, 2.2, new Vec3(0.4, 0, 1), 0.4);
                }
            }
            case "constellation" -> {
                double pulse = stage == ACTIVE ? Math.max(0, Math.sin(t * 0.16)) : 0;
                c.pitch = 13 * in;
                c.height = 1 + 0.1 * in;
                c.shift = new Vec3(0, 0, -0.45 * in);
                c.bloom = in;
                c.tail = new Vec3(Math.sin(age * 0.1) * 0.8 * in, 3.9 + 1.0 * in, 0.2 - 1.5 * in);
                c.sting = new Vec3(0, -0.65 + 1.5 * in, 0.75);
                c.tailPull = 0.1;
                hands(c, 1.75 + 0.9 * in, 0.1 + (0.8 + 0.3 * pulse) * in, 3.0 - 1.0 * in, new Vec3(-0.28 + 0.7 * in, 0.7 * in, 1), 0.25 + 0.6 * in);
                if (stage == WINDUP && p > 0.8) c.snap = 2;
            }
            case "brood" -> {
                double shiver = Math.sin(t * 1.9) * in;
                c.roll = shiver * 11;
                c.pitch = -9 * in;
                c.height = 1 - 0.25 * in;
                c.hump = 0.35 * in;
                c.bend = Math.sin(t * 1.9 + 1) * 14 * in;
                c.bloom = 0.65 * in;
                c.tail = new Vec3(shiver * 1.2, 3.9, -0.8);
                c.snap = 1.8;
            }
            case "waltz" -> waltz(c, stage, p, aim, side);
            case "collapse" -> {
                double down = stage == RECOVER ? 1 : Math.min(1, in * 1.3);
                c.height = 1 - 0.8 * down;
                c.snap = 1.7;
                c.spread = 1 + 0.2 * down;
                c.pitch = -5 * down;
                c.roll = side * 7 * down + Math.sin(age * 0.45) * 1.5;
                c.lead = Math.sin(age * 0.5) * 4;
                c.bloom = down;
                c.arch = 1 - 0.8 * down;
                c.tail = new Vec3(side * 2.8 * down, 3.9 - 4.2 * down, 0.2 - 4.2 * down);
                c.sting = new Vec3(side * 0.7, -0.3, -0.6);
                c.tailPull = 0.06;
                c.fangs = 0.9;
                hands(c, 2.1, 0.1 - 0.55 * down, 2.9, new Vec3(0.15, -0.05, 1), 0.7);
            }
            case "rise" -> {
                c.height = stage == WINDUP ? 0.2 + 0.25 * in : stage == ACTIVE ? 1.22 : 1.22 - 0.22 * p;
                c.snap = 1.7;
                c.pitch = stage == ACTIVE ? 10 : 0;
                c.bloom = stage == WINDUP ? 1 - in : 0;
                hands(c, stage == WINDUP ? 1.7 : 2.6, stage == WINDUP ? -0.4 : 1.3, stage == WINDUP ? 2.4 : 1.9, new Vec3(0.2, stage == WINDUP ? -0.5 : 0.8, 0.8), 0.8);
            }
            case "shed" -> {
                double rage = Math.sin(t * 1.3);
                c.height = 1 + 0.25 * in;
                c.pitch = (17 + 3 * rage) * in;
                c.roll = 6 * Math.sin(t * 0.7) * in;
                c.shift = new Vec3(0, 0, -0.4 * in);
                c.bloom = stage == WINDUP ? 0 : (0.7 + 0.3 * rage) * in;
                c.fangs = 1;
                c.snap = 1.5;
                c.tail = new Vec3(rage * 1.0 * in, 4.6, -1.6);
                c.tailPull = 0.14;
                hands(c, 2.5, 1.5 + 0.3 * rage, 1.9, new Vec3(0.45, 0.9, 0.5), 0.5 + 0.5 * rage);
            }
            case "death" -> death(c, stage, t, p, age);
            default -> {
            }
        }
    }

    /** Breathing, clacking, the tail swaying. Shell broken, it crouches lower and never keeps still. */
    private static void easy(Cues c, int phase, double age) {
        double wild = phase >= 2 ? 1 : 0;
        c.height = 1 - 0.08 * wild + 0.025 * Math.sin(age * 0.09);
        c.haste = 1 - 0.18 * wild;
        c.bloom = 0.34 * wild + 0.08 * wild * Math.sin(age * 0.21);
        c.tail = new Vec3(Math.sin(age * 0.055) * (0.55 + 0.5 * wild), 3.9 + 0.2 * Math.sin(age * 0.08), 0.2 + 0.25 * Math.sin(age * 0.043));
        c.fangs = 0.25 + 0.2 * Math.sin(age * 0.24);
        double clack = Math.max(0, Math.sin(age * 0.11)) > 0.93 ? 1 : 0;
        for (int i = 0; i < 2; i++) {
            c.hand[i] = c.hand[i].add(0.12 * Math.sin(age * 0.07 + i * 2), 0.14 * Math.sin(age * 0.09 + i * 1.7), 0.1 * Math.sin(age * 0.06 + i));
            c.grip[i] = 0.32 + 0.12 * Math.sin(age * 0.1 + i * 2) + 0.55 * clack * (i == (int) (age / 57) % 2 ? 1 : 0);
        }
    }

    /** Both hands alike: out to the side, up, forward; the way they point is given for the left one. */
    private static void hands(Cues c, double out, double up, double ahead, Vec3 way, double grip) {
        for (int i = 0; i < 2; i++) {
            int s = i == 0 ? 1 : -1;
            c.hand[i] = new Vec3(out * s, up, ahead);
            c.handWay[i] = new Vec3(way.x * s, way.y, way.z);
            c.grip[i] = grip;
        }
    }

    private static void sleep(Cues c, double deep) {
        c.height = 1 - 0.75 * deep;
        c.sink = 1.55 * deep;
        c.tuck = deep;
        c.arch = 1 - 0.35 * deep;
        c.tail = new Vec3(1.1 * deep, 3.9 - 2.5 * deep, 0.2);
        c.sting = new Vec3(-0.5, -0.8, 0.3);
        hands(c, 1.2, 0.1 - 0.5 * deep, 2.2, new Vec3(-0.7, 0, 0.7), 0);
    }

    private static void wake(Cues c, int stage, double t, double p, double age) {
        if (stage == WINDUP) {                                       // trembles; then the legs break out one pair after another
            double out = Rig.ease(Mth.clamp((t - 22) / 36, 0, 1));
            sleep(c, 1);
            c.tuck = 1 - out;
            c.stagger = 0.75;
            c.sink = 1.55 - 0.7 * out;
            c.haste = 1.25;
            c.roll = Math.sin(age * 2.1) * (1.5 + 2 * out);
            c.pitch = Math.sin(age * 1.7) * 1.5;
            return;
        }
        double up = stage == ACTIVE ? Rig.ease(Math.min(1, t / 9)) : 1 - Rig.ease(p);
        if (stage == ACTIVE) {                                       // and heaves itself up, claws wide
            c.height = 0.45 + 0.85 * up;
            c.snap = 1.35;
            c.pitch = 15 * up;
            c.fangs = 1;
            c.tail = new Vec3(Math.sin(t * 0.5) * 1.3, 4.7, -1.0);
            c.tailPull = 0.13;
            hands(c, 2.6, 1.5 * up, 2.1, new Vec3(0.4, 0.85, 0.6), 0.55 + 0.5 * Math.sin(t * 0.9));
        } else c.height = 1 + 0.3 * up;
    }

    private static void swipe(Cues c, int stage, double t, double p, int side) {
        int first = side > 0 ? 0 : 1;
        c.handPull = 0.6;
        c.handDamp = 0.32;
        c.height = 0.9;
        c.tail = new Vec3(0, 4.2, -1.3);                             // out of the way
        if (stage == WINDUP) {
            draw(c, first, Rig.ease(p));
            c.twist = side * -17 * Rig.ease(p);
            c.shift = new Vec3(0, 0, -0.45 * Rig.ease(p));
            return;
        }
        if (stage == RECOVER) return;
        boolean second = t >= SECOND;
        int hand = second ? 1 - first : first, s = hand == 0 ? 1 : -1;
        double q = second ? t - SECOND : t;
        if (!second) draw(c, 1 - first, Rig.ease(Math.min(1, q / 9)));
        double a = Math.toRadians(Mth.lerp(Rig.ease(q / 6), 105, -60)) * s;
        c.hand[hand] = new Vec3(Math.sin(a) * 3.1, -0.45, 1.2 + Math.cos(a) * 3.1);
        c.handWay[hand] = new Vec3(Math.sin(a - 0.5 * s), -0.1, Math.cos(a - 0.5 * s));
        c.grip[hand] = q < 4 ? 0.9 : 0;
        c.twist = s * 20 * Rig.ease(q / 6);
        c.shift = new Vec3(0, 0, 0.6 * Math.sin(Math.PI * Math.min(1, q / 9)));
        c.pitch = -5;
        c.snap = 1.7;
    }

    private static void draw(Cues c, int hand, double a) {
        int s = hand == 0 ? 1 : -1;
        c.hand[hand] = c.hand[hand].lerp(new Vec3(2.95 * s, 0.75, 0.9), a);
        c.handWay[hand] = new Vec3(0.9 * s * a - 0.28 * s * (1 - a), 0.15, 1 - 0.6 * a);
        c.grip[hand] = 0.25 + 0.7 * a;
    }

    private static void maul(Cues c, int stage, double p, Vec3 aim) {
        double e = Rig.ease(p);
        if (stage == WINDUP) {
            c.pitch = 14 * e;
            c.height = 1 + 0.14 * e;
            c.shift = new Vec3(0.15 * e, 0, -0.5 * e);
            c.roll = 5 * e;
            c.hand[1] = c.hand[1].lerp(new Vec3(-1.25, 3.0, 0.9), e);
            c.handWay[1] = new Vec3(0, 1, 0.25 - 0.4 * e);
            c.grip[1] = 0.05;
            c.hand[0] = c.hand[0].lerp(new Vec3(1.9, -0.7, 2.6), e);
            c.handWay[0] = new Vec3(0.1, -0.5, 1);
            c.tail = new Vec3(0.6, 3.6, -2.2);
            return;
        }
        double held = stage == ACTIVE ? 1 : p < 0.45 ? 1 : 1 - Rig.ease((p - 0.45) / 0.55);
        c.pitch = -12 * held;
        c.height = 1 - 0.24 * held;
        c.roll = -5 * held;
        c.shift = new Vec3(0, 0, 0.75 * held);
        c.snap = stage == ACTIVE ? 2.6 : 1;
        c.tail = new Vec3(0, 4.5, -1.5);
        if (held > 0.9) {
            c.handWorld[1] = aim.add(0, 0.75, 0);
            c.handPull = 0.9;
            c.handDamp = 0.12;
        }
        c.handWay[1] = new Vec3(-0.05, -0.55 * held, 1);
        c.grip[1] = 0.05;
    }

    private static void sting(Cues c, Rig rig, int stage, double t, double p, Vec3 aim) {
        double k = t % JAB;
        boolean thrust = stage == ACTIVE && k >= JAB_LANDS - 2 && k < JAB_LANDS + 2;
        double in = stage == RECOVER ? 1 - Rig.ease(p) : stage == WINDUP ? Rig.ease(p) : 1;
        hands(c, 1.75 + 0.75 * in, 0.1 + 0.2 * in, 3.0 - 0.6 * in, new Vec3(0.2 * in - 0.2, 0, 1), 0.7);
        c.stingWorld = aim.subtract(rig.now.tail[Rig.TAIL]).normalize();
        if (stage != RECOVER && c.stingWorld.lengthSqr() < 0.5) c.stingWorld = new Vec3(0, -1, 0);
        if (stage == RECOVER) c.stingWorld = null;
        if (thrust) {
            c.tailWorld = aim;
            c.tailPull = 0.82;
            c.tailDamp = 0.1;
            c.pitch = -11;
            c.height = 0.88;
            c.shift = new Vec3(0, 0, 0.7);
            c.hump = 0.55;
            c.snap = 2.4;
        } else {
            c.tail = new Vec3(0, 3.9 + 0.8 * in, 0.2 - 1.5 * in);
            c.tailPull = 0.24;
            c.tailDamp = 0.62;
            c.pitch = 7 * in;
            c.shift = new Vec3(0, 0, -0.25 * in);
        }
    }

    /** The legs wind up the turn, the body lags, coiled; then it comes round in heaves with the tail dragging after. */
    private static void pivot(Cues c, int stage, double in, int way) {
        c.tail = new Vec3(0, Mth.lerp(in, 3.9, -0.55), Mth.lerp(in, 0.2, -5.7));
        c.sting = new Vec3(0, -0.1, -1);
        c.arch = 1 - 0.55 * in;
        c.tailPull = 0.15;
        c.tailDamp = 0.74;
        c.height = 1 - 0.16 * in;
        c.spread = 1 + 0.07 * in;
        hands(c, 1.6, 0.4, 2.5, new Vec3(0.1, 0.25, 1), 0.7);
        if (stage == WINDUP) {
            c.lead = way * 27 * in;
            c.twist = way * -13 * in;
            c.roll = way * -6 * in;
            c.bend = way * -16 * in;
            c.haste = 0.8;
        } else {
            c.lead = way * 17 * in;
            c.haste = 0.72;
            c.snap = 1.3;
        }
    }

    private static void vault(Cues c, Rig rig, int stage, double t, double p, Vec3 aim) {
        if (stage == WINDUP) {                                       // over its own head and into the ground
            double e = Rig.ease(p);
            c.height = 1 - 0.38 * e;
            c.pitch = -8 * e;
            c.hump = 0.6 * e;
            c.shift = new Vec3(0, 0, -0.3 * e);
            hands(c, 2.3, 0.1, 2.2, new Vec3(0.3, 0, 1), 0.2);
            c.stingWorld = new Vec3(0, -1, 0);
            if (t < 9) {
                c.tail = new Vec3(0, 4.6, -0.6);
                c.tailPull = 0.25;
            } else c.tailPinned = aim;
        } else if (stage == ACTIVE) {
            c.air = true;
            c.tailPinned = aim;
            c.stingWorld = new Vec3(0, -1, 0);
            c.pitch = Mth.lerp(p, 16, -12);
            c.roll = 14 * Math.sin(Math.PI * p);
            c.snap = 1.6;
            hands(c, 2.3, 0.7, 1.7, new Vec3(0.5, 0.4, 0.8), 0.9);
        } else {
            double e = Rig.ease(p);
            c.height = 0.42 + 0.58 * e;
            c.snap = p < 0.3 ? 2.6 : 1;
            c.spread = 1.12 - 0.12 * e;
            c.haste = 0.7;
            c.tail = new Vec3(0, 3.0 + 0.9 * e, -2.6 + 2.8 * e);
            hands(c, 2.2, -0.2 + 0.3 * e, 2.6, new Vec3(0.1, 0, 1), 0.6);
        }
    }

    /** Claws crossed before its face. The last bit is a shove with both. */
    private static void guard(Cues c, int stage, double t, double p, double age) {
        if (stage == RECOVER) {
            double out = p < 0.35 ? 1 : 1 - Rig.ease((p - 0.35) / 0.65);
            hands(c, 1.7, 0.3, 3.0 + 1.4 * out, new Vec3(0, 0, 1), 0.9 * out);
            c.handPull = 0.8;
            c.handDamp = 0.2;
            c.shift = new Vec3(0, 0, 0.9 * out);
            c.pitch = -7 * out;
            c.snap = 2;
            return;
        }
        double in = stage == WINDUP ? Rig.ease(p) : 1;
        c.height = 1 - 0.2 * in;
        c.pitch = 5 * in;
        c.spread = 1 + 0.08 * in;
        c.haste = 0.8;
        hands(c, 1.75 - 1.05 * in, 0.1 + 0.75 * in, 3.0 - 0.15 * in, new Vec3(-0.28 - 0.35 * in, -0.12 + 0.85 * in, 1 - 0.45 * in), 0.05);
        c.tail = new Vec3(Math.sin(age * 0.16) * 0.8, 4.1, 0.5);
        c.handPull = 0.45;
    }

    /** One claw is driven into the ground and it swings its whole weight round it, like a pair of compasses. */
    private static void waltz(Cues c, int stage, double p, Vec3 aim, int side) {
        int planted = side > 0 ? 0 : 1, free = 1 - planted, s = side > 0 ? 1 : -1;
        double in = stage == WINDUP ? Rig.ease(p) : stage == ACTIVE ? 1 : 1 - Rig.ease(p);
        c.tail = new Vec3(0, Mth.lerp(in, 3.9, -0.75), Mth.lerp(in, 0.2, -6.0));
        c.sting = new Vec3(0, -0.05, -1);
        c.arch = 1 - 0.75 * in;
        c.tailPull = 0.2;
        c.tailDamp = 0.7;
        c.height = 1 - 0.16 * in;
        c.bloom = Math.max(c.bloom, 0.45 * in);
        c.hand[free] = c.hand[free].lerp(new Vec3(-2.6 * s, 0.9, 1.3), in);
        c.handWay[free] = new Vec3(-0.9 * s, 0.3, 0.5);
        c.grip[free] = 0.9;
        if (stage == RECOVER) return;
        c.snap = 1.3;
        c.haste = 0.6;
        c.spread = 1.05;
        if (stage == WINDUP && p < 0.6) {                            // raised high first: this is the claw to watch
            c.hand[planted] = c.hand[planted].lerp(new Vec3(1.4 * s, 2.5, 1.9), Rig.ease(p / 0.6));
            c.handWay[planted] = new Vec3(0, 0.3, 1);
            c.pitch = 9 * p;
            return;
        }
        c.handWorld[planted] = aim.add(0, 1.35, 0);
        c.handWay[planted] = new Vec3(0, -1, 0.35);
        c.handPull = 0.75;
        c.handDamp = 0.15;
        c.grip[planted] = 0;
        c.shift = new Vec3(0, 0, 0.25);
        c.pitch = -5;
    }

    private static void death(Cues c, int stage, double t, double p, double age) {
        double gone = stage == WINDUP ? 0 : stage == ACTIVE ? p : 1, throes = stage == RECOVER ? 0 : 1 - gone * 0.8;
        c.height = 1 - 0.86 * Rig.ease(Math.min(1, gone * 1.25));
        c.roll = Math.sin(age * 0.6) * 7 * throes - 9 * gone;
        c.pitch = Math.sin(age * 0.43) * 7 * throes - 6 * gone;
        c.snap = 1.3;
        c.spread = 1 + 0.25 * gone;
        c.bloom = Math.min(1, 0.4 + gone * 1.5);
        c.arch = 1 - 0.85 * gone;
        c.tail = new Vec3(Math.sin(age * 0.5) * 2.8 * throes - 1.5 * gone, 4.2 - 4.6 * gone, -1 - 4 * gone);
        c.sting = new Vec3(Math.sin(age * 0.5), 0.2, -0.4);
        c.tailPull = 0.13 * throes + 0.04;
        c.fangs = 1 - gone;
        hands(c, 2.4 - 0.2 * gone, 1.2 - 1.9 * gone, 2.1 + 0.6 * gone, new Vec3(0.4 - 0.4 * gone, 0.7 - 0.8 * gone, 0.8), 0.5 + 0.5 * Math.sin(age * 0.9) * throes);
    }
}
