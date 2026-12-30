package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.entity.Chakram;
import IGoByJake.quicreate.boss.fossil.FossilBoss;
import IGoByJake.quicreate.boss.item.ChakramItem;
import IGoByJake.quicreate.boss.trinket.Trinkets;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;
import java.util.UUID;

/** Build-only: what the bosses leave behind to wear and to throw, and the fossil as a bed. */
public final class TrinketTest {
    private static final BlockPos AT = new BlockPos(8, -40, 9608);
    private static FakePlayer who;
    private static ItemEntity loose;
    private static Husk husk;
    private static Chakram thrown;
    private static double path, far;
    private static Vec3 last;
    private static LivingEntity diver;
    private static FossilBoss heap;
    private static boolean up;

    private TrinketTest() {
    }

    private static ServerLevel level() {
        return SelfTest.level;
    }

    private static boolean wear(String slot, Item what) {
        var inv = CuriosApi.getCuriosInventory(who).resolve().orElse(null);
        if (inv == null || inv.getCurios().get(slot) == null) return false;
        inv.setEquippedCurio(slot, 0, new ItemStack(what));
        return true;
    }

    private static void ticks() {
        who.tickCount++;
        Trinkets.tick(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, who));
    }

    private static void glides(boolean on) {
        who.setOnGround(false);
        who.startFallFlying();
        try {
            var m = LivingEntity.class.getDeclaredMethod("m_21323_");
            m.setAccessible(true);
            m.invoke(who);
        } catch (ReflectiveOperationException e) {
            SelfTest.check("trinkets: the game's own name for it", false, e.toString());
        }
        SelfTest.check("trinkets: " + (on ? "with the wings on a flight goes on" : "without them it ends"), who.isFallFlying() == on, "");
        who.stopFallFlying();
    }

    private static ItemStack under = ItemStack.EMPTY;

    /** What is in this plate, in millibuckets. */
    private static long in(ItemStack plate) {
        return earth.terrarium.adastra.common.utils.FluidUtils.getTank(plate).getFluidAmount();
    }

    private static void breathes(ItemStack plate, net.minecraft.world.entity.Entity who, int ticks) {
        for (int i = 0; i < ticks; i++) {
            who.tickCount++;
            plate.inventoryTick(who.level(), who, 0, false);
        }
    }

    private static String makes(Item what) {
        StringBuilder s = new StringBuilder();
        for (var r : level().getRecipeManager().getRecipes()) if (r.getResultItem(level().registryAccess()).is(what)) s.append(r.getId()).append(' ');
        return s.toString().trim();
    }

    private static Husk struck;
    private static float left;
    private static final java.util.List<String> blows = new java.util.ArrayList<>();

    static void steps() {
        SelfTest.step("trinkets: a place for it", 40, () -> {
            for (int x = -2; x <= 6; x++) for (int z = -1; z <= 5; z++) level().setChunkForced(new ChunkPos(AT).x + x, new ChunkPos(AT).z + z, true);
            for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) level().setBlock(AT.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
            who = new FakePlayer(level(), new GameProfile(UUID.nameUUIDFromBytes("tester".getBytes()), "tester"));
            who.moveTo(AT.getX() + 0.5, AT.getY(), AT.getZ() + 0.5, 0, 0);
        }, () -> SelfTest.waited > 20);
        SelfTest.step("echo bow: the arrow, and then the scream, each a blow of its own", 60, () -> {
            Husk h = EntityType.HUSK.create(level());
            h.setNoAi(true);
            h.setSilent(true);
            h.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);
            h.setHealth(100);
            h.moveTo(AT.getX() + 0.5, AT.getY(), AT.getZ() + 4.5);
            level().addFreshEntity(h);
            struck = h;
            blows.clear();
            left = 100;
            var a = new net.minecraft.world.entity.projectile.Arrow(level(), AT.getX() + 0.5, AT.getY() + 1.2, AT.getZ() + 2);
            a.getPersistentData().putBoolean("QuicreateEcho", true);
            a.setOwner(who);
            a.shoot(0, 0, 1, 2.8F, 0);
            level().addFreshEntity(a);
        }, () -> {
            if (struck.getHealth() < left) blows.add(SelfTest.waited + ": " + (left - struck.getHealth()));
            left = struck.getHealth();
            if (SelfTest.waited < 30) return false;
            SelfTest.check("echo bow: two blows, 12 ticks apart", blows.size() == 2, blows.toString());
            struck.discard();
            return true;
        });
        SelfTest.step("trinkets: recipes and drops", 0, () -> {
            SelfTest.check("no Ad Astra pipe, duct or pump can be made", (makes(Fight.item("ad_astra:desh_fluid_pipe")) + makes(Fight.item("ad_astra:ostrum_fluid_pipe")) + makes(Fight.item("ad_astra:fluid_pipe_duct")) + makes(Fight.item("ad_astra:water_pump"))).isEmpty(), "");
            for (String s : new String[]{"ad_astra:desh_engine", "ad_astra:ostrum_engine", "ad_astra:etrionic_blast_furnace", "quicreate:moon_chakram", "quicreate:echo_bow", "cataclysm:ancient_metal_nugget"}) {
                Item i = Fight.item(s);
                boolean ok = false;
                StringBuilder of = new StringBuilder();
                for (var r : level().getRecipeManager().getRecipes()) if (r.getResultItem(level().registryAccess()).is(i)) {
                    ok = true;
                    for (var in : r.getIngredients()) if (!in.isEmpty()) {
                        if (in.getItems().length == 0) ok = false;
                        else if (of.indexOf(in.getItems()[0].toString()) < 0) of.append(in.getItems()[0]).append("; ");
                    }
                    of.append(r.getType());
                }
                SelfTest.check("recipe: " + s, ok, of.toString());
            }
            for (String s : new String[]{"crescent_ray", "dire_mole", "cratershear", "toxolotl", "ferrox_azur", "dredge", "captive_fossil", "wreckhermit", "driftback", "rat_king"}) {
                var table = level().getServer().getLootData().getLootTable(new ResourceLocation("quicreate", "entities/" + s));
                Husk any = EntityType.HUSK.create(level());
                var all = table.getRandomItems(new LootParams.Builder(level()).withParameter(LootContextParams.THIS_ENTITY, any).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).withParameter(LootContextParams.DAMAGE_SOURCE, level().damageSources().generic()).create(LootContextParamSets.ENTITY));
                SelfTest.check("drops: " + s, !all.isEmpty() && all.stream().noneMatch(ItemStack::isEmpty), all.toString());
            }
        }, () -> true);
        SelfTest.step("trinkets: there are slots for all of them", 0, () -> {
            var inv = CuriosApi.getCuriosInventory(who).resolve().orElse(null);
            StringBuilder s = new StringBuilder();
            if (inv != null) inv.getCurios().forEach((k, v) -> s.append(k).append(' ').append(v.getSlots()).append(", "));
            SelfTest.check("trinkets: slots", inv != null && inv.getCurios().containsKey("charm") && inv.getCurios().get("charm").getSlots() == 2, s.toString());
            glides(false);
            SelfTest.check("trinkets: worn", wear("head", Bosses.STAR_NOSE.get()) & wear("rings", Bosses.POLE_RING.get()) & wear("charm", Bosses.CRESCENT_FIN.get()), "");
            SelfTest.check("trinkets: found", Trinkets.wears(who, Bosses.STAR_NOSE) && Trinkets.wears(who, Bosses.POLE_RING) && Trinkets.wears(who, Bosses.CRESCENT_FIN) && !Trinkets.wears(who, Bosses.STREAMER_GILL), "");
            for (var e : java.util.Map.of("charm", Bosses.CRESCENT_FIN, "head", Bosses.STAR_NOSE, "rings", Bosses.POLE_RING).entrySet())
                SelfTest.check("trinkets: " + e.getValue().getId() + " belongs there", new ItemStack(e.getValue().get()).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("curios", e.getKey()))), "");
            glides(true);
            who.setOnGround(false);
            who.startFallFlying();
            who.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FIREWORK_ROCKET));
            var e = new PlayerInteractEvent.RightClickItem(who, InteractionHand.MAIN_HAND);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(e);
            SelfTest.check("trinkets: no rocket on the wings", e.isCanceled(), "");
            who.stopFallFlying();
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }, () -> true);
        SelfTest.step("trinkets: the ring draws things in", 80, () -> {
            loose = new ItemEntity(level(), AT.getX() + 6, AT.getY() + 0.2, AT.getZ() + 0.5, new ItemStack(Items.COBBLESTONE));
            loose.setNoPickUpDelay();
            level().addFreshEntity(loose);
        }, () -> {
            ticks();
            return loose.distanceTo(who) < 1.2;
        });
        SelfTest.step("trinkets: a heart in ten seconds", 420, () -> {
            loose.discard();
            wear("charm", Bosses.STREAMER_GILL.get());
            who.setHealth(10);
            who.tickCount = 1;
        }, () -> {
            ticks();
            if (who.tickCount == 400) SelfTest.check("trinkets: two hearts in twenty seconds", who.getHealth() == 14, "" + who.getHealth());
            return who.tickCount == 400;
        });
        // ---- the plate
        SelfTest.step("plate: a millibucket every five ticks where there is air, and it stops when full", 0, () -> {
            ItemStack plate = new ItemStack(Fight.item("quicreate:oxsorption_plate"));
            breathes(plate, who, 100);
            SelfTest.check("plate: a hundred ticks", in(plate) == 20, in(plate) + " mB");
            breathes(plate, who, 5200);
            SelfTest.check("plate: full", in(plate) == 1000, in(plate) + " mB");
            ServerLevel moon = HomeTest.world(level().getServer(), "moon");
            FakePlayer there = new FakePlayer(moon, new GameProfile(UUID.nameUUIDFromBytes("tester2".getBytes()), "tester2"));
            there.moveTo(8, 200, 8);
            ItemStack other = new ItemStack(Fight.item("quicreate:oxsorption_plate"));
            breathes(other, there, 200);
            SelfTest.check("plate: nothing on the Moon", in(other) == 0, in(other) + " mB");
            SelfTest.check("plate: the Air Shells people already have", !net.minecraftforge.registries.ForgeRegistries.ITEMS.containsKey(new ResourceLocation("quicreate", "air_shell")), "");
        }, () -> true);
        Husk[] stood = new Husk[2];
        net.minecraft.world.entity.projectile.Arrow[] shot = new net.minecraft.world.entity.projectile.Arrow[1];
        SelfTest.step("echo bow: the arrow hurts, then the scream, and that pushes nobody", 60, () -> {
            for (int i = 0; i < 2; i++) {
                stood[i] = EntityType.HUSK.create(level());
                stood[i].setNoAi(true);
                stood[i].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);
                stood[i].setHealth(100);
                stood[i].moveTo(AT.getX() + 0.5 + i * 2, AT.getY(), AT.getZ() + 5.5);
                level().addFreshEntity(stood[i]);
            }
            stood[1].invulnerableTime = 20;                         // hurt by something else only just now
            shot[0] = new net.minecraft.world.entity.projectile.Arrow(level(), who);
            ((net.minecraft.world.item.BowItem) Bosses.ECHO_BOW.get()).customArrow(shot[0]);
            shot[0].setPos(AT.getX() + 0.5, AT.getY() + 1.2, AT.getZ() - 3);
            shot[0].shoot(0, 0, 1, 3, 0);
            level().addFreshEntity(shot[0]);
        }, () -> {
            if (SelfTest.waited < 22) return false;
            SelfTest.check("echo bow: harm", true, "struck " + (100 - stood[0].getHealth()) + ", beside it " + (100 - stood[1].getHealth()) + ", that one moved " + stood[1].position().distanceTo(new Vec3(AT.getX() + 2.5, AT.getY(), AT.getZ() + 5.5)));
            boolean ok = 100 - stood[0].getHealth() > 11 && Math.abs(100 - stood[1].getHealth() - 8) < 0.1 && Math.abs(stood[1].getX() - AT.getX() - 2.5) < 0.01;
            stood[0].discard();
            stood[1].discard();
            return ok;
        });
        SelfTest.step("plate: nothing under water", 60, () -> {
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 0; y < 5; y++) level().setBlock(AT.offset(20 + x, y, z), (x == 0 && z == 0 ? Blocks.WATER : Blocks.GLASS).defaultBlockState(), 3);
            level().setBlock(AT.offset(20, -1, 0), Blocks.STONE.defaultBlockState(), 3);
            diver = new Dummy(level());
            diver.moveTo(AT.getX() + 20.5, AT.getY(), AT.getZ() + 0.5);
            level().addFreshEntity(diver);
            under = new ItemStack(Fight.item("quicreate:oxsorption_plate"));
        }, () -> {
            if (SelfTest.waited > 10) under.inventoryTick(level(), diver, 0, false);
            if (SelfTest.waited < 50) return false;
            boolean ok = diver.isUnderWater() && in(under) == 0;
            diver.discard();
            return ok;
        });
        SelfTest.step("plate: the sealing mod's upgrades", 0, () -> {
            Item template = Fight.item("adastra_sealing:capacity_upgrade_template");
            boolean there = net.minecraftforge.fml.ModList.get().isLoaded("adastra_sealing");
            long[][] all = {{100, 2000}, {250, 4000}, {500, 8000}, {2000, 10000}};
            String[] tanks = {"steel", "desh", "ostrum", "calorite"};
            if (!there) {
                SelfTest.check("plate: no upgrades without that mod", level().getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMITHING).stream().noneMatch(r -> r instanceof IGoByJake.quicreate.boss.item.PlateCapacityRecipe), "");
                return;
            }
            ItemStack plate = new ItemStack(Fight.item("quicreate:oxsorption_plate"));
            breathes(plate, who, 1500);
            long holds = 1000;
            for (int i = 0; i < 4; i++) {
                int times = 0;
                for (; times < 100; times++) {
                    var in = new net.minecraft.world.SimpleContainer(new ItemStack(template), plate, new ItemStack(Fight.item("ad_astra:" + tanks[i] + "_tank")));
                    var r = level().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMITHING, in, level()).orElse(null);
                    if (r == null) break;
                    plate = r.assemble(in, level().registryAccess());
                    holds = Math.min(all[i][1], holds + all[i][0]);
                }
                long cap = plate.getItem() instanceof IGoByJake.quicreate.boss.item.OxsorptionPlateItem p ? p.getFluidContainer(plate).getTankCapacity(0) : -1;
                SelfTest.check("plate: with " + tanks[i] + " tanks", cap == all[i][1] && holds == cap && in(plate) == 300, times + " of them, holds " + cap + ", still " + in(plate) + " in it");
            }
            breathes(plate, who, 50000);
            SelfTest.check("plate: and that much goes in", in(plate) == 10000, in(plate) + " mB");
        }, () -> true);
        // ---- the chakram
        SelfTest.step("chakram: does not wear out, takes no enchantment, does not stack", 0, () -> {
            ItemStack c = new ItemStack(Bosses.MOON_CHAKRAM.get());
            who.setItemInHand(InteractionHand.MAIN_HAND, c);
            c.hurtAndBreak(5000, who, p -> { });
            c.getItem().hurtEnemy(c, who, who);
            SelfTest.check("chakram: unbreakable", !c.isEmpty() && !c.isDamageableItem() && c.getDamageValue() == 0 && !c.isBarVisible() && c.getMaxStackSize() == 1, "");
            StringBuilder takes = new StringBuilder();
            int asked = 0;
            for (var e : net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS) {
                asked++;
                if (e.canEnchant(c) || e.canApplyAtEnchantingTable(c)) takes.append(" table:").append(net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS.getKey(e));
                var anvil = new net.minecraft.world.inventory.AnvilMenu(0, who.getInventory(), net.minecraft.world.inventory.ContainerLevelAccess.create(level(), AT));
                anvil.getSlot(0).set(c.copy());
                anvil.getSlot(1).set(net.minecraft.world.item.EnchantedBookItem.createForEnchantment(new net.minecraft.world.item.enchantment.EnchantmentInstance(e, 1)));
                if (!anvil.getSlot(2).getItem().isEmpty()) takes.append(" anvil:").append(net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS.getKey(e));
            }
            SelfTest.check("chakram: unenchantable", takes.isEmpty() && !c.isEnchantable() && net.minecraft.world.item.enchantment.EnchantmentHelper.selectEnchantment(level().random, c, 30, true).isEmpty(), asked + " enchantments tried" + takes);
            ItemStack old = c.copy();                                  // one from before that has been used
            old.getOrCreateTag().putInt("Damage", 300);
            SelfTest.check("chakram: a used one from before", !old.isDamaged() && !old.isBarVisible(), "");
        }, () -> true);
        SelfTest.step("chakram: goes off on what it hits, and is back", 100, () -> {
            husk = EntityType.HUSK.create(level());
            husk.setNoAi(true);
            husk.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);
            husk.setHealth(200);
            husk.setNoGravity(true);
            husk.moveTo(AT.getX() + 0.5, AT.getY(), AT.getZ() + 30.5, 0, 0);
            level().addFreshEntity(husk);
            who.getInventory().setItem(who.getInventory().selected, new ItemStack(Bosses.MOON_CHAKRAM.get()));
            who.getMainHandItem().use(level(), who, InteractionHand.MAIN_HAND);
            SelfTest.check("chakram: out of the hand", ChakramItem.out(who.getMainHandItem()), "");
            thrown = level().getEntitiesOfClass(Chakram.class, new AABB(AT).inflate(20)).stream().findFirst().orElse(null);
        }, () -> {
            boolean ok = husk.getHealth() < 185 && thrown != null && thrown.isRemoved() && !ChakramItem.out(who.getMainHandItem());
            if (ok) SelfTest.check("chakram: how hard", true, "husk " + husk.getHealth() + " of 200");
            return ok;
        });
        for (int k = 0; k < 2; k++) {
            boolean wall = k == 1;
            SelfTest.step("chakram: " + (wall ? "farther off a wall" : "far through open air"), 200, () -> {
                husk.discard();
                if (wall) for (int x = -3; x <= 3; x++) for (int y = -3; y <= 6; y++) level().setBlock(AT.offset(x + 0, y, 20), Blocks.STONE.defaultBlockState(), 2);
                who.moveTo(AT.getX() + 0.5, AT.getY(), AT.getZ() + 0.5, 0, 0);
                who.getMainHandItem().use(level(), who, InteractionHand.MAIN_HAND);
                thrown = level().getEntitiesOfClass(Chakram.class, new AABB(AT).inflate(20)).stream().findFirst().orElse(null);
                path = far = 0;
                last = null;
            }, () -> {
                if (thrown == null) return false;
                if (thrown.moon()) {
                    if (last != null) path += thrown.position().distanceTo(last);
                    last = thrown.position();
                    far = Math.max(far, thrown.distanceTo(who));
                }
                boolean ok = thrown.isRemoved() && !ChakramItem.out(who.getMainHandItem());
                if (ok) SelfTest.check("chakram: its way" + (wall ? " with a wall" : ""), wall ? path > 44 && path < 56 : path > 30 && path < 40, "path " + path + ", farthest " + far);
                return ok;
            });
        }
        // ---- the bed of bones
        SelfTest.step("bones: a fall onto the heap", 200, () -> {
            BlockPos home = AT.offset(0, 0, 60);
            for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) level().setBlock(home.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
            heap = FossilBoss.lay(level(), home);
            diver = new Dummy(level());
            diver.moveTo(home.getX() + 0.9, home.getY() + 30, home.getZ() + 0.5);
            level().addFreshEntity(diver);
            up = false;
        }, () -> {
            if (diver.getDeltaMovement().y > 0.4) up = true;
            boolean ok = up && diver.onGround();
            if (ok || SelfTest.waited == 199) SelfTest.check("bones: bounced, landed, unhurt", ok && diver.getHealth() == diver.getMaxHealth(), "bounced " + up + ", at " + diver.position().subtract(heap.position()) + ", health " + diver.getHealth() + " of " + diver.getMaxHealth() + ", heap " + heap.loose(0) + (heap.move() == null ? "" : " " + heap.move().id));
            return ok;
        });
        SelfTest.step("bones: the same fall beside it does hurt", 200, () -> {
            heap.discard();
            diver.discard();
            diver = new Dummy(level());
            diver.moveTo(AT.getX() + 0.5, AT.getY() + 30, AT.getZ() + 60.5);
            level().addFreshEntity(diver);
        }, () -> diver.onGround() && diver.getHealth() < diver.getMaxHealth());
    }

    /** The Shear Edge is an axe, and a pair of shears; also in the hand of a machine. */
    static void edge() {
        SelfTest.step("edge: an axe", 0, () -> { }, () -> {
            ServerLevel l = SelfTest.level;
            FakePlayer p = net.minecraftforge.common.util.FakePlayerFactory.get(l, new GameProfile(UUID.randomUUID(), "edge"));
            ItemStack edge = new ItemStack(Bosses.SHEAR_EDGE.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, edge);
            p.moveTo(AT.getX() + 0.5, AT.getY() + 2, AT.getZ() + 0.5);
            p.setOnGround(false);
            StringBuilder s = new StringBuilder();
            boolean ok = true;
            for (var b : List.of(Blocks.OAK_LOG, Blocks.STRIPPED_SPRUCE_WOOD, Blocks.WARPED_STEM)) {
                float q = b.defaultBlockState().getDestroyProgress(p, l, AT);
                ok &= q >= 1;
                s.append(String.format("%.0f ", q));
            }
            l.setBlockAndUpdate(AT.above(), Blocks.OAK_LOG.defaultBlockState());
            var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(AT.above()), net.minecraft.core.Direction.UP, AT.above(), false);
            edge.useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, hit));
            boolean bare = l.getBlockState(AT.above()).is(Blocks.STRIPPED_OAK_LOG);
            var sheep = EntityType.SHEEP.create(l);
            sheep.moveTo(p.position());
            l.addFreshEntity(sheep);
            edge.interactLivingEntity(p, sheep, InteractionHand.MAIN_HAND);
            boolean shorn = sheep.isSheared();
            sheep.discard();
            l.removeBlock(AT.above(), false);
            boolean plain = !edge.isDamageableItem() && !edge.isEnchantable() && !edge.getItem().canApplyAtEnchantingTable(edge, net.minecraft.world.item.enchantment.Enchantments.BLOCK_EFFICIENCY) && !edge.getItem().isBookEnchantable(edge, new ItemStack(Items.ENCHANTED_BOOK));
            SelfTest.check("edge: does it all", ok && bare && shorn && plain, s + "bare " + bare + ", shorn " + shorn + ", neither wears nor takes enchantments " + plain);
            SelfTest.check("edge: pages for JEI", IGoByJake.quicreate.compat.ShearEdgeJeiPlugin.all().size() >= 20, IGoByJake.quicreate.compat.ShearEdgeJeiPlugin.all().size() + " logs");
            return true;
        });
        SelfTest.step("edge: in a deployer", 400, () -> {
            for (int x = -1; x <= 2; x++) for (int z = -1; z <= 1; z++) SelfTest.level.setChunkForced(new ChunkPos(AT).x + x, new ChunkPos(AT).z + z, true);
            for (int k = 0; k < 2; k++) {
                BlockPos d = AT.offset(6 + 6 * k, 4, 0);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-1, -2, -1), d.offset(1, 1, 1))) SelfTest.level.removeBlock(p, false);
                SelfTest.level.setBlockAndUpdate(d.below(2), Blocks.BIRCH_LOG.defaultBlockState());
                SelfTest.level.setBlockAndUpdate(d, block("deployer").setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, net.minecraft.core.Direction.DOWN));
                SelfTest.level.setBlockAndUpdate(d.east(), block("creative_motor").setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, net.minecraft.core.Direction.WEST));
                SelfTest.level.setBlockAndUpdate(d.south(), block("creative_motor").setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, net.minecraft.core.Direction.NORTH));
            }
        }, () -> {
            boolean both = true;
            StringBuilder s = new StringBuilder();
            for (int k = 0; k < 2; k++) {
                BlockPos d = AT.offset(6 + 6 * k, 4, 0);
                var be = SelfTest.level.getBlockEntity(d);
                if (SelfTest.waited == 20 && be != null) be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER).ifPresent(h -> h.insertItem(0, new ItemStack(d.getX() == AT.getX() + 6 ? Bosses.SHEAR_EDGE.get() : Items.IRON_AXE), false));
                boolean bare = SelfTest.level.getBlockState(d.below(2)).is(Blocks.STRIPPED_BIRCH_LOG);
                both &= bare;
                s.append(bare).append(' ').append(SelfTest.level.getBlockState(d)).append(' ').append(be == null ? "nothing" : be.saveWithoutMetadata()).append("; ");
            }
            if (SelfTest.waited == 30 || SelfTest.waited == 390 || both) System.out.println("[selftest] deployers (the edge, an iron axe) after " + SelfTest.waited + ": " + s);
            return both;
        });
    }

    private static net.minecraft.world.level.block.state.BlockState block(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(new ResourceLocation("create", id)).defaultBlockState();
    }
}
