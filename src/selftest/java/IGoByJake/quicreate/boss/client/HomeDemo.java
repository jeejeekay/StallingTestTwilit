package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Fight;
import IGoByJake.quicreate.boss.HomeTest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** Build-only: pictures of the places the home test has found, in the world it found them in. */
final class HomeDemo {
    private static final Map<String, BlockPos> FOUND = new LinkedHashMap<>();

    static Map<String, Runnable> all() {
        try {
            for (String line : Files.readAllLines(Path.of("saves/homes/found.txt"))) {
                String[] a = line.split(" ");
                FOUND.put(a[0], new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3])));
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        Map<String, Runnable> all = new LinkedHashMap<>();
        all.put("isles", () -> {
            at("home_bank", "overworld", "Wreckhermit", new Vec3(34, 24, 40), new Vec3(0, 0, 0), new Vec3(-20, 5, 30), new Vec3(0, 1, 0), new Vec3(38, -16, 20), new Vec3(0, -9, 0));
            FOUND.keySet().stream().filter(k -> k.startsWith("isle_") && !k.contains("wreck")).toList().forEach(k -> {
                double f = k.contains("drift") ? 2 : 1;
                BlockPos p = FOUND.get(k);
                FOUND.put(k, new BlockPos(p.getX(), 63, p.getZ()));
                at("home_" + k, "overworld", k, new Vec3(13 * f, 8 * f, 14 * f), new Vec3(0, 0, 0), new Vec3(-16 * f, 2.2, 8 * f), new Vec3(0, 1, 0), new Vec3(16 * f, -9, 6 * f), new Vec3(0, -4, 0));
            });
            if (FOUND.containsKey("isle_drift_isle")) lean(FOUND.get("isle_drift_isle"));
        });
        all.put("moon", () -> {
            Demo.shot("home_rain", 200, p -> {
                p.getServer().overworld().setWeatherParameters(0, 12000, true, true);
                var l = p.getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, new net.minecraft.resources.ResourceLocation("ad_astra", "moon")));
                BlockPos h = FOUND.get("hole");
                p.setGameMode(GameType.SPECTATOR);
                p.teleportTo(l, h.getX() + 0.5, h.getY() + 6, h.getZ() + 0.5, 0, -40);
            });
            Demo.shot("home_rain_end", 5, p -> net.minecraft.client.Minecraft.getInstance().execute(() -> {
                var l = net.minecraft.client.Minecraft.getInstance().level;
                var at = net.minecraft.client.Minecraft.getInstance().player.blockPosition();
                Demo.note("RAIN at " + at + " in " + l.dimension().location() + ": level " + l.getRainLevel(1) + ", biome " + l.getBiome(at).unwrapKey().map(k -> k.location().toString()).orElse("?") + ", rains there " + l.getBiome(at).value().hasPrecipitation());
                p.getServer().execute(() -> p.getServer().overworld().setWeatherParameters(6000, 0, false, false));
            }));
            at("home_hole", "moon", "rat", new Vec3(12, 9, 12), new Vec3(-10, 0, -2), new Vec3(5, 2.5, 6), new Vec3(0, 0.5, 0), new Vec3(-15, 14, -2), new Vec3(-17, -20, -2));
            at("home_warren", "moon", "RatKing", new Vec3(0, 8, 19), new Vec3(0, 3, -4), new Vec3(0, 2, 41), new Vec3(0, 2, 20), new Vec3(3, 3, 44), new Vec3(0, 26, 45));
            at("home_crater", "moon", "Cratershear", new Vec3(30, 16, 26), new Vec3(0, 0, 0), new Vec3(-12, 4, 12), new Vec3(0, 1, 0), new Vec3(-3, 3, 11), new Vec3(0, 1, 0));
            for (int i = 0; i < 4; i++) Demo.shot("home_crab_" + i, 60, p -> { });
        });
        all.put("mars", () -> {
            at("home_boneyard", "mars", "FossilBoss", new Vec3(-20, 9, 14), new Vec3(6, 4, -6), new Vec3(3, 2, 20), new Vec3(-2, 18, -4), new Vec3(2, 1.6, -6), new Vec3(0, 30, 0));
            at("home_site", "mars", "FossilBoss", new Vec3(46, 78, 50), new Vec3(0, 42, 0), new Vec3(1.5, 40, 1), new Vec3(0, 20, 0));
            at("home_shrine", "mars", "DireMole", new Vec3(-18, 8, 14), new Vec3(4, 2, -4), new Vec3(2, 3, 40), new Vec3(0, 2, 20));
        });
        all.put("venus", () -> {
            at("home_crust", "venus", "Dredge", new Vec3(46, 22, 30), new Vec3(0, 0, 0), new Vec3(-20, 60, -45), new Vec3(0, 0, 0), new Vec3(0, 6, 34), new Vec3(0, 0, 0));
            if (FOUND.containsKey("breachlow")) {
                Vec3 d = Vec3.atLowerCornerOf(FOUND.get("breachlow").subtract(FOUND.get("breach")));
                at("home_breach", "venus", "breach", new Vec3(6, 7, 6), new Vec3(0, -2, 0), new Vec3(-d.x * 0.4, 4, -d.z * 0.4), d, d.scale(0.45), d.scale(1.6), d.scale(1.35), d.scale(0.5));
                at("home_breachroom", "venus", "breachroom", new Vec3(6, 3, 6), new Vec3(0, 6, 0), new Vec3(-7, 8, 5), new Vec3(0, 7, 0), new Vec3(5, 12, -6), new Vec3(0, 6, 0));
            }
            Demo.shot("home_end_00", 60, p -> {
                BlockPos h = FOUND.get("Dredge");
                p.setGameMode(GameType.SPECTATOR);
                stand(p, "venus", Vec3.atBottomCenterOf(h), new Vec3(-15, 9, 17), new Vec3(0, 7, 0));
                ending = IGoByJake.quicreate.boss.dredge.Dredge.lay(HomeTest.world(p.server, "venus"), h);
            });
            Demo.shot("home_end_01", 40, p -> {
                Fight.set(IGoByJake.quicreate.boss.dredge.Dredge.class, ending, "heading", new Vec3(0, 1, 0));
                ending.rouse();
                Fight.set(IGoByJake.quicreate.boss.core.PhasedBoss.class, ending, "dying", true);
                Fight.start(ending, "death");
            });
            for (int i = 2; i < 62; i++) {
                int n = i;
                Demo.shot(String.format("home_end_%02d", i), 4, p -> {
                    if (n == 16) stand(p, "venus", Vec3.atBottomCenterOf(FOUND.get("Dredge")), new Vec3(-12, 11, 14), new Vec3(0, 8.5, 0));
                });
            }
            at("home_pit", "venus", "Toxolotl", new Vec3(-12, 6, 9), new Vec3(4, 2, -4), new Vec3(2, 3, 34), new Vec3(0, 2, 14));
            Demo.shot("home_young_wait", 700, p -> {
                p.setGameMode(GameType.CREATIVE);
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
            });
            for (int i = 0; i < 4; i++) Demo.shot("home_young_" + i, 50, p -> young(p));
            Demo.shot("home_young_end", 5, p -> Demo.note("YOUNG " + p.serverLevel().getEntitiesOfClass(IGoByJake.quicreate.boss.venus.Toxolotl.class, p.getBoundingBox().inflate(110), t -> t.loose()).stream().map(t -> t.blockPosition().toShortString()).toList() + " by " + p.blockPosition().toShortString()));
        });
        all.put("mercury", () -> at("home_yard", "mercury", "Ram", new Vec3(-12, 6, 9), new Vec3(4, 2, -4), new Vec3(2, 3, 36), new Vec3(0, 2, 16)));
        all.put("spires", () -> at("home_streaks", "mercury", "streaks", new Vec3(5, 2, 5), new Vec3(0, 0, 0), new Vec3(-6, 2, 3), new Vec3(0, 0, 0)));
        all.put("volcano", () -> {
            for (int i = 1; i <= 12; i++) if (FOUND.containsKey("wayin" + i)) at("home_wayin_" + i, "venus", "wayin" + i, new Vec3(9, 9, 9), new Vec3(-2, -1, -2), new Vec3(-9, 9, -9), new Vec3(2, -1, 2));
        });
        all.put("holes", () -> {
            for (String[] w : new String[][]{{"mars", "DireMole", "shrine"}, {"venus", "Toxolotl", "pit"}, {"mercury", "Ram", "lodeyard"}}) {
                int out = IGoByJake.quicreate.boss.world.Arenas.get(w[2]).out + 21;
                at("home_hole_" + w[2], w[0], w[1], new Vec3(2, 3, out + 12), new Vec3(0, 14, out), new Vec3(3, 9, out + 14), new Vec3(0, 2, out - 21));
            }
            at("home_hole_top", "mercury", "Ram", new Vec3(0, 74, IGoByJake.quicreate.boss.world.Arenas.get("lodeyard").out + 44), new Vec3(0, 44, IGoByJake.quicreate.boss.world.Arenas.get("lodeyard").out + 21));
        });
        all.put("crater", () -> {
            Demo.shot("home_crater_go", 160, p -> stand(p, "venus", Vec3.atBottomCenterOf(FOUND.get("Dredge")), new Vec3(0, 6, 24), new Vec3(60, 12, 0)));
            Demo.shot("home_crater_wide", 60, p -> {
                p.setGameMode(GameType.CREATIVE);
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
            });
            Demo.shot("home_crater", 200, p -> {
                var seen = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.PathfinderMob.class, p.getBoundingBox().inflate(120), e -> e.getPersistentData().getBoolean("QuicreateCraterWatcher"));
                Demo.note("WATCHERS " + seen.size() + " " + seen.stream().map(e -> e.blockPosition().toShortString() + " on " + e.level().getBlockState(e.blockPosition().below()).getBlock().getDescriptionId()).toList());
                if (!seen.isEmpty()) Demo.look(p, seen.get(0).position().add(7, 4, 7), seen.get(0).position().add(0, 1, 0));
            });
            Demo.shot("home_crater_end", 5, p -> { });
        });
        all.put("shore", () -> at("home_shore", "venus", "Dredge", new Vec3(0, 30, 60), new Vec3(0, 0, 30), new Vec3(48, 4, 0), new Vec3(70, 0, 20), new Vec3(-30, 6, 40), new Vec3(-60, 0, 60), new Vec3(0, 40, 1), new Vec3(0, 0, 0)));
        all.put("veins", () -> {
            Demo.shot("home_veins_light", 5, p -> p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 99999, 0, false, false)));
            at("home_slope", "venus", "Dredge", new Vec3(150, 22, 0), new Vec3(95, 5, 0), new Vec3(0, 14, 152), new Vec3(0, 2, 95), new Vec3(-128, 6, 30), new Vec3(-95, 8, 0), new Vec3(-20, 14, -20), new Vec3(-70, 14, -20));
            for (int i = 0; i < 4; i++) {
                double a = 0.7 + i * Math.PI / 2;
                if (!FOUND.containsKey("Dredge")) break;
                Demo.shot("home_hall_go_" + i, 120, p -> stand(p, "venus", Vec3.atBottomCenterOf(FOUND.get("Dredge")), new Vec3(78 * Math.cos(a), -10, 78 * Math.sin(a)), new Vec3(0, -10, 0)));
                Demo.shot("home_hall_" + i, 40, HomeDemo::hall);
            }
        });
        all.put("under", () -> {
            under("home_under_warren", "moon", "RatKing");
            under("home_under_boneyard", "mars", "FossilBoss");
            under("home_under_shrine", "mars", "DireMole");
            under("home_under_pit", "venus", "Toxolotl");
            under("home_under_yard", "mercury", "Ram");
        });
        all.put("vision", () -> {
            vision("mars", "FossilBoss", 40, 34);
            vision("moon", "RatKing", 30, 20);
            vision("venus", "Dredge", 130, 30);
            vision("mercury", "Ram", 24, 20);
        });
        all.put("wave", () -> {
            wave("mars", "mars", "FossilBoss", new Vec3(40.5, -999, 34.5), 14);
            wave("cave", "moon", "RatKing", new Vec3(0.5, 0, 16.5), 6);
            for (int i = 0; i < 2; i++) if (FOUND.containsKey("roots" + i)) wave("roots" + i, "venus", "Toxolotl", Vec3.atLowerCornerOf(FOUND.get("roots" + i).subtract(FOUND.get("Toxolotl"))).add(0.5, 0, 0.5), 6);
            FOUND.keySet().stream().filter(k -> k.startsWith("isle_") && !k.contains("wreck") && !k.contains("drift")).findFirst().ifPresent(k -> wave("night", "overworld", k, new Vec3(0.5, -999, 0.5), -14));
        });
        all.put("roots", () -> {
            for (int i = 0; i < 5; i++) if (FOUND.containsKey("roots" + i)) {
                BlockPos from = FOUND.get("roots" + i), to = FOUND.get("rootsto" + i);
                at("home_roots_" + i, "venus", "roots" + i, new Vec3(0, 1.6, 0), Vec3.atLowerCornerOf(to.subtract(from)));
            }
        });
        all.put("sand", HomeDemo::sand);
        all.put("mouths", () -> {
            for (String w : new String[]{"mars", "venus", "mercury"}) for (int i = 0; i < 2; i++) if (FOUND.containsKey("mouth_" + w + i))
                at("home_mouth_" + w + i, w, "mouth_" + w + i, new Vec3(0, 1.6, 0), Vec3.atLowerCornerOf(FOUND.get("mouthto_" + w + i).subtract(FOUND.get("mouth_" + w + i))));
        });
        all.put("film", HomeDemo::film);
        all.put("batch", HomeDemo::batch);
        all.put("retake", HomeDemo::retake);
        all.put("fanfare", HomeDemo::fanfare);
        all.put("strangers", HomeDemo::strangers);
        all.put("dive", HomeDemo::dive);
        all.put("entries", HomeDemo::entries);
        all.put("perf", Perf::script);
        all.put("living", () -> Perf.glacio(FOUND));
        all.put("scenery", () -> {
            for (int i = 0; i < 3; i++) at("home_spire" + i, "mercury", "spire" + i, new Vec3(62, 26, 40), new Vec3(0, 14, 0), new Vec3(24, 6, -22), new Vec3(0, 22, 0));
            if (FOUND.containsKey("springat")) {
                Vec3 w = Vec3.atLowerCornerOf(FOUND.get("springat").subtract(FOUND.get("spring")));
                at("home_spring", "mercury", "spring", w.multiply(-0.8, 0, -0.8).add(0.5, 2, 0.5), w.add(0, -3, 0));
            }
            Demo.shot("home_magnetic_go", 260, p -> stand(p, "mercury", Vec3.atBottomCenterOf(FOUND.get("magnetic")), new Vec3(0, 1, 0), new Vec3(8, 1, 3)));
            for (int i = 0; i < 4; i++) {
                double a = i * Math.PI / 2;
                Demo.shot("home_magnetic_" + i, 50, p -> stand(p, "mercury", Vec3.atBottomCenterOf(FOUND.get("magnetic")), new Vec3(0, 1, 0), new Vec3(Math.cos(a) * 8, 1.5, Math.sin(a) * 8)));
            }
        });
        all.put("chasm", () -> {
            for (int i = 0; i < 2; i++) if (FOUND.containsKey("chasmrim" + i)) {
                BlockPos c = FOUND.get("chasm" + i), r = FOUND.get("chasmrim" + i);
                Vec3 off = Vec3.atLowerCornerOf(r.subtract(c)), out = off.multiply(1, 0, 1).normalize();
                Vec3 side = new Vec3(-out.z, 0, out.x);
                at("home_chasm" + i, "glacio", "chasm" + i, new Vec3(1, 118, 1), new Vec3(0, 0, 0), off.add(out.scale(3)).add(0, 4, 0), side.scale(30), side.scale(70).add(0, 45, 0).add(out.scale(20)), side.scale(-60), new Vec3(0, 3, 0), off.add(side.scale(20)), new Vec3(0, -12, 0), side.scale(30).add(0, -60, 0));
            }
        });
        all.put("sinkholes", () -> {
            for (String w : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) at("home_sinkhole_" + w, w, "sinkhole_" + w, new Vec3(17, 15, 17), new Vec3(0, -6, 0), new Vec3(1, 12, 1), new Vec3(0, -30, 0));
        });
        return all;
    }

    /** Goes there, waits until it is drawn, and takes one picture for each pair of places: from, to, measured from the spot. */
    private static IGoByJake.quicreate.boss.dredge.Dredge star;

    private static Vec3 aim = Vec3.ZERO;

    /** What a lens looks at, so many seconds into the shot; all places are as seen from the middle of the room. */
    private interface Looks {
        Vec3 at(double seconds, float partial);
    }

    /** One film: get there and set it up, roll, and at that tick of it something begins. */
    private static void shoot(String name, String world, String spot, double seconds, int fov, double eager, double[][][] way, Looks looks, java.util.function.Consumer<ServerPlayer> sets, int when, java.util.function.Consumer<ServerPlayer> begins) {
        if (!FOUND.containsKey(spot)) {
            Demo.note(name + ": no " + spot);
            return;
        }
        Vec3 c = Vec3.atBottomCenterOf(FOUND.get(spot));
        Demo.shot(name + "_place", 420, p -> {
            stand(p, world, c, new Vec3(way[0][0][1], way[0][0][2], way[0][0][3]), Vec3.ZERO);
            HomeTest.world(p.server, world).setDayTime(world.equals("overworld") ? 3000 : 5000);
        });
        Demo.shot(name + "_sets", 60, p -> {
            sets.accept(p);
            Demo.look(p, c.add(Film.along(way[0], 0)), c.add(looks.at(0, 0)));
        });
        Demo.shot(name + "_go", 4, p -> net.minecraft.client.Minecraft.getInstance().execute(() -> {
            try {
                aim = c.add(looks.at(0, 0));
                Film.roll(net.minecraft.client.Minecraft.getInstance(), name, seconds, fov, (t, partial) -> {
                    aim = aim.lerp(c.add(looks.at(t, partial)), eager);
                    return new Vec3[]{c.add(Film.along(way[0], t)), aim};
                });
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }));
        Demo.shot(name + "_runs", when, p -> { });
        Demo.shot(name + "_acts", (int) (seconds * 20) - when + 8, begins);
    }

    private static IGoByJake.quicreate.boss.core.PhasedBoss actor;
    private static net.minecraft.world.entity.Entity eaten;
    private static Vec3 crab = Vec3.ZERO;

    private static <T extends IGoByJake.quicreate.boss.core.PhasedBoss> T cast(ServerPlayer p, Class<T> kind, Vec3 c) {
        var all = p.serverLevel().getEntitiesOfClass(kind, new net.minecraft.world.phys.AABB(c, c).inflate(70, 120, 70));
        Demo.note(kind.getSimpleName() + ": " + all.size());
        T b = all.get(0);
        actor = b;
        return b;
    }

    private static Vec3 middle(String spot) {
        return Vec3.atBottomCenterOf(FOUND.get(spot));
    }

    /** The second lot of films: the turtle under its island, the worm under the crab, the ray and its copies, and down a sinkhole to a gate. */
    private static void batch() {
        shoot("driftback_wakes", "overworld", "Driftback", 13.5, 62, 0.03,
                new double[][][]{{{0, -34, 6, 46}, {4, -24, 4.5, 36}, {8, -17, 5, 30}, {13.5, -7, 6.5, 28}}},
                (t, q) -> t < 5.4 ? new Vec3(0, 1.5, 3) : new Vec3(1, 5.5, 12),
                p -> { }, 66, p -> {
                    Vec3 c = middle("Driftback");
                    var b = cast(p, IGoByJake.quicreate.boss.earth.Driftback.class, c);
                    b.setTarget(bait(p, c.add(-2, 0.2, 5)));
                    b.rouse();
                });
        shoot("cratershear_wakes", "moon", "Cratershear", 12, 66, 0.06,
                new double[][][]{{{0, -8, 2.4, 13}, {3, -4.5, 2, 9.5}, {6, -5.5, 2.4, 10.5}, {12, -11, 5, 12}}},
                (t, q) -> {
                    var l = net.minecraft.client.Minecraft.getInstance().level;
                    if (l != null && eaten != null && l.getEntity(eaten.getId()) != null && t < 5.2) crab = l.getEntity(eaten.getId()).getPosition(q).subtract(middle("Cratershear"));
                    return crab.add(0, t < 4.6 ? 0.8 : Math.min(4.2, 0.8 + (t - 4.6) * 2.4), 0);
                },
                p -> {
                    Vec3 c = middle("Cratershear");
                    var b = cast(p, IGoByJake.quicreate.boss.moon.Cratershear.class, c);
                    if (!b.meals().isEmpty()) {
                        eaten = b.meals().get(0);
                        eaten.setPos(c.add(2, 0, 1));
                        crab = new Vec3(2, 0, 1);
                    } else Demo.note("no crab");
                }, 44, p -> {
                    Vec3 c = middle("Cratershear");
                    actor.setTarget(bait(p, c.add(-7, 0.2, 14)));
                    ((IGoByJake.quicreate.boss.moon.Cratershear) actor).rouse();
                });
        retake();
    }

    /** The beginning of a fight as whoever stands there sees it, on the game's own screen. */
    private static void fanfare() {
        begins("rat", "moon", "RatKing", "rat_king", 0, new double[][]{{0, -3, 2.4, 8}, {4, -2, 2.4, 7}, {7, -3, 2.4, 8}}, 7, new Vec3(0, 2.4, 0));
    }

    /** Bosses of other mods, seen by the one they go for: who plays here, really there and in survival. */
    private static void strangers() {
        young();
        looks();
        meets("moon", "cataclysm:ender_guardian", 9, 3.6);
        meets("mars", "cataclysm:ancient_remnant", 11, 5);
        meets("venus", "mowziesmobs:umvuthi", 9, 3.8);
        meets("mercury", "cataclysm:netherite_monstrosity", 11, 3.8);
        meets("glacio", "mowziesmobs:ferrous_wroughtnaut", 4.2, 5);
    }

    private static int shown = -1;

    /** Every frame of ours, one after the other, with nobody there. */
    private static void looks() {
        Fanfare.Look[] all = {IGoByJake.quicreate.boss.client.Looks.SEA, IGoByJake.quicreate.boss.client.Looks.WRECK, IGoByJake.quicreate.boss.client.Looks.DIAMOND, IGoByJake.quicreate.boss.client.Looks.WINGS, IGoByJake.quicreate.boss.client.Looks.COURT,
                IGoByJake.quicreate.boss.client.Looks.HANDS, IGoByJake.quicreate.boss.client.Looks.SPINE, IGoByJake.quicreate.boss.client.Looks.GALENA, IGoByJake.quicreate.boss.client.Looks.WASTE, IGoByJake.quicreate.boss.client.Looks.CRUST};
        String[] names = {"DRIFTBACK", "WRECKHERMIT", "CRATERSHEAR", "CRESCENT RAY", "SCULK RAT KING", "DIRE MOLE", "CAPTIVE FOSSIL", "FERROX AND AZUR", "TOXOLOTL", "THE DREDGE"};
        double each = 3.3;
        shoot("looks", "mars", "flat_mars", each * all.length, 74, 1, new double[][][]{{{0, 0, 1.63, 9}, {1, 0, 1.63, 9}, {each * all.length, 0, 1.63, 9}}}, (t, q) -> {
            int k = (int) (t / each);
            if (k != shown && k < all.length && Film.rolls) {
                shown = k;
                Fanfare.meets(net.minecraft.client.Minecraft.getInstance().player, all[k], () -> middle("flat_mars").add(0, 3, 0));
                try {
                    var n = Fanfare.class.getDeclaredField("name");
                    n.setAccessible(true);
                    n.set(null, names[k]);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            }
            return new Vec3(0, 2.6, 0);
        }, p -> {
            Film.over = null;
            Film.screen = true;
        }, 4, p -> { });
    }

    /** The bosses' young, as they die. */
    private static void young() {
        java.util.List<net.minecraft.world.entity.Mob> three = new java.util.ArrayList<>();
        shoot("young", "mars", "flat_mars", 3, 40, 1, new double[][][]{{{0, 1.2, 1.7, 4.4}, {1, 1.2, 1.7, 4.4}, {3, 1.2, 1.7, 4.4}}}, (t, q) -> new Vec3(0, 0.25, 0), p -> {
            var l = p.serverLevel();
            Vec3 c = middle("flat_mars");
            three.clear();
            for (var k : IGoByJake.quicreate.boss.entity.Critter.Kind.values()) {
                var one = IGoByJake.quicreate.boss.Bosses.CRITTER.get().create(l);
                one.kind(k);
                three.add(one);
            }
            three.add(IGoByJake.quicreate.boss.Bosses.SCULK_RAT.get().create(l));
            for (int i = 0; i < 3; i++) {
                var m = three.get(i);
                m.moveTo(c.x - 1.6 + 1.6 * i, c.y, c.z, 30, 0);
                m.setYBodyRot(30);
                m.setYHeadRot(30);
                m.setNoAi(true);
                m.setNoGravity(true);
                m.setDeltaMovement(Vec3.ZERO);
                l.addFreshEntity(m);
            }
            Film.over = null;
            Film.screen = false;
        }, 14, p -> three.forEach(net.minecraft.world.entity.LivingEntity::kill));
    }

    private static void meets(String planet, String kind, double far, double seconds) {
        shoot("strangers_" + planet, planet, "flat_" + planet, seconds, 74, 1, new double[][][]{{{0, 0, 1.63, far}, {1, 0, 1.63, far}, {seconds, 0, 1.63, far}}}, (t, q) -> new Vec3(0, 2.6, 0), p -> {
            var l = p.serverLevel();
            Vec3 c = middle("flat_" + planet);
            l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(c, c).inflate(60)).forEach(net.minecraft.world.entity.Entity::discard);
            whom = IGoByJake.quicreate.boss.StrangersTest.sleeping(l, kind);
            whom.moveTo(c.x, c.y, c.z, 0, 0);
            whom.setYBodyRot(0);
            whom.setYHeadRot(0);
            whom.setNoAi(!kind.endsWith("monstrosity"));                   // that one has to lie down first
            l.addFreshEntity(whom);
            Film.over = null;
            Film.screen = true;
        }, 4, p -> {
            p.setGameMode(GameType.SURVIVAL);
            for (var e : new net.minecraft.world.effect.MobEffect[]{net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, net.minecraft.world.effect.MobEffects.REGENERATION}) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(e, 400, 200, false, false, false));
            p.getInventory().clearContent();
            whom.setNoAi(false);
            whom.setDeltaMovement(Vec3.ZERO);
            whom.setTarget(p);
            IGoByJake.quicreate.boss.StrangersTest.wake(whom);
        });
    }

    private static net.minecraft.world.entity.Mob whom;

    /** Whatever the kind of boss: its own method of this name, wherever it has it from. */
    private static Object does(Object of, String name) {
        for (Class<?> c = of.getClass(); c != null; c = c.getSuperclass()) try {
            var m = c.getDeclaredMethod(name);
            m.setAccessible(true);
            return m.invoke(of);
        } catch (NoSuchMethodException e) {
            // further up, then
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException("no " + name + " in " + of);
    }

    private static void begins(String name, String world, String spot, String boss, int pick, double[][] way, double seconds, Vec3 looks) {
        shoot("fanfare_" + name, world, spot, seconds, 74, 0.075, new double[][][]{way}, (t, q) -> {
                    if (looks != null) return looks;
                    var l = net.minecraft.client.Minecraft.getInstance().level;             // wherever that one is
                    Vec3 at = whom != null && l != null && l.getEntity(whom.getId()) != null ? l.getEntity(whom.getId()).getPosition(q).subtract(middle(spot)).add(0, 1.4, 0) : Vec3.ZERO;
                    return at.y < 0 ? new Vec3(0, 1.4, 0) : at;
                },
                p -> {
                    Vec3 c = middle(spot);
                    var l = p.serverLevel();
                    var room = new net.minecraft.world.phys.AABB(c, c).inflate(60);
                    l.getEntitiesOfClass(IGoByJake.quicreate.boss.Dummy.class, room).forEach(net.minecraft.world.entity.Entity::discard);
                    var kind = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(IGoByJake.quicreate.boss.Bosses.id(boss));
                    net.minecraft.world.entity.Mob b = null;
                    for (var a : l.getEntitiesOfClass(IGoByJake.quicreate.boss.core.PhasedBoss.class, room)) if (a.getType() == kind && !boss.equals("dredge")) b = a;
                    else a.discard();
                    if (boss.equals("dredge")) {
                        b = (net.minecraft.world.entity.Mob) kind.create(l);
                        b.moveTo(c.x, c.y, c.z, 0, 0);
                        b.setPersistenceRequired();
                        l.addFreshEntity(b);
                    } else if (!(boolean) does(b, "asleep")) does(b, "settle");
                    whom = b;
                    if (boss.equals("ferrox_azur")) {                    // beside it, seen from further round the same ring
                        Vec3 d = b.position().subtract(c), to = d.yRot(0.75F);
                        for (double[] k : way) {
                            k[1] = to.x;
                            k[2] = d.y + 2.2;
                            k[3] = to.z;
                        }
                    }
                    Film.over = null;
                    Film.screen = true;
                }, 4, p -> {
                    if (boss.equals("dredge")) whom.setPos(middle(spot).add(0, -6, 0));
                    whom.setTarget(bait(p, middle(spot).add(way[0][1], 0.2, way[0][3])));
                    does(whom, "rouse");
                });
    }

    private static void retake() {
        shoot("ray_splits", "moon", "Cratershear", 11, 64, 0.09,
                new double[][][]{{{0, 4, 11, 18}, {2.5, 2, 11.5, 15}, {3.6, 0, 12, 17}, {5.5, -2, 14, 26}, {11, -8, 13, 24}}},
                (t, q) -> {
                    var l = net.minecraft.client.Minecraft.getInstance().level;
                    if (t < 3.6 && l != null && actor != null && l.getEntity(actor.getId()) != null) return l.getEntity(actor.getId()).getPosition(q).subtract(middle("Cratershear")).add(0, 0.5, 0);
                    return new Vec3(0, 5, 0);
                },
                p -> {
                    Vec3 c = middle("Cratershear");
                    var l = p.serverLevel();
                    var room = new net.minecraft.world.phys.AABB(c, c).inflate(70);
                    l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, room, e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
                    var b = (IGoByJake.quicreate.boss.moon.CrescentRay) net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(IGoByJake.quicreate.boss.Bosses.id("crescent_ray")).create(l);
                    b.moveTo(c.x, c.y + 8, c.z - 6, 0, 0);
                    b.setPersistenceRequired();
                    l.addFreshEntity(b);
                    actor = b;
                }, 14, p -> {
                    Vec3 c = middle("Cratershear");
                    var b = (IGoByJake.quicreate.boss.moon.CrescentRay) actor;
                    b.setTarget(bait(p, c.add(0, 0.2, 2)));
                    b.rouse();
                    b.endMove();
                    IGoByJake.quicreate.boss.Fight.start(b, "ring");
                });
        dive();
    }

    private static void dive() {
        double gate = IGoByJake.quicreate.boss.world.Arenas.get("shrine").out;
        double[][][] dive = {new double[][]{{0, 0, 90, gate + 50}, {18, 0, 3, gate}}};
        Vec3[] dir = {new Vec3(0, -0.3, -1)};
        shoot("sinkhole_dive", "mars", "DireMole", 18, 80, 1, dive,
                (t, q) -> {                                        // along the way it flies, never quite straight down
                    Vec3 at = Film.along(dive[0], t), d = Film.along(dive[0], Math.min(18, t + 0.55)).subtract(at);
                    if (d.lengthSqr() > 0.05) {
                        d = d.normalize();
                        Vec3 flat = d.multiply(1, 0, 1), was = dir[0].multiply(1, 0, 1).normalize();
                        if (flat.length() < 0.45) d = was.lerp(flat.length() < 0.05 ? was : flat.normalize(), 0.25).normalize().scale(0.45).add(0, d.y, 0).normalize();
                        dir[0] = dir[0].lerp(d, 0.07).normalize();
                    }
                    return at.add(dir[0].scale(10));
                },
                p -> {
                    dive[0] = air(p.serverLevel(), middle("DireMole"), gate, 18);
                    dir[0] = Film.along(dive[0], 1).subtract(Film.along(dive[0], 0)).normalize();
                    net.minecraft.client.Minecraft.getInstance().options.gamma().set(1.0);
                }, 10, p -> { });
    }

    /** A way through open air from high over the land to the middle of a room, with as much room round it as there is; in so many seconds. */
    private static double[][] air(ServerLevel l, Vec3 c, double gate, double seconds) {
        BlockPos o = BlockPos.containing(c);
        int top = 0;
        for (int x = -48; x <= 48; x += 8) for (int z = 0; z <= 96; z += 8) top = Math.max(top, l.getHeight(Heightmap.Types.WORLD_SURFACE, o.getX() + x, o.getZ() + z));
        int W = 141, D = 161, H = top + 26 - o.getY(), x0 = o.getX() - 70, y0 = o.getY(), z0 = o.getZ() - 40;
        boolean[] open = new boolean[W * D * H];
        var q = new BlockPos.MutableBlockPos();
        for (int x = 0; x < W; x++) for (int z = 0; z < D; z++) {
            var chunk = l.getChunk(x0 + x >> 4, z0 + z >> 4);
            for (int y = 0; y < H; y++) open[(y * D + z) * W + x] = chunk.getBlockState(q.set(x0 + x, y0 + y, z0 + z)).getCollisionShape(l, q).isEmpty() && chunk.getFluidState(q).isEmpty();
        }
        byte[] room = new byte[open.length];                      // how far off the nearest thing is, up to 4
        for (int i = 0; i < open.length; i++) room[i] = (byte) (open[i] ? 4 : 0);
        int[] step = {1, -1, W, -W, W * D, -W * D};
        for (int r = 0; r < 3; r++) for (int i = 0; i < open.length; i++) if (room[i] == 4) for (int d : step) if (i + d >= 0 && i + d < open.length && room[i + d] == r) {
            room[i] = (byte) (r + 1);
            break;
        }
        int from = ((H - 6) * D + 40 + (int) gate + 62) * W + 70, to = (3 * D + 40 + 9) * W + 70;
        float[] cost = new float[open.length];
        java.util.Arrays.fill(cost, Float.MAX_VALUE);
        int[] prior = new int[open.length];
        var next = new java.util.PriorityQueue<float[]>((a, b) -> Float.compare(a[0], b[0]));
        cost[from] = 0;
        next.add(new float[]{0, Float.intBitsToFloat(from)});
        while (!next.isEmpty()) {
            float[] n = next.poll();
            int i = Float.floatToRawIntBits(n[1]);
            if (n[0] > cost[i]) continue;
            if (i == to) break;
            int x = i % W, z = i / W % D;
            for (int d : step) {
                int k = i + d;
                if (k < 0 || k >= open.length || room[k] < 1 || (d == 1 || d == -1) && k / W != i / W || (d == W || d == -W) && (z + d / W < 0 || z + d / W >= D)) continue;
                float w = cost[i] + (room[k] == 1 ? 14 : room[k] == 2 ? 4 : room[k] == 3 ? 1.6F : 1);
                if (w >= cost[k]) continue;
                cost[k] = w;
                prior[k] = i;
                next.add(new float[]{w, Float.intBitsToFloat(k)});
            }
        }
        List<Vec3> way = new ArrayList<>();
        if (cost[to] == Float.MAX_VALUE) Demo.note("no way down through the air");
        else for (int i = to; ; i = prior[i]) {
            way.add(0, new Vec3(x0 + i % W + 0.5, y0 + i / W / D + 0.5, z0 + i / W % D + 0.5).subtract(c));
            if (i == from) break;
        }
        if (way.isEmpty()) return new double[][]{{0, 0, 90, gate + 50}, {seconds, 0, 3, gate}};
        for (int round = 0; round < 3; round++) {                  // rounds the corners off
            List<Vec3> soft = new ArrayList<>();
            for (int i = 0; i < way.size(); i++) {
                int r = Math.min(5, Math.min(i, way.size() - 1 - i));
                Vec3 sum = Vec3.ZERO;
                for (int k = -r; k <= r; k++) sum = sum.add(way.get(i + k));
                soft.add(sum.scale(1.0 / (2 * r + 1)));
            }
            way = soft;
        }
        double[] far = new double[way.size()];
        int hits = 0;
        for (int i = 1; i < far.length; i++) far[i] = far[i - 1] + way.get(i).distanceTo(way.get(i - 1));
        for (Vec3 v : way) if (!l.getBlockState(BlockPos.containing(v.add(c))).getCollisionShape(l, BlockPos.containing(v.add(c))).isEmpty()) hits++;
        double all = far[far.length - 1];
        Demo.note(String.format("down through the air: %.0f blocks from %.0f up, %d of %d in something", all, way.get(0).y, hits, way.size()));
        int keys = (int) (seconds * 4);
        double[][] out = new double[keys + 1][];
        for (int k = 0; k <= keys; k++) {
            double u = k / (double) keys, at = all * (0.55 * u + 0.45 * u * u * (3 - 2 * u)) ;
            int i = 1;
            while (i < far.length - 1 && far[i] < at) i++;
            Vec3 v = way.get(i - 1).lerp(way.get(i), net.minecraft.util.Mth.clamp((at - far[i - 1]) / Math.max(1.0E-6, far[i] - far[i - 1]), 0, 1));
            out[k] = new double[]{seconds * u, v.x, v.y, v.z};
        }
        return out;
    }

    /** Mock-ups of the Dredge's entrance, one film for each: always from where whoever fights it would stand. */
    private static void entries() {
        Vec3 c = Vec3.atBottomCenterOf(FOUND.get("Dredge"));
        net.minecraft.world.phys.AABB room = new net.minecraft.world.phys.AABB(c, c).inflate(90);
        Demo.shot("entry_place", 500, p -> stand(p, "venus", c, new Vec3(-3, 5, 20), new Vec3(0, 3, 0)));
        double[] lasts = {9.2, 9, 10.5, 10.5, 8.8};
        for (int v = 1; v <= 5; v++) {
            int k = v;
            double[][] way = {{0, -4.5, 4, 17.5}, {4, -3, 2.8, 15}, {12, 1.5, 2.6, 14.5}};
            Demo.shot("entry_" + v + "_set", 120, p -> {
                var l = p.serverLevel();
                net.minecraft.client.Minecraft.getInstance().execute(() -> Film.rolls = false);
                l.getEntitiesOfClass(IGoByJake.quicreate.boss.Dummy.class, room).forEach(net.minecraft.world.entity.Entity::discard);
                l.getEntitiesOfClass(IGoByJake.quicreate.boss.dredge.Dredge.class, room).forEach(net.minecraft.world.entity.Entity::discard);
                try {                                              // only there while mock/dredge-entry/entries.patch is in
                    IGoByJake.quicreate.boss.dredge.Dredge.class.getField("MOCK").setInt(null, k);
                } catch (ReflectiveOperationException e) {
                    Demo.note("no mock-ups in this one");
                }
                star = (IGoByJake.quicreate.boss.dredge.Dredge) net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(IGoByJake.quicreate.boss.Bosses.id("dredge")).create(l);
                star.moveTo(c.x, c.y, c.z, 0, 0);
                star.setPersistenceRequired();
                l.addFreshEntity(star);
                victim = bait(p, c.add(0, 1, 18.5));
                Demo.look(p, c.add(Film.along(way, 0)), c.add(0, 3, 0));
            });
            Demo.shot("entry_" + v + "_go", 6, p -> {
                star.setPos(c.x, c.y - 6, c.z);
                net.minecraft.client.Minecraft.getInstance().execute(() -> {
                    try {
                        aim = c.add(0, 2, 0);
                        Film.roll(net.minecraft.client.Minecraft.getInstance(), "dredge_entry_" + k, lasts[k - 1], 74, (t, partial) -> {
                            var l = net.minecraft.client.Minecraft.getInstance().level;
                            Vec3 to = c.add(0, 2, 0);
                            if (l != null && l.getEntity(star.getId()) instanceof IGoByJake.quicreate.boss.dredge.Dredge d && d.getY() > c.y - 1.5) to = d.getPosition(partial).add(0, 0.8, 0).lerp(c.add(0, 5, 0), 0.25);
                            aim = aim.lerp(to, 0.08);
                            return new Vec3[]{c.add(Film.along(way, t)), aim};
                        });
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                });
            });
            Demo.shot("entry_" + v + "_wakes", (int) (lasts[v - 1] * 20) + 6, p -> {
                star.setTarget(victim);
                star.rouse();
                Demo.note("entry " + k + " wakes at picture " + Film.frame);
            });
        }
    }

    private static IGoByJake.quicreate.boss.Dummy victim;

    private static IGoByJake.quicreate.boss.Dummy bait(ServerPlayer p, Vec3 at) {
        var bait = new IGoByJake.quicreate.boss.Dummy(p.level());
        bait.setNoAi(true);
        bait.setInvulnerable(true);
        bait.setInvisible(true);
        bait.moveTo(at);
        p.level().addFreshEntity(bait);
        return bait;
    }

    /** So far round its room the shot is turned, for a free view. */
    private static double turned;

    private static Vec3 round(Vec3 v) {
        return v.yRot((float) turned);
    }

    /** The Dredge comes up out of the lava of its volcano, over whoever holds the camera, and roars at them. */
    private static void film() {
        Vec3 c = Vec3.atBottomCenterOf(FOUND.get("Dredge"));
        double[][] way = {{0, -10, 13, 44}, {2.6, -9, 6, 28}, {4.8, -7, 2.6, 18}, {7, -4.5, 2.8, 15.5}, {9.2, -1, 4, 15}, {12, 5, 7, 17}};
        Vec3 prey = new Vec3(-3, 1, 25);
        Demo.shot("film_place", 500, p -> stand(p, "venus", c, new Vec3(-10, 13, 44), new Vec3(0, 3, 0)));
        Demo.shot("film_wake", 200, p -> {
            var l = p.serverLevel();
            star = l.getEntitiesOfClass(IGoByJake.quicreate.boss.dredge.Dredge.class, new net.minecraft.world.phys.AABB(c, c).inflate(80)).get(0);
            int best = Integer.MAX_VALUE;
            double free = 0;
            for (int k = 0; k < 36; k++) {
                turned = k * Math.PI / 18;
                int bad = 0;
                for (double t = 0; t <= 12; t += 0.2) {
                    Vec3 eye = c.add(round(Film.along(way, t)));
                    if (BlockPos.betweenClosedStream(new net.minecraft.world.phys.AABB(eye, eye).inflate(0.7)).anyMatch(b -> !l.getBlockState(b).isAir())) bad += 20;
                    for (double up : new double[]{2, 6, 10}) if (l.clip(new net.minecraft.world.level.ClipContext(eye, c.add(0, up, 0), net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) bad++;
                }
                if (bad < best) {
                    best = bad;
                    free = turned;
                }
            }
            turned = free;
            Demo.note(String.format("the view is turned by %.0f degrees, %d in the way", Math.toDegrees(free), best));
            Demo.look(p, c.add(round(Film.along(way, 0))), c.add(0, 3, 0));
        });
        Demo.shot("film_go", 5, p -> net.minecraft.client.Minecraft.getInstance().execute(() -> {
            try {
                aim = c.add(0, 1, 0);
                Film.roll(net.minecraft.client.Minecraft.getInstance(), "dredge_rising", 12, 68, (t, partial) -> {
                    var l = net.minecraft.client.Minecraft.getInstance().level;
                    Vec3 to = c.add(0, 1.5, 0);
                    if (l != null && star != null && l.getEntity(star.getId()) instanceof IGoByJake.quicreate.boss.dredge.Dredge d && !d.asleep() && d.getY() > c.y - 1) to = d.getPosition(partial).add(0, 0.5, 0).lerp(c.add(0, 6, 0), 0.35);
                    aim = aim.lerp(to, 0.055);
                    return new Vec3[]{c.add(round(Film.along(way, t))), aim};
                });
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }));
        Demo.shot("film_rouse", 32, p -> { });
        Demo.shot("film_rises", 45, p -> {
            star.rouse();
            Demo.note("the Dredge wakes at picture " + Film.frame);
        });
        Demo.shot("film_prey", 180, p -> {                      // whom it goes for, once the camera has gone past there
            var bait = new IGoByJake.quicreate.boss.Dummy(p.level());
            bait.setNoAi(true);
            bait.setInvulnerable(true);
            bait.setInvisible(true);
            bait.moveTo(c.add(round(prey)));
            p.level().addFreshEntity(bait);
            star.setTarget(bait);
        });
        Demo.shot("film_end", 5, p -> { });
    }

    private static void at(String name, String world, String spot, Vec3... looks) {
        if (!FOUND.containsKey(spot)) return;
        for (int i = 0; i < looks.length; i += 2) {
            Vec3 from = looks[i], to = looks[i + 1];
            Demo.shot(name + "_" + i / 2, i == 0 ? 260 : 60, p -> stand(p, world, Vec3.atBottomCenterOf(FOUND.get(spot)), from, to));
        }
    }

    /** Into the hall nearby with the longest view, looking down it. */
    private static void hall(net.minecraft.server.level.ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos o = p.blockPosition();
        double best = 0;
        Vec3 from = null, to = null;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-26, -8, -26), o.offset(26, 10, 26))) {
            if (!l.getBlockState(q).isAir() || !l.getBlockState(q.below()).isSolid() || !l.getBlockState(q.above(2)).isAir() || l.canSeeSky(q)) continue;
            Vec3 eye = Vec3.atBottomCenterOf(q).add(0, 1.6, 0);
            for (int k = 0; k < 12; k++) {
                Vec3 end = eye.add(30 * Math.cos(k * Math.PI / 6), -1, 30 * Math.sin(k * Math.PI / 6));
                Vec3 hit = l.clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, p)).getLocation();
                if (hit.distanceTo(eye) > best && hit.distanceTo(eye) < 28) {
                    best = hit.distanceTo(eye);
                    from = eye;
                    to = hit;
                }
            }
        }
        org.slf4j.LoggerFactory.getLogger("quicreate").info("DEMO hall: {} from {} to {}", best, from, to);
        if (from == null) return;
        Vec3 d = to.subtract(from);
        p.teleportTo(l, from.x, from.y - 1.62, from.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)) + 18, 4);
    }

    /** Its island as it lies in the sea, somebody on it as one plays, and it leans over: seen from the deck, with the eyes on it and off it. */
    private static void lean(BlockPos c) {
        for (int i = 0; i < 12; i++) {
            int n = i;
            Demo.shot(String.format("home_lean_%02d", i), i == 0 ? 60 : i == 1 ? 120 : i == 2 || i == 7 ? 22 : 9, p -> {
                ServerLevel l = p.serverLevel();
                var all = l.getEntitiesOfClass(IGoByJake.quicreate.boss.earth.Driftback.class, new net.minecraft.world.phys.AABB(c).inflate(30));
                org.slf4j.LoggerFactory.getLogger("quicreate").info("DEMO lean {}: {}", n, all.stream().map(b -> b.position() + " " + b.asleep() + " " + (b.move() == null ? "" : b.move().id + " " + b.stage())).toList());
                if (all.isEmpty()) return;
                var boss = all.get(0);
                if (n == 0) {
                    p.setGameMode(GameType.SURVIVAL);
                    p.setInvulnerable(true);
                    p.teleportTo(l, boss.getX() + 0.5, boss.getY() + 1, boss.getZ() - 3, 0, 0);
                }
                if (n == 1) {
                    boss.setTarget(p);
                    boss.rouse();
                }
                if (n == 2 || n == 7) {
                    boss.endMove();
                    boss.setPhase(1);
                    boss.endMove();
                    p.teleportTo(l, boss.getX(), boss.getY() + 0.1, boss.getZ() - 3, n == 2 ? 0 : 180, 0);
                    IGoByJake.quicreate.boss.Fight.start(boss, "roll");
                }
            });
        }
    }

    private static IGoByJake.quicreate.caves.SandstormEntity storm;

    /** The sandstorm in each of the ways it could look: from outside, and from in it. */
    private static void sand() {
        for (int look = 0; look < 1; look++) for (int in = 0; in < 7; in++) {
            int n = in;
            double away = new double[]{112, 85, 60, 38, 22, 12, 4}[in];
            Demo.shot("home_sand_" + look + "_" + in, look + in == 0 ? 300 : in == 0 ? 110 : 60, p -> {
                ServerLevel mars = HomeTest.world(p.server, "mars");
                mars.setDayTime(6000);
                p.setGameMode(GameType.CREATIVE);
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                int x = 40, z = 40;
                mars.getChunk(x >> 4, z >> 4);
                mars.getChunk((int) (x + away) >> 4, z >> 4);
                double y = mars.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                Vec3 mid = new Vec3(x + 0.5, y, z + 0.5);
                stand(p, "mars", mid, new Vec3(away, mars.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) (x + away), z) - y + (n < 2 ? 38 : 1.8), 0), new Vec3(0, n < 2 ? 14 : 4, 0));
                p.setGameMode(GameType.CREATIVE);                              // a storm does not trouble itself for spectators
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                TrinketDemo.client(() -> {
                    var lvl = net.minecraft.client.Minecraft.getInstance().level;
                    if (storm == null || storm.level() != lvl || storm.isRemoved()) {
                        storm = IGoByJake.quicreate.caves.CaveContent.SANDSTORM.get().create(lvl);
                        storm.setId(7777777);
                        storm.setPos(mid.x, mid.y + 1.5, mid.z);
                        for (var e : Map.of("RADIUS", 96F, "HEIGHT", 21F).entrySet()) storm.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Float>) Fight.get(IGoByJake.quicreate.caves.SandstormEntity.class, null, e.getKey()), e.getValue());
                        storm.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Float>) Fight.get(IGoByJake.quicreate.caves.SandstormEntity.class, null, "FADE"), 1F);
                        lvl.putNonPlayerEntity(7777777, storm);
                    }
                });
            });
        }
        Demo.shot("home_sand_end", 5, p -> TrinketDemo.client(() -> storm.discard()));
    }

    /** On the ground over a home: without the nose, then sneaking with it. */
    private static void vision(String world, String spot, int dx, int dz) {
        if (!FOUND.containsKey(spot)) return;
        for (int i = 0; i < 5; i++) {
            int n = i;
            Demo.shot("home_vision_" + world + "_" + i, n == 0 ? 260 : n == 1 ? 14 : n == 2 ? 40 : 60, p -> {
                if (n == 0) {
                    BlockPos c = FOUND.get(spot);
                    ServerLevel l = HomeTest.world(p.server, world);
                    int x = c.getX() + dx, z = c.getZ() + dz;
                    l.getChunk(x >> 4, z >> 4);
                    double y = l.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                    p.setGameMode(GameType.CREATIVE);
                    p.getAbilities().flying = false;
                    p.onUpdateAbilities();
                    Vec3 at = new Vec3(x + 0.5, y, z + 0.5), d = Vec3.atCenterOf(c).subtract(at);
                    p.teleportTo(l, at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 28);
                    TrinketDemo.wear(p, "head", IGoByJake.quicreate.boss.Bosses.STAR_NOSE.get());
                    if (world.equals("mercury")) for (int k = 0; k < 4; k++) {            // those whose light goes over the picture last
                        var e = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation("alexscaves", k < 2 ? "notor" : "teletor")).create(l);
                        e.moveTo(at.add(d.multiply(1, 0, 1).normalize().scale(5 + k)).add(k % 2 * 2 - 1, 2, 0));
                        l.addFreshEntity(e);
                    }
                }
                TrinketDemo.client(() -> org.slf4j.LoggerFactory.getLogger("quicreate").info("DEMO {} {}: {}", world, n, EarthVision.state()));
                if (n == 1) TrinketDemo.client(() -> net.minecraft.client.Minecraft.getInstance().options.keyShift.setDown(true));
                if (n > 1) {
                    BlockPos b = p.blockPosition();
                    int[] have = new int[3];
                    for (int a = -6; a <= 6; a++) for (int c = -6; c <= 6; c++) {
                        var chunk = p.serverLevel().getChunkSource().getChunkNow((b.getX() >> 4) + a, (b.getZ() >> 4) + c);
                        have[chunk == null ? 0 : 1]++;
                    }
                    org.slf4j.LoggerFactory.getLogger("quicreate").info("DEMO server {} at {}: {} chunks there, {} not", world, b, have[1], have[0]);
                }
                if (n == 4) p.connection.teleport(p.getX(), p.getY(), p.getZ(), p.getYRot() + 100, 5);
            });
        }
        for (int k = 0; k < 3; k++) {                                // somebody puts a lump of ore there, digs a corner out of it, takes all of it away: seen at once?
            int n = k;
            Demo.shot("home_vision_" + world + "_dig_" + k, 16, p -> {
                Vec3 way = p.getViewVector(1).multiply(1, 0, 1).normalize();
                BlockPos c = BlockPos.containing(p.position().add(way.scale(7)));
                for (BlockPos b : BlockPos.betweenClosed(c.offset(-2, -1, -2), c.offset(2, 3, 2))) if (n != 1 || b.getY() > c.getY() + 0 && b.getX() >= c.getX())
                    p.serverLevel().setBlock(b, (n == 0 ? net.minecraft.world.level.block.Blocks.DIAMOND_ORE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 3);
            });
        }
        Demo.shot("home_vision_" + world + "_end", 20, p -> TrinketDemo.client(() -> net.minecraft.client.Minecraft.getInstance().options.keyShift.setDown(false)));
    }

    /** The Star Nose's wave from the moment one sneaks, step by step; then the crosshair over ores of the colours it used to be lost on. */
    private static void wave(String name, String world, String spot, Vec3 off, float down) {
        if (!FOUND.containsKey(spot)) return;
        java.util.function.Consumer<Boolean> sneaks = on -> TrinketDemo.client(() -> net.minecraft.client.Minecraft.getInstance().options.keyShift.setDown(on));
        Demo.shot("home_wave_" + name + "_before", 260, p -> {
            BlockPos c = FOUND.get(spot);
            ServerLevel l = HomeTest.world(p.server, world);
            Vec3 at = new Vec3(c.getX() + off.x, c.getY() + off.y, c.getZ() + off.z);
            l.getChunk(BlockPos.containing(at));
            if (off.y < -900) at = new Vec3(at.x, l.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(at.x), (int) Math.floor(at.z)), at.z);
            l.setDayTime(18000);
            l.setWeatherParameters(20000, 0, false, false);
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            p.getInventory().clearContent();
            Vec3 d = Vec3.atCenterOf(c).subtract(at);
            p.teleportTo(l, at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), down);
            TrinketDemo.wear(p, "head", IGoByJake.quicreate.boss.Bosses.STAR_NOSE.get());
            var kinds = new net.minecraft.world.entity.EntityType<?>[]{net.minecraft.world.entity.EntityType.ZOMBIE, net.minecraft.world.entity.EntityType.COW, net.minecraft.world.entity.EntityType.VILLAGER, net.minecraft.world.entity.EntityType.ENDERMAN, net.minecraft.world.entity.EntityType.SPIDER};
            for (int k = 0; k < kinds.length; k++) {                                  // creatures in the rock ahead
                var m = (net.minecraft.world.entity.Mob) kinds[k].create(l);
                Vec3 to = at.add(d.multiply(1, 0, 1).normalize().yRot((k - 2) * 0.33F).scale(9 + k * 3)).add(0, k % 2 * 3 - 2, 0);
                m.moveTo(to.x, to.y, to.z, k * 70, 0);
                m.setNoAi(true);
                m.setNoGravity(true);
                m.setInvulnerable(true);
                m.setPersistenceRequired();
                l.addFreshEntity(m);
            }
            TrinketDemo.client(() -> EarthVision.spends = 400_000_000L);              // no graphics card here: the lists take longer
        });
        for (int i = 0; i < 12; i++) {
            int n = i;
            Demo.shot(String.format("home_wave_%s_%02d", name, i), i == 0 ? 8 : i < 6 ? 5 : 11, p -> {
                if (n == 0) sneaks.accept(true);
                TrinketDemo.client(() -> Demo.note("wave " + name + " " + n + ": " + EarthVision.state()));
            });
        }
        net.minecraft.world.level.block.Block[] ores = {net.minecraft.world.level.block.Blocks.COAL_ORE, net.minecraft.world.level.block.Blocks.IRON_ORE, net.minecraft.world.level.block.Blocks.LAPIS_ORE, net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK};
        for (int k = 0; k < 3; k++) {
            int n = k;
            Demo.shot("home_wave_" + name + "_cross_" + k, 16, p -> {
                BlockPos c = BlockPos.containing(p.getEyePosition().add(p.getViewVector(1).scale(6)));
                for (BlockPos b : BlockPos.betweenClosed(c.offset(-2, -2, -2), c.offset(2, 2, 2))) p.serverLevel().setBlock(b, ores[n].defaultBlockState(), 3);
            });
        }
        Demo.shot("home_wave_" + name + "_after", 20, p -> sneaks.accept(false));
    }

    /** From wherever in the caves under it most of its underside can be seen. */
    private static IGoByJake.quicreate.boss.dredge.Dredge ending;

    /** Beside whichever of the young is nearest. */
    private static void young(net.minecraft.server.level.ServerPlayer p) {
        p.serverLevel().getEntitiesOfClass(IGoByJake.quicreate.boss.venus.Toxolotl.class, p.getBoundingBox().inflate(110), t -> t.loose()).stream().min(java.util.Comparator.comparingDouble(t -> t.distanceToSqr(p))).ifPresent(t -> {
            Vec3 to = t.position().add(t.getForward().multiply(1, 0, 1).normalize().scale(5)).add(0, 2.5, 0), d = t.position().add(0, 0.6, 0).subtract(to.add(0, 1.62, 0));
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 9999, 0, false, false));
            p.connection.teleport(to.x, to.y, to.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        });
    }

    private static void under(String name, String world, String spot) {
        if (!FOUND.containsKey(spot)) return;
        Vec3[] seen = new Vec3[2];
        Demo.shot(name + "_0", 260, p -> {
            BlockPos c = FOUND.get(spot);
            ServerLevel l = HomeTest.world(p.server, world);
            int best = -1;
            for (int y = -12; y >= -52; y -= 4) for (int x = -40; x <= 40; x += 5) for (int z = -40; z <= 40; z += 5) {
                BlockPos at = c.offset(x, y, z);
                if (!l.getBlockState(at).isAir() || !l.getBlockState(at.above()).isAir()) continue;
                int see = 0;
                Vec3 eye = Vec3.atCenterOf(at), sum = Vec3.ZERO;
                for (int tx = -24; tx <= 24; tx += 6) for (int tz = -24; tz <= 24; tz += 6) {
                    var hit = l.clip(new net.minecraft.world.level.ClipContext(eye, Vec3.atCenterOf(c.offset(tx, -3, tz)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, null));
                    if (hit.getLocation().distanceTo(eye) > 14 && hit.getBlockPos().getY() > at.getY()) {
                        see++;
                        sum = sum.add(hit.getLocation());
                    }
                }
                if (see > best) {
                    best = see;
                    seen[0] = eye.subtract(Vec3.atBottomCenterOf(c));
                    seen[1] = see == 0 ? Vec3.ZERO : sum.scale(1.0 / see).subtract(Vec3.atBottomCenterOf(c));
                }
            }
            System.out.println("[demo] " + name + ": sees " + best + " of 81 from " + seen[0] + " to " + seen[1]);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 100000, 0, false, false));
            stand(p, world, Vec3.atBottomCenterOf(c), seen[0], seen[1]);
        });
    }

    private static void stand(ServerPlayer p, String world, Vec3 spot, Vec3 from, Vec3 to) {
        ServerLevel l = HomeTest.world(p.server, world);
        p.setGameMode(GameType.SPECTATOR);
        l.setDayTime(5000);
        Vec3 at = spot.add(from), d = spot.add(to).subtract(at);
        p.teleportTo(l, at.x, at.y - 1.62, at.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
    }
}
