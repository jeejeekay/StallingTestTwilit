package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Where every bone of it goes for a {@link Gait.Frame}. The names are those in tools/make_models.py. Its bones hold
 * together only as long as the amber burns: {@code loose} lets them drop into a heap, each to a place of its own, and
 * brings them back.
 */
public final class FossilBones {
    private FossilBones() {
    }

    /** Where the string of amber hangs: in the gullet while it has its face, then below its bare throat. */
    public static Vec3 throat(Gait.Frame f, boolean face, double age) {
        if (face) return f.head.add(f.headWay.scale(0.42)).add(f.headUp.scale(-0.3 - 0.42 * Mth.clamp(f.jaw, 0, 1)));
        Vec3 l = f.headUp.cross(f.headWay).normalize();
        return f.neck.lerp(f.head, 0.72).add(0, -1.02, 0).add(l.scale(0.12 * Math.sin(age * 0.17))).add(f.foreWay.scale(0.22 + 0.08 * Math.sin(age * 0.23)));
    }

    /** @param glow of the amber, 0 to 1 */
    public static void place(Gait.Frame f, boolean face, double loose, double age, double glow, Pieces.Sink sink) {
        double floor = Math.min(Math.min(f.foot[0].y, f.foot[1].y), Math.min(f.foot[2].y, f.foot[3].y));
        Pieces.Sink out = loose < 0.001 ? sink : heap(f, floor, loose, sink);
        out.piece("chest", f.chest, f.foreWay, f.foreUp, 1, 1, glow);
        out.piece("hips", f.hips, f.hindWay, f.hindUp, 1, 1, glow);
        Vec3 a = f.chest.add(f.foreWay.scale(-1.1)).add(f.foreUp.scale(0.42)), b = f.hips.add(f.hindWay.scale(0.75)).add(f.hindUp.scale(0.2)), m = f.back.add(0, 0.3, 0).scale(2).subtract(a.add(b).scale(0.5));
        for (int i = 0; i < 2; i++) {
            Vec3 way = Pieces.curve(a, m, b, i / 2.0).subtract(Pieces.curve(a, m, b, (i + 1) / 2.0));
            double l = way.length();
            way = l < 1.0E-4 ? f.foreWay : way.scale(1 / l);
            out.piece("vertebra", Pieces.curve(a, m, b, (i + 0.5) / 2), way, Pieces.square(way, f.foreUp.lerp(f.hindUp, (i + 0.5) / 2)), 1, Mth.clamp(l / 0.9, 0.7, 1.5), glow);
        }
        Vec3 nape = f.head.subtract(f.neck);
        double nl = Math.max(0.2, nape.length());
        nape = nape.scale(1 / nl);
        out.piece("neck", f.neck.subtract(nape.scale(0.15)), nape, Pieces.square(nape, f.foreUp.add(f.headUp)), 1, (nl + 0.15) / 1.1, glow);
        Vec3 w = f.headWay, u = f.headUp;
        out.piece("skull", f.head, w, u, 1, 1, glow);
        if (face) out.piece("face", f.head, w, u, 1, 1, glow);
        double open = f.jaw * 0.98;
        out.piece("jaw", f.head.add(u.scale(-0.34)).add(w.scale(-0.02)), w.scale(Math.cos(open)).subtract(u.scale(Math.sin(open))), u.scale(Math.cos(open)).add(w.scale(Math.sin(open))), 1, 1, glow);
        if (!face || f.jaw > 0.12) {
            Vec3 ring = face ? w.scale(0.92).subtract(u.scale(0.35)).normalize() : f.foreWay;
            out.piece("gorget", throat(f, face, age), ring, Pieces.square(ring, u), face ? 0.7 + 0.35 * Math.min(1, f.jaw) : 1.15, 1, glow);
        }
        for (int i = 0; i < Gait.LEGS; i++) {
            boolean front = i < 2;
            Vec3 way = front ? f.foreWay : f.hindWay, flat = way.multiply(1, 0, 1).normalize();
            Pieces.bone(front ? "humerus" : "thigh", f.top[i], f.bend[i], way, front ? 1.45 : 1.55, 1, glow, out);
            Pieces.bone(front ? "ulna" : "shin", f.bend[i], f.ankle[i], way, front ? 1.4 : 1.35, 1, glow, out);
            if (!front) Pieces.bone("hock", f.ankle[i], f.foot[i].add(0, 0.2, 0), way, 0.62, 1, glow, out);
            double lift = Mth.clamp((f.foot[i].y - floor) * 0.8, 0, 0.7);
            Vec3 toe = flat.scale(Math.cos(lift)).add(0, -Math.sin(lift), 0);
            out.piece("foot", f.foot[i], toe, Pieces.square(toe, new Vec3(0, 1, 0)), front ? 1 : 1.08, 1, glow);
        }
        Vec3 up = f.hindUp;
        int n = f.tail.length - 1;
        for (int i = 0; i < n; i++) {
            Vec3 d = f.tail[i + 1].subtract(f.tail[i]).normalize();
            up = Pieces.square(d, up);
            out.piece(i == n - 1 ? "tailtip" : "tailbone", f.tail[i], d, up, i == n - 1 ? 1 : 1.12 - 0.11 * i, 1, glow);
        }
    }

    /** The face lies in front with its eyes to the sky; everything else ends up round the middle, not all at once. */
    private static Pieces.Sink heap(Gait.Frame f, double floor, double loose, Pieces.Sink out) {
        Vec3 middle = f.chest.lerp(f.hips, 0.45), ahead = f.foreWay.multiply(1, 0, 1).normalize();
        int[] n = {0};
        return (name, at, way, up, wide, along, glow) -> {
            int i = n[0]++;
            boolean face = name.equals("face"), big = face || name.equals("chest") || name.equals("hips") || name.equals("skull");
            double a = i * 2.399963, r = 0.45 + 2.1 * Math.sqrt((i * 7 % 23) / 23.0), late = Mth.clamp(loose * 1.6 - (i % 9) / 15.0, 0, 1);
            Vec3 lie = new Vec3(middle.x + Math.cos(a) * r, floor + (big ? 0.35 : 0.14 + 0.5 * Math.max(0, 1 - r / 1.8)), middle.z + Math.sin(a) * r);
            Vec3 lw = new Vec3(Math.cos(a * 3.1), 0.12 * Math.sin(a * 5), Math.sin(a * 3.1)).normalize(), lu = new Vec3(Math.sin(a * 2) * 0.5, 1, Math.cos(a * 2) * 0.5).normalize();
            if (face) {
                lie = new Vec3(middle.x + ahead.x * 2.3, floor - 0.5, middle.z + ahead.z * 2.3);
                lw = ahead.scale(0.5).add(0, 0.87, 0).normalize();
                lu = ahead.scale(-0.87).add(0, 0.5, 0).normalize();
            }
            Vec3 w = way.lerp(lw, late), u = up.lerp(lu, late);
            w = w.lengthSqr() < 0.01 ? lw : w.normalize();
            out.piece(name, new Vec3(Mth.lerp(late, at.x, lie.x), Mth.lerp(late * late, at.y, lie.y), Mth.lerp(late, at.z, lie.z)), w, Pieces.square(w, u), wide, along, glow * (1 - 0.9 * loose));
        };
    }
}
