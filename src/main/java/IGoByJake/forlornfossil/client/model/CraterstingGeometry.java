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
                .texOffs(0, 0).addBox(-15.0F, -8.0F, -22.0F, 30.0F, 12.0F, 38.0F)
                .texOffs(392, 0).addBox(-11.0F, 4.0F, -19.0F, 22.0F, 4.0F, 34.0F)
                .texOffs(196, 50).addBox(-9.0F, -12.0F, -14.0F, 18.0F, 5.0F, 26.0F)
                .texOffs(414, 114).addBox(-12.0F, -5.0F, -30.0F, 24.0F, 9.0F, 9.0F, new CubeDeformation(0.06F))
                .texOffs(348, 135).addBox(2.0F, -9.0F, -28.0F, 5.0F, 4.0F, 4.0F)
                .texOffs(366, 135).addBox(-7.0F, -9.0F, -28.0F, 5.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_rim_l = p_shield.addOrReplaceChild("rim_l", CubeListBuilder.create(), PartPose.offsetAndRotation(14.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.8378F));
        p_rim_l.addOrReplaceChild("rim_l_p", CubeListBuilder.create()
                .texOffs(480, 114).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 12.0F, 6.0F)
                .texOffs(384, 135).addBox(-2.0F, -15.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rim_r = p_shield.addOrReplaceChild("rim_r", CubeListBuilder.create(), PartPose.offsetAndRotation(-14.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.8378F));
        p_rim_r.addOrReplaceChild("rim_r_p", CubeListBuilder.create()
                .texOffs(0, 135).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 12.0F, 6.0F)
                .texOffs(400, 135).addBox(-2.0F, -15.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate0 = root.addOrReplaceChild("plate0", CubeListBuilder.create()
                .texOffs(408, 50).addBox(-16.0F, -8.0F, -12.0F, 32.0F, 13.0F, 16.0F)
                .texOffs(262, 114).addBox(-13.0F, 4.0F, -11.0F, 26.0F, 4.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_pl_shard0 = p_plate0.addOrReplaceChild("pl_shard0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -7.0F, -4.0F, -0.3491F, 0.0F, 0.0F));
        p_pl_shard0.addOrReplaceChild("pl_shard0_p", CubeListBuilder.create()
                .texOffs(176, 135).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 9.0F, 6.0F)
                .texOffs(416, 135).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate1 = root.addOrReplaceChild("plate1", CubeListBuilder.create()
                .texOffs(58, 85).addBox(-14.0F, -7.0F, -12.0F, 28.0F, 12.0F, 16.0F)
                .texOffs(342, 114).addBox(-11.0F, 4.0F, -11.0F, 22.0F, 4.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_pl_shard1 = p_plate1.addOrReplaceChild("pl_shard1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -6.0F, -4.0F, -0.3491F, 0.0F, 0.0F));
        p_pl_shard1.addOrReplaceChild("pl_shard1_p", CubeListBuilder.create()
                .texOffs(224, 135).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(432, 135).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plate2 = root.addOrReplaceChild("plate2", CubeListBuilder.create()
                .texOffs(200, 85).addBox(-11.0F, -6.0F, -12.0F, 22.0F, 11.0F, 15.0F)
                .texOffs(24, 135).addBox(-8.0F, 4.0F, -11.0F, 16.0F, 4.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_pl_shard2 = p_plate2.addOrReplaceChild("pl_shard2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -5.0F, -4.0F, -0.3491F, 0.0F, 0.0F));
        p_pl_shard2.addOrReplaceChild("pl_shard2_p", CubeListBuilder.create()
                .texOffs(296, 135).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(504, 50).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(340, 85).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 8.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("petal", CubeListBuilder.create()
                .texOffs(274, 85).addBox(-6.0F, -4.0F, -20.0F, 12.0F, 3.0F, 21.0F)
                .texOffs(448, 85).addBox(-5.0F, -1.0F, -19.0F, 10.0F, 2.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 85).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 12.0F, 17.0F)
                .texOffs(244, 135).addBox(-3.0F, -9.0F, -13.0F, 6.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("sting", CubeListBuilder.create()
                .texOffs(146, 85).addBox(-7.0F, -7.0F, -10.0F, 14.0F, 14.0F, 13.0F)
                .texOffs(186, 114).addBox(-4.0F, -4.0F, -20.0F, 8.0F, 8.0F, 11.0F)
                .texOffs(144, 135).addBox(-2.0F, -2.0F, -31.0F, 4.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hip", CubeListBuilder.create()
                .texOffs(114, 114).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_femur = root.addOrReplaceChild("femur", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-4.0F, -5.0F, -32.0F, 8.0F, 9.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fm_knee = p_femur.addOrReplaceChild("fm_knee", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -3.0F, -28.0F, 0.5236F, 0.0F, 0.0F));
        p_fm_knee.addOrReplaceChild("fm_knee_p", CubeListBuilder.create()
                .texOffs(312, 135).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(504, 114).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("tibia", CubeListBuilder.create()
                .texOffs(220, 0).addBox(-3.0F, -3.5F, -33.0F, 6.0F, 7.0F, 36.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tarsus", CubeListBuilder.create()
                .texOffs(0, 114).addBox(-2.0F, -2.0F, -15.0F, 4.0F, 4.0F, 17.0F)
                .texOffs(272, 135).addBox(-1.5F, -1.5F, -23.0F, 3.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(66, 50).addBox(-4.0F, -4.0F, -23.0F, 8.0F, 8.0F, 25.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(132, 50).addBox(-5.0F, -5.0F, -20.0F, 10.0F, 10.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_maul = root.addOrReplaceChild("maul", CubeListBuilder.create()
                .texOffs(304, 0).addBox(-11.0F, -9.0F, -21.0F, 22.0F, 18.0F, 22.0F)
                .texOffs(350, 50).addBox(-11.0F, -6.0F, -38.0F, 11.0F, 12.0F, 18.0F, new CubeDeformation(0.06F))
                .texOffs(154, 114).addBox(0.0F, -3.0F, -34.0F, 2.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ml_growth = p_maul.addOrReplaceChild("ml_growth", CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, -8.0F, -10.0F, -0.1396F, 0.0F, 0.2443F));
        p_ml_growth.addOrReplaceChild("ml_growth_p", CubeListBuilder.create()
                .texOffs(116, 135).addBox(-3.5F, -9.0F, -3.5F, 7.0F, 10.0F, 7.0F)
                .texOffs(328, 135).addBox(-2.5F, -14.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("maul_finger", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-4.0F, -5.0F, -22.0F, 8.0F, 10.0F, 25.0F)
                .texOffs(80, 114).addBox(-6.0F, -3.0F, -19.0F, 2.0F, 6.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shear", CubeListBuilder.create()
                .texOffs(284, 50).addBox(-7.0F, -6.0F, -18.0F, 14.0F, 12.0F, 19.0F)
                .texOffs(42, 114).addBox(1.0F, -4.0F, -30.0F, 6.0F, 8.0F, 13.0F, new CubeDeformation(0.06F))
                .texOffs(82, 135).addBox(1.0F, -2.0F, -42.0F, 4.0F, 4.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shear_finger", CubeListBuilder.create()
                .texOffs(404, 85).addBox(-3.0F, -4.0F, -13.0F, 6.0F, 8.0F, 16.0F)
                .texOffs(224, 114).addBox(-2.0F, -2.0F, -27.0F, 4.0F, 4.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fang", CubeListBuilder.create()
                .texOffs(200, 135).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F)
                .texOffs(504, 0).addBox(-1.0F, 6.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
