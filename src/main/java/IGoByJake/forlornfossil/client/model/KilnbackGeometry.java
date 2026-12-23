package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class KilnbackGeometry {
    private KilnbackGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(256, 186).addBox(-15.0F, -4.0F, -8.0F, 30.0F, 7.0F, 16.0F)
                .texOffs(332, 214).addBox(-18.0F, 1.0F, -8.0F, 36.0F, 3.0F, 16.0F)
                .texOffs(178, 214).addBox(-10.0F, -7.0F, -8.0F, 20.0F, 5.0F, 16.0F)
                .texOffs(252, 269).addBox(-12.0F, -5.4F, -5.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(268, 269).addBox(-5.0F, -8.0F, -2.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(284, 269).addBox(3.0F, -8.0F, 1.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(300, 269).addBox(10.0F, -5.4F, -3.0F, 4.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_foot_tip = root.addOrReplaceChild("foot_tip", CubeListBuilder.create()
                .texOffs(348, 186).addBox(-13.0F, -3.0F, -8.0F, 26.0F, 6.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_foot_tip.addOrReplaceChild("ft_t", CubeListBuilder.create()
                .texOffs(0, 236).addBox(-7.0F, -2.0F, -7.0F, 14.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("scar", CubeListBuilder.create()
                .texOffs(282, 236).addBox(-9.0F, -1.0F, -7.0F, 18.0F, 2.0F, 14.0F)
                .texOffs(434, 236).addBox(-6.0F, -2.0F, -6.0F, 12.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_nape = root.addOrReplaceChild("nape", CubeListBuilder.create()
                .texOffs(0, 214).addBox(-7.0F, -7.0F, -8.0F, 14.0F, 13.0F, 9.0F)
                .texOffs(208, 269).addBox(-4.0F, -9.0F, -7.0F, 8.0F, 3.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_nape.addOrReplaceChild("np_o", CubeListBuilder.create()
                .texOffs(250, 214).addBox(-6.4F, -6.4F, -7.6F, 13.0F, 13.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(432, 186).addBox(-7.0F, -5.0F, -7.0F, 14.0F, 9.0F, 13.0F)
                .texOffs(172, 255).addBox(-5.0F, -7.0F, -5.0F, 10.0F, 3.0F, 9.0F)
                .texOffs(372, 269).addBox(-4.0F, 1.0F, -12.4F, 8.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_o", CubeListBuilder.create()
                .texOffs(164, 236).addBox(-5.0F, -4.6F, -5.0F, 10.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(112, 236).addBox(-6.0F, -0.6F, -13.0F, 12.0F, 4.0F, 14.0F)
                .texOffs(210, 255).addBox(-4.0F, -1.2F, -12.0F, 8.0F, 1.0F, 11.0F)
                .texOffs(508, 0).addBox(-5.0F, -2.0F, -13.4F, 1.0F, 2.0F, 1.0F)
                .texOffs(506, 145).addBox(-2.0F, -2.0F, -13.4F, 1.0F, 2.0F, 1.0F)
                .texOffs(500, 214).addBox(1.0F, -2.0F, -13.4F, 1.0F, 2.0F, 1.0F)
                .texOffs(504, 214).addBox(4.0F, -2.0F, -13.4F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stalk", CubeListBuilder.create()
                .texOffs(292, 214).addBox(-1.5F, -1.5F, -16.0F, 3.0F, 3.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(188, 269).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(502, 85).addBox(-1.6F, -1.6F, -3.4F, 3.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(482, 236).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_shell = root.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20.5F, -20.5F, -22.0F, 41.0F, 41.0F, 44.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh", CubeListBuilder.create()
                .texOffs(170, 0).addBox(-20.5F, -20.5F, -21.85F, 41.0F, 41.0F, 44.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_sh_band = p_shell.addOrReplaceChild("sh_band", CubeListBuilder.create()
                .texOffs(156, 85).addBox(-22.0F, -22.0F, -13.0F, 44.0F, 44.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.384F));
        p_sh_band.addOrReplaceChild("sh_band2", CubeListBuilder.create()
                .texOffs(254, 85).addBox(-22.0F, -22.0F, 0.0F, 44.0F, 44.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_shell.addOrReplaceChild("sh_band3", CubeListBuilder.create()
                .texOffs(352, 85).addBox(-21.0F, -21.0F, 0.0F, 42.0F, 42.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, 0.0F, 0.0F, 0.1745F));
        PartDefinition p_sh_front = p_shell.addOrReplaceChild("sh_front", CubeListBuilder.create()
                .texOffs(0, 145).addBox(-15.0F, -16.0F, -7.0F, 30.0F, 32.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -21.0F, 0.1745F, 0.0F, 0.0F));
        p_sh_front.addOrReplaceChild("sh_lip", CubeListBuilder.create()
                .texOffs(0, 186).addBox(-12.0F, -12.0F, -3.0F, 24.0F, 24.0F, 4.0F), PartPose.offset(0.0F, 4.0F, -6.0F));
        p_shell.addOrReplaceChild("sh_back", CubeListBuilder.create()
                .texOffs(366, 145).addBox(-13.0F, -13.0F, 0.0F, 26.0F, 26.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 20.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_sh_w1l = p_shell.addOrReplaceChild("sh_w1l", CubeListBuilder.create(), PartPose.offset(20.0F, -2.0F, 0.0F));
        p_sh_w1l.addOrReplaceChild("sh_w1al", CubeListBuilder.create()
                .texOffs(340, 0).addBox(-5.0F, -15.0F, -15.0F, 10.0F, 30.0F, 30.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
        p_sh_w1l.addOrReplaceChild("sh_w1bl", CubeListBuilder.create()
                .texOffs(0, 85).addBox(-4.6F, -15.0F, -15.0F, 9.0F, 30.0F, 30.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.134F, 0.0F, 0.0F));
        PartDefinition p_sh_w2l = p_shell.addOrReplaceChild("sh_w2l", CubeListBuilder.create()
                .texOffs(446, 85).addBox(-3.0F, -9.0F, -9.0F, 6.0F, 18.0F, 18.0F), PartPose.offsetAndRotation(25.5F, -4.0F, -2.0F, 0.6981F, 0.0F, 0.0F));
        p_sh_w2l.addOrReplaceChild("sh_w2bl", CubeListBuilder.create()
                .texOffs(222, 145).addBox(-3.0F, -9.0F, -9.0F, 6.0F, 18.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_sh_cl = p_shell.addOrReplaceChild("sh_cl", CubeListBuilder.create()
                .texOffs(346, 236).addBox(-1.5F, -4.0F, -4.0F, 3.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(28.0F, -6.0F, -4.0F, 0.384F, 0.0F, 0.0F));
        p_sh_cl.addOrReplaceChild("sh_c2l", CubeListBuilder.create()
                .texOffs(368, 236).addBox(-1.4F, -4.0F, -4.0F, 3.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl0", CubeListBuilder.create()
                .texOffs(248, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, 14.44F, -5.985F, -3.491F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl1", CubeListBuilder.create()
                .texOffs(272, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, 7.728F, -13.39F, -4.084F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl2", CubeListBuilder.create()
                .texOffs(296, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, -1.456F, -15.59F, -4.677F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl3", CubeListBuilder.create()
                .texOffs(320, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, -9.763F, -12.42F, -5.271F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl4", CubeListBuilder.create()
                .texOffs(344, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, -14.52F, -5.572F, -5.864F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl5", CubeListBuilder.create()
                .texOffs(368, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, -14.56F, 2.214F, -6.458F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl6", CubeListBuilder.create()
                .texOffs(392, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, -10.49F, 8.197F, -7.051F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl7", CubeListBuilder.create()
                .texOffs(416, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, -4.256F, 10.61F, -7.645F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gl8", CubeListBuilder.create()
                .texOffs(440, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(24.6F, 1.709F, 9.179F, -8.238F, 0.0F, 0.0F));
        PartDefinition p_sh_w1r = p_shell.addOrReplaceChild("sh_w1r", CubeListBuilder.create(), PartPose.offset(-20.0F, -2.0F, 0.0F));
        p_sh_w1r.addOrReplaceChild("sh_w1ar", CubeListBuilder.create()
                .texOffs(420, 0).addBox(-5.0F, -15.0F, -15.0F, 10.0F, 30.0F, 30.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
        p_sh_w1r.addOrReplaceChild("sh_w1br", CubeListBuilder.create()
                .texOffs(78, 85).addBox(-4.6F, -15.0F, -15.0F, 9.0F, 30.0F, 30.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.134F, 0.0F, 0.0F));
        PartDefinition p_sh_w2r = p_shell.addOrReplaceChild("sh_w2r", CubeListBuilder.create()
                .texOffs(270, 145).addBox(-3.0F, -9.0F, -9.0F, 6.0F, 18.0F, 18.0F), PartPose.offsetAndRotation(-25.5F, -4.0F, -2.0F, 0.6981F, 0.0F, 0.0F));
        p_sh_w2r.addOrReplaceChild("sh_w2br", CubeListBuilder.create()
                .texOffs(318, 145).addBox(-3.0F, -9.0F, -9.0F, 6.0F, 18.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_sh_cr = p_shell.addOrReplaceChild("sh_cr", CubeListBuilder.create()
                .texOffs(390, 236).addBox(-1.5F, -4.0F, -4.0F, 3.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(-28.0F, -6.0F, -4.0F, 0.384F, 0.0F, 0.0F));
        p_sh_cr.addOrReplaceChild("sh_c2r", CubeListBuilder.create()
                .texOffs(412, 236).addBox(-1.4F, -4.0F, -4.0F, 3.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr0", CubeListBuilder.create()
                .texOffs(464, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, 14.44F, -5.985F, -3.491F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr1", CubeListBuilder.create()
                .texOffs(488, 255).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, 7.728F, -13.39F, -4.084F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr2", CubeListBuilder.create()
                .texOffs(0, 269).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, -1.456F, -15.59F, -4.677F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr3", CubeListBuilder.create()
                .texOffs(24, 269).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, -9.763F, -12.42F, -5.271F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr4", CubeListBuilder.create()
                .texOffs(48, 269).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, -14.52F, -5.572F, -5.864F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr5", CubeListBuilder.create()
                .texOffs(72, 269).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, -14.56F, 2.214F, -6.458F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr6", CubeListBuilder.create()
                .texOffs(96, 269).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, -10.49F, 8.197F, -7.051F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr7", CubeListBuilder.create()
                .texOffs(120, 269).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, -4.256F, 10.61F, -7.645F, 0.0F, 0.0F));
        p_shell.addOrReplaceChild("sh_gr8", CubeListBuilder.create()
                .texOffs(144, 269).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-24.6F, 1.709F, 9.179F, -8.238F, 0.0F, 0.0F));
        PartDefinition p_spire = root.addOrReplaceChild("spire", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_sr_a = p_spire.addOrReplaceChild("sr_a", CubeListBuilder.create()
                .texOffs(434, 145).addBox(-9.0F, -10.0F, -9.0F, 18.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, -22.0F, 4.0F, -0.2443F, 0.0F, 0.0F));
        p_sr_a.addOrReplaceChild("sr_b", CubeListBuilder.create()
                .texOffs(56, 186).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 12.0F, 14.0F)
                .texOffs(436, 214).addBox(-8.0F, -12.0F, -8.0F, 16.0F, 3.0F, 16.0F)
                .texOffs(132, 255).addBox(-5.0F, -12.6F, -5.0F, 10.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.1047F, 0.7854F, 0.0F));
        p_spire.addOrReplaceChild("sr_s0", CubeListBuilder.create()
                .texOffs(0, 255).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(-13.0F, -22.0F, -8.0F, 0.0F, 0.0F, -0.4189F));
        p_spire.addOrReplaceChild("sr_s1", CubeListBuilder.create()
                .texOffs(20, 255).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(12.0F, -22.0F, -10.0F, 0.0F, 0.0F, 0.384F));
        p_spire.addOrReplaceChild("sr_s2", CubeListBuilder.create()
                .texOffs(40, 255).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(-11.0F, -22.0F, 14.0F, 0.0F, 0.0F, -0.3491F));
        p_spire.addOrReplaceChild("sr_s3", CubeListBuilder.create()
                .texOffs(60, 255).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(13.0F, -22.0F, 12.0F, 0.0F, 0.0F, 0.4189F));
        PartDefinition p_vent_hot = root.addOrReplaceChild("vent_hot", CubeListBuilder.create()
                .texOffs(112, 186).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 16.0F, 8.0F)
                .texOffs(80, 255).addBox(-5.0F, -5.0F, -5.4F, 10.0F, 10.0F, 3.0F)
                .texOffs(316, 269).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 2.0F)
                .texOffs(500, 0).addBox(-1.0F, -6.0F, -6.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_vent_hot.addOrReplaceChild("vent_hot_o", CubeListBuilder.create()
                .texOffs(46, 214).addBox(-7.6F, -7.6F, -3.0F, 15.0F, 15.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_vent_cold = root.addOrReplaceChild("vent_cold", CubeListBuilder.create()
                .texOffs(160, 186).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 16.0F, 8.0F)
                .texOffs(106, 255).addBox(-5.0F, -5.0F, -5.4F, 10.0F, 10.0F, 3.0F)
                .texOffs(344, 269).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 2.0F)
                .texOffs(494, 85).addBox(-1.0F, -6.0F, -6.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_vent_cold.addOrReplaceChild("vent_cold_o", CubeListBuilder.create()
                .texOffs(90, 214).addBox(-7.6F, -7.6F, -3.0F, 15.0F, 15.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_heart = root.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(78, 145).addBox(-9.0F, -9.0F, -9.0F, 18.0F, 18.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_heart.addOrReplaceChild("ht_o", CubeListBuilder.create()
                .texOffs(150, 145).addBox(-9.0F, -9.0F, -9.0F, 18.0F, 18.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.7854F));
        PartDefinition p_ht_0 = p_heart.addOrReplaceChild("ht_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3491F, 0.0F));
        p_ht_0.addOrReplaceChild("ht_c0", CubeListBuilder.create()
                .texOffs(486, 186).addBox(-5.0F, -9.0F, -2.0F, 10.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -10.0F, -0.4538F, 0.0F, 0.0F));
        PartDefinition p_ht_1 = p_heart.addOrReplaceChild("ht_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.92F, 0.0F));
        p_ht_1.addOrReplaceChild("ht_c1", CubeListBuilder.create()
                .texOffs(204, 236).addBox(-5.0F, -9.0F, -2.0F, 10.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -10.0F, -0.4538F, 0.0F, 0.0F));
        PartDefinition p_ht_2 = p_heart.addOrReplaceChild("ht_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.491F, 0.0F));
        p_ht_2.addOrReplaceChild("ht_c2", CubeListBuilder.create()
                .texOffs(230, 236).addBox(-5.0F, -9.0F, -2.0F, 10.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -10.0F, -0.4538F, 0.0F, 0.0F));
        PartDefinition p_ht_3 = p_heart.addOrReplaceChild("ht_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.061F, 0.0F));
        p_ht_3.addOrReplaceChild("ht_c3", CubeListBuilder.create()
                .texOffs(256, 236).addBox(-5.0F, -9.0F, -2.0F, 10.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -10.0F, -0.4538F, 0.0F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(208, 186).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(56, 236).addBox(-7.0F, 2.0F, -7.0F, 14.0F, 5.0F, 14.0F)
                .texOffs(168, 269).addBox(-7.0F, -8.0F, -2.0F, 5.0F, 6.0F, 5.0F)
                .texOffs(236, 269).addBox(3.0F, -8.0F, 1.0F, 4.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_o", CubeListBuilder.create()
                .texOffs(134, 214).addBox(-5.6F, -5.6F, -5.6F, 11.0F, 11.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3491F, 0.7854F, 0.3491F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
