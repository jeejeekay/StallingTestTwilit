package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class ShardlingGeometry {
    private ShardlingGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 5.0F, 8.0F)
                .texOffs(16, 13).addBox(-0.5F, -5.0F, -3.0F, 1.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 12.67F, 1.0F));
        PartDefinition p_leg_l = p_body.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.0F, -1.0F, -1.5F, 2.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(3.0F, 0.0F, 1.0F, -0.4363F, 0.0F, 0.0F));
        PartDefinition p_shin_l = p_leg_l.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.8727F, 0.0F, 0.0F));
        p_shin_l.addOrReplaceChild("foot_l", CubeListBuilder.create()
                .texOffs(30, 13).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 6.4F, 0.0F, -0.4363F, 0.0F, 0.0F));
        p_body.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(3.0F, 1.0F, -3.0F, -0.6981F, 0.0F, 0.0F));
        p_body.addOrReplaceChild("rib_l0", CubeListBuilder.create()
                .texOffs(78, 13).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 1.0F, -2.0F, 0.0F, 0.0F, -0.3142F));
        p_body.addOrReplaceChild("rib_l1", CubeListBuilder.create()
                .texOffs(82, 13).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 1.0F, 1.0F, 0.0F, 0.0F, -0.3142F));
        PartDefinition p_leg_r = p_body.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-1.0F, -1.0F, -1.5F, 2.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, 1.0F, -0.4363F, 0.0F, 0.0F));
        PartDefinition p_shin_r = p_leg_r.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.8727F, 0.0F, 0.0F));
        p_shin_r.addOrReplaceChild("foot_r", CubeListBuilder.create()
                .texOffs(46, 13).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 6.4F, 0.0F, -0.4363F, 0.0F, 0.0F));
        p_body.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(124, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, 1.0F, -3.0F, -0.6981F, 0.0F, 0.0F));
        p_body.addOrReplaceChild("rib_r0", CubeListBuilder.create()
                .texOffs(86, 13).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 1.0F, -2.0F, 0.0F, 0.0F, 0.3142F));
        p_body.addOrReplaceChild("rib_r1", CubeListBuilder.create()
                .texOffs(90, 13).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.3142F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 4.0F, 6.0F), PartPose.offset(0.0F, -2.0F, -4.0F));
        PartDefinition p_face = p_head.addOrReplaceChild("face", CubeListBuilder.create()
                .texOffs(94, 13).addBox(-5.0F, -4.0F, -0.4F, 10.0F, 3.0F, 1.0F)
                .texOffs(116, 13).addBox(-3.0F, -2.5F, -0.9F, 1.0F, 1.0F, 1.0F)
                .texOffs(120, 13).addBox(2.0F, -2.5F, -0.9F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.5F, -5.5F, -0.1745F, 0.0F, 0.0F));
        p_face.addOrReplaceChild("face_plate", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-3.5F, -3.5F, -0.5F, 7.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(62, 13).addBox(-1.5F, 0.0F, -5.0F, 3.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 0.0F, 0.0F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 4.0F, -0.1396F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.1047F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
