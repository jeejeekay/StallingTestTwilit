package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class WreckhermitGeometry {
    private WreckhermitGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_carapace = root.addOrReplaceChild("carapace", CubeListBuilder.create()
                .texOffs(260, 194).addBox(-20.0F, -7.0F, -19.0F, 40.0F, 12.0F, 24.0F)
                .texOffs(906, 235).addBox(-16.0F, -10.0F, -16.0F, 32.0F, 5.0F, 20.0F)
                .texOffs(448, 235).addBox(-13.0F, 4.0F, -17.0F, 26.0F, 3.0F, 24.0F)
                .texOffs(84, 267).addBox(-14.0F, -6.0F, 4.0F, 28.0F, 11.0F, 12.0F)
                .texOffs(776, 310).addBox(-15.0F, -10.6F, -6.0F, 5.0F, 2.0F, 5.0F)
                .texOffs(796, 310).addBox(9.0F, -11.6F, -9.0F, 5.0F, 2.0F, 5.0F)
                .texOffs(816, 310).addBox(2.0F, -11.6F, -2.0F, 5.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_carapace.addOrReplaceChild("cp_f", CubeListBuilder.create()
                .texOffs(798, 194).addBox(-11.0F, -5.0F, -11.0F, 22.0F, 10.0F, 22.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -17.0F, 0.0F, 0.7854F, 0.0F));
        p_carapace.addOrReplaceChild("cp_s0", CubeListBuilder.create()
                .texOffs(412, 310).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(-14.0F, -8.0F, -14.0F, -0.4189F, -0.391F, 0.0F));
        p_carapace.addOrReplaceChild("cp_s1", CubeListBuilder.create()
                .texOffs(428, 310).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(-6.0F, -8.0F, -20.0F, -0.4189F, -0.1676F, 0.0F));
        p_carapace.addOrReplaceChild("cp_s2", CubeListBuilder.create()
                .texOffs(444, 310).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(6.0F, -8.0F, -20.0F, -0.4189F, 0.1676F, 0.0F));
        p_carapace.addOrReplaceChild("cp_s3", CubeListBuilder.create()
                .texOffs(460, 310).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(14.0F, -8.0F, -14.0F, -0.4189F, 0.391F, 0.0F));
        PartDefinition p_coil = root.addOrReplaceChild("coil", CubeListBuilder.create()
                .texOffs(176, 235).addBox(-7.5F, -7.5F, -12.0F, 15.0F, 15.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_coil.addOrReplaceChild("cl", CubeListBuilder.create()
                .texOffs(232, 235).addBox(-7.5F, -7.5F, -11.85F, 15.0F, 15.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_coil_tip = root.addOrReplaceChild("coil_tip", CubeListBuilder.create()
                .texOffs(210, 267).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 12.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_coil_tip.addOrReplaceChild("ct", CubeListBuilder.create()
                .texOffs(254, 267).addBox(-6.0F, -6.0F, -8.85F, 12.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_coil_tip.addOrReplaceChild("ct_h", CubeListBuilder.create()
                .texOffs(372, 291).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_face = root.addOrReplaceChild("face", CubeListBuilder.create()
                .texOffs(678, 267).addBox(-8.0F, -5.0F, -6.0F, 16.0F, 10.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_face.addOrReplaceChild("fc_p", CubeListBuilder.create()
                .texOffs(986, 291).addBox(-5.0F, -2.0F, -7.0F, 10.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -5.0F, 0.3142F, 0.0F, 0.0F));
        root.addOrReplaceChild("stalk", CubeListBuilder.create()
                .texOffs(404, 291).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 13.0F)
                .texOffs(188, 310).addBox(-3.0F, -3.0F, -17.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(288, 235).addBox(-0.5F, -0.5F, -26.0F, 1.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("palp", CubeListBuilder.create()
                .texOffs(212, 310).addBox(-1.5F, -1.5F, -8.0F, 3.0F, 3.0F, 9.0F)
                .texOffs(956, 310).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_femur = root.addOrReplaceChild("femur", CubeListBuilder.create()
                .texOffs(468, 194).addBox(-3.0F, -3.0F, -28.0F, 6.0F, 6.0F, 29.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_femur.addOrReplaceChild("femur_m", CubeListBuilder.create()
                .texOffs(548, 235).addBox(-4.0F, -4.0F, -17.0F, 8.0F, 8.0F, 19.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_femur.addOrReplaceChild("femur_r", CubeListBuilder.create()
                .texOffs(164, 267).addBox(-3.36F, -3.36F, -16.0F, 6.0F, 6.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_femur.addOrReplaceChild("fe_s", CubeListBuilder.create()
                .texOffs(726, 310).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -14.0F, -0.5236F, 0.0F, 0.0F));
        root.addOrReplaceChild("tibia", CubeListBuilder.create()
                .texOffs(344, 235).addBox(-2.5F, -2.5F, -22.0F, 5.0F, 5.0F, 23.0F)
                .texOffs(678, 291).addBox(-1.5F, -1.5F, -32.0F, 3.0F, 3.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_arm = root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(732, 194).addBox(-3.5F, -3.5F, -25.0F, 7.0F, 7.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_arm.addOrReplaceChild("arm_m", CubeListBuilder.create()
                .texOffs(750, 235).addBox(-4.5F, -4.5F, -15.0F, 9.0F, 9.0F, 17.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_arm.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(298, 267).addBox(-3.78F, -3.78F, -14.0F, 7.0F, 7.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_wrist = root.addOrReplaceChild("wrist", CubeListBuilder.create()
                .texOffs(886, 194).addBox(-4.0F, -4.0F, -23.0F, 8.0F, 8.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_wrist.addOrReplaceChild("wrist_m", CubeListBuilder.create()
                .texOffs(802, 235).addBox(-5.0F, -5.0F, -14.0F, 10.0F, 10.0F, 16.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_wrist.addOrReplaceChild("wrist_r", CubeListBuilder.create()
                .texOffs(342, 267).addBox(-4.2F, -4.2F, -13.0F, 8.0F, 8.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_wrist.addOrReplaceChild("wr_s", CubeListBuilder.create()
                .texOffs(324, 310).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -12.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_claw_l = root.addOrReplaceChild("claw_l", CubeListBuilder.create()
                .texOffs(388, 194).addBox(-10.0F, -8.0F, -16.0F, 20.0F, 16.0F, 20.0F)
                .texOffs(60, 235).addBox(1.0F, -6.0F, -34.0F, 9.0F, 12.0F, 20.0F)
                .texOffs(48, 267).addBox(0.0F, -4.0F, -32.0F, 2.0F, 8.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_claw_l.addOrReplaceChild("cw_o", CubeListBuilder.create()
                .texOffs(950, 194).addBox(-8.6F, -8.6F, -8.0F, 17.0F, 17.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 0.7854F));
        p_claw_l.addOrReplaceChild("cw_t", CubeListBuilder.create()
                .texOffs(38, 291).addBox(-3.0F, -4.0F, -9.0F, 6.0F, 8.0F, 11.0F), PartPose.offsetAndRotation(5.0F, 0.0F, -33.0F, 0.0F, 0.4887F, 0.0F));
        PartDefinition p_finger_l = root.addOrReplaceChild("finger_l", CubeListBuilder.create()
                .texOffs(0, 235).addBox(-5.0F, -5.0F, -20.0F, 8.0F, 10.0F, 22.0F)
                .texOffs(582, 267).addBox(2.0F, -3.0F, -18.0F, 2.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_finger_l.addOrReplaceChild("fn_t", CubeListBuilder.create()
                .texOffs(262, 291).addBox(-3.0F, -3.0F, -9.0F, 5.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -19.0F, 0.0F, -0.5236F, 0.0F));
        PartDefinition p_claw_r = root.addOrReplaceChild("claw_r", CubeListBuilder.create()
                .texOffs(118, 235).addBox(-6.0F, -5.0F, -14.0F, 12.0F, 11.0F, 17.0F)
                .texOffs(602, 235).addBox(-7.0F, -4.0F, -32.0F, 6.0F, 8.0F, 19.0F)
                .texOffs(72, 291).addBox(-2.0F, -2.0F, -30.0F, 2.0F, 4.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_claw_r.addOrReplaceChild("cr_t", CubeListBuilder.create()
                .texOffs(620, 291).addBox(-2.0F, -2.0F, -9.0F, 4.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(-4.0F, 0.0F, -31.0F, 0.0F, -0.3491F, 0.0F));
        PartDefinition p_finger_r = root.addOrReplaceChild("finger_r", CubeListBuilder.create()
                .texOffs(652, 235).addBox(-2.0F, -4.0F, -18.0F, 5.0F, 7.0F, 20.0F)
                .texOffs(294, 291).addBox(-3.0F, -2.0F, -17.0F, 2.0F, 4.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_finger_r.addOrReplaceChild("fr_t", CubeListBuilder.create()
                .texOffs(32, 310).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -17.0F, 0.0F, 0.384F, 0.0F));
        PartDefinition p_galleon = root.addOrReplaceChild("galleon", CubeListBuilder.create()
                .texOffs(568, 141).addBox(-15.0F, 9.0F, -10.0F, 30.0F, 4.0F, 40.0F)
                .texOffs(0, 194).addBox(-15.0F, -13.0F, -6.0F, 30.0F, 3.0F, 38.0F)
                .texOffs(924, 84).addBox(-16.0F, -22.0F, 28.0F, 32.0F, 34.0F, 4.0F)
                .texOffs(926, 291).addBox(-13.0F, -30.0F, 28.0F, 26.0F, 9.0F, 4.0F)
                .texOffs(690, 310).addBox(-10.5F, -17.0F, 31.4F, 5.0F, 7.0F, 1.0F)
                .texOffs(702, 310).addBox(-2.5F, -17.0F, 31.4F, 5.0F, 7.0F, 1.0F)
                .texOffs(714, 310).addBox(5.5F, -17.0F, 31.4F, 5.0F, 7.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_galleon.addOrReplaceChild("gl_sl", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -22.0F, -18.0F, 4.0F, 34.0F, 50.0F)
                .texOffs(456, 84).addBox(-3.0F, -24.0F, -18.0F, 6.0F, 4.0F, 50.0F)
                .texOffs(112, 141).addBox(-2.8F, -7.0F, -18.0F, 5.0F, 3.0F, 50.0F), PartPose.offsetAndRotation(17.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2269F));
        PartDefinition p_gl_pl0 = p_galleon.addOrReplaceChild("gl_pl0", CubeListBuilder.create()
                .texOffs(734, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(18.6F, -11.0F, -10.0F, 0.0F, 0.0F, -0.2269F));
        p_gl_pl0.addOrReplaceChild("gl_cl0", CubeListBuilder.create()
                .texOffs(728, 267).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(508, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.571F, 0.0F));
        PartDefinition p_gl_pl1 = p_galleon.addOrReplaceChild("gl_pl1", CubeListBuilder.create()
                .texOffs(758, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(18.6F, -11.0F, 1.0F, 0.0F, 0.0F, -0.2269F));
        p_gl_pl1.addOrReplaceChild("gl_cl1", CubeListBuilder.create()
                .texOffs(766, 267).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(526, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.571F, 0.0F));
        PartDefinition p_gl_pl2 = p_galleon.addOrReplaceChild("gl_pl2", CubeListBuilder.create()
                .texOffs(782, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(18.6F, -11.0F, 12.0F, 0.0F, 0.0F, -0.2269F));
        p_gl_pl2.addOrReplaceChild("gl_cl2", CubeListBuilder.create()
                .texOffs(804, 267).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(544, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.571F, 0.0F));
        PartDefinition p_gl_pl3 = p_galleon.addOrReplaceChild("gl_pl3", CubeListBuilder.create()
                .texOffs(806, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(18.6F, -11.0F, 23.0F, 0.0F, 0.0F, -0.2269F));
        p_gl_pl3.addOrReplaceChild("gl_cl3", CubeListBuilder.create()
                .texOffs(842, 267).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(562, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.571F, 0.0F));
        p_galleon.addOrReplaceChild("gl_sr", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-2.0F, -22.0F, -18.0F, 4.0F, 34.0F, 50.0F)
                .texOffs(568, 84).addBox(-3.0F, -24.0F, -18.0F, 6.0F, 4.0F, 50.0F)
                .texOffs(222, 141).addBox(-2.8F, -7.0F, -18.0F, 5.0F, 3.0F, 50.0F), PartPose.offsetAndRotation(-17.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2269F));
        PartDefinition p_gl_pr0 = p_galleon.addOrReplaceChild("gl_pr0", CubeListBuilder.create()
                .texOffs(830, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(-18.6F, -11.0F, -10.0F, 0.0F, 0.0F, 0.2269F));
        p_gl_pr0.addOrReplaceChild("gl_cr0", CubeListBuilder.create()
                .texOffs(880, 267).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(580, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.571F, 0.0F));
        PartDefinition p_gl_pr1 = p_galleon.addOrReplaceChild("gl_pr1", CubeListBuilder.create()
                .texOffs(854, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(-18.6F, -11.0F, 1.0F, 0.0F, 0.0F, 0.2269F));
        p_gl_pr1.addOrReplaceChild("gl_cr1", CubeListBuilder.create()
                .texOffs(918, 267).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(598, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.571F, 0.0F));
        PartDefinition p_gl_pr2 = p_galleon.addOrReplaceChild("gl_pr2", CubeListBuilder.create()
                .texOffs(878, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(-18.6F, -11.0F, 12.0F, 0.0F, 0.0F, 0.2269F));
        p_gl_pr2.addOrReplaceChild("gl_cr2", CubeListBuilder.create()
                .texOffs(956, 267).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(616, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.571F, 0.0F));
        PartDefinition p_gl_pr3 = p_galleon.addOrReplaceChild("gl_pr3", CubeListBuilder.create()
                .texOffs(902, 291).addBox(-3.0F, -3.5F, -3.5F, 5.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(-18.6F, -11.0F, 23.0F, 0.0F, 0.0F, 0.2269F));
        p_gl_pr3.addOrReplaceChild("gl_cr3", CubeListBuilder.create()
                .texOffs(0, 291).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(634, 310).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.571F, 0.0F));
        p_galleon.addOrReplaceChild("gl_k", CubeListBuilder.create()
                .texOffs(680, 84).addBox(-7.0F, -7.0F, -18.0F, 14.0F, 14.0F, 40.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 10.0F, 0.0F, 0.0F, 0.7854F));
        p_galleon.addOrReplaceChild("gl_r0l", CubeListBuilder.create()
                .texOffs(1010, 84).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(15.0F, 4.0F, -26.0F, 0.0F, 0.0F, -0.2793F));
        p_galleon.addOrReplaceChild("gl_r0r", CubeListBuilder.create()
                .texOffs(1014, 194).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-15.0F, 4.0F, -26.0F, 0.0F, 0.0F, 0.2793F));
        p_galleon.addOrReplaceChild("gl_r1l", CubeListBuilder.create()
                .texOffs(1010, 235).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(15.0F, 4.0F, -21.0F, 0.0F, 0.0F, -0.2793F));
        p_galleon.addOrReplaceChild("gl_r1r", CubeListBuilder.create()
                .texOffs(500, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-15.0F, 4.0F, -21.0F, 0.0F, 0.0F, 0.2793F));
        p_galleon.addOrReplaceChild("gl_r2l", CubeListBuilder.create()
                .texOffs(508, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(15.0F, 4.0F, -16.0F, 0.0F, 0.0F, -0.2793F));
        p_galleon.addOrReplaceChild("gl_r2r", CubeListBuilder.create()
                .texOffs(516, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-15.0F, 4.0F, -16.0F, 0.0F, 0.0F, 0.2793F));
        PartDefinition p_galleon_rig = root.addOrReplaceChild("galleon_rig", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_gr_m = p_galleon_rig.addOrReplaceChild("gr_m", CubeListBuilder.create()
                .texOffs(788, 84).addBox(-3.0F, -46.0F, -3.0F, 6.0F, 48.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 6.0F, -0.1222F, 0.0F, 0.1571F));
        p_gr_m.addOrReplaceChild("gr_y", CubeListBuilder.create()
                .texOffs(854, 310).addBox(-24.0F, -1.5F, -1.5F, 48.0F, 3.0F, 3.0F)
                .texOffs(546, 267).addBox(-21.0F, 1.0F, -0.5F, 17.0F, 20.0F, 1.0F)
                .texOffs(648, 291).addBox(-1.0F, 1.0F, -0.5F, 14.0F, 13.0F, 1.0F)
                .texOffs(996, 84).addBox(15.0F, 1.0F, -0.5F, 6.0F, 24.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -36.0F, 0.0F, 0.0F, 0.0F, -0.2094F));
        p_galleon_rig.addOrReplaceChild("gr_s", CubeListBuilder.create()
                .texOffs(84, 310).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(968, 310).addBox(-2.0F, -4.0F, 2.6F, 4.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -20.0F, 30.0F, -0.384F, 0.0F, 0.0F));
        p_galleon_rig.addOrReplaceChild("gr_b", CubeListBuilder.create()
                .texOffs(436, 291).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(10.0F, -14.0F, 24.0F, 0.0F, 0.4189F, 0.0F));
        p_galleon_rig.addOrReplaceChild("gr_b2", CubeListBuilder.create()
                .texOffs(706, 291).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(-9.0F, -14.0F, 20.0F, 0.0F, -0.2443F, 0.0F));
        PartDefinition p_whaler = root.addOrReplaceChild("whaler", CubeListBuilder.create()
                .texOffs(436, 141).addBox(-11.0F, 8.0F, -14.0F, 22.0F, 4.0F, 44.0F)
                .texOffs(840, 141).addBox(-12.0F, -9.0F, -8.0F, 24.0F, 3.0F, 40.0F)
                .texOffs(978, 310).addBox(-9.0F, -11.0F, 0.0F, 18.0F, 2.0F, 3.0F)
                .texOffs(0, 323).addBox(-9.0F, -11.0F, 9.0F, 18.0F, 2.0F, 3.0F)
                .texOffs(42, 323).addBox(-9.0F, -11.0F, 18.0F, 18.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_whaler.addOrReplaceChild("wh_sl", CubeListBuilder.create()
                .texOffs(216, 0).addBox(-2.0F, -15.0F, -20.0F, 4.0F, 27.0F, 54.0F)
                .texOffs(664, 0).addBox(-3.0F, -17.0F, -20.0F, 6.0F, 4.0F, 54.0F)
                .texOffs(0, 84).addBox(-2.6F, 4.0F, -20.0F, 5.0F, 3.0F, 54.0F), PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
        p_whaler.addOrReplaceChild("wh_sr", CubeListBuilder.create()
                .texOffs(332, 0).addBox(-2.0F, -15.0F, -20.0F, 4.0F, 27.0F, 54.0F)
                .texOffs(784, 0).addBox(-3.0F, -17.0F, -20.0F, 6.0F, 4.0F, 54.0F)
                .texOffs(118, 84).addBox(-2.6F, 4.0F, -20.0F, 5.0F, 3.0F, 54.0F), PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F));
        p_whaler.addOrReplaceChild("wh_st", CubeListBuilder.create()
                .texOffs(602, 194).addBox(-13.0F, -19.0F, -2.0F, 26.0F, 30.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 33.0F, 0.4189F, 0.0F, 0.0F));
        p_whaler.addOrReplaceChild("wh_k", CubeListBuilder.create()
                .texOffs(904, 0).addBox(-5.0F, -5.0F, -22.0F, 10.0F, 10.0F, 48.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 6.0F, 0.0F, 0.0F, 0.7854F));
        p_whaler.addOrReplaceChild("wh_r0l", CubeListBuilder.create()
                .texOffs(524, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(13.0F, 3.0F, -28.0F, 0.0F, 0.0F, -0.2793F));
        p_whaler.addOrReplaceChild("wh_r0r", CubeListBuilder.create()
                .texOffs(532, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-13.0F, 3.0F, -28.0F, 0.0F, 0.0F, 0.2793F));
        p_whaler.addOrReplaceChild("wh_r1l", CubeListBuilder.create()
                .texOffs(540, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(13.0F, 3.0F, -23.0F, 0.0F, 0.0F, -0.2793F));
        p_whaler.addOrReplaceChild("wh_r1r", CubeListBuilder.create()
                .texOffs(548, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-13.0F, 3.0F, -23.0F, 0.0F, 0.0F, 0.2793F));
        p_whaler.addOrReplaceChild("wh_r2l", CubeListBuilder.create()
                .texOffs(556, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(13.0F, 3.0F, -18.0F, 0.0F, 0.0F, -0.2793F));
        p_whaler.addOrReplaceChild("wh_r2r", CubeListBuilder.create()
                .texOffs(564, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-13.0F, 3.0F, -18.0F, 0.0F, 0.0F, 0.2793F));
        PartDefinition p_whaler_rig = root.addOrReplaceChild("whaler_rig", CubeListBuilder.create()
                .texOffs(994, 267).addBox(-3.0F, -21.0F, -20.0F, 6.0F, 13.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_whaler_rig.addOrReplaceChild("wr_g", CubeListBuilder.create()
                .texOffs(854, 235).addBox(-3.0F, -3.0F, -10.0F, 6.0F, 6.0F, 20.0F)
                .texOffs(468, 291).addBox(-1.0F, -1.0F, -22.0F, 2.0F, 2.0F, 14.0F)
                .texOffs(84, 323).addBox(-2.5F, -0.5F, -25.0F, 5.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -23.0F, -17.0F, 0.1047F, 0.0F, 0.0F));
        p_whaler_rig.addOrReplaceChild("wr_w", CubeListBuilder.create()
                .texOffs(400, 235).addBox(-6.0F, -8.0F, -6.0F, 12.0F, 16.0F, 12.0F)
                .texOffs(108, 310).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(148, 310).addBox(-5.0F, 8.0F, -5.0F, 10.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 8.0F, 0.0F, 0.0F, 1.571F));
        p_whaler_rig.addOrReplaceChild("wr_t", CubeListBuilder.create()
                .texOffs(702, 235).addBox(-7.0F, -16.0F, -5.0F, 14.0F, 17.0F, 10.0F)
                .texOffs(476, 310).addBox(-5.0F, -18.0F, -3.0F, 10.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 24.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition p_lightship = root.addOrReplaceChild("lightship", CubeListBuilder.create()
                .texOffs(708, 141).addBox(-13.0F, 9.0F, -10.0F, 26.0F, 4.0F, 40.0F)
                .texOffs(136, 194).addBox(-13.0F, -10.0F, -6.0F, 26.0F, 3.0F, 36.0F)
                .texOffs(538, 194).addBox(-14.0F, -19.0F, 28.0F, 28.0F, 31.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_lightship.addOrReplaceChild("ls_sl", CubeListBuilder.create()
                .texOffs(448, 0).addBox(-2.0F, -18.0F, -18.0F, 4.0F, 30.0F, 50.0F)
                .texOffs(812, 84).addBox(-3.0F, -20.0F, -18.0F, 6.0F, 3.0F, 50.0F)
                .texOffs(236, 84).addBox(-2.7F, -5.0F, -18.0F, 5.0F, 7.0F, 50.0F), PartPose.offsetAndRotation(15.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
        p_lightship.addOrReplaceChild("ls_sr", CubeListBuilder.create()
                .texOffs(556, 0).addBox(-2.0F, -18.0F, -18.0F, 4.0F, 30.0F, 50.0F)
                .texOffs(0, 141).addBox(-3.0F, -20.0F, -18.0F, 6.0F, 3.0F, 50.0F)
                .texOffs(346, 84).addBox(-2.7F, -5.0F, -18.0F, 5.0F, 7.0F, 50.0F), PartPose.offsetAndRotation(-15.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
        p_lightship.addOrReplaceChild("ls_k", CubeListBuilder.create()
                .texOffs(332, 141).addBox(-6.0F, -6.0F, -18.0F, 12.0F, 12.0F, 40.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 8.0F, 0.0F, 0.0F, 0.7854F));
        p_lightship.addOrReplaceChild("ls_r0l", CubeListBuilder.create()
                .texOffs(572, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(14.0F, 4.0F, -26.0F, 0.0F, 0.0F, -0.2793F));
        p_lightship.addOrReplaceChild("ls_r0r", CubeListBuilder.create()
                .texOffs(580, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-14.0F, 4.0F, -26.0F, 0.0F, 0.0F, 0.2793F));
        p_lightship.addOrReplaceChild("ls_r1l", CubeListBuilder.create()
                .texOffs(588, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(14.0F, 4.0F, -21.0F, 0.0F, 0.0F, -0.2793F));
        p_lightship.addOrReplaceChild("ls_r1r", CubeListBuilder.create()
                .texOffs(596, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-14.0F, 4.0F, -21.0F, 0.0F, 0.0F, 0.2793F));
        p_lightship.addOrReplaceChild("ls_r2l", CubeListBuilder.create()
                .texOffs(604, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(14.0F, 4.0F, -16.0F, 0.0F, 0.0F, -0.2793F));
        p_lightship.addOrReplaceChild("ls_r2r", CubeListBuilder.create()
                .texOffs(612, 291).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(-14.0F, 4.0F, -16.0F, 0.0F, 0.0F, 0.2793F));
        PartDefinition p_lightship_rig = root.addOrReplaceChild("lightship_rig", CubeListBuilder.create()
                .texOffs(968, 141).addBox(-7.0F, -28.0F, 3.0F, 14.0F, 19.0F, 14.0F)
                .texOffs(614, 267).addBox(-8.0F, -30.0F, 2.0F, 16.0F, 3.0F, 16.0F)
                .texOffs(1020, 0).addBox(-6.0F, -53.0F, 4.0F, 1.0F, 12.0F, 1.0F)
                .texOffs(1018, 84).addBox(5.0F, -53.0F, 4.0F, 1.0F, 12.0F, 1.0F)
                .texOffs(1018, 235).addBox(-6.0F, -53.0F, 15.0F, 1.0F, 12.0F, 1.0F)
                .texOffs(1018, 267).addBox(5.0F, -53.0F, 15.0F, 1.0F, 12.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_lr_t = p_lightship_rig.addOrReplaceChild("lr_t", CubeListBuilder.create()
                .texOffs(386, 267).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 11.0F, 10.0F)
                .texOffs(106, 291).addBox(-8.0F, -12.0F, -8.0F, 16.0F, 2.0F, 16.0F)
                .texOffs(426, 267).addBox(-5.0F, -23.0F, -5.0F, 10.0F, 11.0F, 10.0F)
                .texOffs(206, 291).addBox(-7.0F, -26.0F, -7.0F, 14.0F, 3.0F, 14.0F), PartPose.offset(0.0F, -30.0F, 10.0F));
        p_lr_t.addOrReplaceChild("lr_c", CubeListBuilder.create()
                .texOffs(0, 310).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -26.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_lightship_rig.addOrReplaceChild("lr_h", CubeListBuilder.create()
                .texOffs(170, 291).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 12.0F)
                .texOffs(58, 310).addBox(-5.0F, -5.0F, -12.0F, 10.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(-9.0F, -13.0F, -2.0F, 0.0F, -0.3491F, 0.0F));
        root.addOrReplaceChild("link", CubeListBuilder.create()
                .texOffs(836, 310).addBox(-1.5F, -0.5F, -5.0F, 3.0F, 1.0F, 6.0F)
                .texOffs(652, 310).addBox(-0.5F, -1.5F, -8.0F, 1.0F, 3.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_anchor = root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(664, 194).addBox(-2.0F, -2.0F, -16.0F, 4.0F, 4.0F, 30.0F)
                .texOffs(734, 310).addBox(-9.0F, -2.0F, 8.0F, 18.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_anchor.addOrReplaceChild("an_ring", CubeListBuilder.create()
                .texOffs(666, 310).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 15.0F, 0.0F, 0.7854F, 0.0F));
        p_anchor.addOrReplaceChild("an_l", CubeListBuilder.create()
                .texOffs(466, 267).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 17.0F)
                .texOffs(340, 310).addBox(-4.0F, -2.5F, 11.0F, 8.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -15.0F, 0.0F, 0.8378F, 0.0F));
        p_anchor.addOrReplaceChild("an_r", CubeListBuilder.create()
                .texOffs(506, 267).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 17.0F)
                .texOffs(366, 310).addBox(-4.0F, -2.5F, 11.0F, 8.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -15.0F, 0.0F, -0.8378F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(0, 267).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 18.0F)
                .texOffs(236, 310).addBox(-4.0F, -4.0F, -14.0F, 8.0F, 8.0F, 4.0F)
                .texOffs(392, 310).addBox(-3.6F, -3.6F, 0.0F, 7.0F, 7.0F, 3.0F)
                .texOffs(102, 323).addBox(-1.0F, -1.0F, 6.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(324, 291).addBox(3.0F, 0.0F, -6.0F, 2.0F, 7.0F, 10.0F)
                .texOffs(348, 291).addBox(-5.0F, 0.0F, -6.0F, 2.0F, 7.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_gn_l = p_charm.addOrReplaceChild("gn_l", CubeListBuilder.create()
                .texOffs(260, 310).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 6.0F, 6.0F), PartPose.offset(5.0F, 6.0F, 2.0F));
        p_gn_l.addOrReplaceChild("gn2_l", CubeListBuilder.create()
                .texOffs(276, 310).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_gn_r = p_charm.addOrReplaceChild("gn_r", CubeListBuilder.create()
                .texOffs(292, 310).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 6.0F, 6.0F), PartPose.offset(-5.0F, 6.0F, 2.0F));
        p_gn_r.addOrReplaceChild("gn2_r", CubeListBuilder.create()
                .texOffs(308, 310).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
