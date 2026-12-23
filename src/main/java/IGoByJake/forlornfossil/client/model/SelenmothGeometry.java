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
                .texOffs(188, 0).addBox(-10.0F, -10.0F, -13.0F, 20.0F, 20.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_thorax.addOrReplaceChild("tx", CubeListBuilder.create()
                .texOffs(280, 0).addBox(-10.0F, -10.0F, -12.85F, 20.0F, 20.0F, 26.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_thorax.addOrReplaceChild("tx_top", CubeListBuilder.create()
                .texOffs(220, 84).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 12.0F, 19.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ruff = root.addOrReplaceChild("ruff", CubeListBuilder.create()
                .texOffs(448, 0).addBox(-11.5F, -11.5F, -7.0F, 23.0F, 23.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ruff.addOrReplaceChild("rf", CubeListBuilder.create()
                .texOffs(448, 46).addBox(-11.5F, -11.5F, -6.85F, 23.0F, 23.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_rf_0 = p_ruff.addOrReplaceChild("rf_0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rf_0.addOrReplaceChild("rf_t0", CubeListBuilder.create()
                .texOffs(496, 149).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_1 = p_ruff.addOrReplaceChild("rf_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6283F));
        p_rf_1.addOrReplaceChild("rf_t1", CubeListBuilder.create()
                .texOffs(492, 176).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_2 = p_ruff.addOrReplaceChild("rf_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.257F));
        p_rf_2.addOrReplaceChild("rf_t2", CubeListBuilder.create()
                .texOffs(44, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_3 = p_ruff.addOrReplaceChild("rf_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.885F));
        p_rf_3.addOrReplaceChild("rf_t3", CubeListBuilder.create()
                .texOffs(58, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_4 = p_ruff.addOrReplaceChild("rf_4", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.513F));
        p_rf_4.addOrReplaceChild("rf_t4", CubeListBuilder.create()
                .texOffs(72, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_5 = p_ruff.addOrReplaceChild("rf_5", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_rf_5.addOrReplaceChild("rf_t5", CubeListBuilder.create()
                .texOffs(86, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_6 = p_ruff.addOrReplaceChild("rf_6", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.77F));
        p_rf_6.addOrReplaceChild("rf_t6", CubeListBuilder.create()
                .texOffs(100, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_7 = p_ruff.addOrReplaceChild("rf_7", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.398F));
        p_rf_7.addOrReplaceChild("rf_t7", CubeListBuilder.create()
                .texOffs(114, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_8 = p_ruff.addOrReplaceChild("rf_8", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.027F));
        p_rf_8.addOrReplaceChild("rf_t8", CubeListBuilder.create()
                .texOffs(128, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_rf_9 = p_ruff.addOrReplaceChild("rf_9", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.655F));
        p_rf_9.addOrReplaceChild("rf_t9", CubeListBuilder.create()
                .texOffs(142, 223).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -3.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(54, 149).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 11.0F, 12.0F)
                .texOffs(482, 119).addBox(4.0F, -5.0F, -6.0F, 5.0F, 8.0F, 7.0F)
                .texOffs(468, 176).addBox(-9.0F, -5.0F, -6.0F, 5.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_r", CubeListBuilder.create()
                .texOffs(148, 149).addBox(-6.0F, -6.0F, -5.0F, 12.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hd_palpl", CubeListBuilder.create()
                .texOffs(0, 223).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(2.0F, 4.0F, -6.0F, 0.5236F, 0.1396F, 0.0F));
        p_head.addOrReplaceChild("hd_palpr", CubeListBuilder.create()
                .texOffs(22, 223).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(-2.0F, 4.0F, -6.0F, 0.5236F, -0.1396F, 0.0F));
        p_head.addOrReplaceChild("hd_tongue", CubeListBuilder.create()
                .texOffs(476, 195).addBox(-0.5F, -0.5F, -11.0F, 1.0F, 1.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -6.0F, 1.047F, 0.0F, 0.0F));
        root.addOrReplaceChild("antenna_l", CubeListBuilder.create()
                .texOffs(406, 84).addBox(-0.5F, -0.5F, -28.0F, 1.0F, 1.0F, 29.0F)
                .texOffs(288, 234).addBox(-5.0F, 0.0F, -4.0F, 11.0F, 1.0F, 1.0F)
                .texOffs(88, 234).addBox(-8.0F, 0.0F, -7.0F, 17.0F, 1.0F, 1.0F)
                .texOffs(416, 223).addBox(-10.0F, 0.0F, -10.0F, 21.0F, 1.0F, 1.0F)
                .texOffs(320, 223).addBox(-11.0F, 0.0F, -13.0F, 23.0F, 1.0F, 1.0F)
                .texOffs(460, 223).addBox(-10.0F, 0.0F, -16.0F, 21.0F, 1.0F, 1.0F)
                .texOffs(124, 234).addBox(-8.0F, 0.0F, -19.0F, 17.0F, 1.0F, 1.0F)
                .texOffs(232, 234).addBox(-6.0F, 0.0F, -22.0F, 13.0F, 1.0F, 1.0F)
                .texOffs(336, 234).addBox(-4.0F, 0.0F, -25.0F, 9.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("antenna_r", CubeListBuilder.create()
                .texOffs(0, 119).addBox(-0.5F, -0.5F, -28.0F, 1.0F, 1.0F, 29.0F)
                .texOffs(312, 234).addBox(-5.0F, 0.0F, -4.0F, 11.0F, 1.0F, 1.0F)
                .texOffs(160, 234).addBox(-8.0F, 0.0F, -7.0F, 17.0F, 1.0F, 1.0F)
                .texOffs(0, 234).addBox(-10.0F, 0.0F, -10.0F, 21.0F, 1.0F, 1.0F)
                .texOffs(368, 223).addBox(-11.0F, 0.0F, -13.0F, 23.0F, 1.0F, 1.0F)
                .texOffs(44, 234).addBox(-10.0F, 0.0F, -16.0F, 21.0F, 1.0F, 1.0F)
                .texOffs(196, 234).addBox(-8.0F, 0.0F, -19.0F, 17.0F, 1.0F, 1.0F)
                .texOffs(260, 234).addBox(-6.0F, 0.0F, -22.0F, 13.0F, 1.0F, 1.0F)
                .texOffs(356, 234).addBox(-4.0F, 0.0F, -25.0F, 9.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_belly = root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(378, 46).addBox(-8.5F, -8.5F, -17.0F, 17.0F, 17.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_belly.addOrReplaceChild("bl", CubeListBuilder.create()
                .texOffs(150, 84).addBox(-8.5F, -8.5F, -16.85F, 17.0F, 17.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ring = root.addOrReplaceChild("ring", CubeListBuilder.create()
                .texOffs(428, 119).addBox(-9.0F, -9.0F, -9.0F, 18.0F, 18.0F, 9.0F)
                .texOffs(288, 149).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 18.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ring.addOrReplaceChild("rg", CubeListBuilder.create()
                .texOffs(0, 149).addBox(-9.0F, -9.0F, -8.85F, 18.0F, 18.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_ring.addOrReplaceChild("rg_b", CubeListBuilder.create()
                .texOffs(330, 149).addBox(-9.0F, -9.0F, -3.85F, 18.0F, 18.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ring_tip = root.addOrReplaceChild("ring_tip", CubeListBuilder.create()
                .texOffs(466, 84).addBox(-7.0F, -7.0F, -9.0F, 14.0F, 14.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ring_tip.addOrReplaceChild("rt", CubeListBuilder.create()
                .texOffs(102, 149).addBox(-7.0F, -7.0F, -8.85F, 14.0F, 14.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_ring_tip.addOrReplaceChild("rt_t", CubeListBuilder.create()
                .texOffs(404, 176).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(436, 176).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tarsus", CubeListBuilder.create()
                .texOffs(252, 223).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_arm_l", CubeListBuilder.create()
                .texOffs(282, 84).addBox(-2.0F, -2.0F, -26.0F, 4.0F, 4.0F, 27.0F)
                .texOffs(184, 119).addBox(-1.0F, 0.0F, -26.0F, 35.0F, 1.0F, 26.0F)
                .texOffs(192, 149).addBox(34.0F, 0.0F, -24.0F, 4.0F, 1.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore_mid_l = root.addOrReplaceChild("fore_mid_l", CubeListBuilder.create()
                .texOffs(372, 0).addBox(-1.5F, -1.5F, -34.0F, 3.0F, 3.0F, 35.0F)
                .texOffs(228, 46).addBox(-1.0F, 0.0F, -34.0F, 41.0F, 1.0F, 34.0F)
                .texOffs(60, 119).addBox(40.0F, 0.0F, -30.0F, 4.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fm_eye_l = p_fore_mid_l.addOrReplaceChild("fm_eye_l", CubeListBuilder.create()
                .texOffs(124, 176).addBox(-9.0F, -0.2F, -9.0F, 18.0F, 1.0F, 18.0F)
                .texOffs(192, 195).addBox(-6.0F, -0.6F, -6.0F, 12.0F, 2.0F, 12.0F), PartPose.offsetAndRotation(22.0F, -0.6F, -19.0F, 0.0F, 0.7854F, 0.0F));
        p_fm_eye_l.addOrReplaceChild("fm_pup_l", CubeListBuilder.create()
                .texOffs(272, 223).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("fore_tip_l", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-1.0F, -1.0F, -35.0F, 2.0F, 2.0F, 36.0F)
                .texOffs(288, 195).addBox(-1.0F, 0.0F, -12.0F, 35.0F, 1.0F, 12.0F)
                .texOffs(176, 210).addBox(-1.0F, 0.0F, -23.0F, 26.0F, 1.0F, 11.0F)
                .texOffs(156, 223).addBox(-1.0F, 0.0F, -32.0F, 15.0F, 1.0F, 9.0F)
                .texOffs(404, 210).addBox(34.0F, 0.0F, -11.0F, 3.0F, 1.0F, 10.0F)
                .texOffs(430, 210).addBox(25.0F, 0.0F, -22.0F, 3.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hind_l = root.addOrReplaceChild("hind_l", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, 0.0F, -44.0F, 2.0F, 1.0F, 45.0F)
                .texOffs(0, 195).addBox(-12.0F, 0.0F, -14.0F, 34.0F, 1.0F, 14.0F)
                .texOffs(372, 149).addBox(-18.0F, 0.0F, -32.0F, 44.0F, 1.0F, 18.0F)
                .texOffs(0, 210).addBox(-12.0F, 0.0F, -44.0F, 32.0F, 1.0F, 12.0F)
                .texOffs(268, 176).addBox(-6.0F, 0.0F, -62.0F, 16.0F, 1.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hind_l.addOrReplaceChild("hn_eye_l", CubeListBuilder.create()
                .texOffs(324, 210).addBox(-5.0F, -0.4F, -5.0F, 10.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(6.0F, -0.6F, -24.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("fore_arm_r", CubeListBuilder.create()
                .texOffs(344, 84).addBox(-2.0F, -2.0F, -26.0F, 4.0F, 4.0F, 27.0F)
                .texOffs(306, 119).addBox(-34.0F, 0.0F, -26.0F, 35.0F, 1.0F, 26.0F)
                .texOffs(240, 149).addBox(-38.0F, 0.0F, -24.0F, 4.0F, 1.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore_mid_r = root.addOrReplaceChild("fore_mid_r", CubeListBuilder.create()
                .texOffs(76, 46).addBox(-1.5F, -1.5F, -34.0F, 3.0F, 3.0F, 35.0F)
                .texOffs(0, 84).addBox(-40.0F, 0.0F, -34.0F, 41.0F, 1.0F, 34.0F)
                .texOffs(122, 119).addBox(-44.0F, 0.0F, -30.0F, 4.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fm_eye_r = p_fore_mid_r.addOrReplaceChild("fm_eye_r", CubeListBuilder.create()
                .texOffs(196, 176).addBox(-9.0F, -0.2F, -9.0F, 18.0F, 1.0F, 18.0F)
                .texOffs(240, 195).addBox(-6.0F, -0.6F, -6.0F, 12.0F, 2.0F, 12.0F), PartPose.offsetAndRotation(-22.0F, -0.6F, -19.0F, 0.0F, 0.7854F, 0.0F));
        p_fm_eye_r.addOrReplaceChild("fm_pup_r", CubeListBuilder.create()
                .texOffs(296, 223).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("fore_tip_r", CubeListBuilder.create()
                .texOffs(152, 46).addBox(-1.0F, -1.0F, -35.0F, 2.0F, 2.0F, 36.0F)
                .texOffs(382, 195).addBox(-34.0F, 0.0F, -12.0F, 35.0F, 1.0F, 12.0F)
                .texOffs(250, 210).addBox(-25.0F, 0.0F, -23.0F, 26.0F, 1.0F, 11.0F)
                .texOffs(204, 223).addBox(-14.0F, 0.0F, -32.0F, 15.0F, 1.0F, 9.0F)
                .texOffs(456, 210).addBox(-37.0F, 0.0F, -11.0F, 3.0F, 1.0F, 10.0F)
                .texOffs(482, 210).addBox(-28.0F, 0.0F, -22.0F, 3.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hind_r = root.addOrReplaceChild("hind_r", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1.0F, 0.0F, -44.0F, 2.0F, 1.0F, 45.0F)
                .texOffs(96, 195).addBox(-22.0F, 0.0F, -14.0F, 34.0F, 1.0F, 14.0F)
                .texOffs(0, 176).addBox(-26.0F, 0.0F, -32.0F, 44.0F, 1.0F, 18.0F)
                .texOffs(88, 210).addBox(-20.0F, 0.0F, -44.0F, 32.0F, 1.0F, 12.0F)
                .texOffs(336, 176).addBox(-10.0F, 0.0F, -62.0F, 16.0F, 1.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hind_r.addOrReplaceChild("hn_eye_r", CubeListBuilder.create()
                .texOffs(364, 210).addBox(-5.0F, -0.4F, -5.0F, 10.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(-6.0F, -0.6F, -24.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
