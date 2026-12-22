package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The Forlorn Fossil: a raptor's body behind a broad horned mask, wound by a clockwork heart.
 * <ol>
 * <li>{@link MaskPhase} The Mask: meet its charge head-on.</li>
 * <li>{@link WheelPhase} The Bone Wheel: it takes your rails; topple it from the side.</li>
 * <li>{@link BlindPhase} The Blind Heart: faceless, it hunts by sound; make it leap at the wall.</li>
 * </ol>
 */
public class FossilBoss extends PhasedBoss {
    public static final double REACH = 26;
    private BlockPos home;
    private boolean altar;
    private ArenaControl arena;
    private int alone;
    /** Client: how far the wheel has turned, for its model. */
    public float rolled, rolledO;
    public int rolledAt;

    /** What it is stuck to, while lodged. */
    Vec3 wall;

    Scripted wake, stagger, curl, topple, unfurl, lodged, death;

    public FossilBoss(EntityType<? extends FossilBoss> type, Level level) {
        super(type, level);
    }

    /** Wakes it here. From an altar: the altar comes back when the fight is over, either way. */
    public static FossilBoss wake(ServerLevel level, BlockPos home, boolean altar) {
        FossilBoss boss = ForlornFossil.FORLORN_FOSSIL.get().create(level);
        boss.home = home.immutable();
        boss.altar = altar;
        boss.moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0, 0);
        boss.face(0);
        level.addFreshEntity(boss);
        boss.phase();
        boss.arena().gate(false);
        boss.arena().lamps(true);
        boss.startMove(boss.wake);
        return boss;
    }

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new MaskPhase(this), new WheelPhase(this), new BlindPhase(this));
    }

    @Override
    protected List<BossMove<?>> createScripted() {
        wake = new Scripted(this, "wake", 50, 30, 20) {
            @Override
            public void start() {
                say(SoundEvents.DEEPSLATE_BREAK, 2F, 0.5F);
            }

            @Override
            public void windup(int t) {
                burst(dust(), position().add(0, 0.2, 0), 14, 1.8, 0.1);
                if (t % 10 == 0) {
                    say(SoundEvents.BONE_BLOCK_BREAK, 2F, 0.5F);
                    shake(false);
                }
            }

            @Override
            public void active(int t) {
                if (t == 0) roar();
            }
        };
        stagger = new Scripted(this, "stagger", 6, 54, 14) {
            @Override
            public void active(int t) {
                if (t % 6 == 0) burst(ParticleTypes.CRIT, position().add(forward().scale(3)).add(0, 2.4, 0), 6, 0.8, 0.2);
            }
        };
        curl = new Scripted(this, "curl", 34, 16, 6) {
            @Override
            public void windup(int t) {
                if (t == 0) {
                    say(SoundEvents.BONE_BLOCK_BREAK, 3F, 0.5F);
                    burst(bone(), position().add(forward().scale(2.5)).add(0, 2.5, 0), 120, 1.4, 0.35);
                }
                if (t % 5 == 0) say(SoundEvents.CHAIN_BREAK, 1.5F, 0.6F + t * 0.02F);
            }
        };
        topple = new Scripted(this, "topple", 12, 50, 18) {
            @Override
            public void start() {
                stopRolling();
                say(SoundEvents.ANVIL_LAND, 2F, 0.5F);
            }

            @Override
            public void windup(int t) {
                if (t == 11) {
                    slam(0, 0);
                    minions(2);
                }
            }
        };
        unfurl = new Scripted(this, "unfurl", 40, 24, 16) {
            @Override
            public void start() {
                stopRolling();
                if (arena != null) arena.lamps(false);
                say(SoundEvents.CANDLE_EXTINGUISH, 3F, 0.5F);
            }

            @Override
            public void active(int t) {
                if (t == 0) roar();
            }
        };
        lodged = new Scripted(this, "lodged", 5, 84, 16) {
            @Override
            public void start() {
                say(SoundEvents.CHAIN_PLACE, 2F, 0.5F);
                say(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.5F, 0.7F);
                shake(false);
            }

            @Override
            public void windup(int t) {
                if (wall != null) turnTo(wall, 18);
            }

            @Override
            public void active(int t) {
                if (wall != null && t < 14) turnTo(wall, 14);
                if (t % 9 == 0) say(SoundEvents.WARDEN_HEARTBEAT, 3F, 1.2F);
                if (t % 4 == 0) burst(ParticleTypes.SMALL_FLAME, position().add(0, 2, 0), 5, 0.7, 0.03);
            }

            @Override
            public void recover(int t) {
                go(forward().scale(-0.25));
            }
        };
        death = new Scripted(this, "death", 30, 60, 10) {
            @Override
            public void windup(int t) {
                if (t == 0) roar();
            }

            @Override
            public void active(int t) {
                burst(t % 2 == 0 ? bone() : dust(), position().add(0, 2.4 - t * 0.03, 0), 10, 1.8, 0.1);
                if (t % 8 == 0) {
                    say(SoundEvents.BONE_BLOCK_BREAK, 2F, 0.8F - t * 0.006F);
                    shake(false);
                }
            }

            @Override
            public void recover(int t) {
                if (t == 9) {
                    closeUp();
                    finish();
                }
            }
        };
        return List.of(wake, stagger, curl, topple, unfurl, lodged, death);
    }

    /** A move that is never picked by chance; the fight starts it. */
    static class Scripted extends BossMove<FossilBoss> {
        Scripted(FossilBoss boss, String id, int windup, int active, int recover) {
            super(boss, id, windup, active, recover);
        }

        void say(net.minecraft.sounds.SoundEvent s, float v, float p) {
            boss.say(s, v, p);
        }

        void shake(boolean big) {
            boss.shake(big);
        }

        void burst(ParticleOptions o, Vec3 at, int n, double spread, double speed) {
            boss.burst(o, at, n, spread, speed);
        }

        Vec3 position() {
            return boss.position();
        }

        Vec3 forward() {
            return boss.forward();
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected void customServerAiStep() {
        if (home == null) home = blockPosition();
        if (arena == null) arena = new ArenaControl(level(), home);
        if (challengers().isEmpty()) {
            if (++alone > 200 && altar && !dying()) {            // everyone died or left: back to sleep, ready to be woken again
                closeUp();
                discard();
                return;
            }
        } else alone = 0;
        super.customServerAiStep();
    }

    @Override
    public List<LivingEntity> challengers() {
        Vec3 c = centre();
        List<LivingEntity> all = new ArrayList<>();
        for (Player p : level().players()) if (p.isAlive() && !p.isSpectator() && p.position().distanceToSqr(c) < (REACH + 6) * (REACH + 6)) all.add(p);
        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && !target.isRemoved() && !all.contains(target)) all.add(target);
        return all;
    }

    @Override
    protected void beaten() {
        startMove(death);
    }

    /** Opens the gate, lights the lamps and puts the altar back. */
    private void closeUp() {
        arena().gate(true);
        arena().lamps(true);
        if (altar && home != null) {
            level().setBlockAndUpdate(home, ForlornFossil.WINDING_ALTAR.get().defaultBlockState());
            if (!dying()) level().addFreshEntity(new ItemEntity(level(), home.getX() + 0.5, home.getY() + 1.2, home.getZ() + 0.5, new ItemStack(ForlornFossil.WINDING_KEY.get())));
        }
    }

    public ArenaControl arena() {
        if (home == null) home = blockPosition();
        if (arena == null) arena = new ArenaControl(level(), home);
        return arena;
    }

    public Vec3 centre() {
        return home == null ? position() : Vec3.atBottomCenterOf(home);
    }

    public boolean isWheel() {
        return phaseIndex() == 1;
    }

    /** Client: the mask is there until the first phase is over (it falls off in the "curl" that follows). */
    public boolean hasMask() {
        return phaseIndex() == 0;
    }

    void stopRolling() {
        noPhysics = false;
        setNoGravity(false);
        setDeltaMovement(Vec3.ZERO);
    }

    // ------------------------------------------------------------------ shared pieces of moves

    static ParticleOptions dust() {
        return new BlockParticleOption(ParticleTypes.BLOCK, ForlornFossil.BONE_DUST.get().defaultBlockState());
    }

    static ParticleOptions bone() {
        return new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.BONE_BLOCK.defaultBlockState());
    }

    void roar() {
        say(SoundEvents.RAVAGER_ROAR, 3F, 0.55F);
        say(SoundEvents.WITHER_SKELETON_AMBIENT, 3F, 0.4F);
        shake(true);
    }

    /** A heavy landing: hurts whoever is close and on the ground. */
    void slam(double radius, float damage) {
        say(SoundEvents.GENERIC_EXPLODE, 1.2F, 0.6F);
        burst(dust(), position().add(0, 0.2, 0), 80, 2, 0.2);
        shake(true);
        if (radius <= 0) return;
        for (LivingEntity e : challengers()) {
            double d = e.position().subtract(position()).horizontalDistance();
            if (d < radius && Math.abs(e.getY() - getY()) < 2.5) strike(e, damage, away(e, 0.8, 0.45));
        }
    }

    Vec3 away(Entity e, double flat, double up) {
        Vec3 v = e.position().subtract(position()).multiply(1, 0, 1);
        return (v.lengthSqr() < 0.01 ? forward() : v.normalize()).scale(flat).add(0, up, 0);
    }

    int minionsNear() {
        return level().getEntitiesOfClass(Mob.class, AABB.ofSize(centre(), 60, 30, 60), m -> m.isAlive() && m.getType().is(ForlornFossil.MINIONS)).size();
    }

    /** Calls up this many of #forlornfossil:fossil_minions from the dust, up to a limit. */
    void minions(int count) {
        if (!(level() instanceof ServerLevel server)) return;
        List<Holder<EntityType<?>>> kinds = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(ForlornFossil.MINIONS).forEach(kinds::add);
        if (kinds.isEmpty()) return;
        count = Math.min(count, 8 - minionsNear());
        for (int i = 0; i < count; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = 5 + random.nextDouble() * 6;
            Vec3 at = centre().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            Entity e = kinds.get(random.nextInt(kinds.size())).value().create(server);
            if (e == null) continue;
            e.moveTo(at.x, at.y, at.z, random.nextFloat() * 360, 0);
            if (!server.noCollision(e)) continue;
            if (e instanceof Mob mob) {
                mob.finalizeSpawn(server, server.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                mob.setTarget(nearest());
            }
            server.addFreshEntity(e);
            burst(dust(), at.add(0, 0.2, 0), 25, 0.4, 0.1);
        }
        say(SoundEvents.SAND_BREAK, 2F, 0.6F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) tag.put("Home", NbtUtils.writeBlockPos(home));
        tag.putBoolean("Altar", altar);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        altar = tag.getBoolean("Altar");
        stopRolling();
    }
}
