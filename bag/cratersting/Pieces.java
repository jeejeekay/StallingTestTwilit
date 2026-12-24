package IGoByJake.forlornfossil.cratersting;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Where every piece of its model goes for a {@link Rig.Frame}. The names are those in tools/make_models.py. */
public final class Pieces {
    /** Draws one piece: its joint, the way it points, its back, how wide and how long, and how brightly it glows. */
    public interface Sink {
        void piece(String name, Vec3 at, Vec3 forward, Vec3 up, double wide, double along, double glow);
    }

    private Pieces() {
    }

    /**
     * @param broken a bit for every broken leg
     * @param hot    0 to 1: how far its crystals are lit up by what it is doing
     */
    public static void place(Rig.Frame f, int broken, double age, double hot, Sink out) {
        double glow = 0.55 + 0.45 * hot + 0.12 * Math.sin(age * 0.13);
        out.piece("shield", f.centre, f.forward, f.up, 1, 1, glow);
        for (int s = -1; s <= 1; s += 2) {
            double open = f.fangs + Math.sin(age * 0.31 + s) * 0.08;
            Vec3 at = f.at(0.27 * s, -0.2, 1.72);
            out.piece("fang", at, f.forward.add(f.left.scale(s * open * 0.6)).normalize(), f.up.add(f.forward.scale(-open * 0.5)).add(f.left.scale(-s * open * 0.5)).normalize(), 1, 1, glow);
        }
        for (int i = 0; i < 3; i++) {
            Vec3 way = f.spine[i].subtract(f.spine[i + 1]).normalize(), l = i == 0 ? f.left : f.left.lerp(f.backLeft, i / 2.0).normalize();
            out.piece("plate" + i, f.spine[i].lerp(f.spine[i + 1], 0.55), way, way.cross(l).normalize(), 1, 1, glow);
        }
        star(f, age, hot, out);
        // tail
        for (int i = 0; i < Rig.TAIL; i++) {
            Vec3 way = f.tail[i + 1].subtract(f.tail[i]);
            double l = way.length();
            way = l < 1.0E-4 ? f.up : way.scale(1 / l);
            Vec3 up = back(way, f.backLeft);
            double wide = 1.1 - i * 0.06;
            if (i < Rig.TAIL - 1) out.piece("tail", f.tail[i], way, up, wide, l * 16 / 17.2, glow * (0.8 + 0.4 * Math.sin(age * 0.22 - i * 0.7)));
            else out.piece("sting", f.tail[i], way, up, 1.02, l * 16 / 21.6, glow + hot * 0.6);
        }
        for (int i = 0; i < Rig.LEGS; i++) {
            double g = (broken >> i & 1) == 0 ? glow : 0.05;
            Vec3 out2 = f.foot[i].subtract(f.hip[i]).multiply(1, 0, 1).normalize(), side = out2.cross(new Vec3(0, 1, 0));
            out.piece("hip", f.hip[i], out2, f.up, 1, 1, g);
            bone("femur", f.hip[i], f.knee[i], side, 2 * 16 / 32.0, g, out);
            bone("tibia", f.knee[i], f.ankle[i], side, 1, g, out);
            bone("tarsus", f.ankle[i], f.foot[i], side, 1, g, out);
        }
        for (int s = 0; s < 2; s++) {
            Vec3 bend = f.elbow[s].subtract(f.shoulder[s]).cross(f.wrist[s].subtract(f.shoulder[s]));
            Vec3 side = bend.lengthSqr() < 1.0E-4 ? f.left : bend.normalize();
            bone("upper", f.shoulder[s], f.elbow[s], side, 1, glow, out);
            bone("fore", f.elbow[s], f.wrist[s], side, 1, glow, out);
            Vec3 way = f.handWay[s], l = f.up.cross(way).normalize(), up = way.cross(l);
            String hand = s == 0 ? "shear" : "maul";
            // each hand's finger is on the inside; it swings away to open
            int in = s == 0 ? -1 : 1;
            out.piece(hand, f.wrist[s], way, up, 1, 1, glow);
            Vec3 hinge = f.wrist[s].add(way.scale(s == 0 ? 0.95 : 1.12)).add(l.scale(in * (s == 0 ? 0.26 : 0.4)));
            out.piece(hand + "_finger", hinge, way.add(l.scale(in * f.grip[s] * 1.1)).normalize(), up, 1, 1, glow);
        }
    }

    /** Five petals over the heart: shut, a thorn of rock; open, a star. */
    private static void star(Rig.Frame f, double age, double hot, Sink out) {
        Vec3 way = f.spine[0].subtract(f.spine[2]).normalize(), up = way.cross(f.backLeft).normalize(), l = up.cross(way);
        Vec3 at = f.spine[1].add(up.scale(0.62));
        double beat = 1 + 0.08 * Math.sin(age * 0.35) + hot * 0.1;
        out.piece("heart", at, way, up, beat, beat, 0.5 + f.bloom * 0.7);
        double lie = Mth.lerp(Mth.clamp(f.bloom, 0, 1), 1.84, 0.12) + 0.03 * Math.sin(age * 0.09);
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 * i / 5;
            Vec3 round = way.scale(Math.cos(a)).add(l.scale(Math.sin(a)));
            Vec3 along = round.scale(Math.cos(lie)).add(up.scale(Math.sin(lie))).normalize();
            Vec3 outer = round.scale(Math.sin(lie)).subtract(up.scale(Math.cos(lie)));          // the rock side faces out
            out.piece("petal", at.add(round.scale(0.36)), along, outer.normalize(), 1.05, 1.15, 0.3 + f.bloom);
        }
    }

    private static Vec3 back(Vec3 way, Vec3 left) {
        Vec3 u = way.cross(left);
        return u.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : u.normalize();
    }

    private static void bone(String name, Vec3 a, Vec3 b, Vec3 side, double wide, double glow, Sink out) {
        Vec3 way = b.subtract(a);
        double l = way.length();
        if (l < 1.0E-4) return;
        way = way.scale(1 / l);
        double full = switch (name) {
            case "femur" -> Rig.FEMUR;
            case "tibia" -> Rig.TIBIA;
            case "tarsus" -> Rig.TARSUS;
            default -> Rig.UPPER;
        };
        Vec3 up = side.cross(way);
        out.piece(name, a, way, up.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : up.normalize(), wide, l / full, glow);
    }
}
