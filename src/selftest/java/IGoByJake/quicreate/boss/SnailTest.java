package IGoByJake.quicreate.boss;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Set;

/** Build-only, with [fish]: what the fish mod knows of the Rubber Snail. By reflection, the fish mod is no part of the build. */
final class SnailTest {
    private SnailTest() {
    }

    private static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
    }

    static void steps() {
        SelfTest.step("rubber snail", 5, () -> {
            try {
                ItemStack snail = new ItemStack(item("orefishfarm:rubber_snail"));
                Object fish = Class.forName("IGoByJake.orefishfarm.data.FishData").getMethod("fish", ItemStack.class).invoke(null, snail);
                SelfTest.check("rubber snail: sheds rubber", fish != null && (boolean) fish.getClass().getMethod("makesProduct").invoke(fish) && ("" + Class.forName("IGoByJake.orefishfarm.data.FishData").getMethod("productChoices", fish.getClass()).invoke(null, fish)).equals("[1 rubber_ball]"), "" + fish);
                StringBuilder all = new StringBuilder();
                boolean in = false;
                List<?> bonuses = (List<?>) Class.forName("IGoByJake.orefishfarm.tackle.Tackle").getMethod("bonusesOf", ItemStack.class).invoke(null, new ItemStack(item("orefishfarm:shell_sinker")));
                for (Object b : bonuses) {
                    all.append(b).append("; ");
                    in |= b.getClass().getMethod("fish").invoke(b) == snail.getItem();
                }
                SelfTest.check("rubber snail: on the Shell Sinker, next to the five of before", in && bonuses.size() == 6, all.toString());
                Set<String> tags = new java.util.TreeSet<>();
                snail.getTags().forEach(t -> tags.add(t.location().toString()));
                SelfTest.check("rubber snail: crawls, feeds on the bottom, lives in tanks", tags.containsAll(List.of("orefishfarm:crawlers", "orefishfarm:bottom_feeders", "orefishfarm:tank_fish", "minecraft:fishes")), "" + tags);
                SelfTest.check("rubber: nothing out of mud blobs any more", SelfTest.level.getRecipeManager().byKey(new ResourceLocation("quicreate:blasting/rubber_ball_from_mud_blob")).isEmpty(), "");
            } catch (ReflectiveOperationException e) {
                SelfTest.check("rubber snail: the fish mod is there", false, "" + e);
            }
        }, () -> true);
    }
}
