package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.core.PhasedBoss;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;

/** Build-only: is every move of every boss in attacks.tsv, which the attack list is written from, and is nothing in there that no boss does any more? */
final class Listed {
    private Listed() {
    }

    static void check(String name, PhasedBoss boss) {
        Set<String> listed = new TreeSet<>(), breaks = new TreeSet<>(), known = new TreeSet<>(), breakers = new TreeSet<>();
        try (var in = Listed.class.getResourceAsStream("/attacks.tsv")) {
            if (in == null) throw new IOException("attacks.tsv is not there");
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                String[] c = line.split("\t");
                if (line.startsWith("#") || c.length < 4 || !c[0].equals(name)) continue;
                listed.addAll(Set.of(c[3].split(",")));
                if (c.length > 4 && c[4].equals("breaks")) breaks.addAll(Set.of(c[3].split(",")));
            }
        } catch (IOException e) {
            SelfTest.check(name + ": the attack list", false, e.toString());
            return;
        }
        for (BossMove<?> m : Fight.all(boss)) {
            known.add(m.id);
            if (boss.breaks(m.id)) breakers.add(m.id);
        }
        Set<String> missing = new TreeSet<>(known), gone = new TreeSet<>(listed);
        missing.removeAll(listed);
        gone.removeAll(known);
        SelfTest.check(name + ": every move is in the attack list", missing.isEmpty() && gone.isEmpty(), known.size() + " moves; not in the list " + missing + "; in the list, not in the code " + gone);
        SelfTest.check(name + ": what breaks a shield is what the list says breaks one", breaks.equals(breakers), "code " + breakers + ", list " + breaks);
    }
}
