package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** What each player can choose for themselves: which picture warns them. /forlornwarning cross, ring or fangs changes it at once. */
@Mod.EventBusSubscriber(modid = ForlornFossil.MODID, value = Dist.CLIENT)
public final class ClientOptions {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.ConfigValue<String> STYLE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        STYLE = b.comment("The picture that grows where a blow is about to land: " + String.join(", ", Warning.STYLES)).defineInList("warning", Warning.STYLES[0], List.of(Warning.STYLES));
        SPEC = b.build();
    }

    private ClientOptions() {
    }

    static String style() {
        return SPEC.isLoaded() ? STYLE.get() : Warning.STYLES[0];
    }

    public static void choose(String style) {
        STYLE.set(style);
        STYLE.save();
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        var root = Commands.literal("forlornwarning");
        for (String s : Warning.STYLES) root.then(Commands.literal(s).executes(c -> {
            choose(s);
            c.getSource().sendSuccess(() -> Component.translatable("command.forlornfossil.warning", s), false);
            return 1;
        }));
        event.getDispatcher().register(root);
    }
}
