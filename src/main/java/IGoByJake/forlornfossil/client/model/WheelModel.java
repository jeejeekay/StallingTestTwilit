package IGoByJake.forlornfossil.client.model;

import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The fossil curled up round its heart. Rolls by how far it has really travelled. */
public class WheelModel extends HierarchicalModel<FossilBoss> {
    private static final float RADIUS = 44 / 16F;
    private final ModelPart root, wheel, hub;

    public WheelModel(ModelPart root) {
        this.root = root;
        wheel = root.getChild("wheel");
        hub = wheel.getChild("hub");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(FossilBoss e, float swing, float amount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float partial = age - e.tickCount, p = e.stageProgress(partial);
        BossMove.Stage stage = e.stage();
        wheel.xRot = roll(e, partial);
        float lean = Mth.clamp(e.turnRate(partial) * 0.05F, -0.4F, 0.4F);      // banks into its curves like a coin
        wheel.zRot -= lean;
        wheel.x += Mth.sin(lean) * 40;
        hub.xRot = -wheel.xRot + age * 0.12F;                      // the heart keeps its own time
        if (e.doing("curl") && stage == BossMove.Stage.ACTIVE) {
            wheel.xRot += (1 - p) * (1 - p) * 7;
        } else if (e.doing("topple")) {
            float down = stage == BossMove.Stage.WINDUP ? p * p : stage == BossMove.Stage.ACTIVE ? 1 : 1 - FossilModel.ease(p);
            wheel.x = 0;
            wheel.zRot = down * 1.42F;
            wheel.y += down * 32;
            if (stage == BossMove.Stage.ACTIVE) wheel.zRot += Mth.sin(p * 40) * 0.12F * (1 - p) * (1 - p);
        } else if (stage == BossMove.Stage.RECOVER && (e.doing("cross") || e.doing("roll"))) {
            wheel.zRot = Mth.sin(p * 18) * 0.35F * (1 - p);
        } else if (stage == BossMove.Stage.WINDUP && (e.doing("cross") || e.doing("roll"))) {
            wheel.xRot += p * p * 14;                              // spins on the spot, throwing dust
            wheel.y += Mth.sin(age * 2) * p;
        }
    }

    private static float roll(FossilBoss e, float partial) {
        if (e.rolledAt != e.tickCount) {
            Vec3 went = e.position().subtract(e.xo, e.yo, e.zo);
            e.rolledO = e.rolled;
            e.rolled += (float) went.dot(e.forward()) / RADIUS;
            e.rolledAt = e.tickCount;
        }
        return Mth.lerp(partial, e.rolledO, e.rolled);
    }
}
