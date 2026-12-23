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
                .texOffs(0, 0).addBox(-15.0F, -15.0F, -16.0F, 30.0F, 28.0F, 30.0F)
                .texOffs(0, 58).addBox(-11.0F, -20.0F, -13.0F, 22.0F, 7.0F, 24.0F)
                .texOffs(418, 89).addBox(-11.0F, -7.0F, -20.0F, 22.0F, 17.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ch_pl = p_chest.addOrReplaceChild("ch_pl", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-3.0F, -5.0F, -12.0F, 7.0F, 17.0F, 23.0F)
                .texOffs(0, 116).addBox(-1.0F, 9.0F, -9.0F, 4.0F, 6.0F, 17.0F), PartPose.offsetAndRotation(14.0F, -11.0F, -3.0F, 0.0F, 0.0F, -0.2443F));
        p_ch_pl.addOrReplaceChild("ch_sl0", CubeListBuilder.create()
                .texOffs(412, 139).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(3.0F, -2.0F, -7.0F, 0.0F, 0.0F, 1.152F));
        p_ch_pl.addOrReplaceChild("ch_sl1", CubeListBuilder.create()
                .texOffs(432, 139).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(3.0F, -2.0F, 4.0F, 0.0F, 0.0F, 1.152F));
        PartDefinition p_ch_pr = p_chest.addOrReplaceChild("ch_pr", CubeListBuilder.create()
                .texOffs(278, 0).addBox(-3.0F, -5.0F, -12.0F, 7.0F, 17.0F, 23.0F)
                .texOffs(42, 116).addBox(-2.0F, 9.0F, -9.0F, 4.0F, 6.0F, 17.0F), PartPose.offsetAndRotation(-14.0F, -11.0F, -3.0F, 0.0F, 0.0F, 0.2443F));
        p_ch_pr.addOrReplaceChild("ch_sr0", CubeListBuilder.create()
                .texOffs(452, 139).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(-3.0F, -2.0F, -7.0F, 0.0F, 0.0F, -1.152F));
        p_ch_pr.addOrReplaceChild("ch_sr1", CubeListBuilder.create()
                .texOffs(472, 139).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(-3.0F, -2.0F, 4.0F, 0.0F, 0.0F, -1.152F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-12.0F, -12.0F, -13.0F, 24.0F, 23.0F, 25.0F)
                .texOffs(344, 89).addBox(-9.0F, -15.0F, -10.0F, 18.0F, 5.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_pl", CubeListBuilder.create()
                .texOffs(92, 58).addBox(-2.0F, -4.0F, -9.0F, 5.0F, 13.0F, 18.0F), PartPose.offsetAndRotation(11.0F, -7.0F, 1.0F, 0.0F, 0.0F, -0.2094F));
        p_hips.addOrReplaceChild("hp_pr", CubeListBuilder.create()
                .texOffs(138, 58).addBox(-2.0F, -4.0F, -9.0F, 5.0F, 13.0F, 18.0F), PartPose.offsetAndRotation(-11.0F, -7.0F, 1.0F, 0.0F, 0.0F, 0.2094F));
        root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(338, 0).addBox(-13.0F, -13.0F, -7.0F, 26.0F, 24.0F, 14.0F)
                .texOffs(242, 139).addBox(-5.0F, -15.0F, -6.0F, 10.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(418, 0).addBox(-9.0F, -11.0F, -10.0F, 18.0F, 21.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(184, 58).addBox(-8.0F, -8.0F, -9.0F, 16.0F, 14.0F, 16.0F)
                .texOffs(234, 116).addBox(-6.0F, -4.0F, -18.0F, 12.0F, 10.0F, 10.0F, new CubeDeformation(0.06F))
                .texOffs(170, 116).addBox(-9.0F, -11.0F, -11.0F, 18.0F, 6.0F, 14.0F)
                .texOffs(290, 156).addBox(-4.0F, -7.0F, -17.0F, 8.0F, 4.0F, 8.0F)
                .texOffs(494, 116).addBox(6.4F, -4.6F, -8.0F, 3.0F, 3.0F, 5.0F)
                .texOffs(468, 156).addBox(1.5F, -1.0F, -18.6F, 3.0F, 3.0F, 2.0F)
                .texOffs(436, 156).addBox(-9.4F, -4.6F, -8.0F, 3.0F, 3.0F, 5.0F)
                .texOffs(478, 156).addBox(-4.5F, -1.0F, -18.6F, 3.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_b", CubeListBuilder.create()
                .texOffs(214, 139).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -12.0F, 0.2793F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(84, 116).addBox(-5.0F, -1.0F, -15.0F, 10.0F, 5.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ear", CubeListBuilder.create()
                .texOffs(230, 156).addBox(-2.5F, -1.0F, -10.0F, 5.0F, 2.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_l = root.addOrReplaceChild("horn_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hr_0l = p_horn_l.addOrReplaceChild("hr_0l", CubeListBuilder.create()
                .texOffs(364, 58).addBox(-6.5F, -13.0F, -6.5F, 13.0F, 15.0F, 13.0F)
                .texOffs(316, 116).addBox(-7.5F, -7.8F, -7.5F, 15.0F, 3.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5236F, 0.0F, 1.361F));
        PartDefinition p_hr_1l = p_hr_0l.addOrReplaceChild("hr_1l", CubeListBuilder.create()
                .texOffs(54, 89).addBox(-6.0F, -13.0F, -6.0F, 12.0F, 15.0F, 12.0F)
                .texOffs(0, 139).addBox(-7.0F, -7.8F, -7.0F, 14.0F, 3.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.8029F, 0.0F, -0.2793F));
        PartDefinition p_hr_2l = p_hr_1l.addOrReplaceChild("hr_2l", CubeListBuilder.create()
                .texOffs(468, 58).addBox(-5.0F, -13.0F, -5.0F, 10.0F, 15.0F, 10.0F)
                .texOffs(286, 139).addBox(-6.0F, -7.8F, -6.0F, 12.0F, 3.0F, 12.0F), PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.9425F, 0.0F, -0.1745F));
        PartDefinition p_hr_3l = p_hr_2l.addOrReplaceChild("hr_3l", CubeListBuilder.create()
                .texOffs(474, 89).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 14.0F, 8.0F)
                .texOffs(150, 156).addBox(-5.0F, -7.2F, -5.0F, 10.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 1.012F, 0.0F, 0.1047F));
        p_hr_3l.addOrReplaceChild("hr_4l", CubeListBuilder.create()
                .texOffs(482, 0).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -10.5F, 0.0F, 0.9425F, 0.0F, 0.3491F));
        PartDefinition p_horn_r = root.addOrReplaceChild("horn_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hr_0r = p_horn_r.addOrReplaceChild("hr_0r", CubeListBuilder.create()
                .texOffs(416, 58).addBox(-6.5F, -13.0F, -6.5F, 13.0F, 15.0F, 13.0F)
                .texOffs(376, 116).addBox(-7.5F, -7.8F, -7.5F, 15.0F, 3.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5236F, 0.0F, -1.361F));
        PartDefinition p_hr_1r = p_hr_0r.addOrReplaceChild("hr_1r", CubeListBuilder.create()
                .texOffs(102, 89).addBox(-6.0F, -13.0F, -6.0F, 12.0F, 15.0F, 12.0F)
                .texOffs(56, 139).addBox(-7.0F, -7.8F, -7.0F, 14.0F, 3.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.8029F, 0.0F, 0.2793F));
        PartDefinition p_hr_2r = p_hr_1r.addOrReplaceChild("hr_2r", CubeListBuilder.create()
                .texOffs(304, 89).addBox(-5.0F, -13.0F, -5.0F, 10.0F, 15.0F, 10.0F)
                .texOffs(334, 139).addBox(-6.0F, -7.8F, -6.0F, 12.0F, 3.0F, 12.0F), PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.9425F, 0.0F, 0.1745F));
        PartDefinition p_hr_3r = p_hr_2r.addOrReplaceChild("hr_3r", CubeListBuilder.create()
                .texOffs(138, 116).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 14.0F, 8.0F)
                .texOffs(190, 156).addBox(-5.0F, -7.2F, -5.0F, 10.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 1.012F, 0.0F, -0.1047F));
        p_hr_3r.addOrReplaceChild("hr_4r", CubeListBuilder.create()
                .texOffs(436, 116).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -10.5F, 0.0F, 0.9425F, 0.0F, -0.3491F));
        root.addOrReplaceChild("bristle", CubeListBuilder.create()
                .texOffs(382, 139).addBox(-1.5F, -1.5F, -10.0F, 3.0F, 3.0F, 12.0F)
                .texOffs(452, 156).addBox(-1.0F, -1.0F, -15.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(248, 58).addBox(-5.5F, -5.5F, -17.0F, 11.0F, 11.0F, 18.0F)
                .texOffs(150, 89).addBox(-7.0F, -7.0F, -10.0F, 14.0F, 14.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(202, 89).addBox(-4.5F, -4.5F, -16.0F, 9.0F, 9.0F, 17.0F)
                .texOffs(0, 156).addBox(-5.5F, -7.0F, -5.0F, 11.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(306, 58).addBox(-5.5F, -5.5F, -17.0F, 11.0F, 11.0F, 18.0F)
                .texOffs(0, 89).addBox(-7.5F, -7.5F, -10.0F, 15.0F, 15.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(254, 89).addBox(-4.0F, -4.0F, -16.0F, 8.0F, 8.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(278, 116).addBox(-3.5F, -3.5F, -11.0F, 7.0F, 7.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(460, 116).addBox(-6.0F, -5.0F, -7.0F, 5.0F, 5.0F, 12.0F)
                .texOffs(112, 139).addBox(1.0F, -5.0F, -7.0F, 5.0F, 5.0F, 12.0F)
                .texOffs(40, 156).addBox(-5.0F, -7.0F, -5.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.06F))
                .texOffs(262, 156).addBox(-3.5F, -10.0F, -3.0F, 7.0F, 6.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(146, 139).addBox(-6.0F, -5.0F, -7.0F, 5.0F, 5.0F, 12.0F)
                .texOffs(180, 139).addBox(1.0F, -5.0F, -7.0F, 5.0F, 5.0F, 12.0F)
                .texOffs(80, 156).addBox(-5.0F, -7.0F, -5.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.06F))
                .texOffs(408, 156).addBox(-3.5F, -7.0F, -3.0F, 7.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(322, 156).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(120, 156).addBox(-4.0F, -3.0F, -6.0F, 8.0F, 7.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(366, 156).addBox(-8.0F, -2.0F, -2.0F, 16.0F, 5.0F, 5.0F)
                .texOffs(492, 139).addBox(-8.0F, -9.0F, -2.0F, 5.0F, 7.0F, 5.0F)
                .texOffs(346, 156).addBox(3.0F, -9.0F, -2.0F, 5.0F, 7.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
