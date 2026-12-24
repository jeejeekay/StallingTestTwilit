package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class DriftbackGeometry {
    private DriftbackGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(224, 83).addBox(-11.0F, -9.0F, -12.0F, 22.0F, 15.0F, 26.0F)
                .texOffs(548, 134).addBox(-9.0F, -8.0F, -24.0F, 18.0F, 12.0F, 14.0F)
                .texOffs(408, 212).addBox(-8.0F, 3.4F, -23.0F, 16.0F, 2.0F, 12.0F)
                .texOffs(102, 230).addBox(9.6F, -6.0F, -12.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(118, 230).addBox(-11.6F, -6.0F, -12.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_o", CubeListBuilder.create()
                .texOffs(496, 83).addBox(-10.0F, -10.0F, -9.0F, 20.0F, 20.0F, 20.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_hd_beak = p_head.addOrReplaceChild("hd_beak", CubeListBuilder.create()
                .texOffs(636, 192).addBox(-7.0F, -4.0F, -8.0F, 14.0F, 9.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -22.0F, 0.2793F, 0.0F, 0.0F));
        p_hd_beak.addOrReplaceChild("hd_hook", CubeListBuilder.create()
                .texOffs(548, 212).addBox(-3.0F, -2.0F, -5.0F, 6.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 3.0F, -6.0F, 0.5934F, 0.0F, 0.0F));
        PartDefinition p_hd_browl = p_head.addOrReplaceChild("hd_browl", CubeListBuilder.create()
                .texOffs(264, 170).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 5.0F, 16.0F), PartPose.offsetAndRotation(9.0F, -9.0F, -9.0F, 0.1047F, 0.1396F, 0.4189F));
        p_hd_browl.addOrReplaceChild("hd_spl", CubeListBuilder.create()
                .texOffs(134, 230).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, -0.6981F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cheekl", CubeListBuilder.create()
                .texOffs(954, 134).addBox(-2.0F, -5.0F, -6.0F, 4.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(11.0F, 1.0F, 3.0F, 0.0F, -0.2443F, 0.0F));
        PartDefinition p_hd_browr = p_head.addOrReplaceChild("hd_browr", CubeListBuilder.create()
                .texOffs(312, 170).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 5.0F, 16.0F), PartPose.offsetAndRotation(-9.0F, -9.0F, -9.0F, 0.1047F, -0.1396F, -0.4189F));
        p_hd_browr.addOrReplaceChild("hd_spr", CubeListBuilder.create()
                .texOffs(146, 230).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, -0.6981F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cheekr", CubeListBuilder.create()
                .texOffs(986, 134).addBox(-2.0F, -5.0F, -6.0F, 4.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(-11.0F, 1.0F, 3.0F, 0.0F, 0.2443F, 0.0F));
        p_head.addOrReplaceChild("hd_cr0", CubeListBuilder.create()
                .texOffs(1004, 170).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -2.0F, -0.5236F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cr1", CubeListBuilder.create()
                .texOffs(1004, 212).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 5.0F, -0.5236F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cr2", CubeListBuilder.create()
                .texOffs(22, 230).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 12.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(576, 83).addBox(-9.0F, -1.0F, -25.0F, 18.0F, 6.0F, 32.0F)
                .texOffs(472, 134).addBox(-7.0F, -2.4F, -24.0F, 14.0F, 2.0F, 24.0F)
                .texOffs(360, 170).addBox(6.6F, -3.4F, -24.0F, 2.0F, 3.0F, 18.0F, new CubeDeformation(0.06F))
                .texOffs(400, 170).addBox(-8.6F, -3.4F, -24.0F, 2.0F, 3.0F, 18.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_hook", CubeListBuilder.create()
                .texOffs(0, 230).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -24.0F, -0.4538F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_bl", CubeListBuilder.create()
                .texOffs(1016, 83).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(5.0F, 5.0F, -8.0F, 0.5236F, 0.0F, -0.2094F));
        p_jaw.addOrReplaceChild("jw_br", CubeListBuilder.create()
                .texOffs(1016, 192).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, 5.0F, -8.0F, 0.5236F, 0.0F, 0.2094F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(208, 134).addBox(-8.0F, -8.0F, -15.0F, 16.0F, 16.0F, 17.0F)
                .texOffs(570, 212).addBox(-5.0F, -11.0F, -12.0F, 10.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_o", CubeListBuilder.create()
                .texOffs(274, 134).addBox(-8.0F, -8.0F, -14.0F, 16.0F, 16.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_neck.addOrReplaceChild("nk_s", CubeListBuilder.create()
                .texOffs(38, 230).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -10.0F, -7.0F, -0.4887F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fl", CubeListBuilder.create()
                .texOffs(364, 212).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(8.0F, 4.0F, -7.0F, 0.0F, 0.0F, -0.3491F));
        p_neck.addOrReplaceChild("nk_fr", CubeListBuilder.create()
                .texOffs(386, 212).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(-8.0F, 4.0F, -7.0F, 0.0F, 0.0F, 0.3491F));
        PartDefinition p_flipper_arm = root.addOrReplaceChild("flipper_arm", CubeListBuilder.create()
                .texOffs(256, 0).addBox(-7.0F, -7.0F, -40.0F, 14.0F, 14.0F, 43.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_arm.addOrReplaceChild("fa_o", CubeListBuilder.create()
                .texOffs(542, 0).addBox(-7.0F, -7.0F, -38.0F, 14.0F, 14.0F, 40.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_flipper_arm.addOrReplaceChild("fa_p0", CubeListBuilder.create()
                .texOffs(48, 170).addBox(-10.0F, -3.0F, -14.0F, 20.0F, 5.0F, 16.0F)
                .texOffs(464, 212).addBox(-2.5F, -7.0F, -11.0F, 5.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -2.0F, 0.1396F, 0.0F, 0.0F));
        p_flipper_arm.addOrReplaceChild("fa_p1", CubeListBuilder.create()
                .texOffs(120, 170).addBox(-10.0F, -3.0F, -14.0F, 20.0F, 5.0F, 16.0F, new CubeDeformation(0.06F))
                .texOffs(492, 212).addBox(-2.5F, -7.0F, -11.0F, 5.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -14.0F, 0.1396F, 0.0F, 0.0F));
        p_flipper_arm.addOrReplaceChild("fa_p2", CubeListBuilder.create()
                .texOffs(192, 170).addBox(-10.0F, -3.0F, -14.0F, 20.0F, 5.0F, 16.0F)
                .texOffs(520, 212).addBox(-2.5F, -7.0F, -11.0F, 5.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -26.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition p_flipper_l = root.addOrReplaceChild("flipper_l", CubeListBuilder.create()
                .texOffs(320, 83).addBox(-6.0F, -4.0F, -30.0F, 12.0F, 8.0F, 32.0F)
                .texOffs(0, 83).addBox(-5.0F, -2.5F, -74.0F, 10.0F, 5.0F, 46.0F)
                .texOffs(676, 83).addBox(5.0F, -2.0F, -36.0F, 11.0F, 4.0F, 34.0F)
                .texOffs(336, 134).addBox(5.0F, -1.5F, -60.0F, 9.0F, 3.0F, 25.0F, new CubeDeformation(0.06F))
                .texOffs(288, 212).addBox(5.0F, -1.0F, -72.0F, 6.0F, 2.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_pl0", CubeListBuilder.create()
                .texOffs(440, 170).addBox(-8.0F, -3.0F, -14.0F, 16.0F, 4.0F, 16.0F)
                .texOffs(764, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -4.4F, -4.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_ql0", CubeListBuilder.create()
                .texOffs(504, 170).addBox(-8.0F, -1.0F, -14.0F, 16.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 4.4F, -4.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_pl1", CubeListBuilder.create()
                .texOffs(696, 170).addBox(-7.4F, -3.0F, -14.0F, 15.0F, 4.0F, 16.0F)
                .texOffs(788, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -17.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_ql1", CubeListBuilder.create()
                .texOffs(758, 170).addBox(-7.4F, -1.0F, -14.0F, 15.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -17.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_pl2", CubeListBuilder.create()
                .texOffs(944, 170).addBox(-6.8F, -3.0F, -14.0F, 14.0F, 4.0F, 16.0F)
                .texOffs(812, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -3.6F, -30.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_ql2", CubeListBuilder.create()
                .texOffs(0, 192).addBox(-6.8F, -1.0F, -14.0F, 14.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 3.6F, -30.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_pl3", CubeListBuilder.create()
                .texOffs(180, 192).addBox(-6.2F, -3.0F, -14.0F, 13.0F, 4.0F, 16.0F)
                .texOffs(836, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -3.2F, -43.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_ql3", CubeListBuilder.create()
                .texOffs(238, 192).addBox(-6.2F, -1.0F, -14.0F, 13.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 3.2F, -43.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_pl4", CubeListBuilder.create()
                .texOffs(412, 192).addBox(-5.6F, -3.0F, -14.0F, 12.0F, 4.0F, 16.0F)
                .texOffs(860, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -2.8F, -56.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_ql4", CubeListBuilder.create()
                .texOffs(468, 192).addBox(-5.6F, -1.0F, -14.0F, 12.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 2.8F, -56.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_bl0", CubeListBuilder.create()
                .texOffs(892, 192).addBox(-6.0F, -2.0F, -7.0F, 12.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(10.0F, -1.6F, -20.0F, 0.0F, -0.1396F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_bl1", CubeListBuilder.create()
                .texOffs(942, 192).addBox(-6.0F, -2.0F, -7.0F, 12.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(10.0F, -1.6F, -34.0F, 0.0F, -0.1396F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_bl2", CubeListBuilder.create()
                .texOffs(0, 212).addBox(-6.0F, -2.0F, -7.0F, 12.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(10.0F, -1.6F, -48.0F, 0.0F, -0.1396F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl0", CubeListBuilder.create()
                .texOffs(608, 212).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(-5.0F, 0.0F, -40.0F, 0.0F, 0.6283F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl1", CubeListBuilder.create()
                .texOffs(634, 212).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(-5.0F, 0.0F, -54.0F, 0.0F, 0.6283F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl2", CubeListBuilder.create()
                .texOffs(660, 212).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(-5.0F, 0.0F, -68.0F, 0.0F, 0.6283F, 0.0F));
        PartDefinition p_flipper_r = root.addOrReplaceChild("flipper_r", CubeListBuilder.create()
                .texOffs(408, 83).addBox(-6.0F, -4.0F, -30.0F, 12.0F, 8.0F, 32.0F)
                .texOffs(112, 83).addBox(-5.0F, -2.5F, -74.0F, 10.0F, 5.0F, 46.0F)
                .texOffs(766, 83).addBox(-16.0F, -2.0F, -36.0F, 11.0F, 4.0F, 34.0F)
                .texOffs(404, 134).addBox(-16.0F, -1.5F, -60.0F, 9.0F, 3.0F, 25.0F, new CubeDeformation(0.06F))
                .texOffs(326, 212).addBox(-11.0F, -1.0F, -72.0F, 6.0F, 2.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_pr0", CubeListBuilder.create()
                .texOffs(568, 170).addBox(-8.0F, -3.0F, -14.0F, 16.0F, 4.0F, 16.0F)
                .texOffs(884, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -4.4F, -4.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_qr0", CubeListBuilder.create()
                .texOffs(632, 170).addBox(-8.0F, -1.0F, -14.0F, 16.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 4.4F, -4.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_pr1", CubeListBuilder.create()
                .texOffs(820, 170).addBox(-7.4F, -3.0F, -14.0F, 15.0F, 4.0F, 16.0F)
                .texOffs(908, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -17.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_qr1", CubeListBuilder.create()
                .texOffs(882, 170).addBox(-7.4F, -1.0F, -14.0F, 15.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -17.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_pr2", CubeListBuilder.create()
                .texOffs(60, 192).addBox(-6.8F, -3.0F, -14.0F, 14.0F, 4.0F, 16.0F)
                .texOffs(932, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -3.6F, -30.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_qr2", CubeListBuilder.create()
                .texOffs(120, 192).addBox(-6.8F, -1.0F, -14.0F, 14.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 3.6F, -30.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_pr3", CubeListBuilder.create()
                .texOffs(296, 192).addBox(-6.2F, -3.0F, -14.0F, 13.0F, 4.0F, 16.0F)
                .texOffs(956, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -3.2F, -43.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_qr3", CubeListBuilder.create()
                .texOffs(354, 192).addBox(-6.2F, -1.0F, -14.0F, 13.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 3.2F, -43.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_pr4", CubeListBuilder.create()
                .texOffs(524, 192).addBox(-5.6F, -3.0F, -14.0F, 12.0F, 4.0F, 16.0F)
                .texOffs(980, 212).addBox(-2.0F, -6.0F, -10.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -2.8F, -56.0F, 0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_qr4", CubeListBuilder.create()
                .texOffs(580, 192).addBox(-5.6F, -1.0F, -14.0F, 12.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 2.8F, -56.0F, -0.1222F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_br0", CubeListBuilder.create()
                .texOffs(50, 212).addBox(-6.0F, -2.0F, -7.0F, 12.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(-10.0F, -1.6F, -20.0F, 0.0F, 0.1396F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_br1", CubeListBuilder.create()
                .texOffs(100, 212).addBox(-6.0F, -2.0F, -7.0F, 12.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(-10.0F, -1.6F, -34.0F, 0.0F, 0.1396F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_br2", CubeListBuilder.create()
                .texOffs(150, 212).addBox(-6.0F, -2.0F, -7.0F, 12.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(-10.0F, -1.6F, -48.0F, 0.0F, 0.1396F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr0", CubeListBuilder.create()
                .texOffs(686, 212).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(5.0F, 0.0F, -40.0F, 0.0F, -0.6283F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr1", CubeListBuilder.create()
                .texOffs(712, 212).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(5.0F, 0.0F, -54.0F, 0.0F, -0.6283F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr2", CubeListBuilder.create()
                .texOffs(738, 212).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(5.0F, 0.0F, -68.0F, 0.0F, -0.6283F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(668, 134).addBox(-6.0F, -5.0F, -13.0F, 12.0F, 10.0F, 15.0F)
                .texOffs(200, 212).addBox(-8.0F, -8.0F, -12.0F, 16.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl_o", CubeListBuilder.create()
                .texOffs(722, 134).addBox(-5.4F, -5.4F, -12.0F, 11.0F, 11.0F, 13.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_tail.addOrReplaceChild("tl_s", CubeListBuilder.create()
                .texOffs(996, 83).addBox(-1.5F, -9.0F, -3.0F, 3.0F, 11.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.4538F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl_sl", CubeListBuilder.create()
                .texOffs(158, 230).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(5.0F, -4.0F, -6.0F, -0.3491F, 0.0F, 0.8029F));
        p_tail.addOrReplaceChild("tl_sr", CubeListBuilder.create()
                .texOffs(170, 230).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(-5.0F, -4.0F, -6.0F, -0.3491F, 0.0F, -0.8029F));
        PartDefinition p_tail_tip = root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(612, 134).addBox(-5.0F, -4.0F, -16.0F, 10.0F, 8.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail_tip.addOrReplaceChild("tt_c", CubeListBuilder.create()
                .texOffs(0, 170).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tt_0 = p_tail_tip.addOrReplaceChild("tt_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 0.7854F));
        p_tt_0.addOrReplaceChild("tt_a0", CubeListBuilder.create()
                .texOffs(54, 230).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_1 = p_tail_tip.addOrReplaceChild("tt_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 2.356F));
        p_tt_1.addOrReplaceChild("tt_a1", CubeListBuilder.create()
                .texOffs(66, 230).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_2 = p_tail_tip.addOrReplaceChild("tt_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 3.927F));
        p_tt_2.addOrReplaceChild("tt_a2", CubeListBuilder.create()
                .texOffs(78, 230).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_3 = p_tail_tip.addOrReplaceChild("tt_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 5.498F));
        p_tt_3.addOrReplaceChild("tt_a3", CubeListBuilder.create()
                .texOffs(90, 230).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_scute = root.addOrReplaceChild("scute", CubeListBuilder.create()
                .texOffs(650, 0).addBox(-24.0F, -4.0F, -38.0F, 48.0F, 7.0F, 44.0F)
                .texOffs(856, 83).addBox(-19.0F, -7.0F, -30.0F, 38.0F, 4.0F, 32.0F)
                .texOffs(816, 134).addBox(-13.0F, -9.0F, -22.0F, 26.0F, 3.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scute.addOrReplaceChild("sc_e", CubeListBuilder.create()
                .texOffs(684, 192).addBox(-20.0F, -3.0F, -10.0F, 40.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -36.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition p_scute_horn = root.addOrReplaceChild("scute_horn", CubeListBuilder.create()
                .texOffs(834, 0).addBox(-24.0F, -4.0F, -38.0F, 48.0F, 7.0F, 44.0F)
                .texOffs(0, 134).addBox(-19.0F, -7.0F, -30.0F, 38.0F, 4.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_sh_a = p_scute_horn.addOrReplaceChild("sh_a", CubeListBuilder.create()
                .texOffs(140, 134).addBox(-9.0F, -14.0F, -8.0F, 18.0F, 17.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -16.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_sh_b = p_sh_a.addOrReplaceChild("sh_b", CubeListBuilder.create()
                .texOffs(770, 134).addBox(-6.0F, -11.0F, -5.0F, 12.0F, 13.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_sh_b.addOrReplaceChild("sh_c", CubeListBuilder.create()
                .texOffs(992, 192).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_scute_horn.addOrReplaceChild("sh_e", CubeListBuilder.create()
                .texOffs(788, 192).addBox(-20.0F, -3.0F, -10.0F, 40.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -36.0F, 0.2443F, 0.0F, 0.0F));
        root.addOrReplaceChild("hump", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-30.0F, -13.0F, -34.0F, 60.0F, 15.0F, 68.0F)
                .texOffs(370, 0).addBox(-20.0F, -20.0F, -23.0F, 40.0F, 8.0F, 46.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(908, 134).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 18.0F, 5.0F)
                .texOffs(256, 212).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 4.0F)
                .texOffs(314, 230).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_0", CubeListBuilder.create()
                .texOffs(182, 230).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_1", CubeListBuilder.create()
                .texOffs(204, 230).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_charm.addOrReplaceChild("cm_2", CubeListBuilder.create()
                .texOffs(226, 230).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.094F));
        p_charm.addOrReplaceChild("cm_3", CubeListBuilder.create()
                .texOffs(248, 230).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_charm.addOrReplaceChild("cm_4", CubeListBuilder.create()
                .texOffs(270, 230).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.189F));
        p_charm.addOrReplaceChild("cm_5", CubeListBuilder.create()
                .texOffs(292, 230).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
        return LayerDefinition.create(mesh, 1024, 256);
    }
}
