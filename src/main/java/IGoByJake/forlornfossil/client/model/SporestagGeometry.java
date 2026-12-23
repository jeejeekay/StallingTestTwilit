package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class SporestagGeometry {
    private SporestagGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.5F, -12.5F, -14.0F, 21.0F, 25.0F, 25.0F)
                .texOffs(0, 108).addBox(-7.0F, -16.0F, -9.0F, 14.0F, 3.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-10.5F, -10.5F, -13.85F, 21.0F, 21.0F, 25.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_chest.addOrReplaceChild("ch_keel", CubeListBuilder.create()
                .texOffs(306, 50).addBox(-6.0F, -5.0F, -7.0F, 12.0F, 12.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 9.0F, -9.0F, 0.4189F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_shelf", CubeListBuilder.create()
                .texOffs(376, 129).addBox(-1.0F, -2.0F, -5.0F, 9.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(8.0F, -9.0F, 2.0F, 0.0F, 0.0F, 0.6632F));
        p_chest.addOrReplaceChild("ch_shelf2", CubeListBuilder.create()
                .texOffs(250, 146).addBox(-1.0F, -2.0F, -4.0F, 7.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(-8.0F, -11.0F, -4.0F, 0.0F, 3.142F, 0.5934F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(268, 0).addBox(-9.0F, -9.5F, -12.0F, 18.0F, 19.0F, 23.0F)
                .texOffs(0, 129).addBox(-6.0F, -14.0F, -8.0F, 12.0F, 3.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp", CubeListBuilder.create()
                .texOffs(350, 0).addBox(-9.0F, -9.0F, -11.85F, 18.0F, 18.0F, 23.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_hips.addOrReplaceChild("hp_shelf", CubeListBuilder.create()
                .texOffs(218, 146).addBox(-1.0F, -2.0F, -4.0F, 8.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(-7.0F, -8.0F, 5.0F, 0.0F, 3.142F, 0.733F));
        PartDefinition p_spine = root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(68, 82).addBox(-8.0F, -8.0F, -4.5F, 16.0F, 14.0F, 9.0F)
                .texOffs(414, 129).addBox(-5.0F, -11.0F, -4.0F, 10.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_spine.addOrReplaceChild("sp_o", CubeListBuilder.create()
                .texOffs(118, 82).addBox(-6.5F, -6.5F, -5.0F, 13.0F, 13.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(302, 82).addBox(-5.0F, -6.0F, -10.0F, 10.0F, 12.0F, 11.0F)
                .texOffs(158, 146).addBox(-3.0F, -8.0F, -9.0F, 6.0F, 3.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_o", CubeListBuilder.create()
                .texOffs(320, 108).addBox(-5.0F, -5.0F, -9.0F, 10.0F, 10.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("beard", CubeListBuilder.create()
                .texOffs(52, 129).addBox(-2.5F, -0.5F, -14.0F, 5.0F, 1.0F, 15.0F)
                .texOffs(448, 146).addBox(-1.5F, -0.5F, -18.0F, 3.0F, 1.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(164, 82).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 13.0F)
                .texOffs(60, 158).addBox(4.0F, -3.0F, -7.0F, 2.0F, 3.0F, 3.0F)
                .texOffs(70, 158).addBox(-6.0F, -3.0F, -7.0F, 2.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_o", CubeListBuilder.create()
                .texOffs(358, 108).addBox(-4.6F, -4.6F, -6.0F, 9.0F, 9.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -0.5F, -1.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hd_nose", CubeListBuilder.create()
                .texOffs(280, 108).addBox(-3.5F, -3.5F, -12.0F, 7.0F, 7.0F, 13.0F)
                .texOffs(464, 146).addBox(-3.0F, -3.9F, -13.4F, 6.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -0.5F, -7.0F, 0.1222F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_browl", CubeListBuilder.create()
                .texOffs(280, 146).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(4.4F, -4.0F, -5.0F, 0.0F, 0.0F, 0.384F));
        p_head.addOrReplaceChild("hd_browr", CubeListBuilder.create()
                .texOffs(302, 146).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(-4.4F, -4.0F, -5.0F, 0.0F, 0.0F, -0.384F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(64, 108).addBox(-3.0F, -0.5F, -17.0F, 6.0F, 3.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_b", CubeListBuilder.create()
                .texOffs(340, 146).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 2.4F, -12.0F, 0.3142F, 0.0F, 0.0F));
        root.addOrReplaceChild("ear", CubeListBuilder.create()
                .texOffs(270, 129).addBox(-2.5F, -0.5F, -11.0F, 5.0F, 2.0F, 12.0F)
                .texOffs(412, 146).addBox(-1.5F, -0.9F, -9.0F, 3.0F, 1.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_antler_l = root.addOrReplaceChild("antler_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_an_al = p_antler_l.addOrReplaceChild("an_al", CubeListBuilder.create()
                .texOffs(472, 50).addBox(-2.5F, -17.0F, -2.5F, 5.0F, 19.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.384F, 0.0F, 0.8378F));
        PartDefinition p_an_t1l = p_an_al.addOrReplaceChild("an_t1l", CubeListBuilder.create()
                .texOffs(500, 82).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -1.0F, 1.257F, 0.0F, -0.1745F));
        p_an_t1l.addOrReplaceChild("an_t1bl", CubeListBuilder.create()
                .texOffs(324, 146).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_an_bl = p_an_al.addOrReplaceChild("an_bl", CubeListBuilder.create()
                .texOffs(496, 0).addBox(-2.0F, -18.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, -0.2443F, 0.0F, -0.3491F));
        PartDefinition p_an_t2l = p_an_bl.addOrReplaceChild("an_t2l", CubeListBuilder.create()
                .texOffs(188, 129).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 1.047F, 0.0F, 0.3142F));
        p_an_t2l.addOrReplaceChild("an_t2bl", CubeListBuilder.create()
                .texOffs(202, 146).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        PartDefinition p_an_cl = p_an_bl.addOrReplaceChild("an_cl", CubeListBuilder.create()
                .texOffs(476, 82).addBox(-1.5F, -16.0F, -1.5F, 3.0F, 18.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, -0.2094F, 0.0F, -0.4538F));
        p_an_cl.addOrReplaceChild("an_t3l", CubeListBuilder.create()
                .texOffs(254, 129).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 13.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.8378F, 0.0F, 0.5236F));
        p_an_cl.addOrReplaceChild("an_t4l", CubeListBuilder.create()
                .texOffs(304, 129).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.5236F, 0.0F, 0.5934F));
        p_an_cl.addOrReplaceChild("an_t5l", CubeListBuilder.create()
                .texOffs(506, 108).addBox(-0.7F, -8.0F, -0.7F, 1.0F, 9.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.1745F, 0.0F, -0.2443F));
        p_an_bl.addOrReplaceChild("an_shl", CubeListBuilder.create()
                .texOffs(52, 146).addBox(-5.0F, -1.0F, -8.0F, 10.0F, 2.0F, 9.0F)
                .texOffs(352, 146).addBox(-4.0F, 0.6F, -7.0F, 8.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(1.0F, -12.0F, 1.0F, 0.0F, 1.571F, 0.3491F));
        PartDefinition p_antler_r = root.addOrReplaceChild("antler_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_an_ar = p_antler_r.addOrReplaceChild("an_ar", CubeListBuilder.create()
                .texOffs(492, 50).addBox(-2.5F, -17.0F, -2.5F, 5.0F, 19.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.384F, 0.0F, -0.8378F));
        PartDefinition p_an_t1r = p_an_ar.addOrReplaceChild("an_t1r", CubeListBuilder.create()
                .texOffs(200, 129).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -1.0F, 1.257F, 0.0F, 0.1745F));
        p_an_t1r.addOrReplaceChild("an_t1br", CubeListBuilder.create()
                .texOffs(332, 146).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_an_br = p_an_ar.addOrReplaceChild("an_br", CubeListBuilder.create()
                .texOffs(52, 82).addBox(-2.0F, -18.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, -0.2443F, 0.0F, 0.3491F));
        PartDefinition p_an_t2r = p_an_br.addOrReplaceChild("an_t2r", CubeListBuilder.create()
                .texOffs(212, 129).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 1.047F, 0.0F, -0.3142F));
        p_an_t2r.addOrReplaceChild("an_t2br", CubeListBuilder.create()
                .texOffs(210, 146).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        PartDefinition p_an_cr = p_an_br.addOrReplaceChild("an_cr", CubeListBuilder.create()
                .texOffs(488, 82).addBox(-1.5F, -16.0F, -1.5F, 3.0F, 18.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, -0.2094F, 0.0F, 0.4538F));
        p_an_cr.addOrReplaceChild("an_t3r", CubeListBuilder.create()
                .texOffs(262, 129).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 13.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.8378F, 0.0F, -0.5236F));
        p_an_cr.addOrReplaceChild("an_t4r", CubeListBuilder.create()
                .texOffs(312, 129).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.5236F, 0.0F, -0.5934F));
        p_an_cr.addOrReplaceChild("an_t5r", CubeListBuilder.create()
                .texOffs(508, 129).addBox(-0.7F, -8.0F, -0.7F, 1.0F, 9.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.1745F, 0.0F, 0.2443F));
        p_an_br.addOrReplaceChild("an_shr", CubeListBuilder.create()
                .texOffs(90, 146).addBox(-5.0F, -1.0F, -8.0F, 10.0F, 2.0F, 9.0F)
                .texOffs(382, 146).addBox(-4.0F, 0.6F, -7.0F, 8.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(-1.0F, -12.0F, 1.0F, 0.0F, -1.571F, -0.3491F));
        PartDefinition p_crown = root.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(344, 82).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 12.0F)
                .texOffs(184, 0).addBox(-17.0F, -17.0F, -17.0F, 34.0F, 34.0F, 8.0F)
                .texOffs(432, 0).addBox(-13.0F, -13.0F, -22.0F, 26.0F, 26.0F, 6.0F)
                .texOffs(434, 108).addBox(-7.0F, -7.0F, -25.0F, 14.0F, 14.0F, 4.0F)
                .texOffs(64, 50).addBox(-15.0F, -15.0F, -9.6F, 30.0F, 30.0F, 1.0F)
                .texOffs(480, 146).addBox(-11.0F, 4.0F, -17.8F, 4.0F, 4.0F, 2.0F)
                .texOffs(492, 146).addBox(6.0F, -10.0F, -22.8F, 4.0F, 4.0F, 2.0F)
                .texOffs(0, 158).addBox(1.0F, 7.0F, -17.8F, 4.0F, 4.0F, 2.0F)
                .texOffs(12, 158).addBox(-8.0F, -12.0F, -17.8F, 4.0F, 4.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_crown.addOrReplaceChild("cr_skirt", CubeListBuilder.create()
                .texOffs(92, 129).addBox(-7.0F, -7.0F, -1.0F, 14.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("crowncap", CubeListBuilder.create()
                .texOffs(28, 146).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 8.0F)
                .texOffs(210, 82).addBox(-9.0F, -9.0F, -10.0F, 18.0F, 18.0F, 5.0F)
                .texOffs(124, 129).addBox(-6.0F, -6.0F, -13.0F, 12.0F, 12.0F, 4.0F)
                .texOffs(224, 129).addBox(-7.0F, -7.0F, -5.4F, 14.0F, 14.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_arm = root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-3.0F, -3.0F, -25.0F, 6.0F, 6.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_arm.addOrReplaceChild("arm_m", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-4.5F, -4.5F, -15.0F, 9.0F, 9.0F, 17.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_arm.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(388, 82).addBox(-3.78F, -3.78F, -14.0F, 7.0F, 7.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_forearm = root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(248, 50).addBox(-2.0F, -2.0F, -24.0F, 4.0F, 4.0F, 25.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_forearm.addOrReplaceChild("forearm_m", CubeListBuilder.create()
                .texOffs(112, 108).addBox(-2.5F, -2.5F, -14.0F, 5.0F, 5.0F, 16.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_forearm.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(470, 108).addBox(-2.1F, -2.1F, -13.0F, 4.0F, 4.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_forearm.addOrReplaceChild("fa_moss", CubeListBuilder.create()
                .texOffs(128, 146).addBox(-3.0F, 1.0F, -9.0F, 6.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, -4.0F));
        PartDefinition p_thigh = root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(188, 50).addBox(-3.5F, -3.5F, -22.0F, 7.0F, 7.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_thigh.addOrReplaceChild("thigh_m", CubeListBuilder.create()
                .texOffs(418, 50).addBox(-6.0F, -6.0F, -13.0F, 12.0F, 12.0F, 15.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_thigh.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(256, 82).addBox(-5.04F, -5.04F, -12.0F, 10.0F, 10.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_shin = root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(362, 50).addBox(-2.0F, -2.0F, -23.0F, 4.0F, 4.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shin.addOrReplaceChild("shin_m", CubeListBuilder.create()
                .texOffs(432, 82).addBox(-3.0F, -3.0F, -14.0F, 6.0F, 6.0F, 16.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_shin.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(396, 108).addBox(-2.52F, -2.52F, -13.0F, 5.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(154, 108).addBox(-2.0F, -2.0F, -16.0F, 4.0F, 4.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hoof = root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(480, 129).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 4.0F, 8.0F)
                .texOffs(186, 146).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_c", CubeListBuilder.create()
                .texOffs(24, 158).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 3.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition p_hind_hoof = root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(0, 146).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 4.0F, 8.0F)
                .texOffs(432, 146).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_c", CubeListBuilder.create()
                .texOffs(36, 158).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 3.0F, -0.5236F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(320, 129).addBox(-3.0F, -2.0F, -7.0F, 6.0F, 4.0F, 9.0F)
                .texOffs(450, 129).addBox(-3.0F, 1.0F, -8.0F, 6.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(350, 129).addBox(-2.0F, -1.5F, -8.0F, 4.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(156, 129).addBox(-3.0F, -3.0F, -8.0F, 6.0F, 6.0F, 10.0F)
                .texOffs(126, 50).addBox(-12.0F, -12.0F, -14.0F, 24.0F, 24.0F, 7.0F)
                .texOffs(196, 108).addBox(-8.0F, -8.0F, -18.0F, 16.0F, 16.0F, 5.0F)
                .texOffs(238, 108).addBox(-10.0F, -10.0F, -7.4F, 20.0F, 20.0F, 1.0F)
                .texOffs(48, 158).addBox(-3.0F, -7.0F, -18.8F, 4.0F, 4.0F, 2.0F)
                .texOffs(80, 158).addBox(3.0F, 2.0F, -18.8F, 3.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
