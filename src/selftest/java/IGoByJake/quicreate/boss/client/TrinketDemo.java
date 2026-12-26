package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Bosses;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import top.theillusivec4.curios.api.CuriosApi;

/** Build-only: pictures of the fin on a back, the chakram on its way, and the look through the ground. */
final class TrinketDemo {
    private static final BlockPos AT = new BlockPos(8, -58, 9808);
    private static Husk husk;

    private TrinketDemo() {
    }

    static void client(Runnable what) {
        Minecraft.getInstance().execute(what);
    }

    static void wear(ServerPlayer p, String slot, Item what) {
        CuriosApi.getCuriosInventory(p).ifPresent(i -> i.setEquippedCurio(slot, 0, new ItemStack(what)));
    }

    private static Vec3 at(double x, double y, double z) {
        return Vec3.atBottomCenterOf(AT).add(x, y, z);
    }

    private static void place(ServerPlayer p, Vec3 at, float yaw, float pitch) {
        p.stopRiding();
        p.teleportTo(p.serverLevel(), at.x, at.y, at.z, yaw, pitch);
    }

    static void script() {
        Demo.shot("91_fin_back", 90, p -> {
            p.setGameMode(GameType.SURVIVAL);
            p.serverLevel().setDayTime(4000);
            p.serverLevel().setWeatherParameters(20000, 0, false, false);
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) p.serverLevel().setBlock(AT.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            place(p, at(0, 0, 0), 20, 5);
            wear(p, "charm", Bosses.CRESCENT_FIN.get());
            client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK));
        });
        Demo.shot("91_fin_front", 20, p -> client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_FRONT)));
        for (int i = 0; i < 5; i++) {
            int n = i;
            Demo.shot("92_fin_glide_" + i, n == 0 ? 7 : 12, p -> {
                if (n == 0) {
                    place(p, at(0, 60, 0), 0, n == 0 ? 12 : 0);
                    p.startFallFlying();
                    client(() -> {
                        Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
                        Minecraft.getInstance().player.startFallFlying();
                    });
                }
                if (n == 3) client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            });
        }
        Demo.shot("93_chakram_hand", 60, p -> {
            place(p, at(0, 0, 0), 0, 0);
            wear(p, "charm", net.minecraft.world.item.Items.AIR);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Bosses.MOON_CHAKRAM.get()));
            husk = EntityType.HUSK.create(p.serverLevel());
            husk.setNoAi(true);
            husk.moveTo(at(0, 0, 16));
            p.serverLevel().addFreshEntity(husk);
            client(() -> Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON));
        });
        for (int i = 0; i < 9; i++) {
            int n = i;
            Demo.shot("94_chakram_" + i, 2, p -> {
                if (n == 0) p.getMainHandItem().use(p.serverLevel(), p, InteractionHand.MAIN_HAND);
            });
        }
        Demo.shot("95_chakram_side", 40, p -> {
            husk.discard();
            place(p, at(-2.5, 0, 0), -30, 8);
        });
        for (int i = 0; i < 4; i++) {
            int n = i;
            Demo.shot("95_chakram_side_" + i, 2, p -> {
                if (n == 0) p.getMainHandItem().use(p.serverLevel(), p, InteractionHand.MAIN_HAND);
                if (n == 1) client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK));
            });
        }
        Demo.shot("96_end", 20, p -> client(() -> Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON)));
    }
}
