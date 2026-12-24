package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class DireMoleGeometry {
    private DireMoleGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_base = root.addOrReplaceChild("base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-26.0F, -23.0F, -30.0F, 52.0F, 46.0F, 33.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_base.addOrReplaceChild("bs_t", CubeListBuilder.create()
                .texOffs(170, 0).addBox(-22.0F, -22.0F, -29.0F, 44.0F, 44.0F, 31.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_belly = root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(320, 0).addBox(-24.0F, -21.0F, -23.0F, 48.0F, 41.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_belly.addOrReplaceChild("by_t", CubeListBuilder.create()
                .texOffs(0, 79).addBox(-20.0F, -20.0F, -22.0F, 40.0F, 40.0F, 25.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(130, 79).addBox(-21.0F, -17.0F, -16.0F, 42.0F, 32.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_hump", CubeListBuilder.create()
                .texOffs(256, 79).addBox(-18.0F, -9.0F, -10.0F, 36.0F, 22.0F, 20.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -12.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_sl", CubeListBuilder.create()
                .texOffs(450, 79).addBox(-7.0F, -11.0F, -8.0F, 14.0F, 22.0F, 17.0F), PartPose.offsetAndRotation(19.0F, -2.0F, -11.0F, 0.0F, 0.4189F, 0.1745F));
        p_chest.addOrReplaceChild("ch_rl0", CubeListBuilder.create()
                .texOffs(470, 0).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(8.0F, 11.0F, -15.0F, -0.4887F, 0.1396F, 0.0F));
        p_chest.addOrReplaceChild("ch_rl1", CubeListBuilder.create()
                .texOffs(466, 183).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(16.0F, 6.0F, -16.0F, -0.3142F, 0.4189F, 0.0F));
        p_chest.addOrReplaceChild("ch_sr", CubeListBuilder.create()
                .texOffs(0, 144).addBox(-7.0F, -11.0F, -8.0F, 14.0F, 22.0F, 17.0F), PartPose.offsetAndRotation(-19.0F, -2.0F, -11.0F, 0.0F, -0.4189F, -0.1745F));
        p_chest.addOrReplaceChild("ch_rr0", CubeListBuilder.create()
                .texOffs(132, 210).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(-8.0F, 11.0F, -15.0F, -0.4887F, -0.1396F, 0.0F));
        p_chest.addOrReplaceChild("ch_rr1", CubeListBuilder.create()
                .texOffs(170, 210).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(-16.0F, 6.0F, -16.0F, -0.3142F, -0.4189F, 0.0F));
        p_chest.addOrReplaceChild("ch_rb", CubeListBuilder.create()
                .texOffs(70, 210).addBox(-10.0F, -3.0F, -9.0F, 20.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -12.0F, -21.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(164, 144).addBox(-14.0F, -9.0F, -10.0F, 28.0F, 17.0F, 20.0F)
                .texOffs(62, 144).addBox(-17.0F, -12.0F, -5.0F, 34.0F, 20.0F, 17.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_br", CubeListBuilder.create()
                .texOffs(302, 183).addBox(-13.0F, -4.0F, -5.0F, 26.0F, 7.0F, 12.0F), PartPose.offsetAndRotation(0.0F, -9.0F, -8.0F, 0.3142F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_pk", CubeListBuilder.create()
                .texOffs(190, 183).addBox(-9.0F, -6.0F, -5.0F, 18.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 8.0F, -0.4538F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cl", CubeListBuilder.create()
                .texOffs(452, 144).addBox(-4.0F, -7.0F, -6.0F, 8.0F, 13.0F, 14.0F), PartPose.offsetAndRotation(14.0F, 2.0F, -4.0F, 0.0F, -0.3142F, 0.1396F));
        p_head.addOrReplaceChild("hd_tl0", CubeListBuilder.create()
                .texOffs(496, 144).addBox(-1.8F, 0.0F, -1.0F, 4.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(3.0F, 6.0F, -9.5F, -0.1047F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_tl1", CubeListBuilder.create()
                .texOffs(392, 228).addBox(-1.8F, 0.0F, -1.0F, 3.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(8.0F, 6.0F, -8.5F, -0.1047F, 0.0F, -0.1047F));
        p_head.addOrReplaceChild("hd_cr", CubeListBuilder.create()
                .texOffs(72, 183).addBox(-4.0F, -7.0F, -6.0F, 8.0F, 13.0F, 14.0F), PartPose.offsetAndRotation(-14.0F, 2.0F, -4.0F, 0.0F, 0.3142F, -0.1396F));
        p_head.addOrReplaceChild("hd_tr0", CubeListBuilder.create()
                .texOffs(496, 210).addBox(-1.8F, 0.0F, -1.0F, 4.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, 6.0F, -9.5F, -0.1047F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_tr1", CubeListBuilder.create()
                .texOffs(402, 228).addBox(-1.8F, 0.0F, -1.0F, 3.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-8.0F, 6.0F, -8.5F, -0.1047F, 0.0F, 0.1047F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 210).addBox(-11.0F, 0.0F, -9.0F, 22.0F, 5.0F, 13.0F)
                .texOffs(74, 228).addBox(-8.0F, -1.5F, -8.6F, 16.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_l", CubeListBuilder.create()
                .texOffs(356, 228).addBox(-1.5F, -6.0F, -1.0F, 3.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(7.0F, 0.0F, -8.0F, 0.1396F, 0.0F, 0.1396F));
        p_jaw.addOrReplaceChild("jw_r", CubeListBuilder.create()
                .texOffs(366, 228).addBox(-1.5F, -6.0F, -1.0F, 3.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(-7.0F, 0.0F, -8.0F, 0.1396F, 0.0F, -0.1396F));
        PartDefinition p_nose = root.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(316, 210).addBox(-5.0F, -5.0F, -2.0F, 10.0F, 10.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_nose.addOrReplaceChild("ns_t", CubeListBuilder.create()
                .texOffs(0, 228).addBox(-4.5F, -4.5F, -2.6F, 9.0F, 9.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(314, 228).addBox(-3.5F, -3.5F, -2.0F, 7.0F, 7.0F, 3.0F)
                .texOffs(504, 183).addBox(-1.0F, -3.0F, -2.6F, 2.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(284, 210).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 12.0F)
                .texOffs(334, 228).addBox(-1.4F, 1.4F, -9.0F, 3.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler_tip", CubeListBuilder.create()
                .texOffs(172, 228).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F)
                .texOffs(376, 228).addBox(-1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_upper = root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(368, 79).addBox(-8.0F, -8.0F, -21.0F, 16.0F, 16.0F, 25.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_upper.addOrReplaceChild("up_t", CubeListBuilder.create()
                .texOffs(330, 144).addBox(-7.0F, -7.0F, -9.0F, 14.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(260, 144).addBox(-7.0F, -7.0F, -18.0F, 14.0F, 14.0F, 21.0F)
                .texOffs(394, 144).addBox(-9.0F, -8.5F, -10.0F, 18.0F, 17.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hand = root.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(116, 183).addBox(-11.0F, -5.0F, -11.0F, 22.0F, 10.0F, 15.0F)
                .texOffs(124, 228).addBox(-8.0F, -7.0F, -4.0F, 16.0F, 3.0F, 8.0F, new CubeDeformation(0.06F))
                .texOffs(26, 228).addBox(-7.0F, 4.5F, -10.0F, 14.0F, 2.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hand.addOrReplaceChild("hn_m", CubeListBuilder.create()
                .texOffs(0, 183).addBox(-9.0F, -4.5F, -9.0F, 18.0F, 9.0F, 18.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.5F, -6.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_hn_f0 = p_hand.addOrReplaceChild("hn_f0", CubeListBuilder.create()
                .texOffs(346, 210).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(-9.135F, 0.0F, -8.847F, 0.0F, 1.152F, 0.0F));
        PartDefinition p_hn_c0 = p_hn_f0.addOrReplaceChild("hn_c0", CubeListBuilder.create()
                .texOffs(208, 210).addBox(-4.0F, -2.5F, -11.0F, 8.0F, 5.0F, 11.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.1745F, 0.0F, 0.0F));
        p_hn_c0.addOrReplaceChild("hn_e0", CubeListBuilder.create()
                .texOffs(194, 228).addBox(-2.8F, -2.0F, -2.8F, 6.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.1745F, 0.7854F, 0.0F));
        PartDefinition p_hn_f1 = p_hand.addOrReplaceChild("hn_f1", CubeListBuilder.create()
                .texOffs(376, 210).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 7.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(-5.446F, 0.0F, -11.87F, 0.0F, 0.576F, 0.0F));
        PartDefinition p_hn_c1 = p_hn_f1.addOrReplaceChild("hn_c1", CubeListBuilder.create()
                .texOffs(378, 183).addBox(-4.0F, -2.5F, -14.0F, 8.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.1745F, 0.0F, 0.0F));
        p_hn_c1.addOrReplaceChild("hn_e1", CubeListBuilder.create()
                .texOffs(218, 228).addBox(-2.8F, -2.0F, -2.8F, 6.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.1745F, 0.7854F, 0.0F));
        PartDefinition p_hn_f2 = p_hand.addOrReplaceChild("hn_f2", CubeListBuilder.create()
                .texOffs(406, 210).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 7.0F), PartPose.offset(-0.0F, 0.0F, -13.0F));
        PartDefinition p_hn_c2 = p_hn_f2.addOrReplaceChild("hn_c2", CubeListBuilder.create()
                .texOffs(254, 183).addBox(-4.0F, -2.5F, -16.0F, 8.0F, 5.0F, 16.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.1745F, 0.0F, 0.0F));
        p_hn_c2.addOrReplaceChild("hn_e2", CubeListBuilder.create()
                .texOffs(242, 228).addBox(-2.8F, -2.0F, -2.8F, 6.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.1745F, 0.7854F, 0.0F));
        PartDefinition p_hn_f3 = p_hand.addOrReplaceChild("hn_f3", CubeListBuilder.create()
                .texOffs(436, 210).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 7.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(5.446F, 0.0F, -11.87F, 0.0F, -0.576F, 0.0F));
        PartDefinition p_hn_c3 = p_hn_f3.addOrReplaceChild("hn_c3", CubeListBuilder.create()
                .texOffs(422, 183).addBox(-4.0F, -2.5F, -14.0F, 8.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.1745F, 0.0F, 0.0F));
        p_hn_c3.addOrReplaceChild("hn_e3", CubeListBuilder.create()
                .texOffs(266, 228).addBox(-2.8F, -2.0F, -2.8F, 6.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.1745F, 0.7854F, 0.0F));
        PartDefinition p_hn_f4 = p_hand.addOrReplaceChild("hn_f4", CubeListBuilder.create()
                .texOffs(466, 210).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(9.135F, 0.0F, -8.847F, 0.0F, -1.152F, 0.0F));
        PartDefinition p_hn_c4 = p_hn_f4.addOrReplaceChild("hn_c4", CubeListBuilder.create()
                .texOffs(246, 210).addBox(-4.0F, -2.5F, -11.0F, 8.0F, 5.0F, 11.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.1745F, 0.0F, 0.0F));
        p_hn_c4.addOrReplaceChild("hn_e4", CubeListBuilder.create()
                .texOffs(290, 228).addBox(-2.8F, -2.0F, -2.8F, 6.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.1745F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
