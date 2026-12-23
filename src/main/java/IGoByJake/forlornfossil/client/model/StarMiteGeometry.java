package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class StarMiteGeometry {
    private StarMiteGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        p_body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 11).addBox(1.0F, -1.0F, -8.0F, 3.0F, 2.0F, 5.0F)
                .texOffs(16, 11).addBox(-4.0F, -1.0F, -8.0F, 3.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 1.0F, -4.0F));
        PartDefinition p_tail0 = p_body.addOrReplaceChild("tail0", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 2.0F));
        PartDefinition p_tail1 = p_tail0.addOrReplaceChild("tail1", CubeListBuilder.create()
                .texOffs(32, 11).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 4.0F));
        p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(46, 11).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F)
                .texOffs(56, 0).addBox(-1.0F, -3.0F, 4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 4.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
