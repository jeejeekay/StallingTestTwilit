package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class TuskfallGeometry {
    private TuskfallGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-17.0F, -19.0F, -20.0F, 34.0F, 38.0F, 38.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-17.0F, -17.0F, -19.85F, 34.0F, 34.0F, 38.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_chest.addOrReplaceChild("ch_hump", CubeListBuilder.create()
                .texOffs(666, 0).addBox(-13.0F, -13.0F, -14.0F, 26.0F, 26.0F, 28.0F), PartPose.offsetAndRotation(0.0F, -17.0F, -3.0F, 0.0F, 0.0F, 0.7854F));
        p_chest.addOrReplaceChild("ch_breast", CubeListBuilder.create()
                .texOffs(922, 76).addBox(-12.0F, -9.0F, -9.0F, 24.0F, 22.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 12.0F, -13.0F, 0.384F, 0.0F, 0.0F));
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(288, 0).addBox(-15.5F, -16.5F, -19.0F, 31.0F, 33.0F, 36.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hips.addOrReplaceChild("hp", CubeListBuilder.create()
                .texOffs(422, 0).addBox(-15.5F, -15.5F, -18.85F, 31.0F, 31.0F, 36.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_hips.addOrReplaceChild("hp_top", CubeListBuilder.create()
                .texOffs(196, 76).addBox(-10.0F, -10.0F, -14.0F, 20.0F, 20.0F, 28.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_spine = root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-15.5F, -17.0F, -9.0F, 31.0F, 34.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_spine.addOrReplaceChild("sp", CubeListBuilder.create()
                .texOffs(98, 76).addBox(-15.5F, -15.5F, -8.85F, 31.0F, 31.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_spine.addOrReplaceChild("sp_top", CubeListBuilder.create()
                .texOffs(238, 128).addBox(-10.0F, -10.0F, -8.0F, 20.0F, 20.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(882, 0).addBox(-13.0F, -13.0F, -22.0F, 26.0F, 28.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_o", CubeListBuilder.create()
                .texOffs(292, 76).addBox(-13.0F, -13.0F, -20.0F, 26.0F, 26.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(480, 76).addBox(-11.0F, -10.0F, -12.0F, 22.0F, 22.0F, 24.0F)
                .texOffs(216, 211).addBox(9.4F, -3.0F, -9.0F, 2.0F, 3.0F, 4.0F)
                .texOffs(180, 211).addBox(8.6F, -5.4F, -10.0F, 3.0F, 2.0F, 6.0F)
                .texOffs(228, 211).addBox(-11.4F, -3.0F, -9.0F, 2.0F, 3.0F, 4.0F)
                .texOffs(198, 211).addBox(-11.6F, -5.4F, -10.0F, 3.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_o", CubeListBuilder.create()
                .texOffs(840, 76).addBox(-10.5F, -10.5F, -10.0F, 21.0F, 21.0F, 20.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hd_face", CubeListBuilder.create()
                .texOffs(876, 128).addBox(-7.0F, -8.0F, -7.0F, 14.0F, 18.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -11.0F, -0.2443F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_rootl", CubeListBuilder.create()
                .texOffs(532, 168).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(7.0F, 8.0F, -9.0F, 0.3491F, 0.1047F, 0.0F));
        p_head.addOrReplaceChild("hd_rootr", CubeListBuilder.create()
                .texOffs(572, 168).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(-7.0F, 8.0F, -9.0F, 0.3491F, -0.1047F, 0.0F));
        PartDefinition p_dome = root.addOrReplaceChild("dome", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_dm_a = p_dome.addOrReplaceChild("dm_a", CubeListBuilder.create()
                .texOffs(696, 128).addBox(-9.0F, -9.0F, -9.0F, 18.0F, 11.0F, 17.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.1745F, 0.0F, 0.0F));
        p_dm_a.addOrReplaceChild("dm_b", CubeListBuilder.create()
                .texOffs(480, 168).addBox(-6.5F, -5.0F, -6.5F, 13.0F, 7.0F, 13.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_dome.addOrReplaceChild("dm_fringe", CubeListBuilder.create()
                .texOffs(778, 192).addBox(-7.0F, -2.0F, -3.0F, 14.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -11.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(288, 168).addBox(-5.0F, -2.0F, -13.0F, 10.0F, 6.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw_b", CubeListBuilder.create()
                .texOffs(624, 192).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 9.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 3.0F, -8.0F, 0.1745F, 0.0F, 0.0F));
        root.addOrReplaceChild("ear", CubeListBuilder.create()
                .texOffs(476, 192).addBox(-1.0F, -1.0F, -13.0F, 12.0F, 2.0F, 14.0F)
                .texOffs(312, 211).addBox(0.0F, -0.6F, -16.0F, 9.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tusk_l = root.addOrReplaceChild("tusk_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tusk0l = p_tusk_l.addOrReplaceChild("tusk0l", CubeListBuilder.create()
                .texOffs(612, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5934F, -0.2443F, 0.0F));
        PartDefinition p_tusk1l = p_tusk0l.addOrReplaceChild("tusk1l", CubeListBuilder.create()
                .texOffs(652, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3316F, -0.1571F, 0.0F));
        PartDefinition p_tusk2l = p_tusk1l.addOrReplaceChild("tusk2l", CubeListBuilder.create()
                .texOffs(0, 192).addBox(-2.7F, -2.7F, -12.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(0, 211).addBox(-3.3F, -3.3F, -10.0F, 6.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3595F, -0.1047F, 0.0F));
        PartDefinition p_tusk3l = p_tusk2l.addOrReplaceChild("tusk3l", CubeListBuilder.create()
                .texOffs(298, 192).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3875F, 0.06981F, 0.0F));
        PartDefinition p_tusk4l = p_tusk3l.addOrReplaceChild("tusk4l", CubeListBuilder.create()
                .texOffs(528, 192).addBox(-2.2F, -2.2F, -10.0F, 4.0F, 4.0F, 12.0F)
                .texOffs(144, 211).addBox(-2.8F, -2.8F, -8.0F, 5.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.4154F, 0.2443F, 0.0F));
        PartDefinition p_tusk5l = p_tusk4l.addOrReplaceChild("tusk5l", CubeListBuilder.create()
                .texOffs(678, 192).addBox(-1.8F, -1.8F, -9.0F, 4.0F, 4.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, -0.4433F, 0.3142F, 0.0F));
        p_tusk5l.addOrReplaceChild("tusk6l", CubeListBuilder.create()
                .texOffs(876, 192).addBox(-1.3F, -1.3F, -8.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, -0.4712F, 0.2793F, 0.0F));
        PartDefinition p_stub_l = root.addOrReplaceChild("stub_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_stub0l = p_stub_l.addOrReplaceChild("stub0l", CubeListBuilder.create()
                .texOffs(692, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5934F, -0.2443F, 0.0F));
        PartDefinition p_stub1l = p_stub0l.addOrReplaceChild("stub1l", CubeListBuilder.create()
                .texOffs(732, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3316F, -0.1571F, 0.0F));
        PartDefinition p_stub2l = p_stub1l.addOrReplaceChild("stub2l", CubeListBuilder.create()
                .texOffs(38, 192).addBox(-2.7F, -2.7F, -12.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(20, 211).addBox(-3.3F, -3.3F, -10.0F, 6.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3595F, -0.1047F, 0.0F));
        p_stub2l.addOrReplaceChild("stub_cl", CubeListBuilder.create()
                .texOffs(104, 211).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_tusk_r = root.addOrReplaceChild("tusk_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tusk0r = p_tusk_r.addOrReplaceChild("tusk0r", CubeListBuilder.create()
                .texOffs(772, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5934F, 0.2443F, 0.0F));
        PartDefinition p_tusk1r = p_tusk0r.addOrReplaceChild("tusk1r", CubeListBuilder.create()
                .texOffs(812, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3316F, 0.1571F, 0.0F));
        PartDefinition p_tusk2r = p_tusk1r.addOrReplaceChild("tusk2r", CubeListBuilder.create()
                .texOffs(76, 192).addBox(-2.7F, -2.7F, -12.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(40, 211).addBox(-3.3F, -3.3F, -10.0F, 6.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3595F, 0.1047F, 0.0F));
        PartDefinition p_tusk3r = p_tusk2r.addOrReplaceChild("tusk3r", CubeListBuilder.create()
                .texOffs(334, 192).addBox(-2.5F, -2.5F, -11.0F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3875F, -0.06981F, 0.0F));
        PartDefinition p_tusk4r = p_tusk3r.addOrReplaceChild("tusk4r", CubeListBuilder.create()
                .texOffs(560, 192).addBox(-2.2F, -2.2F, -10.0F, 4.0F, 4.0F, 12.0F)
                .texOffs(162, 211).addBox(-2.8F, -2.8F, -8.0F, 5.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.4154F, -0.2443F, 0.0F));
        PartDefinition p_tusk5r = p_tusk4r.addOrReplaceChild("tusk5r", CubeListBuilder.create()
                .texOffs(708, 192).addBox(-1.8F, -1.8F, -9.0F, 4.0F, 4.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, -0.4433F, -0.3142F, 0.0F));
        p_tusk5r.addOrReplaceChild("tusk6r", CubeListBuilder.create()
                .texOffs(902, 192).addBox(-1.3F, -1.3F, -8.0F, 3.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, -0.4712F, -0.2793F, 0.0F));
        PartDefinition p_stub_r = root.addOrReplaceChild("stub_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_stub0r = p_stub_r.addOrReplaceChild("stub0r", CubeListBuilder.create()
                .texOffs(852, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5934F, 0.2443F, 0.0F));
        PartDefinition p_stub1r = p_stub0r.addOrReplaceChild("stub1r", CubeListBuilder.create()
                .texOffs(892, 168).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3316F, 0.1571F, 0.0F));
        PartDefinition p_stub2r = p_stub1r.addOrReplaceChild("stub2r", CubeListBuilder.create()
                .texOffs(114, 192).addBox(-2.7F, -2.7F, -12.0F, 5.0F, 5.0F, 14.0F)
                .texOffs(60, 211).addBox(-3.3F, -3.3F, -10.0F, 6.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, -0.3595F, 0.1047F, 0.0F));
        p_stub2r.addOrReplaceChild("stub_cr", CubeListBuilder.create()
                .texOffs(124, 211).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_trunk = root.addOrReplaceChild("trunk", CubeListBuilder.create()
                .texOffs(370, 192).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_trunk.addOrReplaceChild("tr_o", CubeListBuilder.create()
                .texOffs(954, 192).addBox(-4.0F, -4.0F, -2.0F, 8.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("trunk_tip", CubeListBuilder.create()
                .texOffs(442, 192).addBox(-3.5F, -3.5F, -9.0F, 7.0F, 7.0F, 10.0F)
                .texOffs(1008, 192).addBox(-1.5F, -3.5F, -12.0F, 3.0F, 3.0F, 4.0F)
                .texOffs(338, 211).addBox(-1.5F, 1.5F, -11.0F, 3.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(340, 168).addBox(-9.0F, -1.0F, -17.0F, 18.0F, 3.0F, 18.0F)
                .texOffs(80, 211).addBox(-7.0F, -1.6F, -23.0F, 5.0F, 2.0F, 7.0F)
                .texOffs(978, 192).addBox(0.0F, -0.8F, -25.0F, 6.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_arm = root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(386, 76).addBox(-6.0F, -6.0F, -34.0F, 12.0F, 12.0F, 35.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_arm.addOrReplaceChild("arm_m", CubeListBuilder.create()
                .texOffs(160, 128).addBox(-8.5F, -8.5F, -20.0F, 17.0F, 17.0F, 22.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_arm.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(310, 128).addBox(-7.14F, -7.14F, -19.0F, 14.0F, 14.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_forearm = root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(752, 76).addBox(-5.5F, -5.5F, -32.0F, 11.0F, 11.0F, 33.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_forearm.addOrReplaceChild("forearm_m", CubeListBuilder.create()
                .texOffs(378, 128).addBox(-6.5F, -6.5F, -19.0F, 13.0F, 13.0F, 21.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_forearm.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(638, 128).addBox(-5.46F, -5.46F, -18.0F, 10.0F, 10.0F, 19.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_thigh = root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(572, 76).addBox(-6.0F, -6.0F, -32.0F, 12.0F, 12.0F, 33.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_thigh.addOrReplaceChild("thigh_m", CubeListBuilder.create()
                .texOffs(0, 128).addBox(-9.5F, -9.5F, -19.0F, 19.0F, 19.0F, 21.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_thigh.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(446, 128).addBox(-7.98F, -7.98F, -18.0F, 15.0F, 15.0F, 19.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_shin = root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(80, 128).addBox(-5.0F, -5.0F, -29.0F, 10.0F, 10.0F, 30.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_shin.addOrReplaceChild("shin_m", CubeListBuilder.create()
                .texOffs(514, 128).addBox(-6.5F, -6.5F, -17.0F, 13.0F, 13.0F, 19.0F), PartPose.offset(0.0F, 0.0F, -1.0F));
        p_shin.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(822, 128).addBox(-5.46F, -5.46F, -16.0F, 10.0F, 10.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(974, 128).addBox(-5.0F, -5.0F, -13.0F, 10.0F, 10.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(190, 192).addBox(-7.0F, -5.0F, -7.0F, 14.0F, 5.0F, 13.0F)
                .texOffs(972, 168).addBox(-5.5F, -12.0F, -5.0F, 11.0F, 9.0F, 10.0F)
                .texOffs(240, 211).addBox(-6.0F, -3.0F, -9.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(252, 211).addBox(-1.6F, -3.0F, -9.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(264, 211).addBox(2.8F, -3.0F, -9.0F, 3.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(244, 192).addBox(-7.0F, -5.0F, -7.0F, 14.0F, 5.0F, 13.0F)
                .texOffs(834, 192).addBox(-5.5F, -6.0F, -5.0F, 11.0F, 3.0F, 10.0F)
                .texOffs(276, 211).addBox(-6.0F, -3.0F, -9.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(288, 211).addBox(-1.6F, -3.0F, -9.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(300, 211).addBox(2.8F, -3.0F, -9.0F, 3.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(406, 192).addBox(-3.0F, -3.0F, -11.0F, 6.0F, 6.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(592, 192).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 12.0F)
                .texOffs(928, 192).addBox(-3.0F, -3.0F, -16.0F, 6.0F, 6.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_glacier0 = root.addOrReplaceChild("glacier0", CubeListBuilder.create()
                .texOffs(774, 0).addBox(-11.0F, -11.0F, -26.0F, 22.0F, 22.0F, 32.0F)
                .texOffs(738, 192).addBox(-4.0F, -11.6F, -20.0F, 8.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_gc_a0 = p_glacier0.addOrReplaceChild("gc_a0", CubeListBuilder.create()
                .texOffs(578, 128).addBox(-7.92F, -7.92F, -9.0F, 16.0F, 16.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -21.0F, 0.2443F, 0.1745F, 0.6632F));
        p_gc_a0.addOrReplaceChild("gc_b0", CubeListBuilder.create()
                .texOffs(982, 0).addBox(-4.4F, -4.4F, -8.0F, 9.0F, 9.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.1396F, -0.2443F, 0.3491F));
        p_glacier0.addOrReplaceChild("gc_c0", CubeListBuilder.create()
                .texOffs(0, 168).addBox(-5.0F, -5.0F, -12.0F, 10.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(9.24F, 2.0F, -4.0F, -0.1047F, 0.5934F, 0.2793F));
        p_glacier0.addOrReplaceChild("gc_d0", CubeListBuilder.create()
                .texOffs(48, 168).addBox(-4.0F, -4.0F, -14.0F, 8.0F, 8.0F, 16.0F), PartPose.offsetAndRotation(-8.8F, -4.0F, -3.0F, 0.2094F, -0.6981F, -0.1745F));
        PartDefinition p_glacier1 = root.addOrReplaceChild("glacier1", CubeListBuilder.create()
                .texOffs(556, 0).addBox(-8.5F, -8.5F, -32.0F, 17.0F, 17.0F, 38.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_gc_a1 = p_glacier1.addOrReplaceChild("gc_a1", CubeListBuilder.create()
                .texOffs(922, 128).addBox(-6.12F, -6.12F, -9.0F, 12.0F, 12.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -27.0F, 0.2443F, 0.1745F, 0.6632F));
        p_gc_a1.addOrReplaceChild("gc_b1", CubeListBuilder.create()
                .texOffs(152, 192).addBox(-3.4F, -3.4F, -8.0F, 7.0F, 7.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.1396F, -0.2443F, 0.3491F));
        p_glacier1.addOrReplaceChild("gc_c1", CubeListBuilder.create()
                .texOffs(96, 168).addBox(-5.0F, -5.0F, -12.0F, 10.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(7.14F, 2.0F, -4.0F, -0.1047F, 0.5934F, 0.2793F));
        p_glacier1.addOrReplaceChild("gc_d1", CubeListBuilder.create()
                .texOffs(144, 168).addBox(-4.0F, -4.0F, -14.0F, 8.0F, 8.0F, 16.0F), PartPose.offsetAndRotation(-6.8F, -4.0F, -3.0F, 0.2094F, -0.6981F, -0.1745F));
        PartDefinition p_glacier2 = root.addOrReplaceChild("glacier2", CubeListBuilder.create()
                .texOffs(662, 76).addBox(-9.5F, -9.5F, -20.0F, 19.0F, 19.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_gc_a2 = p_glacier2.addOrReplaceChild("gc_a2", CubeListBuilder.create()
                .texOffs(766, 128).addBox(-6.84F, -6.84F, -9.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -15.0F, 0.2443F, 0.1745F, 0.6632F));
        p_gc_a2.addOrReplaceChild("gc_b2", CubeListBuilder.create()
                .texOffs(932, 168).addBox(-3.8F, -3.8F, -8.0F, 8.0F, 8.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.1396F, -0.2443F, 0.3491F));
        p_glacier2.addOrReplaceChild("gc_c2", CubeListBuilder.create()
                .texOffs(192, 168).addBox(-5.0F, -5.0F, -12.0F, 10.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(7.98F, 2.0F, -4.0F, -0.1047F, 0.5934F, 0.2793F));
        p_glacier2.addOrReplaceChild("gc_d2", CubeListBuilder.create()
                .texOffs(240, 168).addBox(-4.0F, -4.0F, -14.0F, 8.0F, 8.0F, 16.0F), PartPose.offsetAndRotation(-7.6F, -4.0F, -3.0F, 0.2094F, -0.6981F, -0.1745F));
        root.addOrReplaceChild("frostbite", CubeListBuilder.create()
                .texOffs(412, 168).addBox(-9.0F, -2.0F, -8.0F, 18.0F, 4.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_cm0 = p_charm.addOrReplaceChild("cm0", CubeListBuilder.create()
                .texOffs(654, 192).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 10.0F, 6.0F), PartPose.offset(-6.0F, 7.0F, 0.0F));
        PartDefinition p_cm1 = p_cm0.addOrReplaceChild("cm1", CubeListBuilder.create()
                .texOffs(814, 192).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.384F));
        PartDefinition p_cm2 = p_cm1.addOrReplaceChild("cm2", CubeListBuilder.create()
                .texOffs(1006, 76).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.4189F));
        p_cm2.addOrReplaceChild("cm3", CubeListBuilder.create()
                .texOffs(1014, 168).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.384F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
