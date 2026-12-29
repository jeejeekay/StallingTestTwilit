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

    /** The tooltips, side by side. */
    static final class Tips extends net.minecraft.client.gui.screens.Screen {
        Tips() {
            super(net.minecraft.network.chat.Component.empty());
        }

        @Override
        public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float partial) {
            renderBackground(g);
            Item[] all = {Bosses.CRESCENT_FIN.get(), Bosses.STAR_NOSE.get(), Bosses.STREAMER_GILL.get(), Bosses.POLE_RING.get(), Bosses.MOON_CHAKRAM.get(), Bosses.SHEAR_EDGE.get(), Bosses.ORE_LASER_LENS.get(), IGoByJake.quicreate.boss.Fight.item("quicreate:oxsorption_plate")};
            for (int i = 0; i < all.length; i++) {
                int x = 20 + i % 2 * 290, y = 30 + i / 2 * 80;
                g.pose().pushPose();
                g.pose().translate(x, y, 0);
                g.pose().scale(2, 2, 2);
                g.renderItem(new ItemStack(all[i]), 0, 0);
                g.pose().popPose();
                g.renderTooltip(font, new ItemStack(all[i]), x + 32, y + 16);
            }
        }
    }

    static void script() {
        Demo.shot("90_tips", 80, p -> client(() -> Minecraft.getInstance().setScreen(new Tips())));
        Demo.shot("90_tips_end", 5, p -> client(() -> Minecraft.getInstance().setScreen(null)));
        Demo.shot("91_fin_back", 90, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            p.serverLevel().setDayTime(4000);
            p.serverLevel().setWeatherParameters(20000, 0, false, false);
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) p.serverLevel().setBlock(AT.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            place(p, at(0, 0, 0), 20, 5);
            wear(p, "charm", Bosses.CRESCENT_FIN.get());
            client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK));
        });
        Demo.shot("91_fin_front", 20, p -> client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_FRONT)));
        for (int i = 0; i < 6; i++) {
            int n = i;
            Demo.shot("92_fin_glide_" + i, n == 0 ? 8 : 12, p -> {
                if (n == 0) {
                    place(p, at(0, 70, 0), 0, 12);
                    client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK));
                }
                if (n == 1) client(() -> IGoByJake.quicreate.boss.trinket.Glide.ask(Minecraft.getInstance().player));   // what a jump in the air does
                if (n == 2) client(() -> Minecraft.getInstance().player.setXRot(38));
                if (n == 4) client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_FRONT));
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
        for (int i = 0; i < 26; i++) {                             // put away, and taken out again: what one sees of it, tick by tick
            int n = i;
            Demo.shot(String.format("93_draw_%02d", i), i == 1 ? 30 : 1, p -> {
                if (n == 0) client(() -> Minecraft.getInstance().player.getInventory().selected = 3);
                if (n == 2) client(() -> Minecraft.getInstance().player.getInventory().selected = 0);
            });
        }
        Demo.shot("93_chakram_hand_1", 7, p -> { });
        Demo.shot("93_chakram_hand_2", 7, p -> { });
        Demo.shot("93_chakram_hand_front", 14, p -> client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_FRONT)));
        for (int i = 0; i < 12; i++) {
            int n = i;
            Demo.shot(String.format("93_drawn_%02d", i), i == 1 ? 30 : 1, p -> {
                if (n == 0) client(() -> Minecraft.getInstance().player.getInventory().selected = 3);
                if (n == 2) client(() -> Minecraft.getInstance().player.getInventory().selected = 0);
            });
        }
        Demo.shot("93_chakram_hand_back", 14, p -> client(() -> Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK)));
        Demo.shot("93_chakram_hand_left", 14, p -> {
            p.setItemInHand(InteractionHand.OFF_HAND, p.getMainHandItem().copy());
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            client(() -> Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON));
        });
        Demo.shot("93_chakram_hand_end", 14, p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, p.getOffhandItem().copy());
            p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        });
        for (int i = 0; i < 34; i++) {
            int n = i;
            Demo.shot("94_chakram_" + String.format("%02d", i), 1, p -> {
                if (n == 0) p.getMainHandItem().use(p.serverLevel(), p, InteractionHand.MAIN_HAND);
            });
        }
        Demo.shot("94b_far", 60, p -> husk.moveTo(at(0, 0, 40)));      // far enough off to see it come home
        for (int i = 0; i < 46; i++) {
            int n = i;
            Demo.shot("94b_home_" + String.format("%02d", i), 1, p -> {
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
        Demo.shot("95_end", 160, p -> {                              // the way one throws it at the ground before somebody
            client(() -> Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON));
            place(p, at(-2.5, 0, 0), -30, 38);
        });
        for (int i = 0; i < 16; i++) {
            int n = i;
            Demo.shot(String.format("95_ground_%02d", i), 1, p -> {
                if (n == 0) p.getMainHandItem().use(p.serverLevel(), p, InteractionHand.MAIN_HAND);
            });
        }
        Demo.shot("97_bow_0", 40, p -> {
            place(p, at(0, 0, 0), 0, 2);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Bosses.ECHO_BOW.get()));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(net.minecraft.world.item.Items.ARROW, 64));
            p.getInventory().setItem(4, new ItemStack(Bosses.CURVED_TOOTH.get()));
            husk = EntityType.HUSK.create(p.serverLevel());
            husk.setNoAi(true);
            husk.moveTo(at(0, 0, 24));
            p.serverLevel().addFreshEntity(husk);
        });
        Demo.shot("97_bow_1", 24, p -> client(() -> Minecraft.getInstance().gameMode.useItem(Minecraft.getInstance().player, InteractionHand.MAIN_HAND)));
        for (int i = 0; i < 14; i++) {
            int n = i;
            Demo.shot(String.format("97_flies_%02d", i), 1, p -> {
                if (n == 0) p.getMainHandItem().releaseUsing(p.serverLevel(), p, 72000 - 25);
            });
        }
        Demo.shot("98_side", 40, p -> {
            place(p, at(-14, 1, 12), -90, 4);
            husk.setHealth(20);
        });
        for (int i = 0; i < 12; i++) {
            int n = i;
            Demo.shot(String.format("98_side_%02d", i), 1, p -> {
                if (n > 0) return;
                var a = new net.minecraft.world.entity.projectile.Arrow(p.serverLevel(), p);
                ((net.minecraft.world.item.BowItem) Bosses.ECHO_BOW.get()).customArrow(a);
                a.setPos(at(0, 1.4, 0));
                a.shoot(0, 0.03, 1, 3, 0);
                p.serverLevel().addFreshEntity(a);
            });
        }
        Demo.shot("96_end", 20, p -> client(() -> Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON)));
    }
}
