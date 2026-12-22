package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** A brass gauge over the hotbar while riding: glows once you are fast enough to crack bone. */
public final class SpeedGauge implements IGuiOverlay {
    private static final int WIDTH = 82;
    private float shown;

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !(mc.player.getVehicle() instanceof GearTopEntity top)) {
            shown = 0;
            return;
        }
        shown = Mth.lerp(0.2F, shown, (float) (top.shownSpeed() / 1.2));
        int x = width / 2 - WIDTH / 2, y = height - 58, fill = (int) (Mth.clamp(shown, 0, 1) * (WIDTH - 4));
        int mark = (int) (GearTopEntity.RAM_SPEED / 1.2 * (WIDTH - 4));
        boolean fast = top.shownSpeed() >= GearTopEntity.RAM_SPEED;
        g.fill(x, y, x + WIDTH, y + 7, 0xFF3A2016);
        g.fill(x + 1, y + 1, x + WIDTH - 1, y + 6, 0xFFB87E31);
        g.fill(x + 2, y + 2, x + WIDTH - 2, y + 5, 0xFF181120);
        g.fillGradient(x + 2, y + 2, x + 2 + fill, y + 5, fast ? 0xFFFFDC8C : 0xFFA99379, fast ? 0xFFE0701D : 0xFF6F5A58);
        g.fill(x + 2 + mark, y - 1, x + 3 + mark, y + 8, 0xFFFDEBAA);
    }
}
