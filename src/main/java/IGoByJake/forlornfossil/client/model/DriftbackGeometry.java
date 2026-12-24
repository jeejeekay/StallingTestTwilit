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
                .texOffs(918, 0).addBox(-11.0F, -9.0F, -12.0F, 22.0F, 15.0F, 26.0F)
                .texOffs(0, 170).addBox(-9.0F, -8.0F, -24.0F, 18.0F, 12.0F, 14.0F)
                .texOffs(236, 196).addBox(-8.0F, 3.4F, -23.0F, 16.0F, 2.0F, 12.0F)
                .texOffs(690, 196).addBox(9.6F, -6.0F, -12.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(706, 196).addBox(-11.6F, -6.0F, -12.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_o", CubeListBuilder.create()
                .texOffs(656, 83).addBox(-10.0F, -10.0F, -9.0F, 20.0F, 20.0F, 20.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_hd_beak = p_head.addOrReplaceChild("hd_beak", CubeListBuilder.create()
                .texOffs(810, 170).addBox(-7.0F, -4.0F, -8.0F, 14.0F, 9.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -22.0F, 0.2793F, 0.0F, 0.0F));
        p_hd_beak.addOrReplaceChild("hd_hook", CubeListBuilder.create()
                .texOffs(292, 196).addBox(-3.0F, -2.0F, -5.0F, 6.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 3.0F, -6.0F, 0.5934F, 0.0F, 0.0F));
        PartDefinition p_hd_browl = p_head.addOrReplaceChild("hd_browl", CubeListBuilder.create()
                .texOffs(634, 170).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 5.0F, 16.0F), PartPose.offsetAndRotation(9.0F, -9.0F, -9.0F, 0.1047F, 0.1396F, 0.4189F));
        p_hd_browl.addOrReplaceChild("hd_spl", CubeListBuilder.create()
                .texOffs(722, 196).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, -0.6981F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cheekl", CubeListBuilder.create()
                .texOffs(358, 170).addBox(-2.0F, -5.0F, -6.0F, 4.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(11.0F, 1.0F, 3.0F, 0.0F, -0.2443F, 0.0F));
        PartDefinition p_hd_browr = p_head.addOrReplaceChild("hd_browr", CubeListBuilder.create()
                .texOffs(682, 170).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 5.0F, 16.0F), PartPose.offsetAndRotation(-9.0F, -9.0F, -9.0F, 0.1047F, -0.1396F, -0.4189F));
        p_hd_browr.addOrReplaceChild("hd_spr", CubeListBuilder.create()
                .texOffs(734, 196).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, -0.6981F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cheekr", CubeListBuilder.create()
                .texOffs(390, 170).addBox(-2.0F, -5.0F, -6.0F, 4.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(-11.0F, 1.0F, 3.0F, 0.0F, 0.2443F, 0.0F));
        p_head.addOrReplaceChild("hd_cr0", CubeListBuilder.create()
                .texOffs(1006, 170).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -2.0F, -0.5236F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cr1", CubeListBuilder.create()
                .texOffs(462, 196).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 5.0F, -0.5236F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cr2", CubeListBuilder.create()
                .texOffs(478, 196).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 12.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(736, 83).addBox(-9.0F, -1.0F, -25.0F, 18.0F, 6.0F, 32.0F)
                .texOffs(940, 134).addBox(-7.0F, -2.4F, -24.0F, 14.0F, 2.0F, 24.0F)
                .texOffs(730, 170).addBox(6.6F, -3.4F, -24.0F, 2.0F, 3.0F, 18.0F, new CubeDeformation(0.06F))
                .texOffs(770, 170).addBox(-8.6F, -3.4F, -24.0F, 2.0F, 3.0F, 18.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_hook", CubeListBuilder.create()
                .texOffs(440, 196).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -24.0F, -0.4538F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_bl", CubeListBuilder.create()
                .texOffs(1014, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(5.0F, 5.0F, -8.0F, 0.5236F, 0.0F, -0.2094F));
        p_jaw.addOrReplaceChild("jw_br", CubeListBuilder.create()
                .texOffs(1016, 134).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, 5.0F, -8.0F, 0.5236F, 0.0F, 0.2094F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(464, 134).addBox(-8.0F, -8.0F, -15.0F, 16.0F, 16.0F, 17.0F)
                .texOffs(314, 196).addBox(-5.0F, -11.0F, -12.0F, 10.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_o", CubeListBuilder.create()
                .texOffs(530, 134).addBox(-8.0F, -8.0F, -14.0F, 16.0F, 16.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_neck.addOrReplaceChild("nk_s", CubeListBuilder.create()
                .texOffs(494, 196).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -10.0F, -7.0F, -0.4887F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fl", CubeListBuilder.create()
                .texOffs(192, 196).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(8.0F, 4.0F, -7.0F, 0.0F, 0.0F, -0.3491F));
        p_neck.addOrReplaceChild("nk_fr", CubeListBuilder.create()
                .texOffs(214, 196).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(-8.0F, 4.0F, -7.0F, 0.0F, 0.0F, 0.3491F));
        PartDefinition p_flipper_arm = root.addOrReplaceChild("flipper_arm", CubeListBuilder.create()
                .texOffs(524, 0).addBox(-7.0F, -7.0F, -40.0F, 14.0F, 14.0F, 43.0F)
                .texOffs(770, 196).addBox(-8.0F, -8.0F, -10.0F, 16.0F, 3.0F, 6.0F)
                .texOffs(814, 196).addBox(-7.0F, -7.6F, -22.0F, 14.0F, 3.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(854, 196).addBox(-6.0F, -7.2F, -34.0F, 12.0F, 3.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_arm.addOrReplaceChild("fa_o", CubeListBuilder.create()
                .texOffs(810, 0).addBox(-7.0F, -7.0F, -38.0F, 14.0F, 14.0F, 40.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_flipper_l = root.addOrReplaceChild("flipper_l", CubeListBuilder.create()
                .texOffs(592, 134).addBox(-9.0F, -3.0F, -22.0F, 20.0F, 6.0F, 24.0F)
                .texOffs(368, 83).addBox(-11.0F, -2.5F, -58.0F, 34.0F, 5.0F, 38.0F)
                .texOffs(470, 170).addBox(-9.0F, -2.0F, -74.0F, 24.0F, 4.0F, 17.0F)
                .texOffs(256, 0).addBox(-9.0F, -5.0F, -60.0F, 9.0F, 4.0F, 58.0F, new CubeDeformation(0.06F))
                .texOffs(140, 134).addBox(-9.0F, 2.0F, -56.0F, 30.0F, 1.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl0", CubeListBuilder.create()
                .texOffs(558, 196).addBox(-1.8F, -1.6F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(-4.0F, 0.0F, -73.0F, 0.0F, 0.2443F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl1", CubeListBuilder.create()
                .texOffs(580, 196).addBox(-1.8F, -1.6F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offset(4.0F, 0.0F, -73.0F));
        p_flipper_l.addOrReplaceChild("fl_cl2", CubeListBuilder.create()
                .texOffs(602, 196).addBox(-1.8F, -1.6F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(12.0F, 0.0F, -73.0F, 0.0F, -0.2443F, 0.0F));
        root.addOrReplaceChild("soft_l", CubeListBuilder.create()
                .texOffs(768, 134).addBox(3.0F, -3.7F, -52.0F, 17.0F, 1.0F, 26.0F)
                .texOffs(352, 196).addBox(6.0F, -3.9F, -66.0F, 11.0F, 1.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_flipper_r = root.addOrReplaceChild("flipper_r", CubeListBuilder.create()
                .texOffs(680, 134).addBox(-11.0F, -3.0F, -22.0F, 20.0F, 6.0F, 24.0F)
                .texOffs(512, 83).addBox(-23.0F, -2.5F, -58.0F, 34.0F, 5.0F, 38.0F)
                .texOffs(552, 170).addBox(-15.0F, -2.0F, -74.0F, 24.0F, 4.0F, 17.0F)
                .texOffs(390, 0).addBox(0.0F, -5.0F, -60.0F, 9.0F, 4.0F, 58.0F, new CubeDeformation(0.06F))
                .texOffs(268, 134).addBox(-21.0F, 2.0F, -56.0F, 30.0F, 1.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr0", CubeListBuilder.create()
                .texOffs(624, 196).addBox(-1.8F, -1.6F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(4.0F, 0.0F, -73.0F, 0.0F, -0.2443F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr1", CubeListBuilder.create()
                .texOffs(646, 196).addBox(-1.8F, -1.6F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offset(-4.0F, 0.0F, -73.0F));
        p_flipper_r.addOrReplaceChild("fl_cr2", CubeListBuilder.create()
                .texOffs(668, 196).addBox(-1.8F, -1.6F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(-12.0F, 0.0F, -73.0F, 0.0F, 0.2443F, 0.0F));
        root.addOrReplaceChild("soft_r", CubeListBuilder.create()
                .texOffs(854, 134).addBox(-20.0F, -3.7F, -52.0F, 17.0F, 1.0F, 26.0F)
                .texOffs(396, 196).addBox(-17.0F, -3.9F, -66.0F, 11.0F, 1.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(120, 170).addBox(-6.0F, -5.0F, -13.0F, 12.0F, 10.0F, 15.0F)
                .texOffs(104, 196).addBox(-8.0F, -8.0F, -12.0F, 16.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl_o", CubeListBuilder.create()
                .texOffs(976, 83).addBox(-5.4F, -5.4F, -12.0F, 11.0F, 11.0F, 13.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_tail.addOrReplaceChild("tl_s", CubeListBuilder.create()
                .texOffs(962, 170).addBox(-1.5F, -9.0F, -3.0F, 3.0F, 11.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.4538F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl_sl", CubeListBuilder.create()
                .texOffs(746, 196).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(5.0F, -4.0F, -6.0F, -0.3491F, 0.0F, 0.8029F));
        p_tail.addOrReplaceChild("tl_sr", CubeListBuilder.create()
                .texOffs(758, 196).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(-5.0F, -4.0F, -6.0F, -0.3491F, 0.0F, -0.8029F));
        PartDefinition p_tail_tip = root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(64, 170).addBox(-5.0F, -4.0F, -16.0F, 10.0F, 8.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail_tip.addOrReplaceChild("tt_c", CubeListBuilder.create()
                .texOffs(422, 170).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tt_0 = p_tail_tip.addOrReplaceChild("tt_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 0.7854F));
        p_tt_0.addOrReplaceChild("tt_a0", CubeListBuilder.create()
                .texOffs(510, 196).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_1 = p_tail_tip.addOrReplaceChild("tt_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 2.356F));
        p_tt_1.addOrReplaceChild("tt_a1", CubeListBuilder.create()
                .texOffs(522, 196).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_2 = p_tail_tip.addOrReplaceChild("tt_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 3.927F));
        p_tt_2.addOrReplaceChild("tt_a2", CubeListBuilder.create()
                .texOffs(534, 196).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_3 = p_tail_tip.addOrReplaceChild("tt_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 5.498F));
        p_tt_3.addOrReplaceChild("tt_a3", CubeListBuilder.create()
                .texOffs(546, 196).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_scute = root.addOrReplaceChild("scute", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-24.0F, -4.0F, -38.0F, 48.0F, 7.0F, 44.0F)
                .texOffs(836, 83).addBox(-19.0F, -7.0F, -30.0F, 38.0F, 4.0F, 32.0F)
                .texOffs(220, 170).addBox(-13.0F, -9.0F, -22.0F, 26.0F, 3.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scute.addOrReplaceChild("sc_e", CubeListBuilder.create()
                .texOffs(858, 170).addBox(-20.0F, -3.0F, -10.0F, 40.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -36.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition p_scute_horn = root.addOrReplaceChild("scute_horn", CubeListBuilder.create()
                .texOffs(184, 83).addBox(-24.0F, -4.0F, -38.0F, 48.0F, 7.0F, 44.0F)
                .texOffs(0, 134).addBox(-19.0F, -7.0F, -30.0F, 38.0F, 4.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_sh_a = p_scute_horn.addOrReplaceChild("sh_a", CubeListBuilder.create()
                .texOffs(396, 134).addBox(-9.0F, -14.0F, -8.0F, 18.0F, 17.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -16.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_sh_b = p_sh_a.addOrReplaceChild("sh_b", CubeListBuilder.create()
                .texOffs(174, 170).addBox(-6.0F, -11.0F, -5.0F, 12.0F, 13.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_sh_b.addOrReplaceChild("sh_c", CubeListBuilder.create()
                .texOffs(982, 170).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_scute_horn.addOrReplaceChild("sh_e", CubeListBuilder.create()
                .texOffs(0, 196).addBox(-20.0F, -3.0F, -10.0F, 40.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -36.0F, 0.2443F, 0.0F, 0.0F));
        root.addOrReplaceChild("hump", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-30.0F, -13.0F, -34.0F, 60.0F, 15.0F, 68.0F)
                .texOffs(638, 0).addBox(-20.0F, -20.0F, -23.0F, 40.0F, 8.0F, 46.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(312, 170).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 18.0F, 5.0F)
                .texOffs(160, 196).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 4.0F)
                .texOffs(0, 214).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_0", CubeListBuilder.create()
                .texOffs(890, 196).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_1", CubeListBuilder.create()
                .texOffs(912, 196).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_charm.addOrReplaceChild("cm_2", CubeListBuilder.create()
                .texOffs(934, 196).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.094F));
        p_charm.addOrReplaceChild("cm_3", CubeListBuilder.create()
                .texOffs(956, 196).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_charm.addOrReplaceChild("cm_4", CubeListBuilder.create()
                .texOffs(978, 196).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.189F));
        p_charm.addOrReplaceChild("cm_5", CubeListBuilder.create()
                .texOffs(1000, 196).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
        return LayerDefinition.create(mesh, 1024, 256);
    }
}
