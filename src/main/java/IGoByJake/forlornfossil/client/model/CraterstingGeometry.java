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
                .texOffs(0, 47).addBox(-8.0F, -12.0F, -13.0F, 16.0F, 6.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shield.addOrReplaceChild("sh_star", CubeListBuilder.create()
                .texOffs(318, 0).addBox(-14.0F, -7.0F, -14.0F, 28.0F, 9.0F, 28.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_brow = p_shield.addOrReplaceChild("sh_brow", CubeListBuilder.create()
                .texOffs(302, 130).addBox(-12.0F, -5.0F, -8.0F, 24.0F, 9.0F, 10.0F)
                .texOffs(256, 198).addBox(8.5F, -3.0F, -8.6F, 3.0F, 3.0F, 2.0F)
                .texOffs(266, 198).addBox(-11.5F, -3.0F, -8.6F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -20.0F, 0.2094F, 0.0F, 0.0F));
        p_sh_brow.addOrReplaceChild("sh_nose", CubeListBuilder.create()
                .texOffs(244, 107).addBox(-7.0F, -4.0F, -7.0F, 14.0F, 7.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.7854F, 0.0F));
        p_shield.addOrReplaceChild("eye_l", CubeListBuilder.create()
                .texOffs(320, 184).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 5.0F)
                .texOffs(40, 198).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -9.5F, -18.0F, 0.3142F, -0.2443F, 0.0F));
        p_shield.addOrReplaceChild("sh_cheek_l", CubeListBuilder.create()
                .texOffs(108, 80).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 18.0F), PartPose.offsetAndRotation(13.0F, 0.0F, -15.0F, 0.0F, -0.4887F, 0.1396F));
        p_shield.addOrReplaceChild("eye_r", CubeListBuilder.create()
                .texOffs(342, 184).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 5.0F)
                .texOffs(52, 198).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -9.5F, -18.0F, 0.3142F, 0.2443F, 0.0F));
        p_shield.addOrReplaceChild("sh_cheek_r", CubeListBuilder.create()
                .texOffs(160, 80).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 18.0F), PartPose.offsetAndRotation(-13.0F, 0.0F, -15.0F, 0.0F, 0.4887F, -0.1396F));
        PartDefinition p_sh_gem0 = p_shield.addOrReplaceChild("sh_gem0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -11.0F, -4.0F, -0.2443F, 0.0F, 0.0F));
        p_sh_gem0.addOrReplaceChild("sh_gem0_p", CubeListBuilder.create()
                .texOffs(398, 150).addBox(-3.5F, -9.0F, -3.5F, 7.0F, 10.0F, 7.0F)
                .texOffs(396, 184).addBox(-2.5F, -14.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_gem1 = p_shield.addOrReplaceChild("sh_gem1", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, -10.0F, 6.0F, -0.1047F, 0.0F, -0.384F));
        p_sh_gem1.addOrReplaceChild("sh_gem1_p", CubeListBuilder.create()
                .texOffs(132, 184).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(64, 198).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sh_gem2 = p_shield.addOrReplaceChild("sh_gem2", CubeListBuilder.create(), PartPose.offsetAndRotation(5.0F, -10.0F, 7.0F, -0.1047F, 0.0F, 0.3491F));
        p_sh_gem2.addOrReplaceChild("sh_gem2_p", CubeListBuilder.create()
                .texOffs(236, 184).addBox(-2.5F, -6.0F, -2.5F, 5.0F, 7.0F, 5.0F)
                .texOffs(76, 198).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_l0 = p_shield.addOrReplaceChild("rim_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(13.0F, -5.0F, -8.0F, 0.0F, 0.0F, 0.9076F));
        p_rim_l0.addOrReplaceChild("rim_l0_p", CubeListBuilder.create()
                .texOffs(0, 184).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(88, 198).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_l1 = p_shield.addOrReplaceChild("rim_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(13.0F, -5.0F, 6.0F, 0.0F, 0.0F, 0.9076F));
        p_rim_l1.addOrReplaceChild("rim_l1_p", CubeListBuilder.create()
                .texOffs(64, 168).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 11.0F, 5.0F)
                .texOffs(100, 198).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_r0 = p_shield.addOrReplaceChild("rim_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, -8.0F, 0.0F, 0.0F, -0.9076F));
        p_rim_r0.addOrReplaceChild("rim_r0_p", CubeListBuilder.create()
                .texOffs(20, 184).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(112, 198).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_r1 = p_shield.addOrReplaceChild("rim_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, 6.0F, 0.0F, 0.0F, -0.9076F));
        p_rim_r1.addOrReplaceChild("rim_r1_p", CubeListBuilder.create()
                .texOffs(84, 168).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 11.0F, 5.0F)
                .texOffs(124, 198).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate0 = root.addOrReplaceChild("plate0", CubeListBuilder.create()
                .texOffs(326, 47).addBox(-16.0F, -8.0F, -12.0F, 32.0F, 13.0F, 16.0F)
                .texOffs(150, 130).addBox(-13.0F, 4.0F, -11.0F, 26.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate0.addOrReplaceChild("pl_keel0", CubeListBuilder.create()
                .texOffs(150, 168).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -9.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_plate0.addOrReplaceChild("pl_side_l0", CubeListBuilder.create()
                .texOffs(374, 107).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(15.0F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l0 = p_plate0.addOrReplaceChild("pl_shard_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(12.0F, -7.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l0.addOrReplaceChild("pl_shard_l0_p", CubeListBuilder.create()
                .texOffs(256, 184).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(504, 150).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate0.addOrReplaceChild("pl_side_r0", CubeListBuilder.create()
                .texOffs(412, 107).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-15.0F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r0 = p_plate0.addOrReplaceChild("pl_shard_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-12.0F, -7.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r0.addOrReplaceChild("pl_shard_r0_p", CubeListBuilder.create()
                .texOffs(272, 184).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(276, 198).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate1 = root.addOrReplaceChild("plate1", CubeListBuilder.create()
                .texOffs(422, 47).addBox(-14.0F, -7.0F, -12.0F, 28.0F, 12.0F, 16.0F)
                .texOffs(230, 130).addBox(-11.0F, 4.0F, -11.0F, 22.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate1.addOrReplaceChild("pl_keel1", CubeListBuilder.create()
                .texOffs(190, 168).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_plate1.addOrReplaceChild("pl_side_l1", CubeListBuilder.create()
                .texOffs(450, 107).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(13.0F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l1 = p_plate1.addOrReplaceChild("pl_shard_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(10.0F, -6.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l1.addOrReplaceChild("pl_shard_l1_p", CubeListBuilder.create()
                .texOffs(364, 184).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(284, 198).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate1.addOrReplaceChild("pl_side_r1", CubeListBuilder.create()
                .texOffs(0, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-13.0F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r1 = p_plate1.addOrReplaceChild("pl_shard_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-10.0F, -6.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r1.addOrReplaceChild("pl_shard_r1_p", CubeListBuilder.create()
                .texOffs(380, 184).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(292, 198).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate2 = root.addOrReplaceChild("plate2", CubeListBuilder.create()
                .texOffs(212, 80).addBox(-11.0F, -6.0F, -12.0F, 22.0F, 11.0F, 15.0F)
                .texOffs(436, 130).addBox(-8.0F, 4.0F, -11.0F, 16.0F, 5.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plate2.addOrReplaceChild("pl_keel2", CubeListBuilder.create()
                .texOffs(230, 168).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_plate2.addOrReplaceChild("pl_side_l2", CubeListBuilder.create()
                .texOffs(38, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(10.0F, 0.0F, -5.0F, 0.0F, 0.5934F, 0.2443F));
        PartDefinition p_pl_shard_l2 = p_plate2.addOrReplaceChild("pl_shard_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, -5.0F, -4.0F, -0.2443F, 0.0F, 0.6283F));
        p_pl_shard_l2.addOrReplaceChild("pl_shard_l2_p", CubeListBuilder.create()
                .texOffs(436, 184).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(300, 198).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_plate2.addOrReplaceChild("pl_side_r2", CubeListBuilder.create()
                .texOffs(76, 130).addBox(-3.0F, -4.0F, -7.0F, 7.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-10.0F, 0.0F, -5.0F, 0.0F, -0.5934F, -0.2443F));
        PartDefinition p_pl_shard_r2 = p_plate2.addOrReplaceChild("pl_shard_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, -5.0F, -4.0F, -0.2443F, 0.0F, -0.6283F));
        p_pl_shard_r2.addOrReplaceChild("pl_shard_r2_p", CubeListBuilder.create()
                .texOffs(452, 184).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(308, 198).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_heart = root.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(0, 150).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 6.0F, 12.0F)
                .texOffs(172, 107).addBox(-9.0F, -1.0F, -9.0F, 18.0F, 3.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_heart.addOrReplaceChild("ht_turn", CubeListBuilder.create()
                .texOffs(150, 150).addBox(-6.0F, -4.0F, -6.0F, 12.0F, 5.0F, 12.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_petal = root.addOrReplaceChild("petal", CubeListBuilder.create()
                .texOffs(454, 150).addBox(-6.0F, -4.0F, -12.0F, 12.0F, 3.0F, 13.0F)
                .texOffs(104, 168).addBox(-5.0F, -1.0F, -12.0F, 10.0F, 2.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_petal.addOrReplaceChild("pt_mid", CubeListBuilder.create()
                .texOffs(288, 184).addBox(-4.2F, -3.6F, -4.2F, 8.0F, 3.0F, 8.0F)
                .texOffs(480, 184).addBox(-3.5F, -0.8F, -3.5F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 0.7854F, 0.0F));
        p_petal.addOrReplaceChild("pt_tip", CubeListBuilder.create()
                .texOffs(0, 198).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -17.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 80).addBox(-6.0F, -6.0F, -16.0F, 12.0F, 12.0F, 15.0F)
                .texOffs(270, 168).addBox(-4.0F, -4.0F, -19.0F, 8.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tl_fin = p_tail.addOrReplaceChild("tl_fin", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -6.0F, -7.0F, 0.4189F, 0.0F, 0.0F));
        p_tl_fin.addOrReplaceChild("tl_fin_p", CubeListBuilder.create()
                .texOffs(40, 184).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(136, 198).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sting = root.addOrReplaceChild("sting", CubeListBuilder.create()
                .texOffs(380, 80).addBox(-6.0F, -6.0F, -10.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(48, 150).addBox(-3.5F, -3.5F, -20.0F, 7.0F, 7.0F, 11.0F)
                .texOffs(428, 168).addBox(-2.0F, -2.0F, -29.0F, 4.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_sting.addOrReplaceChild("st_turn", CubeListBuilder.create()
                .texOffs(86, 107).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_st_arm0 = p_sting.addOrReplaceChild("st_arm0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_st_arm0.addOrReplaceChild("st_blade0", CubeListBuilder.create()
                .texOffs(494, 130).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_st_arm1 = p_sting.addOrReplaceChild("st_arm1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.356F));
        p_st_arm1.addOrReplaceChild("st_blade1", CubeListBuilder.create()
                .texOffs(380, 168).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_st_arm2 = p_sting.addOrReplaceChild("st_arm2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.927F));
        p_st_arm2.addOrReplaceChild("st_blade2", CubeListBuilder.create()
                .texOffs(396, 168).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_st_arm3 = p_sting.addOrReplaceChild("st_arm3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.498F));
        p_st_arm3.addOrReplaceChild("st_blade3", CubeListBuilder.create()
                .texOffs(412, 168).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, -0.6632F, 0.0F, 0.0F));
        PartDefinition p_hip = root.addOrReplaceChild("hip", CubeListBuilder.create()
                .texOffs(334, 107).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hip.addOrReplaceChild("hp_turn", CubeListBuilder.create()
                .texOffs(198, 150).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 8.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_femur = root.addOrReplaceChild("femur", CubeListBuilder.create()
                .texOffs(270, 47).addBox(-4.0F, -5.0F, -18.0F, 8.0F, 10.0F, 20.0F)
                .texOffs(428, 80).addBox(-3.0F, -4.0F, -32.0F, 6.0F, 8.0F, 15.0F)
                .texOffs(370, 130).addBox(-1.5F, -6.5F, -20.0F, 3.0F, 3.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fm_knee = p_femur.addOrReplaceChild("fm_knee", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -3.0F, -30.0F, 0.5934F, 0.0F, 0.0F));
        p_fm_knee.addOrReplaceChild("fm_knee_p", CubeListBuilder.create()
                .texOffs(60, 184).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(148, 198).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("tibia", CubeListBuilder.create()
                .texOffs(0, 168).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(244, 0).addBox(-3.0F, -3.5F, -33.0F, 6.0F, 7.0F, 31.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tarsus", CubeListBuilder.create()
                .texOffs(212, 184).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(234, 150).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 13.0F)
                .texOffs(80, 184).addBox(-1.5F, -1.5F, -23.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(268, 150).addBox(-4.5F, -4.5F, -4.0F, 9.0F, 9.0F, 8.0F)
                .texOffs(212, 47).addBox(-3.5F, -4.0F, -23.0F, 7.0F, 8.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore = root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(32, 168).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(54, 80).addBox(-5.0F, -5.0F, -20.0F, 10.0F, 10.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fr_spike = p_fore.addOrReplaceChild("fr_spike", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -5.0F, -11.0F, 0.384F, 0.0F, 0.0F));
        p_fr_spike.addOrReplaceChild("fr_spike_p", CubeListBuilder.create()
                .texOffs(152, 184).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(160, 198).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_maul = root.addOrReplaceChild("maul", CubeListBuilder.create()
                .texOffs(302, 150).addBox(-5.0F, -5.0F, -4.0F, 10.0F, 10.0F, 7.0F)
                .texOffs(430, 0).addBox(-11.0F, -9.0F, -21.0F, 22.0F, 18.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_maul.addOrReplaceChild("ml_turn", CubeListBuilder.create()
                .texOffs(86, 47).addBox(-9.0F, -7.0F, -9.0F, 18.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_jaw = p_maul.addOrReplaceChild("ml_jaw", CubeListBuilder.create()
                .texOffs(158, 47).addBox(-5.0F, -7.0F, -15.0F, 10.0F, 14.0F, 17.0F, new CubeDeformation(0.06F))
                .texOffs(114, 130).addBox(-3.0F, -5.0F, -24.0F, 8.0F, 10.0F, 10.0F)
                .texOffs(0, 107).addBox(4.0F, -3.0F, -21.0F, 2.0F, 6.0F, 17.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, -18.0F, 0.0F, 0.1047F, 0.0F));
        p_ml_jaw.addOrReplaceChild("ml_beak", CubeListBuilder.create()
                .texOffs(426, 150).addBox(-3.0F, -4.0F, -8.0F, 5.0F, 8.0F, 9.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -23.0F, 0.0F, 0.4887F, 0.0F));
        PartDefinition p_ml_growth0 = p_maul.addOrReplaceChild("ml_growth0", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, -8.0F, -12.0F, -0.1396F, 0.0F, -0.4189F));
        p_ml_growth0.addOrReplaceChild("ml_growth0_p", CubeListBuilder.create()
                .texOffs(408, 130).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(416, 184).addBox(-2.5F, -16.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth1 = p_maul.addOrReplaceChild("ml_growth1", CubeListBuilder.create(), PartPose.offsetAndRotation(3.0F, -8.0F, -8.0F, 0.1745F, 0.0F, 0.2443F));
        p_ml_growth1.addOrReplaceChild("ml_growth1_p", CubeListBuilder.create()
                .texOffs(488, 107).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(24, 198).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_ml_growth2 = p_maul.addOrReplaceChild("ml_growth2", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -8.0F, -15.0F, -0.3491F, 0.0F, 0.4887F));
        p_ml_growth2.addOrReplaceChild("ml_growth2_p", CubeListBuilder.create()
                .texOffs(172, 184).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(172, 198).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_maul_finger = root.addOrReplaceChild("maul_finger", CubeListBuilder.create()
                .texOffs(118, 150).addBox(-4.0F, -5.0F, -3.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(338, 80).addBox(-4.0F, -6.0F, -14.0F, 8.0F, 12.0F, 13.0F, new CubeDeformation(0.06F))
                .texOffs(368, 150).addBox(-3.5F, -4.0F, -22.0F, 6.0F, 8.0F, 9.0F)
                .texOffs(300, 107).addBox(-5.4F, -3.0F, -19.0F, 2.0F, 6.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_maul_finger.addOrReplaceChild("mf_beak", CubeListBuilder.create()
                .texOffs(484, 168).addBox(-2.0F, -3.0F, -7.0F, 4.0F, 6.0F, 8.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -21.0F, 0.0F, -0.5236F, 0.0F));
        PartDefinition p_shear = root.addOrReplaceChild("shear", CubeListBuilder.create()
                .texOffs(300, 168).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 7.0F)
                .texOffs(286, 80).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 12.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shear.addOrReplaceChild("sr_turn", CubeListBuilder.create()
                .texOffs(38, 107).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sr_jaw = p_shear.addOrReplaceChild("sr_jaw", CubeListBuilder.create()
                .texOffs(470, 80).addBox(-3.0F, -4.0F, -14.0F, 6.0F, 8.0F, 15.0F), PartPose.offsetAndRotation(4.0F, 0.0F, -15.0F, 0.0F, 0.1222F, 0.0F));
        PartDefinition p_sr_blade = p_sr_jaw.addOrReplaceChild("sr_blade", CubeListBuilder.create()
                .texOffs(130, 107).addBox(-2.5F, -3.0F, -15.0F, 5.0F, 6.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.0F, -0.2793F, 0.0F));
        p_sr_blade.addOrReplaceChild("sr_point", CubeListBuilder.create()
                .texOffs(456, 168).addBox(-1.5F, -2.0F, -9.0F, 4.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, 0.2443F, 0.0F));
        p_sr_jaw.addOrReplaceChild("sr_tooth0", CubeListBuilder.create()
                .texOffs(184, 198).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -4.0F, 0.0F, 0.7854F, 0.0F));
        p_sr_jaw.addOrReplaceChild("sr_tooth1", CubeListBuilder.create()
                .texOffs(196, 198).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -9.0F, 0.0F, 0.7854F, 0.0F));
        p_sr_jaw.addOrReplaceChild("sr_tooth2", CubeListBuilder.create()
                .texOffs(208, 198).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -14.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sr_growth = p_shear.addOrReplaceChild("sr_growth", CubeListBuilder.create(), PartPose.offsetAndRotation(3.0F, -5.0F, -9.0F, 0.2793F, 0.0F, 0.4189F));
        p_sr_growth.addOrReplaceChild("sr_growth_p", CubeListBuilder.create()
                .texOffs(192, 184).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(220, 198).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_shear_finger = root.addOrReplaceChild("shear_finger", CubeListBuilder.create()
                .texOffs(330, 168).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 7.0F)
                .texOffs(336, 150).addBox(-2.5F, -3.0F, -13.0F, 5.0F, 6.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_sf_blade = p_shear_finger.addOrReplaceChild("sf_blade", CubeListBuilder.create()
                .texOffs(84, 150).addBox(-2.0F, -2.5F, -12.0F, 4.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 0.2443F, 0.0F));
        p_sf_blade.addOrReplaceChild("sf_point", CubeListBuilder.create()
                .texOffs(106, 184).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, -0.2443F, 0.0F));
        p_shear_finger.addOrReplaceChild("sf_tooth0", CubeListBuilder.create()
                .texOffs(232, 198).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(2.4F, 0.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        p_shear_finger.addOrReplaceChild("sf_tooth1", CubeListBuilder.create()
                .texOffs(244, 198).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(2.4F, 0.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_fang = root.addOrReplaceChild("fang", CubeListBuilder.create()
                .texOffs(356, 168).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fang.addOrReplaceChild("fg_tip", CubeListBuilder.create()
                .texOffs(468, 184).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
