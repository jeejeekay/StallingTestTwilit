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
                .texOffs(126, 210).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(8.0F, 11.0F, -15.0F, -0.4887F, 0.1396F, 0.0F));
        p_chest.addOrReplaceChild("ch_rl1", CubeListBuilder.create()
                .texOffs(164, 210).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(16.0F, 6.0F, -16.0F, -0.3142F, 0.4189F, 0.0F));
        p_chest.addOrReplaceChild("ch_sr", CubeListBuilder.create()
                .texOffs(0, 144).addBox(-7.0F, -11.0F, -8.0F, 14.0F, 22.0F, 17.0F), PartPose.offsetAndRotation(-19.0F, -2.0F, -11.0F, 0.0F, -0.4189F, -0.1745F));
        p_chest.addOrReplaceChild("ch_rr0", CubeListBuilder.create()
                .texOffs(202, 210).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(-8.0F, 11.0F, -15.0F, -0.4887F, -0.1396F, 0.0F));
        p_chest.addOrReplaceChild("ch_rr1", CubeListBuilder.create()
                .texOffs(240, 210).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(-16.0F, 6.0F, -16.0F, -0.3142F, -0.4189F, 0.0F));
        p_chest.addOrReplaceChild("ch_rb", CubeListBuilder.create()
                .texOffs(64, 210).addBox(-10.0F, -3.0F, -9.0F, 20.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -12.0F, -21.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(164, 144).addBox(-14.0F, -9.0F, -10.0F, 28.0F, 17.0F, 20.0F)
                .texOffs(62, 144).addBox(-17.0F, -12.0F, -5.0F, 34.0F, 20.0F, 17.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_br", CubeListBuilder.create()
                .texOffs(212, 183).addBox(-13.0F, -4.0F, -5.0F, 26.0F, 7.0F, 12.0F), PartPose.offsetAndRotation(0.0F, -9.0F, -8.0F, 0.3142F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_pk", CubeListBuilder.create()
                .texOffs(44, 183).addBox(-9.0F, -6.0F, -5.0F, 18.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 8.0F, -0.4538F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cl", CubeListBuilder.create()
                .texOffs(452, 144).addBox(-4.0F, -7.0F, -6.0F, 8.0F, 13.0F, 14.0F), PartPose.offsetAndRotation(14.0F, 2.0F, -4.0F, 0.0F, -0.3142F, 0.1396F));
        p_head.addOrReplaceChild("hd_tl0", CubeListBuilder.create()
                .texOffs(496, 144).addBox(-1.8F, 0.0F, -1.0F, 4.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(3.0F, 6.0F, -9.5F, -0.1047F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_tl1", CubeListBuilder.create()
                .texOffs(250, 228).addBox(-1.8F, 0.0F, -1.0F, 3.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(8.0F, 6.0F, -8.5F, -0.1047F, 0.0F, -0.1047F));
        p_head.addOrReplaceChild("hd_cr", CubeListBuilder.create()
                .texOffs(0, 183).addBox(-4.0F, -7.0F, -6.0F, 8.0F, 13.0F, 14.0F), PartPose.offsetAndRotation(-14.0F, 2.0F, -4.0F, 0.0F, 0.3142F, -0.1396F));
        p_head.addOrReplaceChild("hd_tr0", CubeListBuilder.create()
                .texOffs(180, 228).addBox(-1.8F, 0.0F, -1.0F, 4.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, 6.0F, -9.5F, -0.1047F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_tr1", CubeListBuilder.create()
                .texOffs(260, 228).addBox(-1.8F, 0.0F, -1.0F, 3.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-8.0F, 6.0F, -8.5F, -0.1047F, 0.0F, 0.1047F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(356, 183).addBox(-11.0F, 0.0F, -9.0F, 22.0F, 5.0F, 13.0F)
                .texOffs(50, 228).addBox(-8.0F, -1.5F, -8.6F, 16.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_l", CubeListBuilder.create()
                .texOffs(214, 228).addBox(-1.5F, -6.0F, -1.0F, 3.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(7.0F, 0.0F, -8.0F, 0.1396F, 0.0F, 0.1396F));
        p_jaw.addOrReplaceChild("jw_r", CubeListBuilder.create()
                .texOffs(224, 228).addBox(-1.5F, -6.0F, -1.0F, 3.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(-7.0F, 0.0F, -8.0F, 0.1396F, 0.0F, -0.1396F));
        PartDefinition p_nose = root.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(430, 210).addBox(-5.0F, -5.0F, -2.0F, 10.0F, 10.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_nose.addOrReplaceChild("ns_t", CubeListBuilder.create()
                .texOffs(460, 210).addBox(-4.5F, -4.5F, -2.6F, 9.0F, 9.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(160, 228).addBox(-3.5F, -3.5F, -2.0F, 7.0F, 7.0F, 3.0F)
                .texOffs(270, 228).addBox(-1.0F, -3.0F, -2.6F, 2.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(398, 210).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 12.0F)
                .texOffs(192, 228).addBox(-1.4F, 1.4F, -9.0F, 3.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler_tip", CubeListBuilder.create()
                .texOffs(490, 183).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F)
                .texOffs(234, 228).addBox(-1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_upper = root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(368, 79).addBox(-8.0F, -8.0F, -21.0F, 16.0F, 16.0F, 25.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_upper.addOrReplaceChild("up_t", CubeListBuilder.create()
                .texOffs(330, 144).addBox(-7.0F, -7.0F, -9.0F, 14.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(260, 144).addBox(-7.0F, -7.0F, -18.0F, 14.0F, 14.0F, 21.0F)
                .texOffs(394, 144).addBox(-9.0F, -8.5F, -10.0F, 18.0F, 17.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hand = root.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(108, 183).addBox(-10.0F, -6.0F, -8.0F, 20.0F, 11.0F, 12.0F)
                .texOffs(0, 228).addBox(-8.0F, -8.0F, -5.0F, 16.0F, 3.0F, 9.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hn_f0 = p_hand.addOrReplaceChild("hn_f0", CubeListBuilder.create()
                .texOffs(426, 183).addBox(-2.5F, -3.5F, -9.0F, 5.0F, 7.0F, 11.0F), PartPose.offsetAndRotation(-8.0F, -1.0F, -7.0F, -0.3491F, 0.2443F, 0.0F));
        PartDefinition p_hn_g0 = p_hn_f0.addOrReplaceChild("hn_g0", CubeListBuilder.create()
                .texOffs(288, 183).addBox(-2.2F, -3.0F, -13.0F, 4.0F, 6.0F, 13.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -8.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_hn_h0 = p_hn_g0.addOrReplaceChild("hn_h0", CubeListBuilder.create()
                .texOffs(278, 210).addBox(-1.7F, -2.5F, -11.0F, 3.0F, 5.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.5934F, 0.0F, 0.0F));
        p_hn_h0.addOrReplaceChild("hn_i0", CubeListBuilder.create()
                .texOffs(486, 210).addBox(-1.0F, -1.5F, -7.0F, 2.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_hn_f1 = p_hand.addOrReplaceChild("hn_f1", CubeListBuilder.create()
                .texOffs(458, 183).addBox(-2.5F, -3.5F, -9.0F, 5.0F, 7.0F, 11.0F), PartPose.offsetAndRotation(-2.7F, -1.0F, -7.0F, -0.3491F, 0.08727F, 0.0F));
        PartDefinition p_hn_g1 = p_hn_f1.addOrReplaceChild("hn_g1", CubeListBuilder.create()
                .texOffs(470, 0).addBox(-2.2F, -3.0F, -16.0F, 4.0F, 6.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -8.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_hn_h1 = p_hn_g1.addOrReplaceChild("hn_h1", CubeListBuilder.create()
                .texOffs(308, 210).addBox(-1.7F, -2.5F, -11.0F, 3.0F, 5.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.5934F, 0.0F, 0.0F));
        p_hn_h1.addOrReplaceChild("hn_i1", CubeListBuilder.create()
                .texOffs(100, 228).addBox(-1.0F, -1.5F, -7.0F, 2.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_hn_f2 = p_hand.addOrReplaceChild("hn_f2", CubeListBuilder.create()
                .texOffs(0, 210).addBox(-2.5F, -3.5F, -9.0F, 5.0F, 7.0F, 11.0F), PartPose.offsetAndRotation(2.7F, -1.0F, -7.0F, -0.3491F, -0.08727F, 0.0F));
        PartDefinition p_hn_g2 = p_hn_f2.addOrReplaceChild("hn_g2", CubeListBuilder.create()
                .texOffs(172, 183).addBox(-2.2F, -3.0F, -16.0F, 4.0F, 6.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -8.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_hn_h2 = p_hn_g2.addOrReplaceChild("hn_h2", CubeListBuilder.create()
                .texOffs(338, 210).addBox(-1.7F, -2.5F, -11.0F, 3.0F, 5.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.5934F, 0.0F, 0.0F));
        p_hn_h2.addOrReplaceChild("hn_i2", CubeListBuilder.create()
                .texOffs(120, 228).addBox(-1.0F, -1.5F, -7.0F, 2.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_hn_f3 = p_hand.addOrReplaceChild("hn_f3", CubeListBuilder.create()
                .texOffs(32, 210).addBox(-2.5F, -3.5F, -9.0F, 5.0F, 7.0F, 11.0F), PartPose.offsetAndRotation(8.0F, -1.0F, -7.0F, -0.3491F, -0.2443F, 0.0F));
        PartDefinition p_hn_g3 = p_hn_f3.addOrReplaceChild("hn_g3", CubeListBuilder.create()
                .texOffs(322, 183).addBox(-2.2F, -3.0F, -13.0F, 4.0F, 6.0F, 13.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -8.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition p_hn_h3 = p_hn_g3.addOrReplaceChild("hn_h3", CubeListBuilder.create()
                .texOffs(368, 210).addBox(-1.7F, -2.5F, -11.0F, 3.0F, 5.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.5934F, 0.0F, 0.0F));
        p_hn_h3.addOrReplaceChild("hn_i3", CubeListBuilder.create()
                .texOffs(140, 228).addBox(-1.0F, -1.5F, -7.0F, 2.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.4189F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
