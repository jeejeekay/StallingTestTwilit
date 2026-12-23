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
                .texOffs(132, 0).addBox(-11.0F, 4.0F, -19.0F, 22.0F, 5.0F, 34.0F)
                .texOffs(112, 47).addBox(-6.0F, -13.0F, -15.0F, 12.0F, 7.0F, 29.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shield.addOrReplaceChild("sh_star", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-14.0F, -7.0F, -14.0F, 28.0F, 9.0F, 28.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_brow = p_shield.addOrReplaceChild("sh_brow", CubeListBuilder.create()
                .texOffs(0, 160).addBox(-12.0F, -5.0F, -8.0F, 24.0F, 9.0F, 10.0F)
                .texOffs(24, 223).addBox(8.5F, -3.0F, -8.6F, 3.0F, 3.0F, 2.0F)
                .texOffs(34, 223).addBox(-11.5F, -3.0F, -8.6F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -20.0F, 0.2094F, 0.0F, 0.0F));
        p_sh_brow.addOrReplaceChild("sh_nose", CubeListBuilder.create()
                .texOffs(432, 114).addBox(-7.0F, -4.0F, -7.0F, 14.0F, 7.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.7854F, 0.0F));
        p_shield.addOrReplaceChild("eye_l", CubeListBuilder.create()
                .texOffs(48, 211).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 5.0F)
                .texOffs(304, 211).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -9.5F, -18.0F, 0.3142F, -0.2443F, 0.0F));
        p_shield.addOrReplaceChild("sh_cheek_l", CubeListBuilder.create()
                .texOffs(294, 84).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 18.0F), PartPose.offsetAndRotation(13.0F, 0.0F, -15.0F, 0.0F, -0.4887F, 0.1396F));
        p_shield.addOrReplaceChild("eye_r", CubeListBuilder.create()
                .texOffs(70, 211).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 5.0F)
                .texOffs(316, 211).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -9.5F, -18.0F, 0.3142F, 0.2443F, 0.0F));
        p_shield.addOrReplaceChild("sh_cheek_r", CubeListBuilder.create()
                .texOffs(346, 84).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 18.0F), PartPose.offsetAndRotation(-13.0F, 0.0F, -15.0F, 0.0F, 0.4887F, -0.1396F));
        p_shield.addOrReplaceChild("sh_lid_l", CubeListBuilder.create()
                .texOffs(244, 0).addBox(-3.0F, -7.0F, -15.0F, 11.0F, 9.0F, 29.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(7.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
        p_shield.addOrReplaceChild("sh_lid_r", CubeListBuilder.create()
                .texOffs(324, 0).addBox(-8.0F, -7.0F, -15.0F, 11.0F, 9.0F, 29.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-7.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
        PartDefinition p_sh_gem0 = p_shield.addOrReplaceChild("sh_gem0", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, -11.0F, -9.0F, -0.2094F, 0.0F, -0.1745F));
        p_sh_gem0.addOrReplaceChild("sh_gem0_p", CubeListBuilder.create()
                .texOffs(228, 179).addBox(-2.5F, -11.0F, -2.5F, 5.0F, 12.0F, 5.0F)
                .texOffs(328, 211).addBox(-1.5F, -14.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_gem1 = p_shield.addOrReplaceChild("sh_gem1", CubeListBuilder.create(), PartPose.offsetAndRotation(3.0F, -11.0F, -3.0F, 0.1047F, 0.0F, 0.2443F));
        p_sh_gem1.addOrReplaceChild("sh_gem1_p", CubeListBuilder.create()
                .texOffs(488, 114).addBox(-3.0F, -14.0F, -3.0F, 6.0F, 15.0F, 6.0F)
                .texOffs(240, 211).addBox(-2.0F, -18.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_gem2 = p_shield.addOrReplaceChild("sh_gem2", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.0F, -11.0F, 4.0F, -0.1396F, 0.0F, -0.2793F));
        p_sh_gem2.addOrReplaceChild("sh_gem2_p", CubeListBuilder.create()
                .texOffs(96, 160).addBox(-3.0F, -12.0F, -3.0F, 6.0F, 13.0F, 6.0F)
                .texOffs(256, 211).addBox(-2.0F, -16.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_gem3 = p_shield.addOrReplaceChild("sh_gem3", CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, -11.0F, 10.0F, 0.2443F, 0.0F, 0.1396F));
        p_sh_gem3.addOrReplaceChild("sh_gem3_p", CubeListBuilder.create()
                .texOffs(110, 196).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 10.0F, 5.0F)
                .texOffs(340, 211).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_l0 = p_shield.addOrReplaceChild("rim_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(13.0F, -5.0F, -8.0F, 0.0F, 0.0F, 0.9076F));
        p_rim_l0.addOrReplaceChild("rim_l0_p", CubeListBuilder.create()
                .texOffs(242, 196).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(352, 211).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_l1 = p_shield.addOrReplaceChild("rim_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(13.0F, -5.0F, 6.0F, 0.0F, 0.0F, 0.9076F));
        p_rim_l1.addOrReplaceChild("rim_l1_p", CubeListBuilder.create()
                .texOffs(410, 179).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 11.0F, 5.0F)
                .texOffs(364, 211).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_r0 = p_shield.addOrReplaceChild("rim_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, -8.0F, 0.0F, 0.0F, -0.9076F));
        p_rim_r0.addOrReplaceChild("rim_r0_p", CubeListBuilder.create()
                .texOffs(262, 196).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(376, 211).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_r1 = p_shield.addOrReplaceChild("rim_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, 6.0F, 0.0F, 0.0F, -0.9076F));
        p_rim_r1.addOrReplaceChild("rim_r1_p", CubeListBuilder.create()
                .texOffs(430, 179).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 11.0F, 5.0F)
                .texOffs(388, 211).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate0 = root.addOrReplaceChild("plate0", CubeListBuilder.create()
                .texOffs(56, 84).addBox(-16.0F, -8.0F, -12.0F, 32.0F, 13.0F, 16.0F)
                .texOffs(304, 140).addBox(-13.0F, 4.0F, -11.0F, 26.0F, 5.0F, 14.0F)
                .texOffs(376, 160).addBox(-5.0F, -11.0F, -10.0F, 10.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_pl_g0 = p_plate0.addOrReplaceChild("pl_g0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -10.0F, -4.0F, -0.2793F, 0.0F, 0.1396F));
        p_pl_g0.addOrReplaceChild("pl_g0_p", CubeListBuilder.create()
                .texOffs(362, 179).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(272, 211).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate0.addOrReplaceChild("pl_side_l0", CubeListBuilder.create()
                .texOffs(40, 140).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(15.0F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l0 = p_plate0.addOrReplaceChild("pl_shard_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(12.0F, -7.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l0.addOrReplaceChild("pl_shard_l0_p", CubeListBuilder.create()
                .texOffs(478, 196).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(44, 223).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate0.addOrReplaceChild("pl_side_r0", CubeListBuilder.create()
                .texOffs(78, 140).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-15.0F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r0 = p_plate0.addOrReplaceChild("pl_shard_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-12.0F, -7.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r0.addOrReplaceChild("pl_shard_r0_p", CubeListBuilder.create()
                .texOffs(494, 196).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(52, 223).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate1 = root.addOrReplaceChild("plate1", CubeListBuilder.create()
                .texOffs(152, 84).addBox(-14.0F, -7.0F, -12.0F, 28.0F, 12.0F, 16.0F)
                .texOffs(384, 140).addBox(-11.0F, 4.0F, -11.0F, 22.0F, 5.0F, 14.0F)
                .texOffs(420, 160).addBox(-5.0F, -10.0F, -10.0F, 10.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_pl_g1 = p_plate1.addOrReplaceChild("pl_g1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -9.0F, -4.0F, -0.2793F, 0.0F, 0.0F));
        p_pl_g1.addOrReplaceChild("pl_g1_p", CubeListBuilder.create()
                .texOffs(282, 196).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(400, 211).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate1.addOrReplaceChild("pl_side_l1", CubeListBuilder.create()
                .texOffs(116, 140).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(13.0F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l1 = p_plate1.addOrReplaceChild("pl_shard_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(10.0F, -6.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l1.addOrReplaceChild("pl_shard_l1_p", CubeListBuilder.create()
                .texOffs(92, 211).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(60, 223).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate1.addOrReplaceChild("pl_side_r1", CubeListBuilder.create()
                .texOffs(154, 140).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-13.0F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r1 = p_plate1.addOrReplaceChild("pl_shard_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-10.0F, -6.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r1.addOrReplaceChild("pl_shard_r1_p", CubeListBuilder.create()
                .texOffs(108, 211).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(68, 223).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate2 = root.addOrReplaceChild("plate2", CubeListBuilder.create()
                .texOffs(398, 84).addBox(-11.0F, -6.0F, -12.0F, 22.0F, 11.0F, 15.0F)
                .texOffs(120, 160).addBox(-8.0F, 4.0F, -11.0F, 16.0F, 5.0F, 13.0F)
                .texOffs(464, 160).addBox(-5.0F, -9.0F, -10.0F, 10.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_pl_g2 = p_plate2.addOrReplaceChild("pl_g2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -8.0F, -4.0F, -0.2793F, 0.0F, -0.1396F));
        p_pl_g2.addOrReplaceChild("pl_g2_p", CubeListBuilder.create()
                .texOffs(0, 211).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(76, 223).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate2.addOrReplaceChild("pl_side_l2", CubeListBuilder.create()
                .texOffs(192, 140).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(10.0F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l2 = p_plate2.addOrReplaceChild("pl_shard_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, -5.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l2.addOrReplaceChild("pl_shard_l2_p", CubeListBuilder.create()
                .texOffs(144, 211).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(84, 223).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate2.addOrReplaceChild("pl_side_r2", CubeListBuilder.create()
                .texOffs(230, 140).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-10.0F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r2 = p_plate2.addOrReplaceChild("pl_shard_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, -5.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r2.addOrReplaceChild("pl_shard_r2_p", CubeListBuilder.create()
                .texOffs(160, 211).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(92, 223).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_heart = root.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(178, 160).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 6.0F, 12.0F)
                .texOffs(360, 114).addBox(-9.0F, -1.0F, -9.0F, 18.0F, 3.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_heart.addOrReplaceChild("ht_turn", CubeListBuilder.create()
                .texOffs(328, 160).addBox(-6.0F, -4.0F, -6.0F, 12.0F, 5.0F, 12.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_petal = root.addOrReplaceChild("petal", CubeListBuilder.create()
                .texOffs(248, 179).addBox(-6.0F, -4.0F, -12.0F, 12.0F, 3.0F, 13.0F)
                .texOffs(450, 179).addBox(-5.0F, -1.0F, -12.0F, 10.0F, 2.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_petal.addOrReplaceChild("pt_mid", CubeListBuilder.create()
                .texOffs(16, 211).addBox(-4.2F, -3.6F, -4.2F, 8.0F, 3.0F, 8.0F)
                .texOffs(188, 211).addBox(-3.5F, -0.8F, -3.5F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 0.7854F, 0.0F));
        p_petal.addOrReplaceChild("pt_tip", CubeListBuilder.create()
                .texOffs(216, 211).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -17.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(458, 47).addBox(-6.0F, -6.0F, -16.0F, 12.0F, 12.0F, 15.0F)
                .texOffs(0, 196).addBox(-4.0F, -4.0F, -19.0F, 8.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tl_fin = p_tail.addOrReplaceChild("tl_fin", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -6.0F, -7.0F, 0.4189F, 0.0F, 0.0F));
        p_tl_fin.addOrReplaceChild("tl_fin_p", CubeListBuilder.create()
                .texOffs(302, 196).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(412, 211).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sting = root.addOrReplaceChild("sting", CubeListBuilder.create()
                .texOffs(94, 114).addBox(-6.0F, -6.0F, -10.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(226, 160).addBox(-3.5F, -3.5F, -20.0F, 7.0F, 7.0F, 11.0F)
                .texOffs(162, 196).addBox(-2.0F, -2.0F, -29.0F, 4.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_sting.addOrReplaceChild("st_turn", CubeListBuilder.create()
                .texOffs(274, 114).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_st_arm0 = p_sting.addOrReplaceChild("st_arm0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_st_arm0.addOrReplaceChild("st_blade0", CubeListBuilder.create()
                .texOffs(494, 140).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_st_arm1 = p_sting.addOrReplaceChild("st_arm1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.356F));
        p_st_arm1.addOrReplaceChild("st_blade1", CubeListBuilder.create()
                .texOffs(496, 179).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_st_arm2 = p_sting.addOrReplaceChild("st_arm2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.927F));
        p_st_arm2.addOrReplaceChild("st_blade2", CubeListBuilder.create()
                .texOffs(130, 196).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_st_arm3 = p_sting.addOrReplaceChild("st_arm3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.498F));
        p_st_arm3.addOrReplaceChild("st_blade3", CubeListBuilder.create()
                .texOffs(146, 196).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_hip = root.addOrReplaceChild("hip", CubeListBuilder.create()
                .texOffs(0, 140).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hip.addOrReplaceChild("hp_turn", CubeListBuilder.create()
                .texOffs(0, 179).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 8.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_femur = root.addOrReplaceChild("femur", CubeListBuilder.create()
                .texOffs(0, 84).addBox(-4.0F, -5.0F, -18.0F, 8.0F, 10.0F, 20.0F)
                .texOffs(142, 114).addBox(-3.0F, -4.0F, -32.0F, 6.0F, 8.0F, 15.0F)
                .texOffs(456, 140).addBox(-1.5F, -6.5F, -20.0F, 3.0F, 3.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fm_knee = p_femur.addOrReplaceChild("fm_knee", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -3.0F, -30.0F, 0.5934F, 0.0F, 0.0F));
        p_fm_knee.addOrReplaceChild("fm_knee_p", CubeListBuilder.create()
                .texOffs(322, 196).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(424, 211).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("tibia", CubeListBuilder.create()
                .texOffs(298, 179).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(404, 0).addBox(-3.0F, -3.5F, -33.0F, 6.0F, 7.0F, 31.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tarsus", CubeListBuilder.create()
                .texOffs(454, 196).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(36, 179).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 13.0F)
                .texOffs(342, 196).addBox(-1.5F, -1.5F, -23.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(70, 179).addBox(-4.5F, -4.5F, -4.0F, 9.0F, 9.0F, 8.0F)
                .texOffs(400, 47).addBox(-3.5F, -4.0F, -23.0F, 7.0F, 8.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore = root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(330, 179).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(240, 84).addBox(-5.0F, -5.0F, -20.0F, 10.0F, 10.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fr_spike = p_fore.addOrReplaceChild("fr_spike", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -5.0F, -11.0F, 0.384F, 0.0F, 0.0F));
        p_fr_spike.addOrReplaceChild("fr_spike_p", CubeListBuilder.create()
                .texOffs(394, 196).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(436, 211).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_maul = root.addOrReplaceChild("maul", CubeListBuilder.create()
                .texOffs(104, 179).addBox(-5.0F, -5.0F, -4.0F, 10.0F, 10.0F, 7.0F)
                .texOffs(194, 47).addBox(-11.0F, -9.0F, -21.0F, 22.0F, 18.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_maul.addOrReplaceChild("ml_turn", CubeListBuilder.create()
                .texOffs(274, 47).addBox(-9.0F, -7.0F, -9.0F, 18.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_jaw = p_maul.addOrReplaceChild("ml_jaw", CubeListBuilder.create()
                .texOffs(346, 47).addBox(-5.0F, -7.0F, -15.0F, 10.0F, 14.0F, 17.0F, new CubeDeformation(0.06F))
                .texOffs(268, 140).addBox(-3.0F, -5.0F, -24.0F, 8.0F, 10.0F, 10.0F)
                .texOffs(472, 84).addBox(4.0F, -3.0F, -21.0F, 2.0F, 6.0F, 17.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, -18.0F, 0.0F, 0.1047F, 0.0F));
        p_ml_jaw.addOrReplaceChild("ml_beak", CubeListBuilder.create()
                .texOffs(200, 179).addBox(-3.0F, -4.0F, -8.0F, 5.0F, 8.0F, 9.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -23.0F, 0.0F, 0.4887F, 0.0F));
        PartDefinition p_ml_growth0 = p_maul.addOrReplaceChild("ml_growth0", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, -8.0F, -12.0F, -0.1396F, 0.0F, -0.4189F));
        p_ml_growth0.addOrReplaceChild("ml_growth0_p", CubeListBuilder.create()
                .texOffs(68, 160).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(124, 211).addBox(-2.5F, -16.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth1 = p_maul.addOrReplaceChild("ml_growth1", CubeListBuilder.create(), PartPose.offsetAndRotation(3.0F, -8.0F, -8.0F, 0.1745F, 0.0F, 0.2443F));
        p_ml_growth1.addOrReplaceChild("ml_growth1_p", CubeListBuilder.create()
                .texOffs(386, 179).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(288, 211).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth2 = p_maul.addOrReplaceChild("ml_growth2", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -8.0F, -15.0F, -0.3491F, 0.0F, 0.4887F));
        p_ml_growth2.addOrReplaceChild("ml_growth2_p", CubeListBuilder.create()
                .texOffs(414, 196).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(448, 211).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_maul_finger = root.addOrReplaceChild("maul_finger", CubeListBuilder.create()
                .texOffs(296, 160).addBox(-4.0F, -5.0F, -3.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(52, 114).addBox(-4.0F, -6.0F, -14.0F, 8.0F, 12.0F, 13.0F, new CubeDeformation(0.06F))
                .texOffs(170, 179).addBox(-3.5F, -4.0F, -22.0F, 6.0F, 8.0F, 9.0F)
                .texOffs(478, 0).addBox(-5.4F, -3.0F, -19.0F, 2.0F, 6.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_maul_finger.addOrReplaceChild("mf_beak", CubeListBuilder.create()
                .texOffs(218, 196).addBox(-2.0F, -3.0F, -7.0F, 4.0F, 6.0F, 8.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -21.0F, 0.0F, -0.5236F, 0.0F));
        PartDefinition p_shear = root.addOrReplaceChild("shear", CubeListBuilder.create()
                .texOffs(30, 196).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 7.0F)
                .texOffs(0, 114).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 12.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shear.addOrReplaceChild("sr_turn", CubeListBuilder.create()
                .texOffs(226, 114).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sr_jaw = p_shear.addOrReplaceChild("sr_jaw", CubeListBuilder.create()
                .texOffs(184, 114).addBox(-3.0F, -4.0F, -14.0F, 6.0F, 8.0F, 15.0F), PartPose.offsetAndRotation(4.0F, 0.0F, -15.0F, 0.0F, 0.1222F, 0.0F));
        PartDefinition p_sr_blade = p_sr_jaw.addOrReplaceChild("sr_blade", CubeListBuilder.create()
                .texOffs(318, 114).addBox(-2.5F, -3.0F, -15.0F, 5.0F, 6.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.0F, -0.2793F, 0.0F));
        p_sr_blade.addOrReplaceChild("sr_point", CubeListBuilder.create()
                .texOffs(190, 196).addBox(-1.5F, -2.0F, -9.0F, 4.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, 0.2443F, 0.0F));
        p_sr_jaw.addOrReplaceChild("sr_tooth0", CubeListBuilder.create()
                .texOffs(460, 211).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -4.0F, 0.0F, 0.7854F, 0.0F));
        p_sr_jaw.addOrReplaceChild("sr_tooth1", CubeListBuilder.create()
                .texOffs(472, 211).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -9.0F, 0.0F, 0.7854F, 0.0F));
        p_sr_jaw.addOrReplaceChild("sr_tooth2", CubeListBuilder.create()
                .texOffs(484, 211).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -14.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sr_growth = p_shear.addOrReplaceChild("sr_growth", CubeListBuilder.create(), PartPose.offsetAndRotation(3.0F, -5.0F, -9.0F, 0.2793F, 0.0F, 0.4189F));
        p_sr_growth.addOrReplaceChild("sr_growth_p", CubeListBuilder.create()
                .texOffs(434, 196).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(496, 211).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_shear_finger = root.addOrReplaceChild("shear_finger", CubeListBuilder.create()
                .texOffs(60, 196).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 7.0F)
                .texOffs(138, 179).addBox(-2.5F, -3.0F, -13.0F, 5.0F, 6.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_sf_blade = p_shear_finger.addOrReplaceChild("sf_blade", CubeListBuilder.create()
                .texOffs(262, 160).addBox(-2.0F, -2.5F, -12.0F, 4.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 0.2443F, 0.0F));
        p_sf_blade.addOrReplaceChild("sf_point", CubeListBuilder.create()
                .texOffs(368, 196).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, -0.2443F, 0.0F));
        p_shear_finger.addOrReplaceChild("sf_tooth0", CubeListBuilder.create()
                .texOffs(0, 223).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(2.4F, 0.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_shear_finger.addOrReplaceChild("sf_tooth1", CubeListBuilder.create()
                .texOffs(12, 223).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(2.4F, 0.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_fang = root.addOrReplaceChild("fang", CubeListBuilder.create()
                .texOffs(86, 196).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fang.addOrReplaceChild("fg_tip", CubeListBuilder.create()
                .texOffs(176, 211).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
