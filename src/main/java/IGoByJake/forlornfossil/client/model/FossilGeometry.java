package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class FossilGeometry {
    private FossilGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -13.0F, -18.0F, 10.0F, 10.0F, 40.0F)
                .texOffs(244, 88).addBox(-4.0F, 15.0F, -13.0F, 8.0F, 5.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_keel", CubeListBuilder.create()
                .texOffs(196, 186).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 17.0F, -13.0F, 0.0F, 0.7854F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin0", CubeListBuilder.create()
                .texOffs(428, 145).addBox(-1.5F, -10.0F, -3.0F, 3.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -13.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin1", CubeListBuilder.create()
                .texOffs(446, 145).addBox(-1.5F, -11.0F, -3.0F, 3.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -5.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin2", CubeListBuilder.create()
                .texOffs(464, 145).addBox(-1.5F, -12.0F, -3.0F, 3.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 3.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin3", CubeListBuilder.create()
                .texOffs(482, 145).addBox(-1.5F, -11.0F, -3.0F, 3.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 11.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin4", CubeListBuilder.create()
                .texOffs(0, 167).addBox(-1.5F, -10.0F, -3.0F, 3.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 19.0F, -0.384F, 0.0F, 0.0F));
        PartDefinition p_rib_l0 = p_chest.addOrReplaceChild("rib_l0", CubeListBuilder.create()
                .texOffs(112, 145).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 17.0F, 4.0F), PartPose.offsetAndRotation(4.0F, -11.0F, -14.0F, 0.0F, 0.0F, -1.012F));
        p_rib_l0.addOrReplaceChild("rib_low_l0", CubeListBuilder.create()
                .texOffs(500, 145).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition p_rib_l1 = p_chest.addOrReplaceChild("rib_l1", CubeListBuilder.create()
                .texOffs(216, 120).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(4.0F, -11.0F, -5.6F, 0.0F, 0.0F, -1.012F));
        p_rib_l1.addOrReplaceChild("rib_low_l1", CubeListBuilder.create()
                .texOffs(176, 145).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 18.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition p_rib_l2 = p_chest.addOrReplaceChild("rib_l2", CubeListBuilder.create()
                .texOffs(492, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 21.0F, 4.0F), PartPose.offsetAndRotation(4.0F, -11.0F, 2.8F, 0.0F, 0.0F, -1.012F));
        p_rib_l2.addOrReplaceChild("rib_low_l2", CubeListBuilder.create()
                .texOffs(414, 120).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition p_rib_l3 = p_chest.addOrReplaceChild("rib_l3", CubeListBuilder.create()
                .texOffs(232, 120).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(4.0F, -11.0F, 11.2F, 0.0F, 0.0F, -1.012F));
        p_rib_l3.addOrReplaceChild("rib_low_l3", CubeListBuilder.create()
                .texOffs(188, 145).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 18.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition p_rib_l4 = p_chest.addOrReplaceChild("rib_l4", CubeListBuilder.create()
                .texOffs(128, 145).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 17.0F, 4.0F), PartPose.offsetAndRotation(4.0F, -11.0F, 19.6F, 0.0F, 0.0F, -1.012F));
        p_rib_l4.addOrReplaceChild("rib_low_l4", CubeListBuilder.create()
                .texOffs(438, 167).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_chest.addOrReplaceChild("blade_l", CubeListBuilder.create()
                .texOffs(460, 0).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 24.0F, 12.0F), PartPose.offsetAndRotation(13.0F, -9.0F, -12.0F, 0.384F, 0.0F, -0.2443F));
        PartDefinition p_rib_r0 = p_chest.addOrReplaceChild("rib_r0", CubeListBuilder.create()
                .texOffs(144, 145).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 17.0F, 4.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, -14.0F, 0.0F, 0.0F, 1.012F));
        p_rib_r0.addOrReplaceChild("rib_low_r0", CubeListBuilder.create()
                .texOffs(384, 167).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        PartDefinition p_rib_r1 = p_chest.addOrReplaceChild("rib_r1", CubeListBuilder.create()
                .texOffs(248, 120).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, -5.6F, 0.0F, 0.0F, 1.012F));
        p_rib_r1.addOrReplaceChild("rib_low_r1", CubeListBuilder.create()
                .texOffs(200, 145).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 18.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        PartDefinition p_rib_r2 = p_chest.addOrReplaceChild("rib_r2", CubeListBuilder.create()
                .texOffs(496, 88).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 21.0F, 4.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, 2.8F, 0.0F, 0.0F, 1.012F));
        p_rib_r2.addOrReplaceChild("rib_low_r2", CubeListBuilder.create()
                .texOffs(426, 120).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        PartDefinition p_rib_r3 = p_chest.addOrReplaceChild("rib_r3", CubeListBuilder.create()
                .texOffs(264, 120).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, 11.2F, 0.0F, 0.0F, 1.012F));
        p_rib_r3.addOrReplaceChild("rib_low_r3", CubeListBuilder.create()
                .texOffs(212, 145).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 18.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        PartDefinition p_rib_r4 = p_chest.addOrReplaceChild("rib_r4", CubeListBuilder.create()
                .texOffs(160, 145).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 17.0F, 4.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, 19.6F, 0.0F, 0.0F, 1.012F));
        p_rib_r4.addOrReplaceChild("rib_low_r4", CubeListBuilder.create()
                .texOffs(450, 167).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        p_chest.addOrReplaceChild("blade_r", CubeListBuilder.create()
                .texOffs(72, 50).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 24.0F, 12.0F), PartPose.offsetAndRotation(-13.0F, -9.0F, -12.0F, 0.384F, 0.0F, 0.2443F));
        PartDefinition p_vertebra = root.addOrReplaceChild("vertebra", CubeListBuilder.create()
                .texOffs(0, 120).addBox(-4.5F, -4.5F, -8.0F, 9.0F, 9.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_vertebra.addOrReplaceChild("vt_fin", CubeListBuilder.create()
                .texOffs(420, 167).addBox(-1.5F, -10.0F, -3.0F, 3.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition p_vt_rib_l = p_vertebra.addOrReplaceChild("vt_rib_l", CubeListBuilder.create()
                .texOffs(396, 167).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(4.0F, -2.0F, 0.0F, 0.0F, 0.0F, -1.082F));
        p_vt_rib_l.addOrReplaceChild("vt_rib_low_l", CubeListBuilder.create()
                .texOffs(324, 186).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.9076F));
        PartDefinition p_vt_rib_r = p_vertebra.addOrReplaceChild("vt_rib_r", CubeListBuilder.create()
                .texOffs(408, 167).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(-4.0F, -2.0F, 0.0F, 0.0F, 0.0F, 1.082F));
        p_vt_rib_r.addOrReplaceChild("vt_rib_low_r", CubeListBuilder.create()
                .texOffs(336, 186).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, -0.9076F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(380, 0).addBox(-6.0F, -9.0F, -14.0F, 12.0F, 12.0F, 28.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_fin0", CubeListBuilder.create()
                .texOffs(330, 167).addBox(-1.5F, -11.0F, -3.0F, 3.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -9.0F, -0.3491F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_fin1", CubeListBuilder.create()
                .texOffs(348, 167).addBox(-1.5F, -11.0F, -3.0F, 3.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -1.0F, -0.3491F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_fin2", CubeListBuilder.create()
                .texOffs(366, 167).addBox(-1.5F, -11.0F, -3.0F, 3.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 7.0F, -0.3491F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_l", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-2.0F, -6.0F, -17.0F, 5.0F, 17.0F, 32.0F), PartPose.offsetAndRotation(7.0F, -6.0F, 0.0F, 0.0F, 0.1396F, -0.4189F));
        p_hips.addOrReplaceChild("hp_r", CubeListBuilder.create()
                .texOffs(174, 0).addBox(-2.0F, -6.0F, -17.0F, 5.0F, 17.0F, 32.0F), PartPose.offsetAndRotation(-7.0F, -6.0F, 0.0F, 0.0F, -0.1396F, 0.4189F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(62, 88).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 12.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fin0", CubeListBuilder.create()
                .texOffs(164, 186).addBox(-1.5F, -8.0F, -2.5F, 3.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -4.0F, -0.4189F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fin1", CubeListBuilder.create()
                .texOffs(180, 186).addBox(-1.5F, -8.0F, -2.5F, 3.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -11.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_skull = root.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(104, 50).addBox(-10.0F, -10.0F, -16.0F, 20.0F, 15.0F, 20.0F)
                .texOffs(120, 186).addBox(8.0F, -7.0F, -13.0F, 3.0F, 7.0F, 8.0F)
                .texOffs(496, 186).addBox(9.4F, -5.0F, -11.0F, 2.0F, 3.0F, 4.0F)
                .texOffs(142, 186).addBox(-11.0F, -7.0F, -13.0F, 3.0F, 7.0F, 8.0F)
                .texOffs(40, 202).addBox(-11.4F, -5.0F, -11.0F, 2.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_skull.addOrReplaceChild("sk_snout", CubeListBuilder.create()
                .texOffs(172, 88).addBox(-9.0F, -6.0F, -9.0F, 18.0F, 11.0F, 18.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -17.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sk_beak = p_skull.addOrReplaceChild("sk_beak", CubeListBuilder.create()
                .texOffs(438, 120).addBox(-5.5F, -5.0F, -5.5F, 11.0F, 11.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -27.0F, 0.0F, 0.7854F, 0.0F));
        p_sk_beak.addOrReplaceChild("sk_hook", CubeListBuilder.create()
                .texOffs(432, 186).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offset(-3.0F, 6.0F, -3.0F));
        PartDefinition p_sk_crest = p_skull.addOrReplaceChild("sk_crest", CubeListBuilder.create()
                .texOffs(224, 145).addBox(-13.0F, -15.0F, -2.0F, 26.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 1.0F, -0.6632F, 0.0F, 0.0F));
        p_sk_crest.addOrReplaceChild("sk_crest_top", CubeListBuilder.create()
                .texOffs(28, 145).addBox(-8.0F, -8.0F, -2.5F, 16.0F, 16.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_sk_stump_l = p_skull.addOrReplaceChild("sk_stump_l", CubeListBuilder.create()
                .texOffs(36, 186).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 10.0F, 6.0F), PartPose.offsetAndRotation(7.0F, -9.0F, -9.0F, -0.8029F, -0.1745F, 0.0F));
        p_sk_stump_l.addOrReplaceChild("sk_stump_tip_l", CubeListBuilder.create()
                .texOffs(448, 186).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.4189F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_l0", CubeListBuilder.create()
                .texOffs(504, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(8.0F, 4.5F, -4.0F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_l1", CubeListBuilder.create()
                .texOffs(196, 202).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(6.9F, 4.5F, -8.4F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_l2", CubeListBuilder.create()
                .texOffs(204, 202).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(5.8F, 4.5F, -12.8F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_l3", CubeListBuilder.create()
                .texOffs(212, 202).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(4.7F, 4.5F, -17.2F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sk_stump_r = p_skull.addOrReplaceChild("sk_stump_r", CubeListBuilder.create()
                .texOffs(60, 186).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 10.0F, 6.0F), PartPose.offsetAndRotation(-7.0F, -9.0F, -9.0F, -0.8029F, 0.1745F, 0.0F));
        p_sk_stump_r.addOrReplaceChild("sk_stump_tip_r", CubeListBuilder.create()
                .texOffs(464, 186).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.4189F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_r0", CubeListBuilder.create()
                .texOffs(220, 202).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-8.0F, 4.5F, -4.0F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_r1", CubeListBuilder.create()
                .texOffs(228, 202).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-6.9F, 4.5F, -8.4F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_r2", CubeListBuilder.create()
                .texOffs(236, 202).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-5.8F, 4.5F, -12.8F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_r3", CubeListBuilder.create()
                .texOffs(244, 202).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-4.7F, 4.5F, -17.2F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(420, 88).addBox(-8.0F, 0.0F, -20.0F, 16.0F, 5.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_jw_tip = p_jaw.addOrReplaceChild("jw_tip", CubeListBuilder.create()
                .texOffs(18, 167).addBox(-6.0F, -2.0F, -6.0F, 12.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 1.5F, -20.0F, 0.0F, 0.7854F, 0.0F));
        p_jw_tip.addOrReplaceChild("jw_hook", CubeListBuilder.create()
                .texOffs(480, 186).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offset(-3.0F, -2.0F, -3.0F));
        p_jaw.addOrReplaceChild("jw_tooth_l0", CubeListBuilder.create()
                .texOffs(252, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(6.6F, 0.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_l1", CubeListBuilder.create()
                .texOffs(260, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(6.6F, 0.0F, -7.4F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_l2", CubeListBuilder.create()
                .texOffs(268, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(6.6F, 0.0F, -11.8F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_l3", CubeListBuilder.create()
                .texOffs(276, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(6.6F, 0.0F, -16.2F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_r0", CubeListBuilder.create()
                .texOffs(284, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-6.6F, 0.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_r1", CubeListBuilder.create()
                .texOffs(292, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-6.6F, 0.0F, -7.4F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_r2", CubeListBuilder.create()
                .texOffs(300, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-6.6F, 0.0F, -11.8F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_r3", CubeListBuilder.create()
                .texOffs(308, 202).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-6.6F, 0.0F, -16.2F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_gorget = root.addOrReplaceChild("gorget", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_gorget.addOrReplaceChild("bead0", CubeListBuilder.create()
                .texOffs(52, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-7.361F, -4.25F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead1", CubeListBuilder.create()
                .texOffs(64, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-8.5F, 5.205e-16F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead2", CubeListBuilder.create()
                .texOffs(76, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-7.361F, 4.25F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead3", CubeListBuilder.create()
                .texOffs(88, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-4.25F, 7.361F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead4", CubeListBuilder.create()
                .texOffs(100, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead5", CubeListBuilder.create()
                .texOffs(112, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(4.25F, 7.361F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead6", CubeListBuilder.create()
                .texOffs(124, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(7.361F, 4.25F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead7", CubeListBuilder.create()
                .texOffs(136, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(8.5F, 5.205e-16F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead8", CubeListBuilder.create()
                .texOffs(148, 202).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(7.361F, -4.25F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead_big", CubeListBuilder.create()
                .texOffs(260, 186).addBox(-3.5F, -3.5F, -2.5F, 7.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 9.5F, -1.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("bead_core", CubeListBuilder.create()
                .texOffs(284, 186).addBox(-5.0F, -5.0F, -1.0F, 10.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("humerus", CubeListBuilder.create()
                .texOffs(232, 50).addBox(-4.5F, -5.0F, -23.0F, 9.0F, 10.0F, 24.0F)
                .texOffs(326, 120).addBox(-6.0F, -7.0F, -6.0F, 12.0F, 13.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ulna = root.addOrReplaceChild("ulna", CubeListBuilder.create()
                .texOffs(394, 50).addBox(-4.0F, -4.5F, -22.0F, 8.0F, 9.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ulna.addOrReplaceChild("ul_spur", CubeListBuilder.create()
                .texOffs(224, 186).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-5.0F, -6.0F, -24.0F, 10.0F, 12.0F, 26.0F)
                .texOffs(370, 120).addBox(-6.5F, -7.5F, -5.0F, 13.0F, 14.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-4.5F, -5.0F, -21.0F, 9.0F, 10.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(70, 145).addBox(-4.5F, -4.5F, -10.0F, 9.0F, 9.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_foot = root.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(284, 145).addBox(-7.0F, -7.0F, -6.0F, 14.0F, 7.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_foot.addOrReplaceChild("ft_toe0", CubeListBuilder.create()
                .texOffs(372, 186).addBox(-2.2F, -3.0F, -4.0F, 4.0F, 5.0F, 6.0F)
                .texOffs(160, 202).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-4.6F, -2.0F, -6.0F, 0.0F, 0.2443F, 0.0F));
        p_foot.addOrReplaceChild("ft_toe1", CubeListBuilder.create()
                .texOffs(392, 186).addBox(-2.2F, -3.0F, -4.0F, 4.0F, 5.0F, 6.0F)
                .texOffs(172, 202).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 3.0F), PartPose.offset(0.0F, -2.0F, -6.0F));
        p_foot.addOrReplaceChild("ft_toe2", CubeListBuilder.create()
                .texOffs(412, 186).addBox(-2.2F, -3.0F, -4.0F, 4.0F, 5.0F, 6.0F)
                .texOffs(184, 202).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(4.6F, -2.0F, -6.0F, 0.0F, -0.2443F, 0.0F));
        PartDefinition p_tailbone = root.addOrReplaceChild("tailbone", CubeListBuilder.create()
                .texOffs(168, 120).addBox(-4.5F, -4.5F, -14.0F, 9.0F, 9.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tailbone.addOrReplaceChild("tb_fin", CubeListBuilder.create()
                .texOffs(244, 186).addBox(-1.5F, -7.0F, -2.5F, 3.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -5.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tailtip = root.addOrReplaceChild("tailtip", CubeListBuilder.create()
                .texOffs(366, 145).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tailtip.addOrReplaceChild("tt_spike_l0", CubeListBuilder.create()
                .texOffs(498, 167).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -1.0F, -7.0F, 0.0F, -0.4189F, 0.9774F));
        p_tailtip.addOrReplaceChild("tt_spike_r0", CubeListBuilder.create()
                .texOffs(84, 186).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -1.0F, -7.0F, 0.0F, 0.4189F, -0.9774F));
        p_tailtip.addOrReplaceChild("tt_spike_l1", CubeListBuilder.create()
                .texOffs(96, 186).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -1.0F, -12.0F, 0.0F, -0.4189F, 1.047F));
        p_tailtip.addOrReplaceChild("tt_spike_r1", CubeListBuilder.create()
                .texOffs(108, 186).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -1.0F, -12.0F, 0.0F, 0.4189F, -1.047F));
        PartDefinition p_face = root.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_mask = p_face.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(0, 202).addBox(12.0F, -10.0F, -5.6F, 8.0F, 5.0F, 2.0F)
                .texOffs(316, 202).addBox(14.0F, -9.0F, -6.2F, 4.0F, 2.0F, 1.0F)
                .texOffs(20, 202).addBox(-20.0F, -10.0F, -5.6F, 8.0F, 5.0F, 2.0F)
                .texOffs(326, 202).addBox(-18.0F, -9.0F, -6.2F, 4.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -15.0F, -20.0F, -0.1745F, 0.0F, 0.0F));
        p_mask.addOrReplaceChild("plate_main", CubeListBuilder.create()
                .texOffs(248, 0).addBox(-19.0F, -19.0F, -4.0F, 38.0F, 38.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_mask.addOrReplaceChild("plate_brow", CubeListBuilder.create()
                .texOffs(50, 120).addBox(-25.0F, -8.0F, -4.0F, 50.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -14.0F, -1.0F, 0.1745F, 0.0F, 0.0F));
        p_mask.addOrReplaceChild("plate_chin", CubeListBuilder.create()
                .texOffs(280, 120).addBox(-7.0F, -7.0F, -5.0F, 14.0F, 14.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 17.0F, -4.0F, -0.3491F, 0.0F, 0.7854F));
        p_mask.addOrReplaceChild("ridge", CubeListBuilder.create()
                .texOffs(340, 0).addBox(-5.0F, -17.0F, -5.0F, 10.0F, 34.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
        p_mask.addOrReplaceChild("ridge_low", CubeListBuilder.create()
                .texOffs(338, 145).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 13.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 17.0F, -4.0F, 0.2443F, 0.7854F, 0.0F));
        PartDefinition p_nose_horn = p_mask.addOrReplaceChild("nose_horn", CubeListBuilder.create()
                .texOffs(404, 145).addBox(-3.0F, -12.0F, -3.0F, 6.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -8.0F, 0.4887F, 0.7854F, 0.0F));
        p_nose_horn.addOrReplaceChild("nose_horn2", CubeListBuilder.create()
                .texOffs(308, 186).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition p_cheek_l = p_mask.addOrReplaceChild("cheek_l", CubeListBuilder.create(), PartPose.offsetAndRotation(21.0F, -1.0F, 3.0F, 0.0F, -0.4538F, 0.0F));
        p_cheek_l.addOrReplaceChild("cheek_plate_l", CubeListBuilder.create()
                .texOffs(308, 88).addBox(-11.0F, -11.0F, -3.0F, 22.0F, 22.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_cheek_l.addOrReplaceChild("cheek_spur_l", CubeListBuilder.create()
                .texOffs(246, 167).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(13.0F, 5.0F, 1.0F, 0.0F, 0.0F, -0.6632F));
        PartDefinition p_horn_l = p_mask.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(462, 167).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 7.0F, 9.0F), PartPose.offsetAndRotation(17.0F, -20.0F, -2.0F, -0.9076F, -0.2443F, 0.0F));
        PartDefinition p_horn_b_l = p_horn_l.addOrReplaceChild("horn_b_l", CubeListBuilder.create()
                .texOffs(482, 120).addBox(-3.5F, -15.0F, -3.5F, 7.0F, 15.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.2443F, 0.7854F, 0.0F));
        PartDefinition p_horn_c_l = p_horn_b_l.addOrReplaceChild("horn_c_l", CubeListBuilder.create()
                .texOffs(290, 167).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.2094F, 0.0F, 0.1396F));
        p_horn_c_l.addOrReplaceChild("horn_d_l", CubeListBuilder.create()
                .texOffs(348, 186).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.1745F, 0.0F, 0.1396F));
        PartDefinition p_cheek_r = p_mask.addOrReplaceChild("cheek_r", CubeListBuilder.create(), PartPose.offsetAndRotation(-21.0F, -1.0F, 3.0F, 0.0F, 0.4538F, 0.0F));
        p_cheek_r.addOrReplaceChild("cheek_plate_r", CubeListBuilder.create()
                .texOffs(364, 88).addBox(-11.0F, -11.0F, -3.0F, 22.0F, 22.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_cheek_r.addOrReplaceChild("cheek_spur_r", CubeListBuilder.create()
                .texOffs(268, 167).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(-13.0F, 5.0F, 1.0F, 0.0F, 0.0F, 0.6632F));
        PartDefinition p_horn_r = p_mask.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(0, 186).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 7.0F, 9.0F), PartPose.offsetAndRotation(-17.0F, -20.0F, -2.0F, -0.9076F, 0.2443F, 0.0F));
        PartDefinition p_horn_b_r = p_horn_r.addOrReplaceChild("horn_b_r", CubeListBuilder.create()
                .texOffs(0, 145).addBox(-3.5F, -15.0F, -3.5F, 7.0F, 15.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.2443F, -0.7854F, 0.0F));
        PartDefinition p_horn_c_r = p_horn_b_r.addOrReplaceChild("horn_c_r", CubeListBuilder.create()
                .texOffs(310, 167).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.2094F, 0.0F, -0.1396F));
        p_horn_c_r.addOrReplaceChild("horn_d_r", CubeListBuilder.create()
                .texOffs(360, 186).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.1745F, 0.0F, -0.1396F));
        PartDefinition p_frill = p_mask.addOrReplaceChild("frill", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -10.0F, 8.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_frill0 = p_frill.addOrReplaceChild("frill0", CubeListBuilder.create()
                .texOffs(456, 50).addBox(-10.0F, -27.0F, -2.0F, 20.0F, 27.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.292F));
        p_frill0.addOrReplaceChild("scute0", CubeListBuilder.create()
                .texOffs(66, 167).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -27.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill1 = p_frill.addOrReplaceChild("frill1", CubeListBuilder.create()
                .texOffs(298, 50).addBox(-10.0F, -30.0F, -2.0F, 20.0F, 30.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6458F));
        p_frill1.addOrReplaceChild("scute1", CubeListBuilder.create()
                .texOffs(102, 167).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill2 = p_frill.addOrReplaceChild("frill2", CubeListBuilder.create()
                .texOffs(184, 50).addBox(-10.0F, -31.0F, -2.0F, 20.0F, 31.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_frill2.addOrReplaceChild("scute2", CubeListBuilder.create()
                .texOffs(138, 167).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -31.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill3 = p_frill.addOrReplaceChild("frill3", CubeListBuilder.create()
                .texOffs(346, 50).addBox(-10.0F, -30.0F, -2.0F, 20.0F, 30.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6458F));
        p_frill3.addOrReplaceChild("scute3", CubeListBuilder.create()
                .texOffs(174, 167).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill4 = p_frill.addOrReplaceChild("frill4", CubeListBuilder.create()
                .texOffs(124, 88).addBox(-10.0F, -27.0F, -2.0F, 20.0F, 27.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.292F));
        p_frill4.addOrReplaceChild("scute4", CubeListBuilder.create()
                .texOffs(210, 167).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -27.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
