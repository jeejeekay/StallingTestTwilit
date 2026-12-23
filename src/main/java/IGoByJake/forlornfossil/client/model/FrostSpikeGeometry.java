package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class FrostSpikeGeometry {
    private FrostSpikeGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_blade = root.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -13.0F, -3.0F, 6.0F, 15.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, -0.2094F, 0.0F, 0.0F));
        PartDefinition p_fs_mid = p_blade.addOrReplaceChild("fs_mid", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.1047F, 0.7854F, 0.0F));
        p_fs_mid.addOrReplaceChild("fs_tip", CubeListBuilder.create()
                .texOffs(12, 21).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offset(0.0F, -9.0F, 0.0F));
        p_blade.addOrReplaceChild("fs_s0", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(-4.0F, 0.0F, 1.0F, 0.1396F, 0.0F, -0.4189F));
        p_blade.addOrReplaceChild("fs_s1", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(4.0F, 0.0F, 1.0F, 0.1396F, 0.6981F, 0.4887F));
        p_blade.addOrReplaceChild("fs_s2", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.1396F, 1.396F, 0.1745F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
