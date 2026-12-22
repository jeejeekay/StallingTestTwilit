package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class StarSpikeGeometry {
    private StarSpikeGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_cluster = root.addOrReplaceChild("cluster", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_spike0 = p_cluster.addOrReplaceChild("spike0", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, 0.0F));
        p_spike0.addOrReplaceChild("spike0_p", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -20.0F, -3.5F, 7.0F, 21.0F, 7.0F)
                .texOffs(36, 28).addBox(-2.5F, -25.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_spike1 = p_cluster.addOrReplaceChild("spike1", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 1.0F, 2.0F, 0.1396F, 0.0F, -0.3491F));
        p_spike1.addOrReplaceChild("spike1_p", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 14.0F, 5.0F)
                .texOffs(0, 47).addBox(-1.5F, -16.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_spike2 = p_cluster.addOrReplaceChild("spike2", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, 1.0F, 1.0F, 0.1047F, 0.0F, 0.384F));
        p_spike2.addOrReplaceChild("spike2_p", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-2.5F, -14.0F, -2.5F, 5.0F, 15.0F, 5.0F)
                .texOffs(12, 47).addBox(-1.5F, -17.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_spike3 = p_cluster.addOrReplaceChild("spike3", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, 1.0F, -4.0F, 0.4189F, 0.0F, 0.06981F));
        p_spike3.addOrReplaceChild("spike3_p", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(56, 28).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_spike4 = p_cluster.addOrReplaceChild("spike4", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 1.0F, 5.0F, -0.4189F, 0.0F, -0.08727F));
        p_spike4.addOrReplaceChild("spike4_p", CubeListBuilder.create()
                .texOffs(20, 28).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(24, 47).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
