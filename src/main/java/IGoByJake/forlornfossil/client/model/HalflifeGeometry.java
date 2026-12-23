package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class HalflifeGeometry {
    private HalflifeGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-11.0F, -7.0F, -11.0F, 22.0F, 13.0F, 24.0F)
                .texOffs(222, 38).addBox(-8.0F, 5.2F, -9.0F, 16.0F, 1.0F, 20.0F)
                .texOffs(490, 62).addBox(-11.4F, -4.0F, -8.0F, 1.0F, 5.0F, 9.0F)
                .texOffs(488, 0).addBox(10.4F, -2.0F, -2.0F, 1.0F, 5.0F, 11.0F)
                .texOffs(404, 99).addBox(-7.0F, -7.4F, -8.0F, 6.0F, 1.0F, 7.0F)
                .texOffs(0, 99).addBox(2.0F, -7.4F, 0.0F, 5.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_o", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -8.0F, -10.0F, 16.0F, 16.0F, 22.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-10.0F, -6.5F, -12.0F, 20.0F, 12.0F, 23.0F)
                .texOffs(28, 62).addBox(-7.0F, 4.8F, -9.0F, 14.0F, 1.0F, 18.0F)
                .texOffs(200, 82).addBox(-10.4F, -3.0F, 0.0F, 1.0F, 5.0F, 9.0F)
                .texOffs(220, 82).addBox(9.4F, -4.0F, -8.0F, 1.0F, 5.0F, 9.0F)
                .texOffs(430, 99).addBox(1.0F, -6.9F, -9.0F, 6.0F, 1.0F, 6.0F)
                .texOffs(318, 99).addBox(-7.0F, -6.9F, 1.0F, 5.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_o", CubeListBuilder.create()
                .texOffs(254, 0).addBox(-7.5F, -7.5F, -10.0F, 15.0F, 15.0F, 20.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_spine = root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(294, 38).addBox(-10.0F, -6.5F, -4.5F, 20.0F, 12.0F, 9.0F)
                .texOffs(274, 99).addBox(-7.0F, 4.8F, -4.0F, 14.0F, 1.0F, 8.0F)
                .texOffs(370, 99).addBox(-10.4F, -3.0F, -3.0F, 1.0F, 4.0F, 5.0F)
                .texOffs(394, 99).addBox(9.4F, -4.0F, -1.0F, 1.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_spine.addOrReplaceChild("sp_o", CubeListBuilder.create()
                .texOffs(440, 0).addBox(-7.6F, -7.6F, -4.4F, 15.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(78, 38).addBox(-9.0F, -5.5F, -11.0F, 18.0F, 10.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-11.0F, -5.0F, -10.0F, 22.0F, 7.0F, 17.0F)
                .texOffs(264, 82).addBox(-9.0F, -4.4F, -15.0F, 18.0F, 6.0F, 6.0F)
                .texOffs(344, 99).addBox(-9.0F, -5.4F, -2.0F, 5.0F, 1.0F, 8.0F)
                .texOffs(454, 99).addBox(4.0F, -5.4F, 0.0F, 5.0F, 1.0F, 6.0F)
                .texOffs(0, 109).addBox(-3.0F, -5.4F, -12.0F, 5.0F, 1.0F, 5.0F)
                .texOffs(152, 109).addBox(-8.0F, 1.6F, -13.0F, 16.0F, 1.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_nose", CubeListBuilder.create()
                .texOffs(352, 38).addBox(-7.0F, -4.8F, -7.0F, 14.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_eyel", CubeListBuilder.create()
                .texOffs(446, 82).addBox(-2.5F, -3.0F, -3.0F, 5.0F, 5.0F, 6.0F)
                .texOffs(476, 99).addBox(-1.0F, -2.2F, -2.0F, 4.0F, 3.0F, 4.0F)
                .texOffs(136, 109).addBox(1.7F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(7.0F, -5.0F, -5.0F, 0.0F, 0.3491F, 0.2443F));
        p_head.addOrReplaceChild("hd_eyer", CubeListBuilder.create()
                .texOffs(468, 82).addBox(-2.5F, -3.0F, -3.0F, 5.0F, 5.0F, 6.0F)
                .texOffs(492, 99).addBox(-3.0F, -2.2F, -2.0F, 4.0F, 3.0F, 4.0F)
                .texOffs(144, 109).addBox(-3.3F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-7.0F, -5.0F, -5.0F, 0.0F, -0.3491F, -0.2443F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(358, 0).addBox(-10.0F, -1.0F, -19.0F, 20.0F, 4.0F, 21.0F)
                .texOffs(248, 62).addBox(-8.0F, -1.7F, -18.0F, 16.0F, 1.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_o", CubeListBuilder.create()
                .texOffs(386, 62).addBox(-7.0F, -0.6F, -7.0F, 14.0F, 3.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("frond", CubeListBuilder.create()
                .texOffs(314, 62).addBox(-1.0F, -1.0F, -15.0F, 2.0F, 2.0F, 16.0F)
                .texOffs(312, 82).addBox(-4.0F, -0.4F, -15.0F, 8.0F, 1.0F, 11.0F)
                .texOffs(20, 109).addBox(-2.5F, -0.6F, -19.0F, 5.0F, 1.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_gland = root.addOrReplaceChild("gland", CubeListBuilder.create()
                .texOffs(490, 82).addBox(-2.5F, -4.6F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_gland.addOrReplaceChild("gl_o", CubeListBuilder.create()
                .texOffs(422, 82).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(92, 62).addBox(-1.5F, -1.0F, -16.0F, 3.0F, 2.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tongue_tip", CubeListBuilder.create()
                .texOffs(132, 62).addBox(-1.5F, -1.0F, -16.0F, 3.0F, 2.0F, 17.0F)
                .texOffs(28, 99).addBox(-3.5F, -2.0F, -19.0F, 7.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_arm = root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(408, 38).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_arm.addOrReplaceChild("arm_m", CubeListBuilder.create()
                .texOffs(32, 82).addBox(-3.5F, -3.5F, -7.0F, 7.0F, 7.0F, 9.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_arm.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(350, 82).addBox(-2.94F, -2.94F, -6.0F, 5.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_forearm = root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(172, 62).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_forearm.addOrReplaceChild("forearm_m", CubeListBuilder.create()
                .texOffs(64, 82).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 6.0F, 9.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_forearm.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(374, 82).addBox(-2.52F, -2.52F, -6.0F, 5.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_thigh = root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(140, 38).addBox(-3.5F, -3.5F, -14.0F, 7.0F, 7.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_thigh.addOrReplaceChild("thigh_m", CubeListBuilder.create()
                .texOffs(350, 62).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 10.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_thigh.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(172, 82).addBox(-3.36F, -3.36F, -7.0F, 6.0F, 6.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_shin = root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(210, 62).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shin.addOrReplaceChild("shin_m", CubeListBuilder.create()
                .texOffs(94, 82).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 6.0F, 9.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_shin.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(398, 82).addBox(-2.52F, -2.52F, -6.0F, 5.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_hoof = root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(54, 99).addBox(-3.0F, -3.5F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_0", CubeListBuilder.create()
                .texOffs(102, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(40, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-2.25F, -1.6F, -2.0F, 0.0F, 0.6807F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_1", CubeListBuilder.create()
                .texOffs(122, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(52, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-0.75F, -1.6F, -2.0F, 0.0F, 0.2269F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_2", CubeListBuilder.create()
                .texOffs(142, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(64, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.75F, -1.6F, -2.0F, 0.0F, -0.2269F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_3", CubeListBuilder.create()
                .texOffs(162, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(76, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(2.25F, -1.6F, -2.0F, 0.0F, -0.6807F, 0.0F));
        PartDefinition p_hind_hoof = root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(78, 99).addBox(-3.0F, -3.5F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_0", CubeListBuilder.create()
                .texOffs(182, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(88, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-2.25F, -1.6F, -2.0F, 0.0F, 0.6807F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_1", CubeListBuilder.create()
                .texOffs(202, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(100, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-0.75F, -1.6F, -2.0F, 0.0F, 0.2269F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_2", CubeListBuilder.create()
                .texOffs(222, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(112, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.75F, -1.6F, -2.0F, 0.0F, -0.2269F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_3", CubeListBuilder.create()
                .texOffs(242, 99).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(124, 109).addBox(-1.5F, -0.7F, -10.0F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(2.25F, -1.6F, -2.0F, 0.0F, -0.6807F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(448, 38).addBox(-5.0F, -5.5F, -9.0F, 10.0F, 10.0F, 10.0F)
                .texOffs(262, 99).addBox(-5.4F, -3.0F, -7.0F, 1.0F, 5.0F, 5.0F)
                .texOffs(382, 99).addBox(4.4F, -2.0F, -5.0F, 1.0F, 4.0F, 5.0F)
                .texOffs(488, 38).addBox(-1.0F, -10.0F, -9.0F, 2.0F, 5.0F, 10.0F)
                .texOffs(240, 82).addBox(-1.0F, 4.0F, -9.0F, 2.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(184, 38).addBox(-3.0F, -5.0F, -12.0F, 6.0F, 9.0F, 13.0F)
                .texOffs(324, 0).addBox(-1.0F, -9.0F, -15.0F, 2.0F, 15.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 13.0F, 7.0F)
                .texOffs(124, 82).addBox(-7.0F, 3.0F, -5.0F, 14.0F, 4.0F, 10.0F)
                .texOffs(442, 62).addBox(-5.0F, 6.0F, -7.0F, 10.0F, 3.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_a", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 9.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
