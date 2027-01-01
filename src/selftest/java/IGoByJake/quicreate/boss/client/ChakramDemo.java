package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Bosses;
import IGoByJake.quicreate.boss.entity.Chakram;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Build-only: the Moon Chakram on its way, filmed as whoever threw it sees it, and how evenly it goes. */
@Mod.EventBusSubscriber(modid = Bosses.MODID, value = Dist.CLIENT)
public final class ChakramDemo {
    private static final BlockPos AT = new BlockPos(8, -58, 9908);
    private static final List<String> STEPS = new ArrayList<>();
    private static Vec3 was, wasTold;
    private static int which;
    private static Husk husk;

    private static Vec3 at(double x, double y, double z) {
        return Vec3.atBottomCenterOf(AT).add(x, y, z);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) throws Exception {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.level == null || mc.player == null || mc.player.distanceToSqr(at(0, 0, 0)) > 4000) return;
        for (var e : mc.level.entitiesForRendering()) if (e instanceof Chakram c) {
            var f = Chakram.class.getDeclaredField("told");
            f.setAccessible(true);
            Vec3 m = c.middle(), told = (Vec3) f.get(c);
            if (which == c.getId() && was != null) STEPS.add(String.format("%s%.2f/%.2f", c.moon() ? "" : String.format("<%.1f:", c.home(1)), m.distanceTo(was), told == null || wasTold == null ? -1 : told.distanceTo(wasTold)));
            else STEPS.add("new");
            which = c.getId();
            was = m;
            wasTold = told;
        }
    }

    private static Vec3 aim(double t) {
        double yaw = t < 4 ? 0 : t < 8 ? Mth.clamp((t - 4) * 2, 0, 1) * 35 : 35 - Mth.clamp((t - 8) * 2, 0, 1) * 75, pitch = t < 4 ? 1 : t < 8 ? 1 + Mth.clamp((t - 4) * 2, 0, 1) * 17 : 18 - Mth.clamp((t - 8) * 2, 0, 1) * 30;
        return Vec3.directionFromRotation((float) pitch, (float) yaw);
    }

    private static void toss(ServerPlayer p, double t) {
        Vec3 d = aim(t);
        p.setXRot((float) -Math.toDegrees(Math.asin(d.y)));
        p.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
        p.getMainHandItem().use(p.serverLevel(), p, InteractionHand.MAIN_HAND);
    }

    static void script() {
        Demo.shot("chakram_place", 90, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            p.serverLevel().setDayTime(4000);
            p.serverLevel().setWeatherParameters(20000, 0, false, false);
            for (int x = -30; x <= 30; x++) for (int z = -4; z <= 46; z++) p.serverLevel().setBlock(AT.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            for (int x = 8; x <= 30; x++) for (int y = 0; y < 14; y++) p.serverLevel().setBlock(AT.offset(x, y, 20), Blocks.STONE_BRICKS.defaultBlockState(), 2);
            for (int y = 0; y < 14; y++) for (int z = 0; z <= 46; z++) p.serverLevel().setBlock(AT.offset(-24, y, z), Blocks.STONE_BRICKS.defaultBlockState(), 2);
            p.teleportTo(p.serverLevel(), at(0, 0, 0).x, at(0, 0, 0).y, at(0, 0, 0).z, 0, 1);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Bosses.MOON_CHAKRAM.get()));
            husk = EntityType.HUSK.create(p.serverLevel());
            husk.setNoAi(true);
            husk.moveTo(at(0, 0, 26));
            p.serverLevel().addFreshEntity(husk);
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON));
        });
        for (int i = 0; i < 3; i++) {                              // in the game's own time
            int n = i;
            Demo.shot("chakram_even_" + i, 110, p -> {
                if (n > 0) Demo.note("steps, as seen / as the server said them: " + String.join(" ", STEPS));
                STEPS.clear();
                toss(p, n * 4 + 3.9);
            });
        }
        Demo.shot("chakram_film", 3, p -> {
            Demo.note("steps, as seen / as the server said them: " + String.join(" ", STEPS));
            STEPS.clear();
            Minecraft.getInstance().execute(() -> {
                try {
                    Film.roll(Minecraft.getInstance(), "chakram", 12, 70, (t, partial) -> new Vec3[]{at(0, 1.62, 0), at(0, 1.62, 0).add(aim(t))});
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            });
        });
        for (int i = 0; i < 3; i++) {
            int n = i;
            Demo.shot("chakram_toss_" + i, 80, p -> {
                Demo.note("thrown at picture " + Film.frame);
                toss(p, n * 4 + 3.9);
            });
        }
        Demo.shot("chakram_end", 20, p -> husk.discard());
    }
}
