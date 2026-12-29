package IGoByJake.quicreate.satchel;

import IGoByJake.quicreate.boss.SelfTest;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayer;

import java.util.UUID;

/** Build-only: the Hide Satchel takes anything but itself, and keeps it. */
public final class SatchelTest {
    private SatchelTest() {
    }

    public static void run(ServerLevel level) {
        FakePlayer p = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "satchel"));
        ItemStack bag = new ItemStack(SatchelContent.HIDE_SATCHEL.get());
        p.getInventory().selected = 2;
        p.getInventory().setItem(2, bag);
        ItemStack inner = new ItemStack(SatchelContent.HIDE_SATCHEL.get());
        for (int depth = 0; depth < 3; depth++) {                           // satchels full of satchels
            p.getInventory().setItem(2, inner);
            HideSatchelMenu in = new HideSatchelMenu(1, p.getInventory(), InteractionHand.MAIN_HAND);
            for (int i = 0; i < 98; i++) in.slots.get(i).set(new ItemStack(Items.DIAMOND_SWORD));
            ItemStack next = new ItemStack(SatchelContent.HIDE_SATCHEL.get());
            p.getInventory().setItem(3, next);
            p.getInventory().setItem(2, next);
            HideSatchelMenu out = new HideSatchelMenu(1, p.getInventory(), InteractionHand.MAIN_HAND);
            out.slots.get(98).set(inner);
            inner = next;
        }
        ItemStack kept = inner.copy();
        p.getInventory().clearContent();
        p.getInventory().setItem(2, bag);
        p.getInventory().setItem(5, inner);
        p.getInventory().setItem(6, new ItemStack(Items.SHULKER_BOX));
        HideSatchelMenu m = new HideSatchelMenu(1, p.getInventory(), InteractionHand.MAIN_HAND);
        int bar = HideSatchelMenu.SIZE + 27;
        m.clicked(bar + 5, 0, ClickType.QUICK_MOVE, p);
        m.clicked(bar + 6, 0, ClickType.PICKUP, p);
        m.clicked(98, 0, ClickType.PICKUP, p);
        m.clicked(bar + 2, 0, ClickType.QUICK_MOVE, p);
        m.clicked(bar + 2, 0, ClickType.PICKUP, p);
        m.clicked(40, 2, ClickType.SWAP, p);
        SelfTest.check("a satchel does not go into itself", p.getInventory().getItem(2) == bag && m.getCarried().isEmpty() && m.stillValid(p), "hand " + p.getInventory().getItem(2) + " carried " + m.getCarried());
        ItemStack again = ItemStack.of(bag.save(new net.minecraft.nbt.CompoundTag()));
        p.getInventory().setItem(2, again);
        HideSatchelMenu n = new HideSatchelMenu(2, p.getInventory(), InteractionHand.MAIN_HAND);
        SelfTest.check("a satchel and a shulker box are in it after saving", !kept.isEmpty() && ItemStack.matches(n.slots.get(0).getItem(), kept) && n.slots.get(98).getItem().is(Items.SHULKER_BOX), n.slots.get(0).getItem() + " " + n.slots.get(98).getItem());

        p.getInventory().setItem(2, new ItemStack(Items.STICK));
        p.getInventory().offhand.set(0, bag);
        HideSatchelMenu o = new HideSatchelMenu(3, p.getInventory(), InteractionHand.OFF_HAND);
        o.clicked(40, 40, ClickType.SWAP, p);
        SelfTest.check("nor out of the other hand", p.getOffhandItem() == bag && o.slots.get(40).getItem().isEmpty(), "" + p.getOffhandItem());

        ItemStack full = new ItemStack(SatchelContent.HIDE_SATCHEL.get());
        p.getInventory().setItem(2, full);
        HideSatchelMenu f = new HideSatchelMenu(4, p.getInventory(), InteractionHand.MAIN_HAND);
        for (int i = 0; i < 99; i++) f.slots.get(i).set(kept.copy());
        var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        buf.writeItem(full);
        int bytes = buf.readableBytes();
        ItemStack there = buf.readItem();
        SelfTest.check("99 satchels of satchels: a small message", bytes < 1000 && full.getTag().sizeInBytes() > 1_000_000, bytes + " bytes, real size " + full.getTag().sizeInBytes());
        there.getItem().inventoryTick(there, level, p, 0, false);
        SelfTest.check("and whole again when it comes back", ItemStack.matches(there, full), "keys " + there.getTag().getAllKeys());
    }
}
