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
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(48, 0).addBox(-1.5F, -3.5F, -1.5F, 3.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 18.2F, 0.0F));
        p_body.addOrReplaceChild("mt_turn", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_leg0 = p_body.addOrReplaceChild("leg0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_thigh0 = p_leg0.addOrReplaceChild("thigh0", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-1.5F, -1.0F, -6.0F, 3.0F, 2.0F, 7.0F)
                .texOffs(54, 28).addBox(-0.5F, -2.0F, -5.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, -0.5236F, 0.0F, 0.0F));
        p_thigh0.addOrReplaceChild("shin0", CubeListBuilder.create()
                .texOffs(40, 19).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 7.0F)
                .texOffs(0, 46).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 1.78F, 0.0F, 0.0F));
        PartDefinition p_leg1 = p_body.addOrReplaceChild("leg1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.257F, 0.0F));
        PartDefinition p_thigh1 = p_leg1.addOrReplaceChild("thigh1", CubeListBuilder.create()
                .texOffs(20, 10).addBox(-1.5F, -1.0F, -6.0F, 3.0F, 2.0F, 7.0F)
                .texOffs(18, 37).addBox(-0.5F, -2.0F, -5.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, -0.5236F, 0.0F, 0.0F));
        p_thigh1.addOrReplaceChild("shin1", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 7.0F)
                .texOffs(8, 46).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 1.78F, 0.0F, 0.0F));
        PartDefinition p_leg2 = p_body.addOrReplaceChild("leg2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.513F, 0.0F));
        PartDefinition p_thigh2 = p_leg2.addOrReplaceChild("thigh2", CubeListBuilder.create()
                .texOffs(40, 10).addBox(-1.5F, -1.0F, -6.0F, 3.0F, 2.0F, 7.0F)
                .texOffs(28, 37).addBox(-0.5F, -2.0F, -5.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, -0.5236F, 0.0F, 0.0F));
        p_thigh2.addOrReplaceChild("shin2", CubeListBuilder.create()
                .texOffs(18, 28).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 7.0F)
                .texOffs(16, 46).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 1.78F, 0.0F, 0.0F));
        PartDefinition p_leg3 = p_body.addOrReplaceChild("leg3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.77F, 0.0F));
        PartDefinition p_thigh3 = p_leg3.addOrReplaceChild("thigh3", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-1.5F, -1.0F, -6.0F, 3.0F, 2.0F, 7.0F)
                .texOffs(38, 37).addBox(-0.5F, -2.0F, -5.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, -0.5236F, 0.0F, 0.0F));
        p_thigh3.addOrReplaceChild("shin3", CubeListBuilder.create()
                .texOffs(36, 28).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 7.0F)
                .texOffs(24, 46).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 1.78F, 0.0F, 0.0F));
        PartDefinition p_leg4 = p_body.addOrReplaceChild("leg4", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.027F, 0.0F));
        PartDefinition p_thigh4 = p_leg4.addOrReplaceChild("thigh4", CubeListBuilder.create()
                .texOffs(20, 19).addBox(-1.5F, -1.0F, -6.0F, 3.0F, 2.0F, 7.0F)
                .texOffs(48, 37).addBox(-0.5F, -2.0F, -5.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, -0.5236F, 0.0F, 0.0F));
        p_thigh4.addOrReplaceChild("shin4", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 7.0F)
                .texOffs(32, 46).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 1.78F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
