package IGoByJake.forlornfossil.boss;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A box on a boss that can be rammed, placed relative to where the boss stands and faces. */
public record RamZone(String name, double forward, double up, double width, double height) {
    public AABB box(PhasedBoss boss) {
        Vec3 c = boss.position().add(boss.forward().scale(forward)).add(0, up, 0);
        return AABB.ofSize(c, width, height, width);
    }
}
