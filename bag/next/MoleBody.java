package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.body.Beast;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the dire mole holds itself, and where its pieces go. */
public final class MoleBody {
    public static final double SIZE = 1.25;
    private static final Gait.Build BASE = new Gait.Build(1.25, 2.15, 1.45, 0.75, 0.7, 0.7, 0.65, 0.55, 3, 0.36,
            1.3, 0.98, 0.72, 0.12, 0.3, 0.24, 7, 3.2, 0.7, 0.55, 0.4, 52, 0.22, 0.55);
    public static final Gait.Build BUILD = BASE.scaled(SIZE);
    public static final Beast PIECES = new Beast(BASE, 2, 0.55, 1, 0.5, 0.05, 0, 0.3, 0.1, 0.36);

    private MoleBody() {
    }

    private static Vec3 h(double x, double y, double z) {
        return new Vec3(x, y, z).scale(SIZE);
    }

    public static void pose(Gait g, String move, int stage, double t, double n, boolean asleep, double age) {
        Gait.Cues c = g.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        c.head = h(0.05 * Math.sin(age * 0.09), 0.12 + 0.02 * Math.sin(age * 0.13), 0.55);
        c.nod = -6 + 4 * Math.sin(age * 0.11);
        switch (move) {
            case "smell" -> {
                c.fore = 1 + 0.22 * in;
                c.head = h(0, 0.12 + 0.42 * in, 0.5);
                c.nod = -6 + 58 * in + 3 * Math.sin(age * 1.4);
            }
            case "maul" -> {
                c.rear = 0.8 * in;
                c.head = h(0, 0.3, 0.55);
                c.jaw = in;
            }
            case "stunned" -> {
                c.fore = 1 - 0.5 * in;
                c.hind = 1 - 0.4 * in;
                c.head = h(0.1 * Math.sin(age * 0.2), -0.35 * in, 0.6);
                c.tilt = 20 * Math.sin(age * 0.2) * in;
                c.jaw = 0.5 * in;
            }
            default -> {
            }
        }
    }

    /** @param sniff how wide the star of its nose is spread, 0 to 1 */
    public static void place(Gait.Frame f, double age, double glow, double sniff, Pieces.Sink out) {
        PIECES.place(f, SIZE, age, glow, out);
        Vec3 w = f.headWay, u = f.headUp, l = u.cross(w).normalize(), nose = Beast.onHead(f, 0, -0.04 * SIZE, 1.0 * SIZE);
        out.piece("nose", nose, w, u, SIZE, SIZE, glow);
        for (int i = 0; i < 10; i++) {                             // the star it smells with
            double a = Math.PI * 2 * (i + 0.5) / 10, open = 0.55 + 0.75 * sniff + 0.12 * Math.sin(age * 0.5 + i * 1.9);
            Vec3 ray = l.scale(Math.cos(a)).add(u.scale(Math.sin(a))), way = w.scale(Math.cos(open)).add(ray.scale(Math.sin(open))).normalize();
            out.piece("feeler", nose.add(ray.scale(0.14 * SIZE)).add(w.scale(0.1 * SIZE)), way, Pieces.square(way, ray), SIZE, SIZE * (0.8 + 0.35 * sniff), glow + 0.4 * sniff);
        }
    }
}
