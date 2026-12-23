package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class DireMoleGeometry {
    private DireMoleGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create()
                .texOffs(130, 0).addBox(-25.0F, -22.0F, -30.0F, 50.0F, 44.0F, 33.0F)
                .texOffs(0, 0).addBox(-17.0F, -25.0F, -29.0F, 34.0F, 50.0F, 31.0F)
                .texOffs(146, 81).addBox(-28.0F, -14.0F, -29.0F, 56.0F, 28.0F, 31.0F, new CubeDeformation(0.06F))
                .texOffs(230, 197).addBox(-14.0F, 23.0F, -29.0F, 28.0F, 3.0F, 30.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_belly = root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(0, 81).addBox(-23.5F, -20.0F, -23.0F, 47.0F, 40.0F, 26.0F)
                .texOffs(296, 0).addBox(-16.5F, -23.0F, -22.0F, 33.0F, 46.0F, 24.0F)
                .texOffs(320, 81).addBox(-26.5F, -13.0F, -22.0F, 53.0F, 26.0F, 24.0F, new CubeDeformation(0.06F))
                .texOffs(68, 234).addBox(-15.0F, 21.0F, -22.0F, 30.0F, 3.0F, 23.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_bf1 = p_belly.addOrReplaceChild("bf1", CubeListBuilder.create(), PartPose.offsetAndRotation(17.39F, 10.58F, -7.0F, 0.0F, 0.0F, -0.9425F));
        p_bf1.addOrReplaceChild("bf_f1", CubeListBuilder.create()
                .texOffs(42, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.192F, 0.0F, 0.0F));
        PartDefinition p_bf2 = p_belly.addOrReplaceChild("bf2", CubeListBuilder.create(), PartPose.offsetAndRotation(21.5F, 1.102e-15F, -7.0F, 0.0F, 0.0F, -1.571F));
        p_bf2.addOrReplaceChild("bf_f2", CubeListBuilder.create()
                .texOffs(178, 301).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.2269F, 0.0F, 0.0F));
        PartDefinition p_bf3 = p_belly.addOrReplaceChild("bf3", CubeListBuilder.create(), PartPose.offsetAndRotation(17.39F, -10.58F, -7.0F, 0.0F, 0.0F, -2.199F));
        p_bf3.addOrReplaceChild("bf_f3", CubeListBuilder.create()
                .texOffs(98, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition p_bf4 = p_belly.addOrReplaceChild("bf4", CubeListBuilder.create(), PartPose.offsetAndRotation(6.644F, -17.12F, -7.0F, 0.0F, 0.0F, -2.827F));
        p_bf4.addOrReplaceChild("bf_f4", CubeListBuilder.create()
                .texOffs(228, 301).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.192F, 0.0F, 0.0F));
        PartDefinition p_bf5 = p_belly.addOrReplaceChild("bf5", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.644F, -17.12F, -7.0F, 0.0F, 0.0F, -3.456F));
        p_bf5.addOrReplaceChild("bf_f5", CubeListBuilder.create()
                .texOffs(154, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.2269F, 0.0F, 0.0F));
        PartDefinition p_bf6 = p_belly.addOrReplaceChild("bf6", CubeListBuilder.create(), PartPose.offsetAndRotation(-17.39F, -10.58F, -7.0F, 0.0F, 0.0F, -4.084F));
        p_bf6.addOrReplaceChild("bf_f6", CubeListBuilder.create()
                .texOffs(278, 301).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition p_bf7 = p_belly.addOrReplaceChild("bf7", CubeListBuilder.create(), PartPose.offsetAndRotation(-21.5F, -3.307e-15F, -7.0F, 0.0F, 0.0F, -4.712F));
        p_bf7.addOrReplaceChild("bf_f7", CubeListBuilder.create()
                .texOffs(210, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.192F, 0.0F, 0.0F));
        PartDefinition p_bf8 = p_belly.addOrReplaceChild("bf8", CubeListBuilder.create(), PartPose.offsetAndRotation(-17.39F, 10.58F, -7.0F, 0.0F, 0.0F, -5.341F));
        p_bf8.addOrReplaceChild("bf_f8", CubeListBuilder.create()
                .texOffs(328, 301).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.2269F, 0.0F, 0.0F));
        p_belly.addOrReplaceChild("bl_crust0", CubeListBuilder.create()
                .texOffs(56, 301).addBox(-6.5F, -3.0F, -5.0F, 13.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(-11.0F, -24.0F, -13.0F, 0.0F, -0.2443F, 0.1222F));
        p_belly.addOrReplaceChild("bl_crust1", CubeListBuilder.create()
                .texOffs(0, 284).addBox(-5.0F, -3.0F, -5.5F, 10.0F, 6.0F, 11.0F), PartPose.offsetAndRotation(9.0F, -24.0F, -7.0F, 0.0F, 0.3491F, -0.1745F));
        p_belly.addOrReplaceChild("bl_crust2", CubeListBuilder.create()
                .texOffs(220, 317).addBox(-4.0F, -3.0F, -3.5F, 8.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(-2.0F, -24.0F, -4.0F, 0.0F, 0.5934F, -0.2967F));
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 147).addBox(-20.0F, -16.0F, -15.0F, 40.0F, 32.0F, 18.0F)
                .texOffs(410, 0).addBox(-14.0F, -19.0F, -14.0F, 28.0F, 38.0F, 16.0F)
                .texOffs(106, 197).addBox(-23.0F, -10.0F, -14.0F, 46.0F, 20.0F, 16.0F, new CubeDeformation(0.06F))
                .texOffs(230, 262).addBox(-13.0F, 17.0F, -14.0F, 26.0F, 3.0F, 15.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_hump", CubeListBuilder.create()
                .texOffs(0, 197).addBox(-18.0F, -9.0F, -9.0F, 36.0F, 20.0F, 17.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -12.0F, -0.384F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_pad_l", CubeListBuilder.create()
                .texOffs(194, 147).addBox(-8.0F, -11.0F, -9.0F, 16.0F, 22.0F, 17.0F), PartPose.offsetAndRotation(19.0F, 0.0F, -8.0F, 0.0F, 0.2793F, 0.1047F));
        p_chest.addOrReplaceChild("ch_pad_r", CubeListBuilder.create()
                .texOffs(260, 147).addBox(-8.0F, -11.0F, -9.0F, 16.0F, 22.0F, 17.0F), PartPose.offsetAndRotation(-19.0F, 0.0F, -8.0F, 0.0F, -0.2793F, -0.1047F));
        PartDefinition p_cf1 = p_chest.addOrReplaceChild("cf1", CubeListBuilder.create(), PartPose.offsetAndRotation(10.58F, 11.33F, -7.0F, 0.0F, 0.0F, -0.6283F));
        p_cf1.addOrReplaceChild("cf_f1", CubeListBuilder.create()
                .texOffs(266, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.192F, 0.0F, 0.0F));
        PartDefinition p_cf2 = p_chest.addOrReplaceChild("cf2", CubeListBuilder.create(), PartPose.offsetAndRotation(17.12F, 4.326F, -7.0F, 0.0F, 0.0F, -1.257F));
        p_cf2.addOrReplaceChild("cf_f2", CubeListBuilder.create()
                .texOffs(378, 301).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.2269F, 0.0F, 0.0F));
        PartDefinition p_cf3 = p_chest.addOrReplaceChild("cf3", CubeListBuilder.create(), PartPose.offsetAndRotation(17.12F, -4.326F, -7.0F, 0.0F, 0.0F, -1.885F));
        p_cf3.addOrReplaceChild("cf_f3", CubeListBuilder.create()
                .texOffs(322, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition p_cf4 = p_chest.addOrReplaceChild("cf4", CubeListBuilder.create(), PartPose.offsetAndRotation(10.58F, -11.33F, -7.0F, 0.0F, 0.0F, -2.513F));
        p_cf4.addOrReplaceChild("cf_f4", CubeListBuilder.create()
                .texOffs(428, 301).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.192F, 0.0F, 0.0F));
        PartDefinition p_cf5 = p_chest.addOrReplaceChild("cf5", CubeListBuilder.create(), PartPose.offsetAndRotation(2.204e-15F, -14.0F, -7.0F, 0.0F, 0.0F, -3.142F));
        p_cf5.addOrReplaceChild("cf_f5", CubeListBuilder.create()
                .texOffs(378, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.2269F, 0.0F, 0.0F));
        PartDefinition p_cf6 = p_chest.addOrReplaceChild("cf6", CubeListBuilder.create(), PartPose.offsetAndRotation(-10.58F, -11.33F, -7.0F, 0.0F, 0.0F, -3.77F));
        p_cf6.addOrReplaceChild("cf_f6", CubeListBuilder.create()
                .texOffs(0, 317).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition p_cf7 = p_chest.addOrReplaceChild("cf7", CubeListBuilder.create(), PartPose.offsetAndRotation(-17.12F, -4.326F, -7.0F, 0.0F, 0.0F, -4.398F));
        p_cf7.addOrReplaceChild("cf_f7", CubeListBuilder.create()
                .texOffs(434, 284).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.192F, 0.0F, 0.0F));
        PartDefinition p_cf8 = p_chest.addOrReplaceChild("cf8", CubeListBuilder.create(), PartPose.offsetAndRotation(-17.12F, 4.326F, -7.0F, 0.0F, 0.0F, -5.027F));
        p_cf8.addOrReplaceChild("cf_f8", CubeListBuilder.create()
                .texOffs(50, 317).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.2269F, 0.0F, 0.0F));
        PartDefinition p_cf9 = p_chest.addOrReplaceChild("cf9", CubeListBuilder.create(), PartPose.offsetAndRotation(-10.58F, 11.33F, -7.0F, 0.0F, 0.0F, -5.655F));
        p_cf9.addOrReplaceChild("cf_f9", CubeListBuilder.create()
                .texOffs(0, 301).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.1571F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_crust0", CubeListBuilder.create()
                .texOffs(102, 301).addBox(-6.0F, -3.0F, -4.5F, 12.0F, 6.0F, 9.0F), PartPose.offsetAndRotation(-8.0F, -19.0F, -7.0F, 0.0F, 0.2094F, 0.1047F));
        p_chest.addOrReplaceChild("ch_crust1", CubeListBuilder.create()
                .texOffs(144, 301).addBox(-4.5F, -3.0F, -4.0F, 9.0F, 6.0F, 8.0F), PartPose.offsetAndRotation(7.0F, -20.0F, -11.0F, 0.0F, -0.3142F, -0.1571F));
        p_chest.addOrReplaceChild("ch_crust2", CubeListBuilder.create()
                .texOffs(148, 317).addBox(-6.5F, -3.0F, -3.5F, 13.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(2.0F, -19.0F, 1.0F, 0.0F, 0.5236F, 0.2618F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(326, 147).addBox(-18.0F, -10.0F, -8.0F, 36.0F, 18.0F, 20.0F)
                .texOffs(294, 234).addBox(-15.0F, -13.0F, -7.0F, 30.0F, 5.0F, 18.0F)
                .texOffs(56, 262).addBox(-14.0F, 6.0F, -7.0F, 28.0F, 5.0F, 15.0F)
                .texOffs(312, 262).addBox(-16.0F, -8.0F, -10.0F, 32.0F, 15.0F, 3.0F)
                .texOffs(100, 317).addBox(-11.0F, -5.0F, -11.0F, 22.0F, 11.0F, 2.0F)
                .texOffs(294, 330).addBox(-10.0F, 5.0F, -10.8F, 20.0F, 3.0F, 3.0F, new CubeDeformation(0.06F))
                .texOffs(498, 0).addBox(0.4F, 5.0F, -12.6F, 3.0F, 7.0F, 2.0F)
                .texOffs(408, 330).addBox(6.0F, 5.0F, -12.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(86, 330).addBox(-4.0F, 5.0F, -12.6F, 3.0F, 7.0F, 2.0F)
                .texOffs(416, 330).addBox(-8.0F, 5.0F, -12.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_cheek_l", CubeListBuilder.create()
                .texOffs(438, 147).addBox(-4.0F, -8.0F, -8.0F, 8.0F, 17.0F, 16.0F), PartPose.offsetAndRotation(17.0F, 0.0F, 1.0F, 0.0F, -0.3142F, 0.1396F));
        p_head.addOrReplaceChild("hd_eye_l", CubeListBuilder.create()
                .texOffs(384, 330).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(456, 330).addBox(-1.0F, -1.0F, -1.6F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(12.5F, -4.0F, -10.0F, 0.0F, 0.0F, 0.2094F));
        p_head.addOrReplaceChild("hd_bristle_l0", CubeListBuilder.create()
                .texOffs(492, 262).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(10.0F, 1.0F, -11.0F, 0.1396F, -1.082F, 0.0F));
        p_head.addOrReplaceChild("hd_bristle_l1", CubeListBuilder.create()
                .texOffs(50, 330).addBox(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(10.0F, 2.7F, -11.0F, -0.01745F, -1.082F, 0.0F));
        p_head.addOrReplaceChild("hd_bristle_l2", CubeListBuilder.create()
                .texOffs(206, 330).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(10.0F, 4.4F, -11.0F, -0.1745F, -1.082F, 0.0F));
        p_head.addOrReplaceChild("hd_cheek_r", CubeListBuilder.create()
                .texOffs(346, 197).addBox(-4.0F, -8.0F, -8.0F, 8.0F, 17.0F, 16.0F), PartPose.offsetAndRotation(-17.0F, 0.0F, 1.0F, 0.0F, 0.3142F, -0.1396F));
        p_head.addOrReplaceChild("hd_eye_r", CubeListBuilder.create()
                .texOffs(396, 330).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(464, 330).addBox(-1.0F, -1.0F, -1.6F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-12.5F, -4.0F, -10.0F, 0.0F, 0.0F, -0.2094F));
        p_head.addOrReplaceChild("hd_bristle_r0", CubeListBuilder.create()
                .texOffs(490, 284).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(-10.0F, 1.0F, -11.0F, 0.1396F, 1.082F, 0.0F));
        p_head.addOrReplaceChild("hd_bristle_r1", CubeListBuilder.create()
                .texOffs(68, 330).addBox(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-10.0F, 2.7F, -11.0F, -0.01745F, 1.082F, 0.0F));
        p_head.addOrReplaceChild("hd_bristle_r2", CubeListBuilder.create()
                .texOffs(222, 330).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(-10.0F, 4.4F, -11.0F, -0.1745F, 1.082F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(382, 262).addBox(-11.0F, 0.0F, -10.0F, 22.0F, 5.0F, 13.0F)
                .texOffs(456, 317).addBox(-9.0F, -0.6F, -9.4F, 18.0F, 1.0F, 10.0F)
                .texOffs(278, 330).addBox(1.0F, -4.0F, -10.6F, 2.0F, 5.0F, 2.0F)
                .texOffs(424, 330).addBox(6.0F, -2.0F, -10.4F, 2.0F, 3.0F, 2.0F)
                .texOffs(286, 330).addBox(-3.0F, -4.0F, -10.6F, 2.0F, 5.0F, 2.0F)
                .texOffs(432, 330).addBox(-8.0F, -2.0F, -10.4F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_nose = root.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(250, 317).addBox(-4.0F, -3.5F, -3.0F, 8.0F, 7.0F, 6.0F)
                .texOffs(440, 330).addBox(-3.0F, -1.4F, -3.6F, 2.0F, 3.0F, 2.0F)
                .texOffs(448, 330).addBox(1.0F, -1.4F, -3.6F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_nose.addOrReplaceChild("ns_turn", CubeListBuilder.create()
                .texOffs(486, 147).addBox(-3.5F, -3.5F, -2.4F, 7.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(188, 330).addBox(-1.5F, -1.0F, -5.0F, 3.0F, 2.0F, 6.0F)
                .texOffs(372, 330).addBox(-1.0F, -0.8F, -8.0F, 2.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(116, 147).addBox(-7.5F, -7.5F, -21.0F, 15.0F, 15.0F, 24.0F)
                .texOffs(0, 234).addBox(-9.5F, -6.5F, -14.0F, 19.0F, 13.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(394, 197).addBox(-7.5F, -7.5F, -14.0F, 15.0F, 15.0F, 17.0F)
                .texOffs(0, 262).addBox(-9.0F, -6.0F, -10.0F, 18.0F, 12.0F, 10.0F)
                .texOffs(142, 262).addBox(-6.0F, -6.0F, -20.0F, 12.0F, 12.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hand = root.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(390, 234).addBox(-11.0F, -5.0F, -11.0F, 22.0F, 10.0F, 13.0F)
                .texOffs(0, 330).addBox(-8.5F, -6.4F, -8.0F, 17.0F, 3.0F, 8.0F)
                .texOffs(278, 317).addBox(-9.0F, 3.4F, -9.0F, 18.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hn_0 = p_hand.addOrReplaceChild("hn_0", CubeListBuilder.create()
                .texOffs(396, 317).addBox(-4.5F, -3.4F, -4.0F, 9.0F, 6.0F, 6.0F)
                .texOffs(474, 81).addBox(-4.0F, -2.6F, -12.0F, 8.0F, 4.0F, 10.0F)
                .texOffs(144, 330).addBox(-3.0F, -2.1F, -17.0F, 6.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(-9.6F, 0.6F, -9.0F, -0.06981F, 0.2269F, 0.4189F));
        p_hn_0.addOrReplaceChild("hn_tip0", CubeListBuilder.create()
                .texOffs(340, 330).addBox(-2.083F, -1.0F, -2.083F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -0.6F, -17.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_hn_1 = p_hand.addOrReplaceChild("hn_1", CubeListBuilder.create()
                .texOffs(332, 317).addBox(-5.0F, -3.4F, -4.0F, 10.0F, 6.0F, 6.0F)
                .texOffs(460, 234).addBox(-4.5F, -1.6F, -19.0F, 9.0F, 4.0F, 17.0F)
                .texOffs(96, 330).addBox(-3.5F, -1.1F, -24.0F, 7.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(-3.3F, -1.0F, -9.0F, -0.06981F, 0.06981F, 0.1396F));
        p_hn_1.addOrReplaceChild("hn_tip1", CubeListBuilder.create()
                .texOffs(238, 330).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.4F, -24.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_hn_2 = p_hand.addOrReplaceChild("hn_2", CubeListBuilder.create()
                .texOffs(364, 317).addBox(-5.0F, -3.4F, -4.0F, 10.0F, 6.0F, 6.0F)
                .texOffs(182, 262).addBox(-4.5F, -2.6F, -17.0F, 9.0F, 4.0F, 15.0F)
                .texOffs(120, 330).addBox(-3.5F, -2.1F, -22.0F, 7.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(3.3F, -1.0F, -9.0F, -0.06981F, -0.06981F, -0.1396F));
        p_hn_2.addOrReplaceChild("hn_tip2", CubeListBuilder.create()
                .texOffs(258, 330).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -0.6F, -22.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_hn_3 = p_hand.addOrReplaceChild("hn_3", CubeListBuilder.create()
                .texOffs(426, 317).addBox(-4.5F, -3.4F, -4.0F, 9.0F, 6.0F, 6.0F)
                .texOffs(478, 301).addBox(-4.0F, -1.6F, -11.0F, 8.0F, 4.0F, 9.0F)
                .texOffs(166, 330).addBox(-3.0F, -1.1F, -16.0F, 6.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(9.6F, 0.6F, -9.0F, -0.06981F, -0.2269F, -0.4189F));
        p_hn_3.addOrReplaceChild("hn_tip3", CubeListBuilder.create()
                .texOffs(356, 330).addBox(-2.083F, -1.0F, -2.083F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.4F, -16.0F, 0.0F, 0.7854F, 0.0F));
        p_hand.addOrReplaceChild("hn_spur", CubeListBuilder.create()
                .texOffs(188, 317).addBox(-3.0F, -1.0F, -9.0F, 6.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -2.0F, 0.6632F, 0.0F, 0.0F));
        PartDefinition p_clod_a = root.addOrReplaceChild("clod_a", CubeListBuilder.create()
                .texOffs(234, 234).addBox(-8.0F, -5.0F, -7.0F, 16.0F, 10.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_clod_a.addOrReplaceChild("ca_turn", CubeListBuilder.create()
                .texOffs(458, 197).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(2.0F, -2.0F, 1.0F, 0.3491F, 0.6981F, 0.2443F));
        PartDefinition p_clod_b = root.addOrReplaceChild("clod_b", CubeListBuilder.create()
                .texOffs(174, 234).addBox(-7.0F, -4.0F, -8.0F, 14.0F, 9.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_clod_b.addOrReplaceChild("cb_turn", CubeListBuilder.create()
                .texOffs(452, 262).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(-3.0F, -3.0F, -2.0F, -0.2793F, 0.5934F, -0.3491F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
