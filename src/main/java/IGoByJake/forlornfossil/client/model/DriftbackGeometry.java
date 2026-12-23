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
                .texOffs(406, 0).addBox(-11.0F, -9.0F, -12.0F, 22.0F, 15.0F, 26.0F)
                .texOffs(144, 184).addBox(-9.0F, -8.0F, -24.0F, 18.0F, 12.0F, 14.0F)
                .texOffs(256, 235).addBox(-8.0F, 3.4F, -23.0F, 16.0F, 2.0F, 12.0F)
                .texOffs(136, 266).addBox(9.6F, -6.0F, -12.0F, 2.0F, 5.0F, 6.0F)
                .texOffs(152, 266).addBox(-11.6F, -6.0F, -12.0F, 2.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_o", CubeListBuilder.create()
                .texOffs(88, 108).addBox(-10.0F, -10.0F, -9.0F, 20.0F, 20.0F, 20.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_hd_beak = p_head.addOrReplaceChild("hd_beak", CubeListBuilder.create()
                .texOffs(334, 212).addBox(-7.0F, -4.0F, -8.0F, 14.0F, 9.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -22.0F, 0.2793F, 0.0F, 0.0F));
        p_hd_beak.addOrReplaceChild("hd_hook", CubeListBuilder.create()
                .texOffs(312, 235).addBox(-3.0F, -2.0F, -5.0F, 6.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 3.0F, -6.0F, 0.5934F, 0.0F, 0.0F));
        PartDefinition p_hd_browl = p_head.addOrReplaceChild("hd_browl", CubeListBuilder.create()
                .texOffs(158, 212).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 5.0F, 16.0F), PartPose.offsetAndRotation(9.0F, -9.0F, -9.0F, 0.1047F, 0.1396F, 0.4189F));
        p_hd_browl.addOrReplaceChild("hd_spl", CubeListBuilder.create()
                .texOffs(498, 253).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, -0.6981F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cheekl", CubeListBuilder.create()
                .texOffs(46, 212).addBox(-2.0F, -5.0F, -6.0F, 4.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(11.0F, 1.0F, 3.0F, 0.0F, -0.2443F, 0.0F));
        PartDefinition p_hd_browr = p_head.addOrReplaceChild("hd_browr", CubeListBuilder.create()
                .texOffs(206, 212).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 5.0F, 16.0F), PartPose.offsetAndRotation(-9.0F, -9.0F, -9.0F, 0.1047F, -0.1396F, -0.4189F));
        p_hd_browr.addOrReplaceChild("hd_spr", CubeListBuilder.create()
                .texOffs(168, 266).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, -0.6981F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cheekr", CubeListBuilder.create()
                .texOffs(78, 212).addBox(-2.0F, -5.0F, -6.0F, 4.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(-11.0F, 1.0F, 3.0F, 0.0F, 0.2443F, 0.0F));
        p_head.addOrReplaceChild("hd_cr0", CubeListBuilder.create()
                .texOffs(496, 57).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -2.0F, -0.5236F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cr1", CubeListBuilder.create()
                .texOffs(198, 253).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 5.0F, -0.5236F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cr2", CubeListBuilder.create()
                .texOffs(214, 253).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 12.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(168, 108).addBox(-9.0F, -1.0F, -25.0F, 18.0F, 6.0F, 32.0F)
                .texOffs(68, 184).addBox(-7.0F, -2.4F, -24.0F, 14.0F, 2.0F, 24.0F)
                .texOffs(254, 212).addBox(6.6F, -3.4F, -24.0F, 2.0F, 3.0F, 18.0F)
                .texOffs(294, 212).addBox(-8.6F, -3.4F, -24.0F, 2.0F, 3.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_hook", CubeListBuilder.create()
                .texOffs(176, 253).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -24.0F, -0.4538F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_bl", CubeListBuilder.create()
                .texOffs(502, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(5.0F, 5.0F, -8.0F, 0.5236F, 0.0F, -0.2094F));
        p_jaw.addOrReplaceChild("jw_br", CubeListBuilder.create()
                .texOffs(502, 148).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, 5.0F, -8.0F, 0.5236F, 0.0F, 0.2094F));
        root.addOrReplaceChild("lure", CubeListBuilder.create()
                .texOffs(152, 253).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(348, 148).addBox(-8.0F, -8.0F, -15.0F, 16.0F, 16.0F, 17.0F)
                .texOffs(334, 235).addBox(-5.0F, -11.0F, -12.0F, 10.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_o", CubeListBuilder.create()
                .texOffs(448, 108).addBox(-8.0F, -8.0F, -14.0F, 16.0F, 16.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_neck.addOrReplaceChild("nk_s", CubeListBuilder.create()
                .texOffs(230, 253).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -10.0F, -7.0F, -0.4887F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fl", CubeListBuilder.create()
                .texOffs(212, 235).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(8.0F, 4.0F, -7.0F, 0.0F, 0.0F, -0.3491F));
        p_neck.addOrReplaceChild("nk_fr", CubeListBuilder.create()
                .texOffs(234, 235).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(-8.0F, 4.0F, -7.0F, 0.0F, 0.0F, 0.3491F));
        PartDefinition p_flipper_arm = root.addOrReplaceChild("flipper_arm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -7.0F, -40.0F, 14.0F, 14.0F, 43.0F)
                .texOffs(26, 253).addBox(-6.0F, -9.6F, -34.0F, 12.0F, 3.0F, 9.0F)
                .texOffs(68, 253).addBox(-6.0F, -9.6F, -22.0F, 12.0F, 3.0F, 9.0F)
                .texOffs(110, 253).addBox(-6.0F, -9.6F, -10.0F, 12.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_arm.addOrReplaceChild("fa_o", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-7.0F, -7.0F, -38.0F, 14.0F, 14.0F, 40.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_flipper_l = root.addOrReplaceChild("flipper_l", CubeListBuilder.create()
                .texOffs(408, 57).addBox(-6.0F, -4.0F, -30.0F, 12.0F, 8.0F, 32.0F)
                .texOffs(184, 57).addBox(-5.0F, -2.5F, -74.0F, 10.0F, 5.0F, 46.0F)
                .texOffs(268, 108).addBox(5.0F, -2.0F, -36.0F, 11.0F, 4.0F, 34.0F)
                .texOffs(414, 148).addBox(5.0F, -1.5F, -60.0F, 9.0F, 3.0F, 25.0F)
                .texOffs(136, 235).addBox(5.0F, -1.0F, -72.0F, 6.0F, 2.0F, 13.0F)
                .texOffs(294, 253).addBox(-4.0F, -5.4F, -10.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(328, 253).addBox(-4.0F, -5.0F, -22.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(362, 253).addBox(-4.0F, -4.6F, -34.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(396, 253).addBox(-4.0F, -4.2F, -46.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(430, 253).addBox(-4.0F, -3.8F, -58.0F, 8.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl0", CubeListBuilder.create()
                .texOffs(372, 235).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(-5.0F, 0.0F, -40.0F, 0.0F, 0.6283F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl1", CubeListBuilder.create()
                .texOffs(398, 235).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(-5.0F, 0.0F, -54.0F, 0.0F, 0.6283F, 0.0F));
        p_flipper_l.addOrReplaceChild("fl_cl2", CubeListBuilder.create()
                .texOffs(424, 235).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(-5.0F, 0.0F, -68.0F, 0.0F, 0.6283F, 0.0F));
        PartDefinition p_flipper_r = root.addOrReplaceChild("flipper_r", CubeListBuilder.create()
                .texOffs(0, 108).addBox(-6.0F, -4.0F, -30.0F, 12.0F, 8.0F, 32.0F)
                .texOffs(296, 57).addBox(-5.0F, -2.5F, -74.0F, 10.0F, 5.0F, 46.0F)
                .texOffs(358, 108).addBox(-16.0F, -2.0F, -36.0F, 11.0F, 4.0F, 34.0F)
                .texOffs(0, 184).addBox(-16.0F, -1.5F, -60.0F, 9.0F, 3.0F, 25.0F)
                .texOffs(174, 235).addBox(-11.0F, -1.0F, -72.0F, 6.0F, 2.0F, 13.0F)
                .texOffs(464, 253).addBox(-4.0F, -5.4F, -10.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(0, 266).addBox(-4.0F, -5.0F, -22.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(34, 266).addBox(-4.0F, -4.6F, -34.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(68, 266).addBox(-4.0F, -4.2F, -46.0F, 8.0F, 2.0F, 9.0F)
                .texOffs(102, 266).addBox(-4.0F, -3.8F, -58.0F, 8.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr0", CubeListBuilder.create()
                .texOffs(450, 235).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(5.0F, 0.0F, -40.0F, 0.0F, -0.6283F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr1", CubeListBuilder.create()
                .texOffs(476, 235).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(5.0F, 0.0F, -54.0F, 0.0F, -0.6283F, 0.0F));
        p_flipper_r.addOrReplaceChild("fl_cr2", CubeListBuilder.create()
                .texOffs(0, 253).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(5.0F, 0.0F, -68.0F, 0.0F, -0.6283F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(264, 184).addBox(-6.0F, -5.0F, -13.0F, 12.0F, 10.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl_o", CubeListBuilder.create()
                .texOffs(318, 184).addBox(-5.4F, -5.4F, -12.0F, 11.0F, 11.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_tail.addOrReplaceChild("tl_s", CubeListBuilder.create()
                .texOffs(482, 148).addBox(-1.5F, -9.0F, -3.0F, 3.0F, 11.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.4538F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl_sl", CubeListBuilder.create()
                .texOffs(180, 266).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(5.0F, -4.0F, -6.0F, -0.3491F, 0.0F, 0.8029F));
        p_tail.addOrReplaceChild("tl_sr", CubeListBuilder.create()
                .texOffs(192, 266).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(-5.0F, -4.0F, -6.0F, -0.3491F, 0.0F, -0.8029F));
        PartDefinition p_tail_tip = root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(208, 184).addBox(-5.0F, -4.0F, -16.0F, 10.0F, 8.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail_tip.addOrReplaceChild("tt_c", CubeListBuilder.create()
                .texOffs(110, 212).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tt_0 = p_tail_tip.addOrReplaceChild("tt_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 0.7854F));
        p_tt_0.addOrReplaceChild("tt_a0", CubeListBuilder.create()
                .texOffs(246, 253).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_1 = p_tail_tip.addOrReplaceChild("tt_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 2.356F));
        p_tt_1.addOrReplaceChild("tt_a1", CubeListBuilder.create()
                .texOffs(258, 253).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_2 = p_tail_tip.addOrReplaceChild("tt_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 3.927F));
        p_tt_2.addOrReplaceChild("tt_a2", CubeListBuilder.create()
                .texOffs(270, 253).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tt_3 = p_tail_tip.addOrReplaceChild("tt_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 5.498F));
        p_tt_3.addOrReplaceChild("tt_a3", CubeListBuilder.create()
                .texOffs(282, 253).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_scute = root.addOrReplaceChild("scute", CubeListBuilder.create()
                .texOffs(222, 0).addBox(-24.0F, -4.0F, -38.0F, 48.0F, 7.0F, 44.0F)
                .texOffs(0, 148).addBox(-19.0F, -7.0F, -30.0F, 38.0F, 4.0F, 32.0F)
                .texOffs(412, 184).addBox(-13.0F, -9.0F, -22.0F, 26.0F, 3.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scute.addOrReplaceChild("sc_e", CubeListBuilder.create()
                .texOffs(382, 212).addBox(-20.0F, -3.0F, -10.0F, 40.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -36.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition p_scute_horn = root.addOrReplaceChild("scute_horn", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-24.0F, -4.0F, -38.0F, 48.0F, 7.0F, 44.0F)
                .texOffs(140, 148).addBox(-19.0F, -7.0F, -30.0F, 38.0F, 4.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_sh_a = p_scute_horn.addOrReplaceChild("sh_a", CubeListBuilder.create()
                .texOffs(280, 148).addBox(-9.0F, -14.0F, -8.0F, 18.0F, 17.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -16.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_sh_b = p_sh_a.addOrReplaceChild("sh_b", CubeListBuilder.create()
                .texOffs(366, 184).addBox(-6.0F, -11.0F, -5.0F, 12.0F, 13.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_sh_b.addOrReplaceChild("sh_c", CubeListBuilder.create()
                .texOffs(486, 212).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_scute_horn.addOrReplaceChild("sh_e", CubeListBuilder.create()
                .texOffs(0, 235).addBox(-20.0F, -3.0F, -10.0F, 40.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -36.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(0, 212).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 18.0F, 5.0F)
                .texOffs(104, 235).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 4.0F)
                .texOffs(336, 266).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_0", CubeListBuilder.create()
                .texOffs(204, 266).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_1", CubeListBuilder.create()
                .texOffs(226, 266).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_charm.addOrReplaceChild("cm_2", CubeListBuilder.create()
                .texOffs(248, 266).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.094F));
        p_charm.addOrReplaceChild("cm_3", CubeListBuilder.create()
                .texOffs(270, 266).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_charm.addOrReplaceChild("cm_4", CubeListBuilder.create()
                .texOffs(292, 266).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.189F));
        p_charm.addOrReplaceChild("cm_5", CubeListBuilder.create()
                .texOffs(314, 266).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
