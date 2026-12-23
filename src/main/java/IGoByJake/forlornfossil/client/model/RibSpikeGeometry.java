package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class RibSpikeGeometry {
    private RibSpikeGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_rib = root.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 14.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 25.0F, 3.0F, 0.3491F, 0.0F, 0.0F));
        PartDefinition p_rb_mid = p_rib.addOrReplaceChild("rb_mid", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 13.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        p_rb_mid.addOrReplaceChild("rb_top", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.4538F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
