package IGoByJake.quicreate.boss;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Build-only: everything the guide book shows is really in the game (one unknown item blanks the whole book). */
public final class BookTest {
    private static final List<String> WRONG = new ArrayList<>();
    private static final Set<String> AWAY = new TreeSet<>();
    private static int seen;
    /** These name a milestone's creature but clear at another moment, or mean more than it does. */
    private static final Set<String> FINE = Set.of("minecraft:adventure/kill_all_mobs", "minecraft:adventure/kill_a_mob", "minecraft:adventure/spyglass_at_dragon", "minecraft:end/respawn_dragon", "cataclysm:kill_all_bosses");

    private BookTest() {
    }

    public static void steps() {
        SelfTest.step("the guide book is read", 5, BookTest::read, () -> true);
    }

    private static boolean here(String id) {
        String mod = id.split(":")[0];
        if (ModList.get().isLoaded(mod)) return true;
        AWAY.add(mod);
        return false;
    }

    private static void read() {
        Path root = ModList.get().getModFileById(Bosses.MODID).getFile().findResource("assets", Bosses.MODID, "patchouli_books", "skyblock", "en_us", "entries");
        try (var all = Files.walk(root)) {
            for (Path f : all.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject e = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
                String name = root.relativize(f).toString();
                item(name, e.get("icon").getAsString());
                if (e.has("advancement")) quest(name, e.get("advancement").getAsString());
                if (e.has("turnin")) quest(name, e.get("turnin").getAsString());
                for (JsonElement x : e.getAsJsonArray("pages")) {
                    JsonObject p = x.getAsJsonObject();
                    if (p.has("item")) item(name, p.get("item").getAsString());
                    if (p.has("trigger")) quest(name, p.get("trigger").getAsString());
                    if (p.has("entity") && here(p.get("entity").getAsString())) {
                        seen++;
                        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(new ResourceLocation(p.get("entity").getAsString()))) WRONG.add(name + " creature " + p.get("entity").getAsString());
                    }
                    if (p.has("multiblock")) for (var m : p.getAsJsonObject("multiblock").getAsJsonObject("mapping").entrySet()) {
                        String s = m.getValue().getAsString();
                        if (!here(s)) continue;
                        seen++;
                        try {
                            BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false);
                        } catch (Exception no) {
                            WRONG.add(name + " block " + s);
                        }
                    }
                }
            }
        } catch (Exception bad) {
            WRONG.add(bad.toString());
        }
        SelfTest.check("everything in the guide book is in the game", WRONG.isEmpty(), seen + " looked up, " + WRONG + ", mods not here " + AWAY);
        twice();
        var table = SelfTest.level.getServer().getLootData().getLootTable(new ResourceLocation(Bosses.MODID, "kelpy_ball_medium"));
        int got = 0, rolls = 0;
        for (int i = 0; i < 20000; i++) for (var s : table.getRandomItems(new LootParams.Builder(SelfTest.level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST))) {
            rolls++;
            if (BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("create_new_age:thorium")) got++;
        }
        double share = 100.0 * got / Math.max(1, rolls);
        SelfTest.check("thorium in medium kelpy balls, 2 % a roll", share > 1.6 && share < 2.4, String.format("%.2f %% of %d", share, rolls));
    }

    private static void item(String where, String id) {
        String bare = id.split("[{#]")[0];
        if (!here(bare)) return;
        seen++;
        if (!BuiltInRegistries.ITEM.containsKey(new ResourceLocation(bare))) WRONG.add(where + " item " + bare);
    }

    private static void quest(String where, String id) {
        seen++;
        if (SelfTest.level.getServer().getAdvancements().getAdvancement(new ResourceLocation(id)) == null) WRONG.add(where + " quest " + id);
    }

    /** Other mods' advancements that pop up for a thing one of our milestones pops up for too. */
    private static void twice() {
        var ids = java.util.regex.Pattern.compile("\"([a-z_0-9]+:[a-z_0-9/]+)\"");
        Set<String> ours = new TreeSet<>();
        List<net.minecraft.advancements.Advancement> others = new ArrayList<>();
        for (var a : SelfTest.level.getServer().getAdvancements().getAllAdvancements()) {
            if (a.getDisplay() == null) continue;
            if (a.getId().getNamespace().equals(Bosses.MODID)) {
                var m = ids.matcher(a.deconstruct().serializeToJson().getAsJsonObject("criteria").toString());
                if (a.getDisplay().shouldShowToast()) while (m.find()) ours.add(m.group(1));
            } else others.add(a);
        }
        ours.removeIf(x -> x.startsWith("quicreate:has_") || x.startsWith("minecraft:player_killed") || x.equals("minecraft:location") || x.equals("minecraft:changed_dimension") || x.equals("minecraft:entity_properties"));
        int quiet = 0;
        List<String> loud = new ArrayList<>();
        for (var a : others) {
            if (!a.getDisplay().shouldShowToast() && !a.getDisplay().shouldAnnounceChat()) quiet++;
            if (!a.getDisplay().shouldShowToast()) continue;
            JsonObject c = a.deconstruct().serializeToJson().getAsJsonObject("criteria");
            Set<String> hit = new TreeSet<>();
            var m = ids.matcher(c.toString());
            while (m.find()) if (ours.contains(m.group(1))) hit.add(m.group(1));
            var t = java.util.regex.Pattern.compile("\"tag\":\"([^\"]+)\"").matcher(c.toString());
            while (t.find()) for (var h : BuiltInRegistries.ITEM.getTagOrEmpty(net.minecraft.tags.ItemTags.create(new ResourceLocation(t.group(1))))) {
                String i = BuiltInRegistries.ITEM.getKey(h.value()).toString();
                if (ours.contains(i)) hit.add("#" + i);
            }
            if (!hit.isEmpty() && !FINE.contains(a.getId().toString())) loud.add(a.getId() + " \"" + a.getDisplay().getTitle().getString() + "\" " + c.keySet().size() + "c " + hit);
        }
        SelfTest.check("other mods' advancements keep quiet where a milestone pops up", quiet > 30 && loud.isEmpty(), quiet + " quiet; still loud: " + loud);
    }
}
