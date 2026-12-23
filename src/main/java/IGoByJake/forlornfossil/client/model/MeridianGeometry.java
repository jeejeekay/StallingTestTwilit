package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class MeridianGeometry {
    private MeridianGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -5.0F, -37.0F, 12.0F, 10.0F, 40.0F)
                .texOffs(64, 50).addBox(-2.0F, 5.0F, -34.0F, 4.0F, 1.0F, 30.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_thorax.addOrReplaceChild("tx_o", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-5.4F, -5.4F, -35.0F, 11.0F, 11.0F, 37.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_plate_thorax = root.addOrReplaceChild("plate_thorax", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate_thorax.addOrReplaceChild("pt_0", CubeListBuilder.create()
                .texOffs(126, 125).addBox(-7.0F, -2.0F, -9.0F, 14.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -5.2F, -5.0F, -0.2094F, 0.0F, 0.0F));
        p_plate_thorax.addOrReplaceChild("pt_1", CubeListBuilder.create()
                .texOffs(174, 125).addBox(-6.6F, -2.0F, -9.0F, 13.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -5.2F, -14.0F, -0.2094F, 0.0F, 0.0F));
        p_plate_thorax.addOrReplaceChild("pt_2", CubeListBuilder.create()
                .texOffs(220, 125).addBox(-6.2F, -2.0F, -9.0F, 12.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -5.2F, -23.0F, -0.2094F, 0.0F, 0.0F));
        p_plate_thorax.addOrReplaceChild("pt_3", CubeListBuilder.create()
                .texOffs(264, 125).addBox(-5.8F, -2.0F, -9.0F, 11.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -5.2F, -32.0F, -0.2094F, 0.0F, 0.0F));
        p_plate_thorax.addOrReplaceChild("pt_sl", CubeListBuilder.create()
                .texOffs(280, 0).addBox(-1.0F, -4.0F, -16.0F, 2.0F, 9.0F, 30.0F), PartPose.offsetAndRotation(6.4F, -1.0F, -18.0F, 0.0F, 0.08727F, -0.1396F));
        p_plate_thorax.addOrReplaceChild("pt_sr", CubeListBuilder.create()
                .texOffs(344, 0).addBox(-1.0F, -4.0F, -16.0F, 2.0F, 9.0F, 30.0F), PartPose.offsetAndRotation(-6.4F, -1.0F, -18.0F, 0.0F, -0.08727F, 0.1396F));
        PartDefinition p_ring = root.addOrReplaceChild("ring", CubeListBuilder.create()
                .texOffs(132, 50).addBox(-8.5F, -8.5F, -13.0F, 17.0F, 17.0F, 14.0F)
                .texOffs(430, 125).addBox(-6.0F, 8.0F, -11.0F, 12.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ring.addOrReplaceChild("rg", CubeListBuilder.create()
                .texOffs(194, 50).addBox(-8.5F, -8.5F, -12.85F, 17.0F, 17.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ring_tip = root.addOrReplaceChild("ring_tip", CubeListBuilder.create()
                .texOffs(366, 50).addBox(-7.0F, -7.0F, -11.0F, 14.0F, 14.0F, 12.0F)
                .texOffs(468, 109).addBox(-1.5F, -1.5F, -20.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ring_tip.addOrReplaceChild("rt", CubeListBuilder.create()
                .texOffs(418, 50).addBox(-7.0F, -7.0F, -10.85F, 14.0F, 14.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_ring_tip.addOrReplaceChild("rt_t", CubeListBuilder.create()
                .texOffs(0, 109).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate_ring = root.addOrReplaceChild("plate_ring", CubeListBuilder.create()
                .texOffs(92, 109).addBox(-11.0F, -11.0F, -13.0F, 22.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_pr_l = p_plate_ring.addOrReplaceChild("pr_l", CubeListBuilder.create()
                .texOffs(160, 109).addBox(-2.0F, -1.4F, -6.0F, 14.0F, 3.0F, 12.0F), PartPose.offsetAndRotation(9.5F, -9.0F, -7.0F, 0.0F, 0.0F, 0.5585F));
        p_pr_l.addOrReplaceChild("pr_bl", CubeListBuilder.create()
                .texOffs(264, 109).addBox(-1.0F, -1.4F, -6.0F, 9.0F, 3.0F, 12.0F), PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.733F));
        PartDefinition p_pr_r = p_plate_ring.addOrReplaceChild("pr_r", CubeListBuilder.create()
                .texOffs(212, 109).addBox(-12.0F, -1.4F, -6.0F, 14.0F, 3.0F, 12.0F), PartPose.offsetAndRotation(-9.5F, -9.0F, -7.0F, 0.0F, 0.0F, -0.5585F));
        p_pr_r.addOrReplaceChild("pr_br", CubeListBuilder.create()
                .texOffs(306, 109).addBox(-8.0F, -1.4F, -6.0F, 9.0F, 3.0F, 12.0F), PartPose.offsetAndRotation(-11.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.733F));
        PartDefinition p_plate_tip = root.addOrReplaceChild("plate_tip", CubeListBuilder.create()
                .texOffs(0, 125).addBox(-8.0F, -9.0F, -11.0F, 16.0F, 3.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate_tip.addOrReplaceChild("pq_t", CubeListBuilder.create()
                .texOffs(390, 125).addBox(-5.0F, -1.0F, -9.0F, 10.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -10.0F, 0.4189F, 0.0F, 0.0F));
        p_plate_tip.addOrReplaceChild("pq_l", CubeListBuilder.create()
                .texOffs(306, 125).addBox(-2.0F, -1.2F, -5.0F, 11.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(7.5F, -7.0F, -5.0F, 0.0F, 0.0F, 0.6632F));
        p_plate_tip.addOrReplaceChild("pq_r", CubeListBuilder.create()
                .texOffs(348, 125).addBox(-9.0F, -1.2F, -5.0F, 11.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-7.5F, -7.0F, -5.0F, 0.0F, 0.0F, -0.6632F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(32, 109).addBox(-2.5F, -2.5F, -9.0F, 5.0F, 5.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(288, 84).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 9.0F, 9.0F)
                .texOffs(64, 139).addBox(-3.0F, -5.6F, -4.0F, 6.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_chin", CubeListBuilder.create()
                .texOffs(54, 125).addBox(-3.4F, -3.4F, -3.0F, 7.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -2.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hd_brow", CubeListBuilder.create()
                .texOffs(138, 139).addBox(-2.0F, -3.0F, -1.0F, 4.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -5.0F, 0.5236F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_eyel", CubeListBuilder.create()
                .texOffs(348, 109).addBox(-3.5F, -4.0F, -4.5F, 7.0F, 7.0F, 8.0F)
                .texOffs(0, 139).addBox(-4.0F, -4.8F, -4.0F, 8.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(6.0F, -2.5F, -1.0F, 0.0F, -0.2793F, 0.4887F));
        p_head.addOrReplaceChild("hd_eyer", CubeListBuilder.create()
                .texOffs(378, 109).addBox(-3.5F, -4.0F, -4.5F, 7.0F, 7.0F, 8.0F)
                .texOffs(32, 139).addBox(-4.0F, -4.8F, -4.0F, 8.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(-6.0F, -2.5F, -1.0F, 0.0F, 0.2793F, -0.4887F));
        PartDefinition p_mandible = root.addOrReplaceChild("mandible", CubeListBuilder.create()
                .texOffs(496, 84).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_mandible.addOrReplaceChild("md_t", CubeListBuilder.create()
                .texOffs(436, 139).addBox(-0.6F, -0.6F, -3.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.3491F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(56, 84).addBox(-0.5F, -0.5F, -22.0F, 1.0F, 1.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_femur = root.addOrReplaceChild("femur", CubeListBuilder.create()
                .texOffs(408, 0).addBox(-2.0F, -2.0F, -29.0F, 4.0F, 4.0F, 30.0F)
                .texOffs(352, 84).addBox(-3.0F, -3.4F, -20.0F, 6.0F, 2.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_femur.addOrReplaceChild("femur_m", CubeListBuilder.create()
                .texOffs(104, 84).addBox(-2.5F, -2.5F, -17.0F, 5.0F, 5.0F, 19.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_femur.addOrReplaceChild("femur_r", CubeListBuilder.create()
                .texOffs(470, 50).addBox(-2.1F, -2.1F, -16.0F, 4.0F, 4.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_tibia = root.addOrReplaceChild("tibia", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-1.5F, -1.5F, -36.0F, 3.0F, 3.0F, 37.0F)
                .texOffs(426, 84).addBox(-2.0F, -2.6F, -16.0F, 4.0F, 2.0F, 14.0F)
                .texOffs(494, 125).addBox(-1.0F, -1.0F, -40.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tibia.addOrReplaceChild("tb_0", CubeListBuilder.create()
                .texOffs(446, 139).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -1.5F, -10.0F, -0.8727F, 0.0F, 0.0F));
        p_tibia.addOrReplaceChild("tb_1", CubeListBuilder.create()
                .texOffs(450, 139).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -1.5F, -18.0F, -0.8727F, 0.0F, 0.0F));
        p_tibia.addOrReplaceChild("tb_2", CubeListBuilder.create()
                .texOffs(454, 139).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -1.5F, -26.0F, -0.8727F, 0.0F, 0.0F));
        PartDefinition p_arm = root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(256, 50).addBox(-2.5F, -2.5F, -25.0F, 5.0F, 5.0F, 26.0F)
                .texOffs(240, 84).addBox(-4.0F, -4.6F, -20.0F, 8.0F, 2.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_arm.addOrReplaceChild("arm_m", CubeListBuilder.create()
                .texOffs(152, 84).addBox(-3.5F, -3.5F, -15.0F, 7.0F, 7.0F, 17.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_arm.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(200, 84).addBox(-2.94F, -2.94F, -14.0F, 5.0F, 5.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_arm.addOrReplaceChild("ar_s", CubeListBuilder.create()
                .texOffs(394, 84).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 9.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_scythe = root.addOrReplaceChild("scythe", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-2.0F, -3.0F, -26.0F, 4.0F, 6.0F, 28.0F)
                .texOffs(0, 84).addBox(-2.6F, -4.4F, -24.0F, 5.0F, 2.0F, 23.0F)
                .texOffs(318, 50).addBox(-0.6F, 3.0F, -25.0F, 1.0F, 4.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_sy_a = p_scythe.addOrReplaceChild("sy_a", CubeListBuilder.create()
                .texOffs(476, 0).addBox(-1.5F, -2.5F, -14.0F, 3.0F, 6.0F, 15.0F)
                .texOffs(64, 109).addBox(-0.5F, 3.0F, -13.0F, 1.0F, 3.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -25.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_sy_b = p_sy_a.addOrReplaceChild("sy_b", CubeListBuilder.create()
                .texOffs(322, 84).addBox(-1.0F, -2.0F, -12.0F, 2.0F, 5.0F, 13.0F)
                .texOffs(80, 125).addBox(-0.5F, 2.4F, -11.0F, 1.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, -0.4887F, 0.0F, 0.0F));
        p_sy_b.addOrReplaceChild("sy_c", CubeListBuilder.create()
                .texOffs(104, 125).addBox(-0.6F, -1.4F, -9.0F, 1.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.4189F, 0.0F, 0.0F));
        p_scythe.addOrReplaceChild("sy_t0", CubeListBuilder.create()
                .texOffs(406, 139).addBox(-0.5F, -1.0F, -0.8F, 1.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -4.0F, -0.3142F, 0.0F, 0.0F));
        p_scythe.addOrReplaceChild("sy_t1", CubeListBuilder.create()
                .texOffs(412, 139).addBox(-0.5F, -1.0F, -0.8F, 1.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -8.4F, -0.3142F, 0.0F, 0.0F));
        p_scythe.addOrReplaceChild("sy_t2", CubeListBuilder.create()
                .texOffs(418, 139).addBox(-0.5F, -1.0F, -0.8F, 1.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -12.8F, -0.3142F, 0.0F, 0.0F));
        p_scythe.addOrReplaceChild("sy_t3", CubeListBuilder.create()
                .texOffs(424, 139).addBox(-0.5F, -1.0F, -0.8F, 1.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -17.2F, -0.3142F, 0.0F, 0.0F));
        p_scythe.addOrReplaceChild("sy_t4", CubeListBuilder.create()
                .texOffs(430, 139).addBox(-0.5F, -1.0F, -0.8F, 1.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -21.6F, -0.3142F, 0.0F, 0.0F));
        PartDefinition p_disc = root.addOrReplaceChild("disc", CubeListBuilder.create()
                .texOffs(408, 109).addBox(-6.0F, -6.0F, -1.6F, 12.0F, 12.0F, 3.0F)
                .texOffs(494, 109).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_disc.addOrReplaceChild("dc_o", CubeListBuilder.create()
                .texOffs(438, 109).addBox(-6.0F, -6.0F, -1.4F, 12.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_disc_ring = root.addOrReplaceChild("disc_ring", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_disc_ring.addOrReplaceChild("dr_0", CubeListBuilder.create()
                .texOffs(150, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(90, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_disc_ring.addOrReplaceChild("dr_1", CubeListBuilder.create()
                .texOffs(180, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(96, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_disc_ring.addOrReplaceChild("dr_2", CubeListBuilder.create()
                .texOffs(210, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(102, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        p_disc_ring.addOrReplaceChild("dr_3", CubeListBuilder.create()
                .texOffs(240, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(108, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.356F));
        p_disc_ring.addOrReplaceChild("dr_4", CubeListBuilder.create()
                .texOffs(270, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(114, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_disc_ring.addOrReplaceChild("dr_5", CubeListBuilder.create()
                .texOffs(300, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(120, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.927F));
        p_disc_ring.addOrReplaceChild("dr_6", CubeListBuilder.create()
                .texOffs(330, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(126, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.712F));
        p_disc_ring.addOrReplaceChild("dr_7", CubeListBuilder.create()
                .texOffs(360, 139).addBox(-6.4F, -15.0F, -1.0F, 13.0F, 4.0F, 2.0F)
                .texOffs(132, 139).addBox(-1.0F, -12.0F, -1.4F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.498F));
        PartDefinition p_hand_long = root.addOrReplaceChild("hand_long", CubeListBuilder.create()
                .texOffs(462, 84).addBox(-1.2F, -0.6F, -14.0F, 2.0F, 1.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hand_long.addOrReplaceChild("hl_t", CubeListBuilder.create()
                .texOffs(390, 139).addBox(-2.0F, -0.8F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("hand_short", CubeListBuilder.create()
                .texOffs(472, 125).addBox(-1.0F, -0.6F, -8.0F, 2.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
