package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class FerroxAzurGeometry {
    private FerroxAzurGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.5F, -8.0F, -10.0F, 15.0F, 16.0F, 19.0F)
                .texOffs(352, 35).addBox(-5.0F, -13.0F, -8.0F, 10.0F, 3.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-7.5F, -7.5F, -9.85F, 15.0F, 15.0F, 19.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_chest.addOrReplaceChild("ch_mane", CubeListBuilder.create()
                .texOffs(256, 0).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 19.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -7.0F, -0.1745F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_pll", CubeListBuilder.create()
                .texOffs(308, 0).addBox(-1.0F, -6.0F, -7.0F, 2.0F, 12.0F, 13.0F), PartPose.offsetAndRotation(8.4F, -1.0F, -3.0F, 0.0F, 0.1396F, -0.1047F));
        p_chest.addOrReplaceChild("ch_plr", CubeListBuilder.create()
                .texOffs(338, 0).addBox(-1.0F, -6.0F, -7.0F, 2.0F, 12.0F, 13.0F), PartPose.offsetAndRotation(-8.4F, -1.0F, -3.0F, 0.0F, -0.1396F, 0.1047F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-6.5F, -7.0F, -9.0F, 13.0F, 14.0F, 17.0F)
                .texOffs(142, 58).addBox(-4.0F, -11.0F, -7.0F, 8.0F, 3.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp", CubeListBuilder.create()
                .texOffs(196, 0).addBox(-6.5F, -6.5F, -8.85F, 13.0F, 13.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_hips.addOrReplaceChild("hp_pll", CubeListBuilder.create()
                .texOffs(42, 35).addBox(-1.0F, -5.0F, -6.0F, 2.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(7.6F, 0.0F, 0.0F, 0.0F, -0.1047F, -0.1047F));
        p_hips.addOrReplaceChild("hp_plr", CubeListBuilder.create()
                .texOffs(70, 35).addBox(-1.0F, -5.0F, -6.0F, 2.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(-7.6F, 0.0F, 0.0F, 0.0F, 0.1047F, 0.1047F));
        PartDefinition p_spine = root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(368, 0).addBox(-7.0F, -7.0F, -5.0F, 14.0F, 14.0F, 10.0F)
                .texOffs(358, 75).addBox(-3.0F, -10.0F, -4.0F, 6.0F, 3.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_spine.addOrReplaceChild("sp_o", CubeListBuilder.create()
                .texOffs(98, 35).addBox(-6.4F, -6.4F, -4.6F, 13.0F, 13.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-5.5F, -6.0F, -8.0F, 11.0F, 13.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_o", CubeListBuilder.create()
                .texOffs(404, 35).addBox(-5.4F, -5.4F, -7.0F, 11.0F, 11.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(314, 35).addBox(-4.0F, -4.0F, -7.0F, 8.0F, 9.0F, 11.0F)
                .texOffs(406, 89).addBox(3.2F, -2.4F, -5.4F, 2.0F, 2.0F, 3.0F)
                .texOffs(416, 89).addBox(-5.2F, -2.4F, -5.4F, 2.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_nose", CubeListBuilder.create()
                .texOffs(434, 58).addBox(-3.0F, -3.2F, -7.0F, 6.0F, 6.0F, 8.0F)
                .texOffs(392, 89).addBox(-2.5F, -3.6F, -8.0F, 5.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.5F, -6.0F, 0.2443F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_brow", CubeListBuilder.create()
                .texOffs(324, 75).addBox(-4.5F, -2.0F, -4.0F, 9.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -4.0F, 0.5585F, 0.0F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(344, 58).addBox(-2.4F, -0.5F, -11.0F, 5.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_b", CubeListBuilder.create()
                .texOffs(362, 89).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -8.0F, 0.2443F, 0.0F, 0.0F));
        root.addOrReplaceChild("ear", CubeListBuilder.create()
                .texOffs(324, 89).addBox(-1.5F, -0.5F, -7.0F, 3.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_l = root.addOrReplaceChild("horn_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hr_0l = p_horn_l.addOrReplaceChild("hr_0l", CubeListBuilder.create()
                .texOffs(184, 58).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(180, 75).addBox(-4.5F, -6.0F, -4.5F, 9.0F, 2.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 1.292F));
        PartDefinition p_hr_1l = p_hr_0l.addOrReplaceChild("hr_1l", CubeListBuilder.create()
                .texOffs(216, 58).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(216, 75).addBox(-4.5F, -6.0F, -4.5F, 9.0F, 2.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.5236F, 0.0F, -0.2793F));
        PartDefinition p_hr_2l = p_hr_1l.addOrReplaceChild("hr_2l", CubeListBuilder.create()
                .texOffs(378, 58).addBox(-3.7F, -7.0F, -3.7F, 7.0F, 8.0F, 7.0F)
                .texOffs(60, 89).addBox(-4.2F, -6.0F, -4.2F, 8.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.7505F, 0.0F, -0.2443F));
        PartDefinition p_hr_3l = p_hr_2l.addOrReplaceChild("hr_3l", CubeListBuilder.create()
                .texOffs(462, 58).addBox(-3.5F, -6.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(92, 89).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.7505F, 0.0F, -0.1396F));
        PartDefinition p_hr_4l = p_hr_3l.addOrReplaceChild("hr_4l", CubeListBuilder.create()
                .texOffs(84, 75).addBox(-3.2F, -6.0F, -3.2F, 6.0F, 7.0F, 6.0F)
                .texOffs(268, 89).addBox(-3.7F, -5.0F, -3.7F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.7505F, 0.0F, 0.06981F));
        PartDefinition p_hr_5l = p_hr_4l.addOrReplaceChild("hr_5l", CubeListBuilder.create()
                .texOffs(108, 75).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.7505F, 0.0F, 0.1745F));
        p_hr_5l.addOrReplaceChild("hr_6l", CubeListBuilder.create()
                .texOffs(488, 75).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.7505F, 0.0F, 0.2094F));
        PartDefinition p_horn_r = root.addOrReplaceChild("horn_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hr_0r = p_horn_r.addOrReplaceChild("hr_0r", CubeListBuilder.create()
                .texOffs(248, 58).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(252, 75).addBox(-4.5F, -6.0F, -4.5F, 9.0F, 2.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, -1.292F));
        PartDefinition p_hr_1r = p_hr_0r.addOrReplaceChild("hr_1r", CubeListBuilder.create()
                .texOffs(280, 58).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(288, 75).addBox(-4.5F, -6.0F, -4.5F, 9.0F, 2.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.5236F, 0.0F, 0.2793F));
        PartDefinition p_hr_2r = p_hr_1r.addOrReplaceChild("hr_2r", CubeListBuilder.create()
                .texOffs(406, 58).addBox(-3.7F, -7.0F, -3.7F, 7.0F, 8.0F, 7.0F)
                .texOffs(124, 89).addBox(-4.2F, -6.0F, -4.2F, 8.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.7505F, 0.0F, 0.2443F));
        PartDefinition p_hr_3r = p_hr_2r.addOrReplaceChild("hr_3r", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-3.5F, -6.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(156, 89).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.7505F, 0.0F, 0.1396F));
        PartDefinition p_hr_4r = p_hr_3r.addOrReplaceChild("hr_4r", CubeListBuilder.create()
                .texOffs(132, 75).addBox(-3.2F, -6.0F, -3.2F, 6.0F, 7.0F, 6.0F)
                .texOffs(296, 89).addBox(-3.7F, -5.0F, -3.7F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.7505F, 0.0F, -0.06981F));
        PartDefinition p_hr_5r = p_hr_4r.addOrReplaceChild("hr_5r", CubeListBuilder.create()
                .texOffs(156, 75).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.7505F, 0.0F, -0.1745F));
        p_hr_5r.addOrReplaceChild("hr_6r", CubeListBuilder.create()
                .texOffs(0, 89).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.7505F, 0.0F, -0.2094F));
        root.addOrReplaceChild("bristle", CubeListBuilder.create()
                .texOffs(490, 58).addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 9.0F)
                .texOffs(426, 89).addBox(-0.5F, -0.5F, -11.0F, 1.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_arm = root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(416, 0).addBox(-2.5F, -2.5F, -18.0F, 5.0F, 5.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_arm.addOrReplaceChild("arm_m", CubeListBuilder.create()
                .texOffs(230, 35).addBox(-4.0F, -4.0F, -11.0F, 8.0F, 8.0F, 13.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_arm.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(478, 35).addBox(-3.36F, -3.36F, -10.0F, 6.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_forearm = root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(142, 35).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 18.0F)
                .texOffs(386, 75).addBox(-3.0F, -3.4F, -9.0F, 6.0F, 3.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_forearm.addOrReplaceChild("forearm_m", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-2.5F, -2.5F, -10.0F, 5.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_forearm.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(28, 75).addBox(-2.1F, -2.1F, -9.0F, 4.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_thigh = root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(464, 0).addBox(-3.0F, -3.0F, -17.0F, 6.0F, 6.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_thigh.addOrReplaceChild("thigh_m", CubeListBuilder.create()
                .texOffs(186, 35).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 12.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_thigh.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(442, 35).addBox(-4.2F, -4.2F, -9.0F, 8.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_shin = root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(272, 35).addBox(-2.0F, -2.0F, -16.0F, 4.0F, 4.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shin.addOrReplaceChild("shin_m", CubeListBuilder.create()
                .texOffs(34, 58).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 11.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_shin.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(56, 75).addBox(-2.52F, -2.52F, -8.0F, 5.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(312, 58).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(414, 75).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 4.0F, 7.0F)
                .texOffs(188, 89).addBox(-3.4F, -1.6F, -4.4F, 7.0F, 2.0F, 8.0F)
                .texOffs(346, 89).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(440, 75).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 4.0F, 7.0F)
                .texOffs(218, 89).addBox(-3.4F, -1.6F, -4.4F, 7.0F, 2.0F, 8.0F)
                .texOffs(376, 89).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(248, 89).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(466, 75).addBox(-2.5F, -2.0F, -5.0F, 5.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(102, 58).addBox(-9.0F, -10.0F, -2.0F, 5.0F, 12.0F, 5.0F)
                .texOffs(122, 58).addBox(4.0F, -10.0F, -2.0F, 5.0F, 12.0F, 5.0F)
                .texOffs(20, 89).addBox(-9.0F, -16.0F, -2.0F, 5.0F, 6.0F, 5.0F)
                .texOffs(40, 89).addBox(4.0F, -16.0F, -2.0F, 5.0F, 6.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_a", CubeListBuilder.create()
                .texOffs(68, 58).addBox(-6.0F, -6.0F, -2.5F, 12.0F, 12.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.5F, 0.0F, 0.0F, 0.7854F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
