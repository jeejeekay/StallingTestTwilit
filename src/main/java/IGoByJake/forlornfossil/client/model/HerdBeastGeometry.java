package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class HerdBeastGeometry {
    private HerdBeastGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -6.0F, -12.0F, 6.0F, 6.0F, 26.0F), PartPose.offset(0.0F, 4.0F, 2.0F));
        PartDefinition p_hb_rib_l0 = p_body.addOrReplaceChild("hb_rib_l0", CubeListBuilder.create()
                .texOffs(160, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -4.0F, -9.0F, 0.0F, 0.0F, -0.9076F));
        p_hb_rib_l0.addOrReplaceChild("hb_rib_low_l0", CubeListBuilder.create()
                .texOffs(240, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_hb_rib_l1 = p_body.addOrReplaceChild("hb_rib_l1", CubeListBuilder.create()
                .texOffs(170, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -4.0F, -3.0F, 0.0F, 0.0F, -0.9076F));
        p_hb_rib_l1.addOrReplaceChild("hb_rib_low_l1", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_hb_rib_l2 = p_body.addOrReplaceChild("hb_rib_l2", CubeListBuilder.create()
                .texOffs(180, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -4.0F, 3.0F, 0.0F, 0.0F, -0.9076F));
        p_hb_rib_l2.addOrReplaceChild("hb_rib_low_l2", CubeListBuilder.create()
                .texOffs(10, 48).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_hb_rib_l3 = p_body.addOrReplaceChild("hb_rib_l3", CubeListBuilder.create()
                .texOffs(190, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -4.0F, 9.0F, 0.0F, 0.0F, -0.9076F));
        p_hb_rib_l3.addOrReplaceChild("hb_rib_low_l3", CubeListBuilder.create()
                .texOffs(20, 48).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_leg_fl = p_body.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(32, 32).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F), PartPose.offset(6.0F, 0.0F, -9.0F));
        p_leg_fl.addOrReplaceChild("low_fl", CubeListBuilder.create()
                .texOffs(104, 32).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 9.0F, 4.0F)
                .texOffs(70, 48).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition p_leg_hl = p_body.addOrReplaceChild("leg_hl", CubeListBuilder.create()
                .texOffs(50, 32).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F), PartPose.offset(6.0F, 0.0F, 10.0F));
        p_leg_hl.addOrReplaceChild("low_hl", CubeListBuilder.create()
                .texOffs(118, 32).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 9.0F, 4.0F)
                .texOffs(94, 48).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition p_hb_rib_r0 = p_body.addOrReplaceChild("hb_rib_r0", CubeListBuilder.create()
                .texOffs(200, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -4.0F, -9.0F, 0.0F, 0.0F, 0.9076F));
        p_hb_rib_r0.addOrReplaceChild("hb_rib_low_r0", CubeListBuilder.create()
                .texOffs(30, 48).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, -1.082F));
        PartDefinition p_hb_rib_r1 = p_body.addOrReplaceChild("hb_rib_r1", CubeListBuilder.create()
                .texOffs(210, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -4.0F, -3.0F, 0.0F, 0.0F, 0.9076F));
        p_hb_rib_r1.addOrReplaceChild("hb_rib_low_r1", CubeListBuilder.create()
                .texOffs(40, 48).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, -1.082F));
        PartDefinition p_hb_rib_r2 = p_body.addOrReplaceChild("hb_rib_r2", CubeListBuilder.create()
                .texOffs(220, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -4.0F, 3.0F, 0.0F, 0.0F, 0.9076F));
        p_hb_rib_r2.addOrReplaceChild("hb_rib_low_r2", CubeListBuilder.create()
                .texOffs(50, 48).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, -1.082F));
        PartDefinition p_hb_rib_r3 = p_body.addOrReplaceChild("hb_rib_r3", CubeListBuilder.create()
                .texOffs(230, 32).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -4.0F, 9.0F, 0.0F, 0.0F, 0.9076F));
        p_hb_rib_r3.addOrReplaceChild("hb_rib_low_r3", CubeListBuilder.create()
                .texOffs(60, 48).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, -1.082F));
        PartDefinition p_leg_fr = p_body.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(68, 32).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F), PartPose.offset(-6.0F, 0.0F, -9.0F));
        p_leg_fr.addOrReplaceChild("low_fr", CubeListBuilder.create()
                .texOffs(132, 32).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 9.0F, 4.0F)
                .texOffs(118, 48).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition p_leg_hr = p_body.addOrReplaceChild("leg_hr", CubeListBuilder.create()
                .texOffs(86, 32).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F), PartPose.offset(-6.0F, 0.0F, 10.0F));
        p_leg_hr.addOrReplaceChild("low_hr", CubeListBuilder.create()
                .texOffs(146, 32).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 9.0F, 4.0F)
                .texOffs(142, 48).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 9.0F, 12.0F)
                .texOffs(178, 48).addBox(3.5F, -3.0F, -9.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(188, 48).addBox(-5.5F, -3.0F, -9.0F, 2.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -13.0F, 0.2094F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hb_snout", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-4.5F, -3.0F, -4.5F, 9.0F, 7.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_hb_frill = p_head.addOrReplaceChild("hb_frill", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-11.0F, -13.0F, -1.5F, 22.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, -0.5934F, 0.0F, 0.0F));
        p_hb_frill.addOrReplaceChild("hb_frill_top", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-6.0F, -6.0F, -2.0F, 12.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hb_horn_l", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-1.5F, -14.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(4.0F, -4.0F, -6.0F, 1.012F, -0.1396F, 0.0F));
        p_head.addOrReplaceChild("hb_horn_r", CubeListBuilder.create()
                .texOffs(156, 0).addBox(-1.5F, -14.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(-4.0F, -4.0F, -6.0F, 1.012F, 0.1396F, 0.0F));
        p_head.addOrReplaceChild("hb_nose", CubeListBuilder.create()
                .texOffs(166, 48).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -12.0F, 0.5236F, 0.7854F, 0.0F));
        p_body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 14.0F, -0.2443F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
