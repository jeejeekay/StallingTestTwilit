package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class CairnlingGeometry {
    private CairnlingGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -4.0F, -8.0F, 7.0F, 7.0F, 16.0F)
                .texOffs(82, 0).addBox(-4.5F, -5.0F, -9.0F, 9.0F, 9.0F, 7.0F)
                .texOffs(106, 35).addBox(-4.0F, -1.0F, -1.0F, 8.0F, 3.0F, 1.0F)
                .texOffs(0, 42).addBox(-4.0F, -1.0F, 1.6F, 8.0F, 3.0F, 1.0F)
                .texOffs(18, 42).addBox(-4.0F, -1.0F, 4.2F, 8.0F, 3.0F, 1.0F), PartPose.offset(0.0F, 13.0F, 1.0F));
        p_body.addOrReplaceChild("back", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 1.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3.5F, -4.0F, -5.0F, 7.0F, 6.0F, 6.0F)
                .texOffs(86, 23).addBox(-2.0F, -1.5F, -10.0F, 4.0F, 3.0F, 5.0F)
                .texOffs(40, 42).addBox(1.2F, -2.5F, -5.4F, 2.0F, 1.0F, 1.0F)
                .texOffs(124, 35).addBox(1.0F, 1.0F, -9.4F, 1.0F, 3.0F, 1.0F)
                .texOffs(46, 42).addBox(-3.2F, -2.5F, -5.4F, 2.0F, 1.0F, 1.0F)
                .texOffs(36, 42).addBox(-2.0F, 1.0F, -9.4F, 1.0F, 3.0F, 1.0F), PartPose.offset(0.0F, -3.0F, -9.0F));
        p_head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(88, 35).addBox(-1.4F, -1.4F, -1.4F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -9.6F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(122, 23).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.4F, -4.0F, -1.0F, -0.384F, 0.0F, 0.2793F));
        p_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(100, 35).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.4F, -4.0F, -1.0F, -0.384F, 0.0F, -0.2793F));
        p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(104, 23).addBox(-1.5F, 0.0F, -5.0F, 3.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 1.5F, -4.0F, 0.1745F, 0.0F, 0.0F));
        PartDefinition p_leg_fl = p_body.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(2.8F, 1.0F, -6.0F));
        p_leg_fl.addOrReplaceChild("low_fl", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(32, 35).addBox(-1.5F, 3.5F, -2.5F, 3.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 5.5F, 0.0F));
        PartDefinition p_leg_hl = p_body.addOrReplaceChild("leg_hl", CubeListBuilder.create()
                .texOffs(50, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(2.8F, 1.0F, 6.0F));
        p_leg_hl.addOrReplaceChild("low_hl", CubeListBuilder.create()
                .texOffs(8, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(46, 35).addBox(-1.5F, 3.5F, -2.5F, 3.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 5.5F, 0.0F));
        PartDefinition p_leg_fr = p_body.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(62, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(-2.8F, 1.0F, -6.0F));
        p_leg_fr.addOrReplaceChild("low_fr", CubeListBuilder.create()
                .texOffs(16, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(60, 35).addBox(-1.5F, 3.5F, -2.5F, 3.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 5.5F, 0.0F));
        PartDefinition p_leg_hr = p_body.addOrReplaceChild("leg_hr", CubeListBuilder.create()
                .texOffs(74, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(-2.8F, 1.0F, 6.0F));
        p_leg_hr.addOrReplaceChild("low_hr", CubeListBuilder.create()
                .texOffs(24, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(74, 35).addBox(-1.5F, 3.5F, -2.5F, 3.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 5.5F, 0.0F));
        p_body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(26, 23).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 8.0F, -0.5934F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
