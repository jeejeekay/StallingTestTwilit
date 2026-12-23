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
                .texOffs(0, 0).addBox(-3.5F, -18.0F, -3.5F, 7.0F, 19.0F, 7.0F)
                .texOffs(0, 26).addBox(-2.5F, -23.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_spike1 = p_cluster.addOrReplaceChild("spike1", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 1.0F, 2.0F, 0.1396F, 0.0F, -0.3491F));
        p_spike1.addOrReplaceChild("spike1_p", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-2.5F, -11.0F, -2.5F, 5.0F, 12.0F, 5.0F)
                .texOffs(48, 0).addBox(-1.5F, -14.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
