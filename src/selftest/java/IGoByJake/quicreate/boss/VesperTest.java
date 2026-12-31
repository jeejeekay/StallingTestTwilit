package IGoByJake.quicreate.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Build-only: eight vespers of Alex's Caves in a cave with pillars and walls: what a tick costs, how often they bite, how long they hang about without getting anywhere. */
final class VesperTest {
    private static final BlockPos C = new BlockPos(8, 60, 900);
    private static final int HALF = 20, HIGH = 14;
    private static final List<Mob> BATS = new ArrayList<>();
    private static Dummy prey;
    private static long began, spent;
    private static int ticks, bites, first, idle, looked;
    private static boolean counts;

    private VesperTest() {
    }

    static void steps() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent e) -> {
            if (e.level != SelfTest.level || !counts) return;
            if (e.phase == TickEvent.Phase.START) began = System.nanoTime();
            else if (began != 0) {
                spent += System.nanoTime() - began;
                ticks++;
            }
        });
        MinecraftForge.EVENT_BUS.addListener((LivingHurtEvent e) -> {
            if (e.getEntity() == prey && BATS.contains(e.getSource().getEntity())) {
                bites++;
                if (first < 0) first = SelfTest.waited;
            }
        });
        SelfTest.step("vespers: a cave", 40, () -> {
            ServerLevel l = SelfTest.level;
            HomeTest.fetch(l, C, 3);
            for (int x = -HALF - 1; x <= HALF + 1; x++) for (int z = -HALF - 1; z <= HALF + 1; z++) for (int y = -1; y <= HIGH; y++) {
                boolean rock = Math.abs(x) > HALF || Math.abs(z) > HALF || y < 0 || y == HIGH;
                rock |= Math.floorMod(x, 9) < 3 && Math.floorMod(z, 9) < 3 && (x > 3 || x < -3);                     // pillars
                rock |= z == 7 && x < 8 && y < 11 || z == -9 && x > -8 && y > 3 || x == 0 && z > -9 && z < 2 && y < 9;                 // walls, open at one side, above or below
                l.setBlock(C.offset(x, y, z), (rock ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            }
        }, () -> SelfTest.waited > 30);
        run("nobody there", 0, 300, false);
        run("they are after somebody who walks about", 8, 1200, false);
        run("they cannot get at somebody", 8, 600, true);
    }

    private static void run(String name, int many, int time, boolean shut) {
        SelfTest.step("vespers: " + name, time + 10, () -> {
            ServerLevel l = SelfTest.level;
            prey = new Dummy(l);
            prey.setNoAi(true);
            prey.moveTo(at(0, shut));
            l.addFreshEntity(prey);
            if (shut) for (BlockPos p : BlockPos.betweenClosed(prey.blockPosition().offset(-2, 0, -2), prey.blockPosition().offset(2, 4, 2)))
                if (Math.abs(p.getX() - prey.getBlockX()) == 2 || Math.abs(p.getZ() - prey.getBlockZ()) == 2 || p.getY() - prey.getBlockY() == 4) l.setBlock(p, Blocks.GLASS.defaultBlockState(), 2);
            BATS.clear();
            for (int i = 0; i < many; i++) {
                Mob b = (Mob) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("alexscaves:vesper")).create(l);
                b.moveTo(C.getX() - 16.5 + 4 * i, C.getY() + 10, C.getZ() + (i % 2 == 0 ? -15.5 : 13.5), 0, 0);
                b.setPersistenceRequired();
                l.addFreshEntity(b);
                BATS.add(b);
            }
            spent = began = 0;
            ticks = bites = idle = looked = 0;
            first = -1;
        }, () -> {
            counts = SelfTest.waited > 20;
            prey.setPos(at(SelfTest.waited, shut));
            prey.setHealth(100);
            prey.invulnerableTime = 0;
            for (Mob b : BATS) {
                b.setHealth(b.getMaxHealth());
                if (b.getTarget() != prey) b.setTarget(prey);
                if (SelfTest.waited > 40) {
                    looked++;
                    if (b.getDeltaMovement().length() < 0.03 && b.distanceTo(prey) > 4) idle++;
                }
            }
            if (SelfTest.waited < time) return false;
            counts = false;
            SelfTest.check("vespers: " + name + ", so it goes", BATS.stream().noneMatch(b -> b.isRemoved()) && (shut || BATS.isEmpty() || bites > 5),
                    String.format("%.2f ms a tick; %d bites, the first after %d ticks; %.0f %% of the time they hang about; on average %.1f blocks away", spent / 1e6 / Math.max(1, ticks), bites, first, 100.0 * idle / Math.max(1, looked), BATS.stream().mapToDouble(b -> b.distanceTo(prey)).average().orElse(0)));
            BATS.forEach(net.minecraft.world.entity.Entity::discard);
            prey.discard();
            return true;
        });
    }

    /** Where they are after so many ticks: round the cave at a walk, between the walls. */
    private static Vec3 at(int t, boolean shut) {
        double a = shut ? 1 : t * 0.012;
        return new Vec3(C.getX() + 0.5 + Math.cos(a) * 15, C.getY(), C.getZ() + 0.5 + Math.sin(a) * 15);
    }
}
