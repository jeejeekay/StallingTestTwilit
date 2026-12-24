package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class SelenmothGeometry {
    private SelenmothGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create()
                .texOffs(152, 42).addBox(-8.0F, -8.0F, -11.0F, 16.0F, 15.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_thorax.addOrReplaceChild("tx_t", CubeListBuilder.create()
                .texOffs(228, 42).addBox(-7.4F, -7.4F, -9.0F, 15.0F, 15.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.7854F));
        p_thorax.addOrReplaceChild("tx_b", CubeListBuilder.create()
                .texOffs(442, 80).addBox(-5.0F, -2.0F, -9.0F, 10.0F, 4.0F, 19.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.1047F, 0.0F, 0.0F));
        PartDefinition p_ruff = root.addOrReplaceChild("ruff", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_rf0 = p_ruff.addOrReplaceChild("rf0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rf0.addOrReplaceChild("rg0", CubeListBuilder.create()
                .texOffs(0, 158).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_rf1 = p_ruff.addOrReplaceChild("rf1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_rf1.addOrReplaceChild("rg1", CubeListBuilder.create()
                .texOffs(42, 158).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_rf2 = p_ruff.addOrReplaceChild("rf2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.094F));
        p_rf2.addOrReplaceChild("rg2", CubeListBuilder.create()
                .texOffs(84, 158).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_rf3 = p_ruff.addOrReplaceChild("rf3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_rf3.addOrReplaceChild("rg3", CubeListBuilder.create()
                .texOffs(126, 158).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_rf4 = p_ruff.addOrReplaceChild("rf4", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.189F));
        p_rf4.addOrReplaceChild("rg4", CubeListBuilder.create()
                .texOffs(168, 158).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_rf5 = p_ruff.addOrReplaceChild("rf5", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
        p_rf5.addOrReplaceChild("rg5", CubeListBuilder.create()
                .texOffs(210, 158).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.5934F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(132, 136).addBox(-6.0F, -6.0F, -5.0F, 12.0F, 11.0F, 10.0F)
                .texOffs(342, 175).addBox(-4.5F, -4.0F, -6.5F, 9.0F, 9.0F, 4.0F, new CubeDeformation(0.06F))
                .texOffs(496, 158).addBox(-2.0F, 2.0F, -9.0F, 4.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_l", CubeListBuilder.create()
                .texOffs(48, 213).addBox(-2.6F, -1.4F, -1.6F, 5.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(3.4F, -0.8F, -6.0F, 0.0F, -0.5236F, -0.4538F));
        p_head.addOrReplaceChild("hd_r", CubeListBuilder.create()
                .texOffs(64, 213).addBox(-2.6F, -1.4F, -1.6F, 5.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.4F, -0.8F, -6.0F, 0.0F, 0.5236F, 0.4538F));
        root.addOrReplaceChild("horn_a_l", CubeListBuilder.create()
                .texOffs(204, 111).addBox(-1.5F, -1.5F, -19.0F, 3.0F, 3.0F, 20.0F)
                .texOffs(404, 158).addBox(-4.0F, -0.5F, -18.0F, 8.0F, 1.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("horn_b_l", CubeListBuilder.create()
                .texOffs(250, 111).addBox(-1.5F, -1.5F, -18.5F, 3.0F, 3.0F, 20.0F)
                .texOffs(386, 136).addBox(-6.0F, -0.5F, -18.0F, 12.0F, 1.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("horn_c_l", CubeListBuilder.create()
                .texOffs(336, 158).addBox(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 15.0F)
                .texOffs(404, 191).addBox(-4.0F, -0.5F, -10.0F, 8.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("horn_a_r", CubeListBuilder.create()
                .texOffs(296, 111).addBox(-1.5F, -1.5F, -19.0F, 3.0F, 3.0F, 20.0F)
                .texOffs(450, 158).addBox(-4.0F, -0.5F, -18.0F, 8.0F, 1.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("horn_b_r", CubeListBuilder.create()
                .texOffs(342, 111).addBox(-1.5F, -1.5F, -18.5F, 3.0F, 3.0F, 20.0F)
                .texOffs(444, 136).addBox(-6.0F, -0.5F, -18.0F, 12.0F, 1.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("horn_c_r", CubeListBuilder.create()
                .texOffs(370, 158).addBox(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 15.0F)
                .texOffs(440, 191).addBox(-4.0F, -0.5F, -10.0F, 8.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("brow", CubeListBuilder.create()
                .texOffs(468, 0).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F)
                .texOffs(106, 175).addBox(-7.5F, -3.8F, -3.8F, 15.0F, 7.0F, 7.0F)
                .texOffs(480, 42).addBox(-3.8F, -7.5F, -3.8F, 7.0F, 15.0F, 7.0F, new CubeDeformation(0.06F))
                .texOffs(0, 136).addBox(-3.8F, -3.8F, -7.5F, 7.0F, 7.0F, 15.0F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ring", CubeListBuilder.create()
                .texOffs(176, 136).addBox(-6.5F, -6.0F, -8.0F, 13.0F, 12.0F, 9.0F)
                .texOffs(0, 175).addBox(-7.0F, -6.6F, -3.0F, 14.0F, 13.0F, 3.0F)
                .texOffs(500, 80).addBox(-1.5F, -7.4F, -6.5F, 3.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ring_tip", CubeListBuilder.create()
                .texOffs(348, 136).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 9.0F)
                .texOffs(368, 175).addBox(-3.5F, -3.5F, -13.0F, 7.0F, 7.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(34, 175).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tarsus", CubeListBuilder.create()
                .texOffs(492, 111).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(394, 175).addBox(-1.4F, -1.4F, -10.0F, 2.0F, 2.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_arm_l", CubeListBuilder.create()
                .texOffs(294, 42).addBox(-2.5F, -2.5F, -24.0F, 5.0F, 5.0F, 26.0F)
                .texOffs(0, 111).addBox(0.0F, -0.5F, -24.0F, 27.0F, 1.0F, 24.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore_mid_l = root.addOrReplaceChild("fore_mid_l", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.2F, -2.2F, -37.0F, 4.0F, 4.0F, 38.0F)
                .texOffs(168, 0).addBox(0.0F, -0.5F, -37.0F, 38.0F, 1.0F, 37.0F, new CubeDeformation(0.06F))
                .texOffs(388, 111).addBox(38.0F, -0.5F, -29.0F, 5.0F, 1.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fore_mid_l.addOrReplaceChild("fm_l", CubeListBuilder.create()
                .texOffs(420, 175).addBox(-11.55F, -1.8F, -4.851F, 23.0F, 3.0F, 9.0F)
                .texOffs(314, 80).addBox(-4.851F, -1.8F, -11.55F, 9.0F, 3.0F, 23.0F, new CubeDeformation(0.06F))
                .texOffs(220, 136).addBox(-8.316F, -1.65F, -8.316F, 16.0F, 3.0F, 16.0F), PartPose.offset(18.0F, 0.0F, -14.5F));
        PartDefinition p_fore_tip_l = root.addOrReplaceChild("fore_tip_l", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-1.8F, -1.8F, -34.0F, 3.0F, 3.0F, 35.0F)
                .texOffs(150, 175).addBox(0.0F, -0.5F, -12.0F, 36.0F, 1.0F, 12.0F)
                .texOffs(140, 191).addBox(0.0F, -0.5F, -22.0F, 27.0F, 1.0F, 10.0F)
                .texOffs(152, 203).addBox(0.0F, -0.5F, -31.0F, 17.0F, 1.0F, 9.0F)
                .texOffs(296, 203).addBox(-3.0F, -0.5F, -39.0F, 11.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fore_tip_l.addOrReplaceChild("ft_l", CubeListBuilder.create()
                .texOffs(64, 191).addBox(-2.0F, -0.6F, -10.0F, 8.0F, 1.0F, 11.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, -36.0F, 0.0F, -0.5934F, 0.0F));
        PartDefinition p_hind_a_l = root.addOrReplaceChild("hind_a_l", CubeListBuilder.create()
                .texOffs(356, 42).addBox(-1.8F, -1.8F, -27.0F, 3.0F, 3.0F, 28.0F)
                .texOffs(62, 80).addBox(-14.0F, -0.5F, -27.0F, 36.0F, 1.0F, 27.0F, new CubeDeformation(0.06F))
                .texOffs(252, 158).addBox(-19.0F, -0.5F, -22.0F, 5.0F, 1.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ha_l = p_hind_a_l.addOrReplaceChild("ha_l", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, 0.0F, -16.5F, 0.0F, 0.3491F, 0.0F));
        p_ha_l.addOrReplaceChild("hc_l0", CubeListBuilder.create()
                .texOffs(492, 203).addBox(-1.952F, -1.4F, -2.9F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(1.693F, 0.0F, -6.792F, 0.0F, 1.326F, 0.0F));
        p_ha_l.addOrReplaceChild("hc_l1", CubeListBuilder.create()
                .texOffs(372, 203).addBox(-2.641F, -1.4F, -2.9F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(5.516F, 0.0F, -4.31F, 0.0F, 0.6632F, 0.0F));
        p_ha_l.addOrReplaceChild("hc_l2", CubeListBuilder.create()
                .texOffs(392, 203).addBox(-2.9F, -1.4F, -2.9F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offset(7.0F, 0.0F, 0.0F));
        p_ha_l.addOrReplaceChild("hc_l3", CubeListBuilder.create()
                .texOffs(412, 203).addBox(-2.641F, -1.4F, -2.9F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(5.516F, 0.0F, 4.31F, 0.0F, -0.6632F, 0.0F));
        p_ha_l.addOrReplaceChild("hc_l4", CubeListBuilder.create()
                .texOffs(0, 213).addBox(-1.952F, -1.4F, -2.9F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(1.693F, 0.0F, 6.792F, 0.0F, -1.326F, 0.0F));
        root.addOrReplaceChild("hind_b_l", CubeListBuilder.create()
                .texOffs(44, 136).addBox(-1.4F, -1.4F, -19.0F, 2.0F, 2.0F, 20.0F)
                .texOffs(0, 203).addBox(-13.0F, -0.5F, -9.0F, 29.0F, 1.0F, 9.0F)
                .texOffs(288, 191).addBox(-8.0F, -0.5F, -19.0F, 19.0F, 1.0F, 10.0F, new CubeDeformation(0.18F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_arm_r", CubeListBuilder.create()
                .texOffs(418, 42).addBox(-2.5F, -2.5F, -24.0F, 5.0F, 5.0F, 26.0F)
                .texOffs(102, 111).addBox(-27.0F, -0.5F, -24.0F, 27.0F, 1.0F, 24.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore_mid_r = root.addOrReplaceChild("fore_mid_r", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2.2F, -2.2F, -37.0F, 4.0F, 4.0F, 38.0F)
                .texOffs(318, 0).addBox(-38.0F, -0.5F, -37.0F, 38.0F, 1.0F, 37.0F, new CubeDeformation(0.06F))
                .texOffs(440, 111).addBox(-43.0F, -0.5F, -29.0F, 5.0F, 1.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fore_mid_r.addOrReplaceChild("fm_r", CubeListBuilder.create()
                .texOffs(0, 191).addBox(-11.55F, -1.8F, -4.851F, 23.0F, 3.0F, 9.0F)
                .texOffs(378, 80).addBox(-4.851F, -1.8F, -11.55F, 9.0F, 3.0F, 23.0F, new CubeDeformation(0.06F))
                .texOffs(284, 136).addBox(-8.316F, -1.65F, -8.316F, 16.0F, 3.0F, 16.0F), PartPose.offset(-18.0F, 0.0F, -14.5F));
        PartDefinition p_fore_tip_r = root.addOrReplaceChild("fore_tip_r", CubeListBuilder.create()
                .texOffs(76, 42).addBox(-1.8F, -1.8F, -34.0F, 3.0F, 3.0F, 35.0F)
                .texOffs(246, 175).addBox(-36.0F, -0.5F, -12.0F, 36.0F, 1.0F, 12.0F)
                .texOffs(214, 191).addBox(-27.0F, -0.5F, -22.0F, 27.0F, 1.0F, 10.0F)
                .texOffs(204, 203).addBox(-17.0F, -0.5F, -31.0F, 17.0F, 1.0F, 9.0F)
                .texOffs(334, 203).addBox(-8.0F, -0.5F, -39.0F, 11.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fore_tip_r.addOrReplaceChild("ft_r", CubeListBuilder.create()
                .texOffs(102, 191).addBox(-6.0F, -0.6F, -10.0F, 8.0F, 1.0F, 11.0F), PartPose.offsetAndRotation(2.0F, 0.0F, -36.0F, 0.0F, 0.5934F, 0.0F));
        PartDefinition p_hind_a_r = root.addOrReplaceChild("hind_a_r", CubeListBuilder.create()
                .texOffs(0, 80).addBox(-1.8F, -1.8F, -27.0F, 3.0F, 3.0F, 28.0F)
                .texOffs(188, 80).addBox(-22.0F, -0.5F, -27.0F, 36.0F, 1.0F, 27.0F, new CubeDeformation(0.06F))
                .texOffs(294, 158).addBox(14.0F, -0.5F, -22.0F, 5.0F, 1.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ha_r = p_hind_a_r.addOrReplaceChild("ha_r", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 0.0F, -16.5F, 0.0F, -0.3491F, 0.0F));
        p_ha_r.addOrReplaceChild("hc_r0", CubeListBuilder.create()
                .texOffs(16, 213).addBox(-1.952F, -1.4F, -2.9F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-1.693F, 0.0F, -6.792F, 0.0F, -1.326F, 0.0F));
        p_ha_r.addOrReplaceChild("hc_r1", CubeListBuilder.create()
                .texOffs(432, 203).addBox(-2.641F, -1.4F, -2.9F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(-5.516F, 0.0F, -4.31F, 0.0F, -0.6632F, 0.0F));
        p_ha_r.addOrReplaceChild("hc_r2", CubeListBuilder.create()
                .texOffs(452, 203).addBox(-2.9F, -1.4F, -2.9F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offset(-7.0F, 0.0F, 0.0F));
        p_ha_r.addOrReplaceChild("hc_r3", CubeListBuilder.create()
                .texOffs(472, 203).addBox(-2.641F, -1.4F, -2.9F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(-5.516F, 0.0F, 4.31F, 0.0F, 0.6632F, 0.0F));
        p_ha_r.addOrReplaceChild("hc_r4", CubeListBuilder.create()
                .texOffs(32, 213).addBox(-1.952F, -1.4F, -2.9F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-1.693F, 0.0F, 6.792F, 0.0F, 1.326F, 0.0F));
        root.addOrReplaceChild("hind_b_r", CubeListBuilder.create()
                .texOffs(88, 136).addBox(-1.4F, -1.4F, -19.0F, 2.0F, 2.0F, 20.0F)
                .texOffs(76, 203).addBox(-16.0F, -0.5F, -9.0F, 29.0F, 1.0F, 9.0F)
                .texOffs(346, 191).addBox(-11.0F, -0.5F, -19.0F, 19.0F, 1.0F, 10.0F, new CubeDeformation(0.18F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ribbon", CubeListBuilder.create()
                .texOffs(66, 175).addBox(-3.0F, -0.5F, -13.0F, 6.0F, 1.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ribbon_tip = root.addOrReplaceChild("ribbon_tip", CubeListBuilder.create()
                .texOffs(476, 191).addBox(-4.0F, -0.5F, -7.0F, 8.0F, 1.0F, 8.0F)
                .texOffs(256, 203).addBox(-5.5F, -0.5F, -16.0F, 11.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ribbon_tip.addOrReplaceChild("rt", CubeListBuilder.create()
                .texOffs(96, 213).addBox(-3.142F, -1.0F, -1.319F, 6.0F, 2.0F, 2.0F)
                .texOffs(484, 175).addBox(-1.319F, -1.0F, -3.142F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(80, 213).addBox(-2.262F, -0.85F, -2.262F, 4.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 0.0F, -11.5F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
