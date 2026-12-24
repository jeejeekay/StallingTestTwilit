package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class RadamanderGeometry {
    private RadamanderGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, -7.0F, -12.0F, 20.0F, 13.0F, 25.0F)
                .texOffs(218, 0).addBox(-7.0F, -9.0F, -10.0F, 14.0F, 4.0F, 22.0F)
                .texOffs(158, 38).addBox(-2.0F, -10.0F, -9.0F, 4.0F, 2.0F, 20.0F)
                .texOffs(436, 0).addBox(-8.0F, 5.0F, -11.0F, 16.0F, 2.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_sl", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 9.0F, 11.0F), PartPose.offsetAndRotation(9.0F, -1.0F, -6.0F, 0.0F, 0.2094F, 0.3142F));
        p_chest.addOrReplaceChild("ch_sr", CubeListBuilder.create()
                .texOffs(34, 62).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 9.0F, 11.0F), PartPose.offsetAndRotation(-9.0F, -1.0F, -6.0F, 0.0F, -0.2094F, -0.3142F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-9.0F, -6.5F, -13.0F, 18.0F, 12.0F, 25.0F)
                .texOffs(370, 0).addBox(-6.0F, -8.5F, -11.0F, 12.0F, 4.0F, 21.0F)
                .texOffs(324, 38).addBox(-2.0F, -9.5F, -10.0F, 4.0F, 2.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_sl", CubeListBuilder.create()
                .texOffs(68, 62).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 9.0F, 11.0F), PartPose.offsetAndRotation(8.0F, -1.0F, 3.0F, 0.0F, -0.2094F, 0.3142F));
        p_hips.addOrReplaceChild("hp_sr", CubeListBuilder.create()
                .texOffs(102, 62).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 9.0F, 11.0F), PartPose.offsetAndRotation(-8.0F, -1.0F, 3.0F, 0.0F, 0.2094F, -0.3142F));
        root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(100, 38).addBox(-9.5F, -6.8F, -5.0F, 19.0F, 12.0F, 10.0F)
                .texOffs(154, 82).addBox(-6.5F, -8.8F, -5.0F, 13.0F, 4.0F, 10.0F, new CubeDeformation(0.06F))
                .texOffs(462, 82).addBox(-2.0F, -9.6F, -4.0F, 4.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(42, 38).addBox(-8.0F, -5.5F, -11.0F, 16.0F, 10.0F, 13.0F)
                .texOffs(252, 82).addBox(-6.0F, 4.0F, -9.0F, 12.0F, 2.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(290, 0).addBox(-11.0F, -5.0F, -11.0F, 22.0F, 7.0F, 18.0F)
                .texOffs(102, 82).addBox(-9.0F, -4.0F, -17.0F, 18.0F, 6.0F, 8.0F, new CubeDeformation(0.06F))
                .texOffs(52, 82).addBox(-6.0F, -7.0F, -9.0F, 12.0F, 3.0F, 13.0F)
                .texOffs(458, 98).addBox(1.5F, -3.6F, -17.6F, 1.0F, 1.0F, 1.0F)
                .texOffs(462, 98).addBox(-2.5F, -3.6F, -17.6F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_el", CubeListBuilder.create()
                .texOffs(200, 82).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 6.0F, 7.0F)
                .texOffs(280, 98).addBox(-2.4F, -3.2F, -4.7F, 5.0F, 4.0F, 2.0F)
                .texOffs(506, 82).addBox(-0.8F, -3.0F, -5.2F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(8.0F, -6.0F, -7.0F, 0.0F, -0.2443F, 0.2443F));
        p_head.addOrReplaceChild("hd_cl", CubeListBuilder.create()
                .texOffs(286, 62).addBox(-2.5F, -4.0F, -6.0F, 5.0F, 7.0F, 12.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(10.0F, -1.0F, 2.0F, 0.0F, 0.3142F, 0.0F));
        p_head.addOrReplaceChild("hd_er", CubeListBuilder.create()
                .texOffs(226, 82).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 6.0F, 7.0F)
                .texOffs(294, 98).addBox(-2.4F, -3.2F, -4.7F, 5.0F, 4.0F, 2.0F)
                .texOffs(428, 98).addBox(-0.8F, -3.0F, -5.2F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-8.0F, -6.0F, -7.0F, 0.0F, 0.2443F, -0.2443F));
        p_head.addOrReplaceChild("hd_cr", CubeListBuilder.create()
                .texOffs(320, 62).addBox(-2.5F, -4.0F, -6.0F, 5.0F, 7.0F, 12.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-10.0F, -1.0F, 2.0F, 0.0F, -0.3142F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(250, 38).addBox(-10.0F, -1.0F, -15.0F, 20.0F, 4.0F, 17.0F)
                .texOffs(140, 98).addBox(-8.0F, -1.0F, -20.0F, 16.0F, 3.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(354, 62).addBox(-8.0F, -2.0F, -17.0F, 16.0F, 1.0F, 16.0F)
                .texOffs(434, 98).addBox(6.9F, -3.0F, -12.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.18F))
                .texOffs(438, 98).addBox(5.1F, -3.0F, -17.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.06F))
                .texOffs(442, 98).addBox(3.3F, -3.0F, -17.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.06F))
                .texOffs(446, 98).addBox(-7.9F, -3.0F, -12.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.18F))
                .texOffs(450, 98).addBox(-6.1F, -3.0F, -17.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.06F))
                .texOffs(454, 98).addBox(-4.3F, -3.0F, -17.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_frond = root.addOrReplaceChild("frond", CubeListBuilder.create()
                .texOffs(454, 62).addBox(-1.5F, -1.5F, -13.0F, 3.0F, 3.0F, 14.0F)
                .texOffs(490, 38).addBox(-1.0F, -1.0F, -21.0F, 2.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_frond.addOrReplaceChild("fr_l0", CubeListBuilder.create()
                .texOffs(184, 98).addBox(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -5.0F, 0.0F, -0.6632F, 0.0F));
        p_frond.addOrReplaceChild("fr_r0", CubeListBuilder.create()
                .texOffs(202, 98).addBox(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -5.0F, 0.0F, 0.6632F, 0.0F));
        p_frond.addOrReplaceChild("fr_l1", CubeListBuilder.create()
                .texOffs(220, 98).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -9.0F, 0.0F, -0.6632F, 0.0F));
        p_frond.addOrReplaceChild("fr_r1", CubeListBuilder.create()
                .texOffs(236, 98).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -9.0F, 0.0F, 0.6632F, 0.0F));
        p_frond.addOrReplaceChild("fr_l2", CubeListBuilder.create()
                .texOffs(252, 98).addBox(-0.5F, -0.5F, -6.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -13.0F, 0.0F, -0.6632F, 0.0F));
        p_frond.addOrReplaceChild("fr_r2", CubeListBuilder.create()
                .texOffs(266, 98).addBox(-0.5F, -0.5F, -6.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -13.0F, 0.0F, 0.6632F, 0.0F));
        p_frond.addOrReplaceChild("fr_l3", CubeListBuilder.create()
                .texOffs(308, 98).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -17.0F, 0.0F, -0.6632F, 0.0F));
        p_frond.addOrReplaceChild("fr_r3", CubeListBuilder.create()
                .texOffs(320, 98).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -17.0F, 0.0F, 0.6632F, 0.0F));
        root.addOrReplaceChild("gland", CubeListBuilder.create()
                .texOffs(388, 82).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(296, 82).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(168, 62).addBox(-1.5F, -1.0F, -16.0F, 3.0F, 2.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tongue_tip", CubeListBuilder.create()
                .texOffs(208, 62).addBox(-1.5F, -1.0F, -16.0F, 3.0F, 2.0F, 17.0F)
                .texOffs(436, 82).addBox(-3.5F, -2.0F, -19.0F, 7.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(370, 38).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(410, 38).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(206, 38).addBox(-3.5F, -3.5F, -14.0F, 7.0F, 7.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(450, 38).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hoof = root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(328, 82).addBox(-3.5F, -3.5F, -4.0F, 7.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_t0", CubeListBuilder.create()
                .texOffs(486, 82).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(332, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, -1.0F, -3.0F, 0.0F, 0.6283F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_t1", CubeListBuilder.create()
                .texOffs(0, 98).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.06F))
                .texOffs(344, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-1.0F, -1.0F, -3.0F, 0.0F, 0.2094F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_t2", CubeListBuilder.create()
                .texOffs(20, 98).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(356, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(1.0F, -1.0F, -3.0F, 0.0F, -0.2094F, 0.0F));
        p_hoof.addOrReplaceChild("hoof_t3", CubeListBuilder.create()
                .texOffs(40, 98).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.06F))
                .texOffs(368, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(3.0F, -1.0F, -3.0F, 0.0F, -0.6283F, 0.0F));
        PartDefinition p_hind_hoof = root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(358, 82).addBox(-3.5F, -3.5F, -4.0F, 7.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_t0", CubeListBuilder.create()
                .texOffs(60, 98).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(380, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, -1.0F, -3.0F, 0.0F, 0.6283F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_t1", CubeListBuilder.create()
                .texOffs(80, 98).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.06F))
                .texOffs(392, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-1.0F, -1.0F, -3.0F, 0.0F, 0.2094F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_t2", CubeListBuilder.create()
                .texOffs(100, 98).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(404, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(1.0F, -1.0F, -3.0F, 0.0F, -0.2094F, 0.0F));
        p_hind_hoof.addOrReplaceChild("hind_hoof_t3", CubeListBuilder.create()
                .texOffs(120, 98).addBox(-1.0F, -0.8F, -7.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.06F))
                .texOffs(416, 98).addBox(-1.5F, -1.3F, -8.6F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(3.0F, -1.0F, -3.0F, 0.0F, -0.6283F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(248, 62).addBox(-4.5F, -5.0F, -9.0F, 9.0F, 9.0F, 10.0F)
                .texOffs(488, 62).addBox(-1.0F, -9.0F, -9.0F, 2.0F, 5.0F, 10.0F, new CubeDeformation(0.06F))
                .texOffs(412, 82).addBox(-1.0F, -10.0F, -9.0F, 2.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-3.0F, -5.0F, -14.0F, 6.0F, 9.0F, 15.0F)
                .texOffs(176, 0).addBox(-1.0F, -9.0F, -20.0F, 2.0F, 15.0F, 19.0F)
                .texOffs(418, 62).addBox(-1.0F, -10.0F, -17.0F, 2.0F, 1.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(136, 62).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 12.0F, 8.0F)
                .texOffs(0, 82).addBox(-7.0F, 4.0F, -6.0F, 14.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 128);
    }
}
