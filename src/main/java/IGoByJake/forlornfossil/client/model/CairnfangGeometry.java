package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class CairnfangGeometry {
    private CairnfangGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -9.0F, -13.0F, 6.0F, 6.0F, 25.0F)
                .texOffs(192, 57).addBox(-3.0F, 6.0F, -12.0F, 6.0F, 4.0F, 18.0F)
                .texOffs(220, 81).addBox(-4.0F, -3.0F, -7.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_core", CubeListBuilder.create()
                .texOffs(0, 101).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin0", CubeListBuilder.create()
                .texOffs(110, 117).addBox(-1.0F, -7.0F, -2.0F, 2.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -9.0F, -0.4189F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin1", CubeListBuilder.create()
                .texOffs(122, 117).addBox(-1.0F, -7.0F, -2.0F, 2.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -3.0F, -0.4189F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin2", CubeListBuilder.create()
                .texOffs(134, 117).addBox(-1.0F, -7.0F, -2.0F, 2.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 3.0F, -0.4189F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_fin3", CubeListBuilder.create()
                .texOffs(146, 117).addBox(-1.0F, -7.0F, -2.0F, 2.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 9.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_rib_l0 = p_chest.addOrReplaceChild("rib_l0", CubeListBuilder.create()
                .texOffs(158, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -7.0F, -10.0F, 0.0F, 0.0F, -0.9425F));
        p_rib_l0.addOrReplaceChild("rib_low_l0", CubeListBuilder.create()
                .texOffs(246, 0).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_rib_l1 = p_chest.addOrReplaceChild("rib_l1", CubeListBuilder.create()
                .texOffs(168, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -7.0F, -4.4F, 0.0F, 0.0F, -0.9425F));
        p_rib_l1.addOrReplaceChild("rib_low_l1", CubeListBuilder.create()
                .texOffs(40, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_rib_l2 = p_chest.addOrReplaceChild("rib_l2", CubeListBuilder.create()
                .texOffs(178, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -7.0F, 1.2F, 0.0F, 0.0F, -0.9425F));
        p_rib_l2.addOrReplaceChild("rib_low_l2", CubeListBuilder.create()
                .texOffs(50, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, 1.082F));
        PartDefinition p_rib_l3 = p_chest.addOrReplaceChild("rib_l3", CubeListBuilder.create()
                .texOffs(188, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(2.0F, -7.0F, 6.8F, 0.0F, 0.0F, -0.9425F));
        p_rib_l3.addOrReplaceChild("rib_low_l3", CubeListBuilder.create()
                .texOffs(60, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, 1.082F));
        p_chest.addOrReplaceChild("blade_l", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-1.5F, -5.0F, -4.0F, 3.0F, 15.0F, 8.0F), PartPose.offsetAndRotation(6.5F, -7.0F, -7.0F, 0.3142F, 0.0F, -0.2094F));
        PartDefinition p_rib_r0 = p_chest.addOrReplaceChild("rib_r0", CubeListBuilder.create()
                .texOffs(198, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -7.0F, -10.0F, 0.0F, 0.0F, 0.9425F));
        p_rib_r0.addOrReplaceChild("rib_low_r0", CubeListBuilder.create()
                .texOffs(70, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, -1.082F));
        PartDefinition p_rib_r1 = p_chest.addOrReplaceChild("rib_r1", CubeListBuilder.create()
                .texOffs(208, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -7.0F, -4.4F, 0.0F, 0.0F, 0.9425F));
        p_rib_r1.addOrReplaceChild("rib_low_r1", CubeListBuilder.create()
                .texOffs(80, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, -1.082F));
        PartDefinition p_rib_r2 = p_chest.addOrReplaceChild("rib_r2", CubeListBuilder.create()
                .texOffs(218, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -7.0F, 1.2F, 0.0F, 0.0F, 0.9425F));
        p_rib_r2.addOrReplaceChild("rib_low_r2", CubeListBuilder.create()
                .texOffs(90, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, -1.082F));
        PartDefinition p_rib_r3 = p_chest.addOrReplaceChild("rib_r3", CubeListBuilder.create()
                .texOffs(228, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, -7.0F, 6.8F, 0.0F, 0.0F, 0.9425F));
        p_rib_r3.addOrReplaceChild("rib_low_r3", CubeListBuilder.create()
                .texOffs(100, 117).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, -1.082F));
        p_chest.addOrReplaceChild("blade_r", CubeListBuilder.create()
                .texOffs(226, 31).addBox(-1.5F, -5.0F, -4.0F, 3.0F, 15.0F, 8.0F), PartPose.offsetAndRotation(-6.5F, -7.0F, -7.0F, 0.3142F, 0.0F, 0.2094F));
        PartDefinition p_vertebra = root.addOrReplaceChild("vertebra", CubeListBuilder.create()
                .texOffs(32, 101).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_vertebra.addOrReplaceChild("vt_fin", CubeListBuilder.create()
                .texOffs(238, 117).addBox(-1.0F, -7.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.384F, 0.0F, 0.0F));
        p_vertebra.addOrReplaceChild("vt_wing_l", CubeListBuilder.create()
                .texOffs(170, 130).addBox(0.0F, -1.0F, -2.0F, 5.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F));
        p_vertebra.addOrReplaceChild("vt_wing_r", CubeListBuilder.create()
                .texOffs(188, 130).addBox(-5.0F, -1.0F, -2.0F, 5.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-4.0F, -5.0F, -8.0F, 8.0F, 9.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp_l", CubeListBuilder.create()
                .texOffs(50, 31).addBox(-1.5F, -5.0F, -8.0F, 4.0F, 11.0F, 15.0F), PartPose.offsetAndRotation(4.0F, -3.0F, 0.0F, 0.0F, 0.1745F, -0.3491F));
        p_hips.addOrReplaceChild("hp_r", CubeListBuilder.create()
                .texOffs(88, 31).addBox(-1.5F, -5.0F, -8.0F, 4.0F, 11.0F, 15.0F), PartPose.offsetAndRotation(-4.0F, -3.0F, 0.0F, 0.0F, -0.1745F, 0.3491F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(172, 0).addBox(-3.5F, -3.5F, -18.0F, 7.0F, 7.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fin0", CubeListBuilder.create()
                .texOffs(44, 130).addBox(-1.0F, -6.0F, -1.5F, 2.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -4.0F, -0.5236F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fin1", CubeListBuilder.create()
                .texOffs(54, 130).addBox(-1.0F, -6.0F, -1.5F, 2.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -9.0F, -0.5236F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_fin2", CubeListBuilder.create()
                .texOffs(64, 130).addBox(-1.0F, -6.0F, -1.5F, 2.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -14.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(126, 31).addBox(-7.0F, -7.0F, -11.0F, 14.0F, 11.0F, 13.0F)
                .texOffs(0, 81).addBox(-4.5F, -4.0F, -23.0F, 9.0F, 7.0F, 13.0F)
                .texOffs(218, 130).addBox(4.0F, -4.0F, -12.0F, 3.0F, 3.0F, 2.0F)
                .texOffs(72, 140).addBox(4.6F, -3.4F, -12.6F, 2.0F, 2.0F, 1.0F)
                .texOffs(228, 130).addBox(-7.5F, -4.0F, -12.0F, 3.0F, 3.0F, 2.0F)
                .texOffs(78, 140).addBox(-6.6F, -3.4F, -12.6F, 2.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_nose", CubeListBuilder.create()
                .texOffs(220, 101).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -22.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_ridge", CubeListBuilder.create()
                .texOffs(44, 81).addBox(-2.5F, -2.5F, -8.0F, 5.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -15.0F, 0.1047F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hd_crown", CubeListBuilder.create()
                .texOffs(92, 101).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -4.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_cheek_l", CubeListBuilder.create()
                .texOffs(156, 81).addBox(-1.5F, -2.0F, -8.0F, 3.0F, 4.0F, 13.0F), PartPose.offsetAndRotation(6.0F, 1.0F, -8.0F, 0.0F, 0.3491F, -0.2443F));
        PartDefinition p_hd_ear_l = p_head.addOrReplaceChild("hd_ear_l", CubeListBuilder.create()
                .texOffs(240, 57).addBox(-2.0F, -9.0F, -1.5F, 4.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, -0.9076F, 0.2443F, 0.384F));
        p_hd_ear_l.addOrReplaceChild("hd_ear_tip_l", CubeListBuilder.create()
                .texOffs(248, 31).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_tooth_l0", CubeListBuilder.create()
                .texOffs(252, 81).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.6F, 3.0F, -12.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_tooth_l1", CubeListBuilder.create()
                .texOffs(250, 117).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.6F, 3.0F, -14.6F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_tooth_l2", CubeListBuilder.create()
                .texOffs(32, 140).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.6F, 3.0F, -17.2F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_cheek_r", CubeListBuilder.create()
                .texOffs(188, 81).addBox(-1.5F, -2.0F, -8.0F, 3.0F, 4.0F, 13.0F), PartPose.offsetAndRotation(-6.0F, 1.0F, -8.0F, 0.0F, -0.3491F, 0.2443F));
        PartDefinition p_hd_ear_r = p_head.addOrReplaceChild("hd_ear_r", CubeListBuilder.create()
                .texOffs(26, 117).addBox(-2.0F, -9.0F, -1.5F, 4.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, -0.9076F, -0.2443F, -0.384F));
        p_hd_ear_r.addOrReplaceChild("hd_ear_tip_r", CubeListBuilder.create()
                .texOffs(248, 101).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_tooth_r0", CubeListBuilder.create()
                .texOffs(36, 140).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.6F, 3.0F, -12.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_tooth_r1", CubeListBuilder.create()
                .texOffs(40, 140).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.6F, 3.0F, -14.6F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("hd_tooth_r2", CubeListBuilder.create()
                .texOffs(44, 140).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.6F, 3.0F, -17.2F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(46, 57).addBox(-4.0F, -1.0F, -19.0F, 8.0F, 3.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tip", CubeListBuilder.create()
                .texOffs(20, 130).addBox(-3.0F, -1.5F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.5F, -18.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_l0", CubeListBuilder.create()
                .texOffs(48, 140).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.2F, -1.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_l1", CubeListBuilder.create()
                .texOffs(52, 140).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.2F, -1.0F, -13.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_l2", CubeListBuilder.create()
                .texOffs(56, 140).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.2F, -1.0F, -16.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_r0", CubeListBuilder.create()
                .texOffs(60, 140).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.2F, -1.0F, -10.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_r1", CubeListBuilder.create()
                .texOffs(64, 140).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.2F, -1.0F, -13.0F, 0.0F, 0.7854F, 0.0F));
        p_jaw.addOrReplaceChild("jw_tooth_r2", CubeListBuilder.create()
                .texOffs(68, 140).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.2F, -1.0F, -16.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_sabre = root.addOrReplaceChild("sabre", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-2.5F, -1.0F, -25.0F, 5.0F, 2.0F, 25.0F)
                .texOffs(148, 57).addBox(-1.0F, -1.6F, -22.0F, 2.0F, 3.0F, 20.0F)
                .texOffs(140, 130).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 4.0F, 3.0F)
                .texOffs(0, 130).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_sabre.addOrReplaceChild("sb_tip", CubeListBuilder.create()
                .texOffs(206, 130).addBox(-1.8F, -1.0F, -1.8F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -25.0F, 0.0F, 0.7854F, 0.0F));
        p_sabre.addOrReplaceChild("sb_chip0", CubeListBuilder.create()
                .texOffs(8, 140).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(2.3F, 0.0F, -9.0F, 0.0F, 0.7854F, 0.0F));
        p_sabre.addOrReplaceChild("sb_chip1", CubeListBuilder.create()
                .texOffs(16, 140).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-2.3F, 0.0F, -15.0F, 0.0F, 0.7854F, 0.0F));
        p_sabre.addOrReplaceChild("sb_chip2", CubeListBuilder.create()
                .texOffs(24, 140).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(2.3F, 0.0F, -20.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("humerus", CubeListBuilder.create()
                .texOffs(180, 31).addBox(-2.5F, -3.0F, -17.0F, 5.0F, 6.0F, 18.0F)
                .texOffs(64, 101).addBox(-3.5F, -4.0F, -4.0F, 7.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ulna = root.addOrReplaceChild("ulna", CubeListBuilder.create()
                .texOffs(102, 57).addBox(-2.0F, -2.0F, -18.0F, 4.0F, 4.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ulna.addOrReplaceChild("ul_spur", CubeListBuilder.create()
                .texOffs(116, 130).addBox(-1.5F, -5.0F, -2.0F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.4887F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-3.0F, -4.0F, -18.0F, 6.0F, 8.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-2.0F, -2.5F, -18.0F, 4.0F, 5.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hock = root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(82, 81).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hock.addOrReplaceChild("hk_spur", CubeListBuilder.create()
                .texOffs(128, 130).addBox(-1.5F, -5.0F, -1.0F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition p_paw = root.addOrReplaceChild("paw", CubeListBuilder.create()
                .texOffs(132, 101).addBox(-3.5F, -5.0F, -5.0F, 7.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_paw.addOrReplaceChild("pw_toe0", CubeListBuilder.create()
                .texOffs(74, 130).addBox(-1.0F, -2.0F, -4.0F, 2.0F, 3.0F, 5.0F)
                .texOffs(238, 130).addBox(-0.5F, -1.0F, -7.0F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-2.4F, -1.5F, -5.0F, 0.0F, 0.2094F, 0.0F));
        p_paw.addOrReplaceChild("pw_toe1", CubeListBuilder.create()
                .texOffs(88, 130).addBox(-1.0F, -2.0F, -4.0F, 2.0F, 3.0F, 5.0F)
                .texOffs(246, 130).addBox(-0.5F, -1.0F, -7.0F, 1.0F, 2.0F, 3.0F), PartPose.offset(0.0F, -1.5F, -5.0F));
        p_paw.addOrReplaceChild("pw_toe2", CubeListBuilder.create()
                .texOffs(102, 130).addBox(-1.0F, -2.0F, -4.0F, 2.0F, 3.0F, 5.0F)
                .texOffs(0, 140).addBox(-0.5F, -1.0F, -7.0F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(2.4F, -1.5F, -5.0F, 0.0F, -0.2094F, 0.0F));
        PartDefinition p_tailbone = root.addOrReplaceChild("tailbone", CubeListBuilder.create()
                .texOffs(164, 101).addBox(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tailbone.addOrReplaceChild("tb_fin", CubeListBuilder.create()
                .texOffs(162, 130).addBox(-0.5F, -4.0F, -1.5F, 1.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, -0.4887F, 0.0F, 0.0F));
        PartDefinition p_tailtip = root.addOrReplaceChild("tailtip", CubeListBuilder.create()
                .texOffs(0, 117).addBox(-1.5F, -1.5F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tailtip.addOrReplaceChild("tt_fur", CubeListBuilder.create()
                .texOffs(192, 101).addBox(-2.5F, -2.5F, -7.0F, 5.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ruff = root.addOrReplaceChild("ruff", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ruff.addOrReplaceChild("rf", CubeListBuilder.create()
                .texOffs(120, 81).addBox(-5.0F, -5.0F, -7.0F, 10.0F, 10.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
