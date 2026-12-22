package IGoByJake.forlornfossil.world;

import IGoByJake.forlornfossil.block.WindingAltarBlock;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** For building and testing: /forlornfossil arena [smeltcoil | cratersting | cairnfang] | wake | phase 1-3. Operators only. */
public final class ArenaCommand {
    private ArenaCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("forlornfossil").requires(s -> s.hasPermission(2))
                .then(Commands.literal("arena").executes(c -> {
                    BlockPos at = BlockPos.containing(c.getSource().getPosition());
                    int n = ArenaPlan.build(c.getSource().getLevel(), at, null);
                    c.getSource().sendSuccess(() -> Component.translatable("command.forlornfossil.arena", n), true);
                    return n;
                }).then(Commands.literal("smeltcoil").executes(c -> {
                    BlockPos at = BlockPos.containing(c.getSource().getPosition());
                    int n = CrustPlan.build(c.getSource().getLevel(), at);
                    c.getSource().sendSuccess(() -> Component.translatable("command.forlornfossil.arena_smeltcoil", n), true);
                    return n;
                })).then(Commands.literal("cratersting").executes(c -> {
                    BlockPos at = BlockPos.containing(c.getSource().getPosition());
                    int n = CraterPlan.build(c.getSource().getLevel(), at);
                    c.getSource().sendSuccess(() -> Component.translatable("command.forlornfossil.arena_cratersting", n), true);
                    return n;
                })).then(Commands.literal("cairnfang").executes(c -> {
                    BlockPos at = BlockPos.containing(c.getSource().getPosition());
                    int n = DenPlan.build(c.getSource().getLevel(), at);
                    c.getSource().sendSuccess(() -> Component.translatable("command.forlornfossil.arena_cairnfang", n), true);
                    return n;
                })))
                .then(Commands.literal("wake").executes(c -> {
                    WindingAltarBlock.wind(c.getSource().getLevel(), BlockPos.containing(c.getSource().getPosition()));
                    return 1;
                }))
                .then(Commands.literal("phase").then(Commands.argument("number", IntegerArgumentType.integer(1, 3)).executes(c -> {
                    List<PhasedBoss> all = c.getSource().getLevel().getEntitiesOfClass(PhasedBoss.class, AABB.ofSize(c.getSource().getPosition(), 80, 60, 80));
                    all.forEach(b -> b.setPhase(IntegerArgumentType.getInteger(c, "number") - 1));
                    return all.size();
                }))));
    }
}
