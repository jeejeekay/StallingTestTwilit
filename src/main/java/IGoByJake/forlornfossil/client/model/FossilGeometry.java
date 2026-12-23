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
                .texOffs(186, 88).addBox(-4.0F, 15.0F, -13.0F, 8.0F, 5.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_rib_l0 = p_chest.addOrReplaceChild("rib_l0", CubeListBuilder.create()
                .texOffs(492, 0).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(4.0F, -11.0F, -12.0F, 0.0F, 0.0F, -0.9076F));
        p_rib_l0.addOrReplaceChild("rib_low_l0", CubeListBuilder.create()
                .texOffs(402, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 17.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.9774F));
        PartDefinition p_rib_l1 = p_chest.addOrReplaceChild("rib_l1", CubeListBuilder.create()
                .texOffs(474, 88).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(4.0F, -11.0F, 1.0F, 0.0F, 0.0F, -0.9076F));
        p_rib_l1.addOrReplaceChild("rib_low_l1", CubeListBuilder.create()
                .texOffs(422, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 17.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.9774F));
        PartDefinition p_rib_l2 = p_chest.addOrReplaceChild("rib_l2", CubeListBuilder.create()
                .texOffs(0, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(4.0F, -11.0F, 14.0F, 0.0F, 0.0F, -0.9076F));
        p_rib_l2.addOrReplaceChild("rib_low_l2", CubeListBuilder.create()
                .texOffs(442, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 17.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.9774F));
        p_chest.addOrReplaceChild("blade_l", CubeListBuilder.create()
                .texOffs(460, 0).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 24.0F, 12.0F), PartPose.offsetAndRotation(13.0F, -9.0F, -12.0F, 0.384F, 0.0F, -0.2443F));
        PartDefinition p_rib_r0 = p_chest.addOrReplaceChild("rib_r0", CubeListBuilder.create()
                .texOffs(20, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, -12.0F, 0.0F, 0.0F, 0.9076F));
        p_rib_r0.addOrReplaceChild("rib_low_r0", CubeListBuilder.create()
                .texOffs(462, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 17.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, -0.9774F));
        PartDefinition p_rib_r1 = p_chest.addOrReplaceChild("rib_r1", CubeListBuilder.create()
                .texOffs(40, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, 1.0F, 0.0F, 0.0F, 0.9076F));
        p_rib_r1.addOrReplaceChild("rib_low_r1", CubeListBuilder.create()
                .texOffs(482, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 17.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, -0.9774F));
        PartDefinition p_rib_r2 = p_chest.addOrReplaceChild("rib_r2", CubeListBuilder.create()
                .texOffs(60, 120).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, 14.0F, 0.0F, 0.0F, 0.9076F));
        p_rib_r2.addOrReplaceChild("rib_low_r2", CubeListBuilder.create()
                .texOffs(0, 145).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 17.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, -0.9774F));
        p_chest.addOrReplaceChild("blade_r", CubeListBuilder.create()
                .texOffs(72, 50).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 24.0F, 12.0F), PartPose.offsetAndRotation(-13.0F, -9.0F, -12.0F, 0.384F, 0.0F, 0.2443F));
        root.addOrReplaceChild("vertebra", CubeListBuilder.create()
                .texOffs(424, 88).addBox(-4.5F, -4.5F, -8.0F, 9.0F, 9.0F, 16.0F)
                .texOffs(328, 145).addBox(-1.5F, -12.0F, -4.0F, 3.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(380, 0).addBox(-6.0F, -9.0F, -14.0F, 12.0F, 12.0F, 28.0F)
                .texOffs(454, 50).addBox(-1.5F, -16.0F, -10.0F, 3.0F, 8.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_l", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-2.0F, -6.0F, -17.0F, 5.0F, 17.0F, 32.0F), PartPose.offsetAndRotation(7.0F, -6.0F, 0.0F, 0.0F, 0.1396F, -0.4189F));
        p_hips.addOrReplaceChild("hp_r", CubeListBuilder.create()
                .texOffs(174, 0).addBox(-2.0F, -6.0F, -17.0F, 5.0F, 17.0F, 32.0F), PartPose.offsetAndRotation(-7.0F, -6.0F, 0.0F, 0.0F, -0.1396F, 0.4189F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(124, 88).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 12.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_skull = root.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(104, 50).addBox(-10.0F, -10.0F, -16.0F, 20.0F, 15.0F, 20.0F)
                .texOffs(370, 88).addBox(-7.0F, -7.0F, -28.0F, 14.0F, 12.0F, 13.0F, new CubeDeformation(0.06F))
                .texOffs(122, 145).addBox(-3.0F, -5.0F, -34.0F, 6.0F, 14.0F, 7.0F)
                .texOffs(374, 145).addBox(8.4F, -7.0F, -12.0F, 2.0F, 5.0F, 6.0F)
                .texOffs(390, 145).addBox(-10.4F, -7.0F, -12.0F, 2.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_skull.addOrReplaceChild("sk_crest", CubeListBuilder.create()
                .texOffs(20, 145).addBox(-13.0F, -17.0F, -2.0F, 26.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 1.0F, -0.6632F, 0.0F, 0.0F));
        p_skull.addOrReplaceChild("sk_stump_l", CubeListBuilder.create()
                .texOffs(280, 145).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(7.0F, -9.0F, -9.0F, -0.8029F, -0.1745F, 0.0F));
        p_skull.addOrReplaceChild("sk_stump_r", CubeListBuilder.create()
                .texOffs(304, 145).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(-7.0F, -9.0F, -9.0F, -0.8029F, 0.1745F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(406, 145).addBox(-8.0F, 0.0F, -3.0F, 16.0F, 5.0F, 5.0F)
                .texOffs(246, 120).addBox(-8.0F, 0.0F, -20.0F, 4.0F, 5.0F, 18.0F, new CubeDeformation(0.06F))
                .texOffs(290, 120).addBox(4.0F, 0.0F, -20.0F, 4.0F, 5.0F, 18.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("gorget", CubeListBuilder.create()
                .texOffs(202, 145).addBox(-6.0F, 3.0F, -4.0F, 12.0F, 12.0F, 8.0F)
                .texOffs(500, 50).addBox(-10.0F, -9.0F, -1.5F, 3.0F, 14.0F, 3.0F)
                .texOffs(494, 88).addBox(7.0F, -9.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("humerus", CubeListBuilder.create()
                .texOffs(388, 50).addBox(-4.5F, -5.0F, -23.0F, 9.0F, 10.0F, 24.0F)
                .texOffs(334, 120).addBox(-6.0F, -7.0F, -6.0F, 12.0F, 13.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ulna", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-4.0F, -4.5F, -22.0F, 8.0F, 9.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-5.0F, -6.0F, -24.0F, 10.0F, 12.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(62, 88).addBox(-4.5F, -5.0F, -21.0F, 9.0F, 10.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(80, 145).addBox(-4.5F, -4.5F, -10.0F, 9.0F, 9.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(148, 145).addBox(-7.0F, -7.0F, -6.0F, 14.0F, 7.0F, 13.0F)
                .texOffs(448, 145).addBox(-6.0F, -4.0F, -10.0F, 12.0F, 4.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tailbone", CubeListBuilder.create()
                .texOffs(198, 120).addBox(-4.5F, -4.5F, -14.0F, 9.0F, 9.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tailtip = root.addOrReplaceChild("tailtip", CubeListBuilder.create()
                .texOffs(242, 145).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tailtip.addOrReplaceChild("tt_spike_l", CubeListBuilder.create()
                .texOffs(350, 145).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -1.0F, -9.0F, 0.0F, -0.4189F, 1.047F));
        p_tailtip.addOrReplaceChild("tt_spike_r", CubeListBuilder.create()
                .texOffs(362, 145).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -1.0F, -9.0F, 0.0F, 0.4189F, -1.047F));
        PartDefinition p_face = root.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_mask = p_face.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(482, 145).addBox(12.0F, -10.0F, -6.0F, 8.0F, 5.0F, 3.0F)
                .texOffs(0, 168).addBox(-20.0F, -10.0F, -6.0F, 8.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -15.0F, -20.0F, -0.1745F, 0.0F, 0.0F));
        p_mask.addOrReplaceChild("plate_main", CubeListBuilder.create()
                .texOffs(248, 0).addBox(-19.0F, -19.0F, -4.0F, 38.0F, 38.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_mask.addOrReplaceChild("plate_brow", CubeListBuilder.create()
                .texOffs(80, 120).addBox(-25.0F, -8.0F, -4.0F, 50.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -14.0F, -1.0F, 0.1745F, 0.0F, 0.0F));
        p_mask.addOrReplaceChild("ridge", CubeListBuilder.create()
                .texOffs(340, 0).addBox(-5.0F, -17.0F, -5.0F, 10.0F, 34.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
        p_mask.addOrReplaceChild("nose_horn", CubeListBuilder.create()
                .texOffs(378, 120).addBox(-3.0F, -16.0F, -3.0F, 6.0F, 17.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -8.0F, 0.4887F, 0.7854F, 0.0F));
        PartDefinition p_horn_l = p_mask.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(250, 88).addBox(-4.5F, -16.0F, -4.5F, 9.0F, 19.0F, 9.0F), PartPose.offsetAndRotation(17.0F, -20.0F, -2.0F, -0.8029F, -0.2443F, 0.0F));
        p_horn_l.addOrReplaceChild("horn_b_l", CubeListBuilder.create()
                .texOffs(322, 88).addBox(-3.0F, -20.0F, -3.0F, 6.0F, 21.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.3142F, 0.0F, 0.1745F));
        PartDefinition p_horn_r = p_mask.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(286, 88).addBox(-4.5F, -16.0F, -4.5F, 9.0F, 19.0F, 9.0F), PartPose.offsetAndRotation(-17.0F, -20.0F, -2.0F, -0.8029F, 0.2443F, 0.0F));
        p_horn_r.addOrReplaceChild("horn_b_r", CubeListBuilder.create()
                .texOffs(346, 88).addBox(-3.0F, -20.0F, -3.0F, 6.0F, 21.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.3142F, 0.0F, -0.1745F));
        PartDefinition p_frill = p_mask.addOrReplaceChild("frill", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -10.0F, 8.0F, -0.4189F, 0.0F, 0.0F));
        p_frill.addOrReplaceChild("frill0", CubeListBuilder.create()
                .texOffs(184, 50).addBox(-15.0F, -30.0F, -2.0F, 30.0F, 30.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.082F));
        p_frill.addOrReplaceChild("frill1", CubeListBuilder.create()
                .texOffs(252, 50).addBox(-15.0F, -30.0F, -2.0F, 30.0F, 30.0F, 4.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_frill.addOrReplaceChild("frill2", CubeListBuilder.create()
                .texOffs(320, 50).addBox(-15.0F, -30.0F, -2.0F, 30.0F, 30.0F, 4.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.082F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
