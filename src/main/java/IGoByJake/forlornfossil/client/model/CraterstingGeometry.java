package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class CraterstingGeometry {
    private CraterstingGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_shield = root.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-15.0F, -7.0F, -20.0F, 30.0F, 11.0F, 36.0F)
                .texOffs(252, 0).addBox(-11.0F, 4.0F, -19.0F, 22.0F, 5.0F, 34.0F)
                .texOffs(364, 0).addBox(-7.0F, -12.0F, -13.0F, 14.0F, 6.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shield.addOrReplaceChild("sh_star", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-15.0F, -7.0F, -15.0F, 30.0F, 9.0F, 30.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_shield.addOrReplaceChild("sh_crown", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-7.0F, -3.0F, -7.0F, 14.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -4.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_brow = p_shield.addOrReplaceChild("sh_brow", CubeListBuilder.create()
                .texOffs(0, 150).addBox(-12.0F, -5.0F, -8.0F, 24.0F, 9.0F, 10.0F)
                .texOffs(304, 169).addBox(-10.0F, 2.0F, -11.0F, 20.0F, 3.0F, 12.0F)
                .texOffs(320, 214).addBox(7.5F, -4.0F, -8.8F, 2.0F, 2.0F, 2.0F)
                .texOffs(328, 214).addBox(8.8F, -1.8F, -7.4F, 2.0F, 2.0F, 2.0F)
                .texOffs(336, 214).addBox(10.1F, 0.4F, -6.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(344, 214).addBox(-9.5F, -4.0F, -8.8F, 2.0F, 2.0F, 2.0F)
                .texOffs(352, 214).addBox(-10.8F, -1.8F, -7.4F, 2.0F, 2.0F, 2.0F)
                .texOffs(360, 214).addBox(-12.1F, 0.4F, -6.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -20.0F, 0.2094F, 0.0F, 0.0F));
        p_sh_brow.addOrReplaceChild("sh_nose", CubeListBuilder.create()
                .texOffs(434, 80).addBox(-8.0F, -4.0F, -8.0F, 16.0F, 7.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.7854F, 0.0F));
        p_shield.addOrReplaceChild("eye_l", CubeListBuilder.create()
                .texOffs(380, 201).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 4.0F)
                .texOffs(290, 214).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(4.0F, -9.5F, -17.0F, 0.3142F, -0.2443F, 0.0F));
        PartDefinition p_rim_l0 = p_shield.addOrReplaceChild("rim_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(13.0F, -5.0F, -9.0F, 0.0F, 0.0F, 0.9076F));
        p_rim_l0.addOrReplaceChild("rim_l0_p", CubeListBuilder.create()
                .texOffs(138, 201).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(368, 214).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_l1 = p_shield.addOrReplaceChild("rim_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(13.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.9076F));
        p_rim_l1.addOrReplaceChild("rim_l1_p", CubeListBuilder.create()
                .texOffs(494, 47).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(376, 214).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_l2 = p_shield.addOrReplaceChild("rim_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(13.0F, -5.0F, 9.0F, 0.0F, 0.0F, 0.9076F));
        p_rim_l2.addOrReplaceChild("rim_l2_p", CubeListBuilder.create()
                .texOffs(26, 201).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 9.0F, 4.0F)
                .texOffs(384, 214).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_shield.addOrReplaceChild("sh_cheek_l", CubeListBuilder.create()
                .texOffs(0, 80).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 18.0F), PartPose.offsetAndRotation(13.0F, 0.0F, -15.0F, 0.0F, -0.4887F, 0.1396F));
        p_shield.addOrReplaceChild("eye_r", CubeListBuilder.create()
                .texOffs(398, 201).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 4.0F)
                .texOffs(300, 214).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, -9.5F, -17.0F, 0.3142F, 0.2443F, 0.0F));
        PartDefinition p_rim_r0 = p_shield.addOrReplaceChild("rim_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, -9.0F, 0.0F, 0.0F, -0.9076F));
        p_rim_r0.addOrReplaceChild("rim_r0_p", CubeListBuilder.create()
                .texOffs(154, 201).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(392, 214).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_r1 = p_shield.addOrReplaceChild("rim_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.9076F));
        p_rim_r1.addOrReplaceChild("rim_r1_p", CubeListBuilder.create()
                .texOffs(494, 169).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(400, 214).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_r2 = p_shield.addOrReplaceChild("rim_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, 9.0F, 0.0F, 0.0F, -0.9076F));
        p_rim_r2.addOrReplaceChild("rim_r2_p", CubeListBuilder.create()
                .texOffs(42, 201).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 9.0F, 4.0F)
                .texOffs(408, 214).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_shield.addOrReplaceChild("sh_cheek_r", CubeListBuilder.create()
                .texOffs(52, 80).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 18.0F), PartPose.offsetAndRotation(-13.0F, 0.0F, -15.0F, 0.0F, 0.4887F, -0.1396F));
        PartDefinition p_plate0 = root.addOrReplaceChild("plate0", CubeListBuilder.create()
                .texOffs(202, 47).addBox(-16.0F, -8.0F, -12.0F, 32.0F, 13.0F, 16.0F)
                .texOffs(306, 130).addBox(-13.0F, 4.0F, -11.0F, 26.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate0.addOrReplaceChild("pl_lip0", CubeListBuilder.create()
                .texOffs(180, 186).addBox(-14.0F, -2.0F, -9.0F, 28.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -1.0F, 0.1571F, 0.0F, 0.0F));
        p_plate0.addOrReplaceChild("pl_keel0", CubeListBuilder.create()
                .texOffs(414, 169).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -9.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_plate0.addOrReplaceChild("pl_side_l0", CubeListBuilder.create()
                .texOffs(40, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(15.0F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l0 = p_plate0.addOrReplaceChild("pl_shard_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(12.0F, -7.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l0.addOrReplaceChild("pl_shard_l0_p", CubeListBuilder.create()
                .texOffs(498, 80).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                .texOffs(508, 150).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate0.addOrReplaceChild("pl_side_r0", CubeListBuilder.create()
                .texOffs(78, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-15.0F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r0 = p_plate0.addOrReplaceChild("pl_shard_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-12.0F, -7.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r0.addOrReplaceChild("pl_shard_r0_p", CubeListBuilder.create()
                .texOffs(498, 130).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                .texOffs(472, 214).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate1 = root.addOrReplaceChild("plate1", CubeListBuilder.create()
                .texOffs(298, 47).addBox(-14.5F, -7.0F, -12.0F, 29.0F, 12.0F, 16.0F)
                .texOffs(386, 130).addBox(-11.5F, 4.0F, -11.0F, 23.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate1.addOrReplaceChild("pl_lip1", CubeListBuilder.create()
                .texOffs(256, 186).addBox(-12.5F, -2.0F, -9.0F, 25.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -1.0F, 0.1571F, 0.0F, 0.0F));
        p_plate1.addOrReplaceChild("pl_keel1", CubeListBuilder.create()
                .texOffs(454, 169).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_plate1.addOrReplaceChild("pl_side_l1", CubeListBuilder.create()
                .texOffs(116, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(13.5F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l1 = p_plate1.addOrReplaceChild("pl_shard_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(10.5F, -6.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l1.addOrReplaceChild("pl_shard_l1_p", CubeListBuilder.create()
                .texOffs(328, 201).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                .texOffs(476, 214).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate1.addOrReplaceChild("pl_side_r1", CubeListBuilder.create()
                .texOffs(154, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-13.5F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r1 = p_plate1.addOrReplaceChild("pl_shard_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-10.5F, -6.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r1.addOrReplaceChild("pl_shard_r1_p", CubeListBuilder.create()
                .texOffs(340, 201).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                .texOffs(480, 214).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate2 = root.addOrReplaceChild("plate2", CubeListBuilder.create()
                .texOffs(104, 80).addBox(-11.5F, -6.0F, -12.0F, 23.0F, 11.0F, 15.0F)
                .texOffs(218, 150).addBox(-8.5F, 4.0F, -11.0F, 17.0F, 5.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate2.addOrReplaceChild("pl_lip2", CubeListBuilder.create()
                .texOffs(326, 186).addBox(-9.5F, -2.0F, -9.0F, 19.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -1.0F, 0.1571F, 0.0F, 0.0F));
        p_plate2.addOrReplaceChild("pl_keel2", CubeListBuilder.create()
                .texOffs(0, 186).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_plate2.addOrReplaceChild("pl_side_l2", CubeListBuilder.create()
                .texOffs(192, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(10.5F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l2 = p_plate2.addOrReplaceChild("pl_shard_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(7.5F, -5.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l2.addOrReplaceChild("pl_shard_l2_p", CubeListBuilder.create()
                .texOffs(450, 201).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(484, 214).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate2.addOrReplaceChild("pl_side_r2", CubeListBuilder.create()
                .texOffs(230, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-10.5F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r2 = p_plate2.addOrReplaceChild("pl_shard_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.5F, -5.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r2.addOrReplaceChild("pl_shard_r2_p", CubeListBuilder.create()
                .texOffs(462, 201).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(488, 214).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_heart = root.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(278, 150).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 6.0F, 12.0F)
                .texOffs(268, 107).addBox(-9.0F, -1.0F, -9.0F, 18.0F, 3.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_heart.addOrReplaceChild("ht_turn", CubeListBuilder.create()
                .texOffs(390, 150).addBox(-6.0F, -4.0F, -6.0F, 12.0F, 5.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_heart.addOrReplaceChild("ht_ring", CubeListBuilder.create()
                .texOffs(340, 107).addBox(-9.0F, -1.0F, -9.0F, 18.0F, 3.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_petal = root.addOrReplaceChild("petal", CubeListBuilder.create()
                .texOffs(130, 169).addBox(-6.0F, -4.0F, -12.0F, 12.0F, 3.0F, 13.0F)
                .texOffs(368, 169).addBox(-5.0F, -1.0F, -12.0F, 10.0F, 2.0F, 13.0F)
                .texOffs(90, 201).addBox(-1.5F, -6.0F, -10.0F, 3.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_petal.addOrReplaceChild("pt_mid", CubeListBuilder.create()
                .texOffs(218, 201).addBox(-4.2F, -3.6F, -4.2F, 8.0F, 3.0F, 8.0F)
                .texOffs(352, 201).addBox(-3.5F, -0.8F, -3.5F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 0.7854F, 0.0F));
        p_petal.addOrReplaceChild("pt_tip", CubeListBuilder.create()
                .texOffs(210, 214).addBox(-2.5F, -1.5F, -2.5F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -18.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(440, 47).addBox(-6.0F, -6.0F, -16.0F, 12.0F, 12.0F, 15.0F)
                .texOffs(40, 186).addBox(-4.0F, -4.0F, -19.0F, 8.0F, 8.0F, 7.0F)
                .texOffs(0, 214).addBox(-6.5F, -7.0F, -5.0F, 13.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl_turn", CubeListBuilder.create()
                .texOffs(0, 107).addBox(-5.5F, -5.5F, -14.0F, 11.0F, 11.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_tl_fin = p_tail.addOrReplaceChild("tl_fin", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -6.0F, -7.0F, 0.4189F, 0.0F, 0.0F));
        p_tl_fin.addOrReplaceChild("tl_fin_p", CubeListBuilder.create()
                .texOffs(58, 201).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 9.0F, 4.0F)
                .texOffs(416, 214).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tl_side_l = p_tail.addOrReplaceChild("tl_side_l", CubeListBuilder.create(), PartPose.offsetAndRotation(5.0F, -4.0F, -9.0F, 0.2793F, 0.0F, 1.012F));
        p_tl_side_l.addOrReplaceChild("tl_side_l_p", CubeListBuilder.create()
                .texOffs(504, 0).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(492, 214).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tl_side_r = p_tail.addOrReplaceChild("tl_side_r", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, -4.0F, -9.0F, 0.2793F, 0.0F, -1.012F));
        p_tl_side_r.addOrReplaceChild("tl_side_r_p", CubeListBuilder.create()
                .texOffs(502, 186).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(496, 214).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sting = root.addOrReplaceChild("sting", CubeListBuilder.create()
                .texOffs(386, 80).addBox(-6.0F, -6.0F, -10.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(250, 201).addBox(-3.5F, -3.5F, -12.0F, 7.0F, 7.0F, 4.0F)
                .texOffs(0, 201).addBox(-2.5F, -2.5F, -18.0F, 5.0F, 5.0F, 8.0F)
                .texOffs(106, 214).addBox(-1.5F, -1.5F, -22.0F, 3.0F, 3.0F, 5.0F)
                .texOffs(310, 214).addBox(-0.5F, -0.5F, -25.0F, 1.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_sting.addOrReplaceChild("st_turn", CubeListBuilder.create()
                .texOffs(224, 107).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_st_arm0 = p_sting.addOrReplaceChild("st_arm0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_st_blade0 = p_st_arm0.addOrReplaceChild("st_blade0", CubeListBuilder.create()
                .texOffs(438, 186).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        p_st_blade0.addOrReplaceChild("st_point0", CubeListBuilder.create()
                .texOffs(498, 201).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_sting.addOrReplaceChild("st_vein0", CubeListBuilder.create()
                .texOffs(34, 214).addBox(-1.0F, -6.8F, -8.0F, 2.0F, 1.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_st_arm1 = p_sting.addOrReplaceChild("st_arm1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.356F));
        PartDefinition p_st_blade1 = p_st_arm1.addOrReplaceChild("st_blade1", CubeListBuilder.create()
                .texOffs(454, 186).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        p_st_blade1.addOrReplaceChild("st_point1", CubeListBuilder.create()
                .texOffs(154, 214).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_sting.addOrReplaceChild("st_vein1", CubeListBuilder.create()
                .texOffs(52, 214).addBox(-1.0F, -6.8F, -8.0F, 2.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        PartDefinition p_st_arm2 = p_sting.addOrReplaceChild("st_arm2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.927F));
        PartDefinition p_st_blade2 = p_st_arm2.addOrReplaceChild("st_blade2", CubeListBuilder.create()
                .texOffs(470, 186).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        p_st_blade2.addOrReplaceChild("st_point2", CubeListBuilder.create()
                .texOffs(166, 214).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_sting.addOrReplaceChild("st_vein2", CubeListBuilder.create()
                .texOffs(70, 214).addBox(-1.0F, -6.8F, -8.0F, 2.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        PartDefinition p_st_arm3 = p_sting.addOrReplaceChild("st_arm3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.498F));
        PartDefinition p_st_blade3 = p_st_arm3.addOrReplaceChild("st_blade3", CubeListBuilder.create()
                .texOffs(486, 186).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        p_st_blade3.addOrReplaceChild("st_point3", CubeListBuilder.create()
                .texOffs(178, 214).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_sting.addOrReplaceChild("st_vein3", CubeListBuilder.create()
                .texOffs(88, 214).addBox(-1.0F, -6.8F, -8.0F, 2.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.712F));
        PartDefinition p_hip = root.addOrReplaceChild("hip", CubeListBuilder.create()
                .texOffs(0, 130).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hip.addOrReplaceChild("hp_turn", CubeListBuilder.create()
                .texOffs(438, 150).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 8.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_femur = root.addOrReplaceChild("femur", CubeListBuilder.create()
                .texOffs(146, 47).addBox(-4.0F, -5.0F, -18.0F, 8.0F, 10.0F, 20.0F)
                .texOffs(92, 107).addBox(-3.0F, -4.0F, -32.0F, 6.0F, 8.0F, 15.0F)
                .texOffs(460, 130).addBox(-1.5F, -6.5F, -20.0F, 3.0F, 3.0F, 16.0F)
                .texOffs(284, 80).addBox(-2.5F, 3.0F, -29.0F, 5.0F, 3.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fm_knee = p_femur.addOrReplaceChild("fm_knee", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -3.0F, -30.0F, 0.5934F, 0.0F, 0.0F));
        p_fm_knee.addOrReplaceChild("fm_knee_p", CubeListBuilder.create()
                .texOffs(74, 201).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 9.0F, 4.0F)
                .texOffs(424, 214).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_fm_back = p_femur.addOrReplaceChild("fm_back", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -5.0F, -21.0F, 0.5236F, 0.0F, 0.0F));
        p_fm_back.addOrReplaceChild("fm_back_p", CubeListBuilder.create()
                .texOffs(474, 201).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(500, 214).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tibia = root.addOrReplaceChild("tibia", CubeListBuilder.create()
                .texOffs(180, 169).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(338, 80).addBox(-3.0F, -3.5F, -20.0F, 6.0F, 7.0F, 18.0F)
                .texOffs(268, 130).addBox(-2.5F, -3.0F, -33.0F, 5.0F, 6.0F, 14.0F)
                .texOffs(384, 186).addBox(-1.0F, -5.0F, -18.0F, 2.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tb_spur = p_tibia.addOrReplaceChild("tb_spur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 3.0F, -26.0F, 2.618F, 0.0F, 0.0F));
        p_tb_spur.addOrReplaceChild("tb_spur_p", CubeListBuilder.create()
                .texOffs(202, 214).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(504, 214).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("tarsus", CubeListBuilder.create()
                .texOffs(114, 201).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(212, 169).addBox(-2.0F, -2.0F, -13.0F, 4.0F, 4.0F, 12.0F)
                .texOffs(288, 201).addBox(-1.5F, -1.5F, -19.0F, 3.0F, 3.0F, 7.0F)
                .texOffs(230, 214).addBox(-1.0F, -1.0F, -23.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(474, 150).addBox(-4.5F, -4.5F, -4.0F, 9.0F, 9.0F, 8.0F)
                .texOffs(446, 0).addBox(-3.5F, -4.0F, -23.0F, 7.0F, 8.0F, 22.0F)
                .texOffs(70, 186).addBox(-1.5F, -6.0F, -18.0F, 3.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore = root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(244, 169).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(180, 80).addBox(-4.5F, -4.5F, -20.0F, 9.0F, 9.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fore.addOrReplaceChild("fr_turn", CubeListBuilder.create()
                .texOffs(46, 107).addBox(-4.5F, -4.5F, -7.0F, 9.0F, 9.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_fr_spike = p_fore.addOrReplaceChild("fr_spike", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -5.0F, -12.0F, 0.384F, 0.0F, 0.0F));
        p_fr_spike.addOrReplaceChild("fr_spike_p", CubeListBuilder.create()
                .texOffs(170, 201).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(432, 214).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_fr_spike2 = p_fore.addOrReplaceChild("fr_spike2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, -5.0F, 0.384F, 0.0F, 0.0F));
        p_fr_spike2.addOrReplaceChild("fr_spike2_p", CubeListBuilder.create()
                .texOffs(190, 214).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F)
                .texOffs(508, 214).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_maul = root.addOrReplaceChild("maul", CubeListBuilder.create()
                .texOffs(0, 169).addBox(-5.0F, -5.0F, -4.0F, 10.0F, 10.0F, 7.0F)
                .texOffs(0, 47).addBox(-10.0F, -8.0F, -20.0F, 20.0F, 16.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_maul.addOrReplaceChild("ml_turn", CubeListBuilder.create()
                .texOffs(74, 47).addBox(-9.0F, -7.0F, -9.0F, 18.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_jaw = p_maul.addOrReplaceChild("ml_jaw", CubeListBuilder.create()
                .texOffs(388, 47).addBox(-5.0F, -6.0F, -14.0F, 10.0F, 12.0F, 16.0F)
                .texOffs(34, 169).addBox(-3.0F, -4.0F, -22.0F, 7.0F, 8.0F, 9.0F)
                .texOffs(160, 150).addBox(4.0F, -2.0F, -19.0F, 2.0F, 4.0F, 15.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, -18.0F, 0.0F, 0.1047F, 0.0F));
        PartDefinition p_ml_tip = p_ml_jaw.addOrReplaceChild("ml_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, 0.0F, -21.0F, 1.571F, 0.0F, 0.1745F));
        p_ml_tip.addOrReplaceChild("ml_tip_p", CubeListBuilder.create()
                .texOffs(308, 201).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(258, 214).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth0 = p_maul.addOrReplaceChild("ml_growth0", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, -7.0F, -12.0F, -0.1396F, 0.0F, -0.4189F));
        p_ml_growth0.addOrReplaceChild("ml_growth0_p", CubeListBuilder.create()
                .texOffs(194, 150).addBox(-3.0F, -12.0F, -3.0F, 6.0F, 13.0F, 6.0F)
                .texOffs(122, 214).addBox(-2.0F, -16.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth1 = p_maul.addOrReplaceChild("ml_growth1", CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, -7.0F, -8.0F, 0.1745F, 0.0F, 0.2094F));
        p_ml_growth1.addOrReplaceChild("ml_growth1_p", CubeListBuilder.create()
                .texOffs(490, 107).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 10.0F, 5.0F)
                .texOffs(270, 214).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth2 = p_maul.addOrReplaceChild("ml_growth2", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -7.0F, -15.0F, -0.3491F, 0.0F, 0.4538F));
        p_ml_growth2.addOrReplaceChild("ml_growth2_p", CubeListBuilder.create()
                .texOffs(186, 201).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(440, 214).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth3 = p_maul.addOrReplaceChild("ml_growth3", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, -7.0F, -5.0F, 0.384F, 0.0F, -0.5934F));
        p_ml_growth3.addOrReplaceChild("ml_growth3_p", CubeListBuilder.create()
                .texOffs(272, 201).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(448, 214).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_maul_finger = root.addOrReplaceChild("maul_finger", CubeListBuilder.create()
                .texOffs(326, 150).addBox(-4.0F, -5.0F, -3.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(134, 107).addBox(-4.0F, -5.0F, -14.0F, 8.0F, 10.0F, 13.0F)
                .texOffs(276, 169).addBox(-3.5F, -4.0F, -21.0F, 6.0F, 8.0F, 8.0F)
                .texOffs(358, 150).addBox(-5.0F, -2.0F, -18.0F, 2.0F, 4.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_mf_tip = p_maul_finger.addOrReplaceChild("mf_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 0.0F, -20.0F, 1.571F, 0.0F, -0.2094F));
        p_mf_tip.addOrReplaceChild("mf_tip_p", CubeListBuilder.create()
                .texOffs(138, 214).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(456, 214).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_shear = root.addOrReplaceChild("shear", CubeListBuilder.create()
                .texOffs(100, 186).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 7.0F)
                .texOffs(232, 80).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 12.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shear.addOrReplaceChild("sr_turn", CubeListBuilder.create()
                .texOffs(176, 107).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        p_shear.addOrReplaceChild("sr_jaw", CubeListBuilder.create()
                .texOffs(452, 107).addBox(-3.0F, -4.0F, -12.0F, 6.0F, 8.0F, 13.0F)
                .texOffs(66, 169).addBox(-2.5F, -3.0F, -22.0F, 5.0F, 6.0F, 11.0F)
                .texOffs(412, 107).addBox(-4.0F, -1.5F, -21.0F, 2.0F, 3.0F, 18.0F)
                .texOffs(416, 201).addBox(-1.5F, -1.5F, -27.0F, 3.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(4.0F, 0.0F, -15.0F, 0.0F, -0.08727F, 0.0F));
        PartDefinition p_sr_growth = p_shear.addOrReplaceChild("sr_growth", CubeListBuilder.create(), PartPose.offsetAndRotation(3.0F, -5.0F, -9.0F, 0.2793F, 0.0F, 0.4189F));
        p_sr_growth.addOrReplaceChild("sr_growth_p", CubeListBuilder.create()
                .texOffs(202, 201).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(464, 214).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sr_growth2 = p_shear.addOrReplaceChild("sr_growth2", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, -5.0F, -5.0F, 0.4189F, 0.0F, -0.2793F));
        p_sr_growth2.addOrReplaceChild("sr_growth2_p", CubeListBuilder.create()
                .texOffs(486, 201).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(0, 222).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("shear_finger", CubeListBuilder.create()
                .texOffs(130, 186).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 7.0F)
                .texOffs(98, 169).addBox(-2.5F, -3.0F, -13.0F, 5.0F, 6.0F, 11.0F)
                .texOffs(412, 186).addBox(-2.0F, -2.5F, -21.0F, 4.0F, 5.0F, 9.0F)
                .texOffs(124, 150).addBox(2.0F, -1.5F, -19.0F, 2.0F, 3.0F, 16.0F)
                .texOffs(244, 214).addBox(-1.0F, -1.0F, -25.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fang = root.addOrReplaceChild("fang", CubeListBuilder.create()
                .texOffs(156, 186).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fang.addOrReplaceChild("fg_tip", CubeListBuilder.create()
                .texOffs(434, 201).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(282, 214).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
