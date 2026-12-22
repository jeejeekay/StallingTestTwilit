package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class StoneToothGeometry {
    private StoneToothGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_blade = root.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -22.0F, -1.5F, 6.0F, 24.0F, 3.0F)
                .texOffs(18, 0).addBox(-1.0F, -20.0F, -2.2F, 2.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_blade.addOrReplaceChild("st_tip", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-2.1F, -2.1F, -1.4F, 4.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -22.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_blade.addOrReplaceChild("st_side0", CubeListBuilder.create()
                .texOffs(30, 0).addBox(-1.5F, -10.0F, -1.0F, 3.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, 0.0F, 1.0F, 0.1396F, 0.0F, -0.3491F));
        p_blade.addOrReplaceChild("st_side1", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.5F, -8.0F, -1.0F, 3.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(4.0F, 0.0F, 1.0F, 0.1396F, 0.0F, 0.4189F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
