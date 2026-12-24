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
                .texOffs(0, 88).addBox(-4.0F, 15.0F, -14.0F, 8.0F, 5.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin0", CubeListBuilder.create()
                .texOffs(126, 167).addBox(-1.5F, -9.0F, -3.0F, 3.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -12.0F, -11.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin1", CubeListBuilder.create()
                .texOffs(144, 167).addBox(-1.5F, -11.0F, -3.0F, 3.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 1.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin2", CubeListBuilder.create()
                .texOffs(162, 167).addBox(-1.5F, -9.0F, -3.0F, 3.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 13.0F, -0.384F, 0.0F, 0.0F));
        PartDefinition p_rib_l0 = p_chest.addOrReplaceChild("rib_l0", CubeListBuilder.create()
                .texOffs(158, 144).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 17.0F, 5.0F), PartPose.offsetAndRotation(4.0F, -11.0F, -13.0F, 0.0F, 0.0F, -0.9774F));
        p_rib_l0.addOrReplaceChild("rib_low_l0", CubeListBuilder.create()
                .texOffs(486, 144).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 15.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition p_rib_l1 = p_chest.addOrReplaceChild("rib_l1", CubeListBuilder.create()
                .texOffs(444, 88).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 20.0F, 5.0F), PartPose.offsetAndRotation(4.0F, -11.0F, -2.5F, 0.0F, 0.0F, -0.9774F));
        p_rib_l1.addOrReplaceChild("rib_low_l1", CubeListBuilder.create()
                .texOffs(498, 88).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 19.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition p_rib_l2 = p_chest.addOrReplaceChild("rib_l2", CubeListBuilder.create()
                .texOffs(462, 88).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 20.0F, 5.0F), PartPose.offsetAndRotation(4.0F, -11.0F, 8.0F, 0.0F, 0.0F, -0.9774F));
        p_rib_l2.addOrReplaceChild("rib_low_l2", CubeListBuilder.create()
                .texOffs(478, 119).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 19.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition p_rib_l3 = p_chest.addOrReplaceChild("rib_l3", CubeListBuilder.create()
                .texOffs(176, 144).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 17.0F, 5.0F), PartPose.offsetAndRotation(4.0F, -11.0F, 18.5F, 0.0F, 0.0F, -0.9774F));
        p_rib_l3.addOrReplaceChild("rib_low_l3", CubeListBuilder.create()
                .texOffs(0, 167).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 15.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_chest.addOrReplaceChild("blade_l", CubeListBuilder.create()
                .texOffs(72, 50).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 24.0F, 12.0F), PartPose.offsetAndRotation(13.0F, -9.0F, -12.0F, 0.384F, 0.0F, -0.2443F));
        PartDefinition p_rib_r0 = p_chest.addOrReplaceChild("rib_r0", CubeListBuilder.create()
                .texOffs(194, 144).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 17.0F, 5.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, -13.0F, 0.0F, 0.0F, 0.9774F));
        p_rib_r0.addOrReplaceChild("rib_low_r0", CubeListBuilder.create()
                .texOffs(14, 167).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 15.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        PartDefinition p_rib_r1 = p_chest.addOrReplaceChild("rib_r1", CubeListBuilder.create()
                .texOffs(480, 88).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 20.0F, 5.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, -2.5F, 0.0F, 0.0F, 0.9774F));
        p_rib_r1.addOrReplaceChild("rib_low_r1", CubeListBuilder.create()
                .texOffs(492, 119).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 19.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        PartDefinition p_rib_r2 = p_chest.addOrReplaceChild("rib_r2", CubeListBuilder.create()
                .texOffs(0, 119).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 20.0F, 5.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, 8.0F, 0.0F, 0.0F, 0.9774F));
        p_rib_r2.addOrReplaceChild("rib_low_r2", CubeListBuilder.create()
                .texOffs(0, 144).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 19.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        PartDefinition p_rib_r3 = p_chest.addOrReplaceChild("rib_r3", CubeListBuilder.create()
                .texOffs(212, 144).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 17.0F, 5.0F), PartPose.offsetAndRotation(-4.0F, -11.0F, 18.5F, 0.0F, 0.0F, 0.9774F));
        p_rib_r3.addOrReplaceChild("rib_low_r3", CubeListBuilder.create()
                .texOffs(28, 167).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 15.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, -1.047F));
        p_chest.addOrReplaceChild("blade_r", CubeListBuilder.create()
                .texOffs(104, 50).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 24.0F, 12.0F), PartPose.offsetAndRotation(-13.0F, -9.0F, -12.0F, 0.384F, 0.0F, 0.2443F));
        PartDefinition p_vertebra = root.addOrReplaceChild("vertebra", CubeListBuilder.create()
                .texOffs(394, 88).addBox(-4.5F, -4.5F, -8.0F, 9.0F, 9.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_vertebra.addOrReplaceChild("vt_fin", CubeListBuilder.create()
                .texOffs(426, 167).addBox(-1.5F, -9.0F, -3.0F, 3.0F, 10.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        p_vertebra.addOrReplaceChild("vt_rib_l", CubeListBuilder.create()
                .texOffs(180, 167).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 14.0F, 4.0F), PartPose.offsetAndRotation(4.0F, -2.0F, 0.0F, 0.0F, 0.0F, -1.082F));
        p_vertebra.addOrReplaceChild("vt_rib_r", CubeListBuilder.create()
                .texOffs(194, 167).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 14.0F, 4.0F), PartPose.offsetAndRotation(-4.0F, -2.0F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(380, 0).addBox(-6.0F, -9.0F, -14.0F, 12.0F, 12.0F, 28.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_fin0", CubeListBuilder.create()
                .texOffs(86, 167).addBox(-1.5F, -10.0F, -3.0F, 3.0F, 11.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -6.0F, -0.3491F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_fin1", CubeListBuilder.create()
                .texOffs(106, 167).addBox(-1.5F, -10.0F, -3.0F, 3.0F, 11.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 5.0F, -0.3491F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_l", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-2.0F, -6.0F, -17.0F, 5.0F, 17.0F, 32.0F), PartPose.offsetAndRotation(7.0F, -6.0F, 0.0F, 0.0F, 0.1396F, -0.4189F));
        p_hips.addOrReplaceChild("hp_r", CubeListBuilder.create()
                .texOffs(174, 0).addBox(-2.0F, -6.0F, -17.0F, 5.0F, 17.0F, 32.0F), PartPose.offsetAndRotation(-7.0F, -6.0F, 0.0F, 0.0F, -0.1396F, 0.4189F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(68, 88).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 12.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fin", CubeListBuilder.create()
                .texOffs(44, 186).addBox(-1.5F, -8.0F, -3.0F, 3.0F, 9.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -7.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_skull = root.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(136, 50).addBox(-10.0F, -10.0F, -16.0F, 20.0F, 15.0F, 20.0F)
                .texOffs(0, 186).addBox(8.0F, -7.0F, -13.0F, 3.0F, 7.0F, 8.0F)
                .texOffs(426, 201).addBox(9.6F, -5.0F, -11.0F, 2.0F, 3.0F, 4.0F)
                .texOffs(22, 186).addBox(-11.0F, -7.0F, -13.0F, 3.0F, 7.0F, 8.0F)
                .texOffs(438, 201).addBox(-11.6F, -5.0F, -11.0F, 2.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_skull.addOrReplaceChild("sk_snout", CubeListBuilder.create()
                .texOffs(226, 88).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 10.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -17.0F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_beak", CubeListBuilder.create()
                .texOffs(118, 144).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -26.0F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_crest", CubeListBuilder.create()
                .texOffs(14, 144).addBox(-13.0F, -17.0F, -2.0F, 26.0F, 18.0F, 4.0F)
                .texOffs(164, 201).addBox(-8.0F, -21.0F, -1.5F, 16.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 1.0F, -0.6632F, 0.0F, 0.0F));
        p_skull.addOrReplaceChild("sk_stump_l", CubeListBuilder.create()
                .texOffs(378, 167).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(7.0F, -9.0F, -9.0F, -0.8029F, -0.1745F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_l0", CubeListBuilder.create()
                .texOffs(450, 201).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(7.6F, 4.5F, -6.0F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_l1", CubeListBuilder.create()
                .texOffs(462, 201).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(6.0F, 4.5F, -12.0F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_stump_r", CubeListBuilder.create()
                .texOffs(402, 167).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(-7.0F, -9.0F, -9.0F, -0.8029F, 0.1745F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_r0", CubeListBuilder.create()
                .texOffs(474, 201).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(-7.6F, 4.5F, -6.0F, 0.0F, 0.7854F, 0.0F));
        p_skull.addOrReplaceChild("sk_tooth_r1", CubeListBuilder.create()
                .texOffs(486, 201).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(-6.0F, 4.5F, -12.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(46, 201).addBox(-8.0F, 0.0F, -3.0F, 16.0F, 5.0F, 5.0F)
                .texOffs(302, 119).addBox(-8.0F, 0.0F, -20.0F, 4.0F, 5.0F, 18.0F, new CubeDeformation(0.06F))
                .texOffs(346, 119).addBox(4.0F, 0.0F, -20.0F, 4.0F, 5.0F, 18.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_hook_l", CubeListBuilder.create()
                .texOffs(500, 186).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(6.0F, 0.0F, -18.0F, 0.3142F, 0.3491F, 0.0F));
        p_jaw.addOrReplaceChild("jw_hook_r", CubeListBuilder.create()
                .texOffs(106, 201).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, -18.0F, 0.3142F, -0.3491F, 0.0F));
        PartDefinition p_collar = root.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_collar.addOrReplaceChild("cl_0", CubeListBuilder.create()
                .texOffs(262, 186).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F)
                .texOffs(250, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_collar.addOrReplaceChild("cl_1", CubeListBuilder.create()
                .texOffs(294, 186).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(272, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_collar.addOrReplaceChild("cl_2", CubeListBuilder.create()
                .texOffs(326, 186).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F)
                .texOffs(294, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        p_collar.addOrReplaceChild("cl_3", CubeListBuilder.create()
                .texOffs(358, 186).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(316, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.356F));
        p_collar.addOrReplaceChild("cl_4", CubeListBuilder.create()
                .texOffs(390, 186).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F)
                .texOffs(338, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_collar.addOrReplaceChild("cl_5", CubeListBuilder.create()
                .texOffs(422, 186).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(360, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.927F));
        p_collar.addOrReplaceChild("cl_6", CubeListBuilder.create()
                .texOffs(454, 186).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F)
                .texOffs(382, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.712F));
        p_collar.addOrReplaceChild("cl_7", CubeListBuilder.create()
                .texOffs(0, 201).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(0.06F))
                .texOffs(404, 201).addBox(-3.5F, -16.5F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.498F));
        PartDefinition p_gem = root.addOrReplaceChild("gem", CubeListBuilder.create()
                .texOffs(62, 186).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_gem.addOrReplaceChild("gm_set", CubeListBuilder.create()
                .texOffs(88, 186).addBox(-5.0F, -5.0F, -1.0F, 10.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_gorget = root.addOrReplaceChild("gorget", CubeListBuilder.create()
                .texOffs(230, 144).addBox(-6.5F, -6.5F, -5.0F, 13.0F, 13.0F, 8.0F)
                .texOffs(118, 201).addBox(-10.0F, -14.0F, -1.5F, 20.0F, 6.0F, 3.0F)
                .texOffs(88, 201).addBox(-3.0F, 11.0F, -1.5F, 6.0F, 7.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_gorget.addOrReplaceChild("gg_set", CubeListBuilder.create()
                .texOffs(74, 144).addBox(-9.0F, -9.0F, -2.0F, 18.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_gorget.addOrReplaceChild("gg_chain_l", CubeListBuilder.create()
                .texOffs(234, 186).addBox(-2.0F, -8.0F, -1.5F, 4.0F, 9.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(8.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.4887F));
        p_gorget.addOrReplaceChild("gg_drop_l", CubeListBuilder.create()
                .texOffs(486, 186).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(8.0F, 6.0F, 0.0F, 0.0F, 0.0F, -0.2094F));
        p_gorget.addOrReplaceChild("gg_chain_r", CubeListBuilder.create()
                .texOffs(248, 186).addBox(-2.0F, -8.0F, -1.5F, 4.0F, 9.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-8.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.4887F));
        p_gorget.addOrReplaceChild("gg_drop_r", CubeListBuilder.create()
                .texOffs(32, 201).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(-8.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.2094F));
        root.addOrReplaceChild("humerus", CubeListBuilder.create()
                .texOffs(216, 50).addBox(-4.5F, -5.0F, -23.0F, 9.0F, 10.0F, 24.0F)
                .texOffs(390, 119).addBox(-6.0F, -7.0F, -6.0F, 12.0F, 13.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ulna = root.addOrReplaceChild("ulna", CubeListBuilder.create()
                .texOffs(378, 50).addBox(-4.0F, -4.5F, -22.0F, 8.0F, 9.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ulna.addOrReplaceChild("ul_spur", CubeListBuilder.create()
                .texOffs(114, 186).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-5.0F, -6.0F, -24.0F, 10.0F, 12.0F, 26.0F)
                .texOffs(434, 119).addBox(-6.5F, -7.5F, -5.0F, 13.0F, 14.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(440, 50).addBox(-4.5F, -5.0F, -21.0F, 9.0F, 10.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(272, 144).addBox(-4.5F, -4.5F, -10.0F, 9.0F, 9.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_foot = root.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(370, 144).addBox(-7.0F, -7.0F, -6.0F, 14.0F, 7.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_foot.addOrReplaceChild("ft_toe0", CubeListBuilder.create()
                .texOffs(152, 186).addBox(-2.0F, -2.6F, -5.0F, 4.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(-4.7F, -2.0F, -6.0F, 0.0F, 0.2443F, 0.0F));
        p_foot.addOrReplaceChild("ft_toe1", CubeListBuilder.create()
                .texOffs(174, 186).addBox(-2.0F, -2.6F, -5.0F, 4.0F, 5.0F, 7.0F), PartPose.offset(0.0F, -2.0F, -6.0F));
        p_foot.addOrReplaceChild("ft_toe2", CubeListBuilder.create()
                .texOffs(196, 186).addBox(-2.0F, -2.6F, -5.0F, 4.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(4.7F, -2.0F, -6.0F, 0.0F, -0.2443F, 0.0F));
        PartDefinition p_tailbone = root.addOrReplaceChild("tailbone", CubeListBuilder.create()
                .texOffs(136, 119).addBox(-4.5F, -4.5F, -14.0F, 9.0F, 9.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tailbone.addOrReplaceChild("tb_fin", CubeListBuilder.create()
                .texOffs(134, 186).addBox(-1.5F, -6.0F, -2.5F, 3.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -6.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_tailtip = root.addOrReplaceChild("tailtip", CubeListBuilder.create()
                .texOffs(424, 144).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tailtip.addOrReplaceChild("tt_spike_l0", CubeListBuilder.create()
                .texOffs(500, 144).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -1.0F, -6.0F, 0.0F, -0.4189F, 0.9774F));
        p_tailtip.addOrReplaceChild("tt_spike_r0", CubeListBuilder.create()
                .texOffs(476, 167).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -1.0F, -6.0F, 0.0F, 0.4189F, -0.9774F));
        p_tailtip.addOrReplaceChild("tt_spike_l1", CubeListBuilder.create()
                .texOffs(488, 167).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -1.0F, -11.0F, 0.0F, -0.4189F, 1.047F));
        p_tailtip.addOrReplaceChild("tt_spike_r1", CubeListBuilder.create()
                .texOffs(500, 167).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -1.0F, -11.0F, 0.0F, 0.4189F, -1.047F));
        PartDefinition p_face = root.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fmask = p_face.addOrReplaceChild("fmask", CubeListBuilder.create()
                .texOffs(202, 201).addBox(11.0F, -10.4F, -5.6F, 10.0F, 6.0F, 2.0F)
                .texOffs(0, 212).addBox(13.0F, -9.4F, -6.4F, 6.0F, 4.0F, 2.0F)
                .texOffs(226, 201).addBox(-21.0F, -10.4F, -5.6F, 10.0F, 6.0F, 2.0F)
                .texOffs(16, 212).addBox(-19.0F, -9.4F, -6.4F, 6.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -15.0F, -20.0F, -0.1745F, 0.0F, 0.0F));
        p_fmask.addOrReplaceChild("plate_main", CubeListBuilder.create()
                .texOffs(248, 0).addBox(-19.0F, -19.0F, -4.0F, 38.0F, 38.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_fmask.addOrReplaceChild("plate_brow", CubeListBuilder.create()
                .texOffs(18, 119).addBox(-25.0F, -8.0F, -4.0F, 50.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -14.0F, -1.0F, 0.1745F, 0.0F, 0.0F));
        p_fmask.addOrReplaceChild("plate_chin", CubeListBuilder.create()
                .texOffs(256, 119).addBox(-7.0F, -7.0F, -5.0F, 14.0F, 14.0F, 9.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 17.0F, -4.0F, -0.3491F, 0.0F, 0.7854F));
        p_fmask.addOrReplaceChild("ridge", CubeListBuilder.create()
                .texOffs(340, 0).addBox(-5.0F, -17.0F, -5.0F, 10.0F, 34.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_nose_horn = p_fmask.addOrReplaceChild("nose_horn", CubeListBuilder.create()
                .texOffs(462, 144).addBox(-3.0F, -12.0F, -3.0F, 6.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -8.0F, 0.4887F, 0.7854F, 0.0F));
        p_nose_horn.addOrReplaceChild("nose_horn2", CubeListBuilder.create()
                .texOffs(218, 186).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition p_cheek_l = p_fmask.addOrReplaceChild("cheek_l", CubeListBuilder.create(), PartPose.offsetAndRotation(21.0F, -1.0F, 3.0F, 0.0F, -0.4538F, 0.0F));
        p_cheek_l.addOrReplaceChild("cheek_plate_l", CubeListBuilder.create()
                .texOffs(290, 88).addBox(-10.0F, -10.0F, -3.0F, 20.0F, 20.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_cheek_l.addOrReplaceChild("cheek_spur_l", CubeListBuilder.create()
                .texOffs(42, 167).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(13.0F, 5.0F, 1.0F, 0.0F, 0.0F, -0.6632F));
        PartDefinition p_horn_l = p_fmask.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(184, 119).addBox(-4.5F, -12.0F, -4.5F, 9.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(17.0F, -20.0F, -2.0F, -0.8029F, -0.2443F, 0.0F));
        PartDefinition p_horn_b_l = p_horn_l.addOrReplaceChild("horn_b_l", CubeListBuilder.create()
                .texOffs(314, 144).addBox(-3.5F, -13.0F, -3.5F, 7.0F, 14.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.2793F, 0.0F, 0.1396F));
        p_horn_b_l.addOrReplaceChild("horn_c_l", CubeListBuilder.create()
                .texOffs(444, 167).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.2094F, 0.0F, 0.1396F));
        PartDefinition p_cheek_r = p_fmask.addOrReplaceChild("cheek_r", CubeListBuilder.create(), PartPose.offsetAndRotation(-21.0F, -1.0F, 3.0F, 0.0F, 0.4538F, 0.0F));
        p_cheek_r.addOrReplaceChild("cheek_plate_r", CubeListBuilder.create()
                .texOffs(342, 88).addBox(-10.0F, -10.0F, -3.0F, 20.0F, 20.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_cheek_r.addOrReplaceChild("cheek_spur_r", CubeListBuilder.create()
                .texOffs(64, 167).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(-13.0F, 5.0F, 1.0F, 0.0F, 0.0F, 0.6632F));
        PartDefinition p_horn_r = p_fmask.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(220, 119).addBox(-4.5F, -12.0F, -4.5F, 9.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(-17.0F, -20.0F, -2.0F, -0.8029F, 0.2443F, 0.0F));
        PartDefinition p_horn_b_r = p_horn_r.addOrReplaceChild("horn_b_r", CubeListBuilder.create()
                .texOffs(342, 144).addBox(-3.5F, -13.0F, -3.5F, 7.0F, 14.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.2793F, 0.0F, -0.1396F));
        p_horn_b_r.addOrReplaceChild("horn_c_r", CubeListBuilder.create()
                .texOffs(460, 167).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.2094F, 0.0F, -0.1396F));
        PartDefinition p_frill = p_fmask.addOrReplaceChild("frill", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -10.0F, 8.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_frill0 = p_frill.addOrReplaceChild("frill0", CubeListBuilder.create()
                .texOffs(130, 88).addBox(-10.0F, -27.0F, -2.0F, 20.0F, 27.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.152F));
        p_frill0.addOrReplaceChild("scute0", CubeListBuilder.create()
                .texOffs(208, 167).addBox(-5.5F, -5.5F, -3.0F, 11.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -26.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill1 = p_frill.addOrReplaceChild("frill1", CubeListBuilder.create()
                .texOffs(282, 50).addBox(-10.0F, -30.0F, -2.0F, 20.0F, 30.0F, 4.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.576F));
        p_frill1.addOrReplaceChild("scute1", CubeListBuilder.create()
                .texOffs(242, 167).addBox(-5.5F, -5.5F, -3.0F, 11.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -29.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill2 = p_frill.addOrReplaceChild("frill2", CubeListBuilder.create()
                .texOffs(460, 0).addBox(-10.0F, -32.0F, -2.0F, 20.0F, 32.0F, 4.0F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_frill2.addOrReplaceChild("scute2", CubeListBuilder.create()
                .texOffs(276, 167).addBox(-5.5F, -5.5F, -3.0F, 11.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -31.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill3 = p_frill.addOrReplaceChild("frill3", CubeListBuilder.create()
                .texOffs(330, 50).addBox(-10.0F, -30.0F, -2.0F, 20.0F, 30.0F, 4.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.576F));
        p_frill3.addOrReplaceChild("scute3", CubeListBuilder.create()
                .texOffs(310, 167).addBox(-5.5F, -5.5F, -3.0F, 11.0F, 11.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -29.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill4 = p_frill.addOrReplaceChild("frill4", CubeListBuilder.create()
                .texOffs(178, 88).addBox(-10.0F, -27.0F, -2.0F, 20.0F, 27.0F, 4.0F, new CubeDeformation(0.24F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.152F));
        p_frill4.addOrReplaceChild("scute4", CubeListBuilder.create()
                .texOffs(344, 167).addBox(-5.5F, -5.5F, -3.0F, 11.0F, 11.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, -26.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
