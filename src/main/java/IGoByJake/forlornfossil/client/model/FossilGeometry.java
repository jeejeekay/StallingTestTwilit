package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class FossilGeometry {
    private FossilGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(368, 0).addBox(-8.0F, -8.0F, -9.0F, 16.0F, 15.0F, 19.0F)
                .texOffs(400, 80).addBox(-2.0F, -17.0F, -7.0F, 4.0F, 10.0F, 14.0F), PartPose.offset(0.0F, -32.4F, 10.0F));
        p_body.addOrReplaceChild("hip_l", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-2.0F, -11.0F, -10.0F, 5.0F, 22.0F, 21.0F), PartPose.offsetAndRotation(8.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.2793F));
        PartDefinition p_thigh_l = p_body.addOrReplaceChild("thigh_l", CubeListBuilder.create()
                .texOffs(236, 0).addBox(-4.5F, -4.0F, -6.0F, 9.0F, 27.0F, 12.0F)
                .texOffs(34, 165).addBox(-3.0F, 20.0F, -4.0F, 6.0F, 6.0F, 8.0F), PartPose.offsetAndRotation(13.0F, 1.0F, 0.0F, -0.5585F, 0.0F, 0.0F));
        PartDefinition p_shin_l = p_thigh_l.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(48, 46).addBox(-3.5F, -2.0F, -4.0F, 7.0F, 26.0F, 8.0F)
                .texOffs(500, 80).addBox(-1.0F, 2.0F, 3.0F, 2.0F, 17.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 1.082F, 0.0F, 0.0F));
        PartDefinition p_ankle_l = p_shin_l.addOrReplaceChild("ankle_l", CubeListBuilder.create()
                .texOffs(0, 106).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 17.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, -0.9076F, 0.0F, 0.0F));
        PartDefinition p_foot_l = p_ankle_l.addOrReplaceChild("foot_l", CubeListBuilder.create()
                .texOffs(452, 148).addBox(-4.0F, -2.0F, -5.0F, 8.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.384F, 0.0F, 0.0F));
        p_foot_l.addOrReplaceChild("toe_l0", CubeListBuilder.create()
                .texOffs(194, 148).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 4.0F, 11.0F)
                .texOffs(410, 165).addBox(-1.0F, 0.0F, -16.0F, 2.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(-2.5F, 0.0F, -4.0F, 0.0F, 0.3491F, 0.0F));
        p_foot_l.addOrReplaceChild("toe_l1", CubeListBuilder.create()
                .texOffs(224, 148).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 4.0F, 11.0F)
                .texOffs(424, 165).addBox(-1.0F, 0.0F, -16.0F, 2.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(2.5F, 0.0F, -4.0F, 0.0F, -0.3491F, 0.0F));
        p_foot_l.addOrReplaceChild("sickle_l", CubeListBuilder.create()
                .texOffs(314, 148).addBox(-1.5F, -2.0F, -11.0F, 3.0F, 4.0F, 11.0F)
                .texOffs(342, 165).addBox(-1.0F, -5.0F, -13.0F, 2.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(-4.0F, -1.0F, -3.0F, -0.8378F, 0.1745F, 0.0F));
        p_body.addOrReplaceChild("hip_r", CubeListBuilder.create()
                .texOffs(184, 0).addBox(-3.0F, -11.0F, -10.0F, 5.0F, 22.0F, 21.0F), PartPose.offsetAndRotation(-8.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.2793F));
        PartDefinition p_thigh_r = p_body.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(278, 0).addBox(-4.5F, -4.0F, -6.0F, 9.0F, 27.0F, 12.0F)
                .texOffs(62, 165).addBox(-3.0F, 20.0F, -4.0F, 6.0F, 6.0F, 8.0F), PartPose.offsetAndRotation(-13.0F, 1.0F, 0.0F, -0.5585F, 0.0F, 0.0F));
        PartDefinition p_shin_r = p_thigh_r.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(78, 46).addBox(-3.5F, -2.0F, -4.0F, 7.0F, 26.0F, 8.0F)
                .texOffs(466, 106).addBox(-1.0F, 2.0F, 3.0F, 2.0F, 17.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 1.082F, 0.0F, 0.0F));
        PartDefinition p_ankle_r = p_shin_r.addOrReplaceChild("ankle_r", CubeListBuilder.create()
                .texOffs(24, 106).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 17.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, -0.9076F, 0.0F, 0.0F));
        PartDefinition p_foot_r = p_ankle_r.addOrReplaceChild("foot_r", CubeListBuilder.create()
                .texOffs(0, 165).addBox(-4.0F, -2.0F, -5.0F, 8.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.384F, 0.0F, 0.0F));
        p_foot_r.addOrReplaceChild("toe_r0", CubeListBuilder.create()
                .texOffs(254, 148).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 4.0F, 11.0F)
                .texOffs(438, 165).addBox(-1.0F, 0.0F, -16.0F, 2.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(-2.5F, 0.0F, -4.0F, 0.0F, 0.3491F, 0.0F));
        p_foot_r.addOrReplaceChild("toe_r1", CubeListBuilder.create()
                .texOffs(284, 148).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 4.0F, 11.0F)
                .texOffs(452, 165).addBox(-1.0F, 0.0F, -16.0F, 2.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(2.5F, 0.0F, -4.0F, 0.0F, -0.3491F, 0.0F));
        p_foot_r.addOrReplaceChild("sickle_r", CubeListBuilder.create()
                .texOffs(342, 148).addBox(-1.5F, -2.0F, -11.0F, 3.0F, 4.0F, 11.0F)
                .texOffs(352, 165).addBox(-1.0F, -5.0F, -13.0F, 2.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(4.0F, -1.0F, -3.0F, -0.8378F, -0.1745F, 0.0F));
        PartDefinition p_torso = p_body.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(256, 80).addBox(-5.0F, -5.0F, -14.0F, 10.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -8.0F, 0.06981F, 0.0F, 0.0F));
        p_torso.addOrReplaceChild("fin_a0", CubeListBuilder.create()
                .texOffs(34, 148).addBox(-1.5F, -12.0F, -3.0F, 3.0F, 12.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -3.0F, 0.3142F, 0.0F, 0.0F));
        p_torso.addOrReplaceChild("fin_a1", CubeListBuilder.create()
                .texOffs(430, 129).addBox(-1.5F, -13.0F, -3.0F, 3.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -10.0F, 0.3142F, 0.0F, 0.0F));
        PartDefinition p_chest = p_torso.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(108, 46).addBox(-6.0F, -6.0F, -22.0F, 12.0F, 11.0F, 22.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.08727F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("fin_b0", CubeListBuilder.create()
                .texOffs(38, 129).addBox(-1.5F, -14.0F, -3.0F, 3.0F, 14.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -3.0F, 0.3142F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("fin_b1", CubeListBuilder.create()
                .texOffs(446, 129).addBox(-1.5F, -13.0F, -3.0F, 3.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -10.0F, 0.3142F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("fin_b2", CubeListBuilder.create()
                .texOffs(50, 148).addBox(-1.5F, -12.0F, -3.0F, 3.0F, 12.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -17.0F, 0.3142F, 0.0F, 0.0F));
        PartDefinition p_ribs_l = p_chest.addOrReplaceChild("ribs_l", CubeListBuilder.create(), PartPose.offset(5.0F, -1.0F, 0.0F));
        PartDefinition p_rib_l0 = p_ribs_l.addOrReplaceChild("rib_l0", CubeListBuilder.create()
                .texOffs(66, 148).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, -0.9774F));
        p_rib_l0.addOrReplaceChild("rib_low_l0", CubeListBuilder.create()
                .texOffs(108, 165).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 1.187F));
        PartDefinition p_rib_l1 = p_ribs_l.addOrReplaceChild("rib_l1", CubeListBuilder.create()
                .texOffs(434, 106).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.0F, -0.9774F));
        p_rib_l1.addOrReplaceChild("rib_low_l1", CubeListBuilder.create()
                .texOffs(98, 148).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 1.187F));
        PartDefinition p_rib_l2 = p_ribs_l.addOrReplaceChild("rib_l2", CubeListBuilder.create()
                .texOffs(274, 106).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 17.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.0F, 0.0F, -0.9774F));
        p_rib_l2.addOrReplaceChild("rib_low_l2", CubeListBuilder.create()
                .texOffs(500, 106).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 1.187F));
        PartDefinition p_rib_l3 = p_ribs_l.addOrReplaceChild("rib_l3", CubeListBuilder.create()
                .texOffs(462, 129).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 14.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -19.0F, 0.0F, 0.0F, -0.9774F));
        p_rib_l3.addOrReplaceChild("rib_low_l3", CubeListBuilder.create()
                .texOffs(388, 148).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0F, 0.0F, 1.187F));
        PartDefinition p_ribs_r = p_chest.addOrReplaceChild("ribs_r", CubeListBuilder.create(), PartPose.offset(-5.0F, -1.0F, 0.0F));
        PartDefinition p_rib_r0 = p_ribs_r.addOrReplaceChild("rib_r0", CubeListBuilder.create()
                .texOffs(82, 148).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.9774F));
        p_rib_r0.addOrReplaceChild("rib_low_r0", CubeListBuilder.create()
                .texOffs(120, 165).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, -1.187F));
        PartDefinition p_rib_r1 = p_ribs_r.addOrReplaceChild("rib_r1", CubeListBuilder.create()
                .texOffs(450, 106).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.0F, 0.9774F));
        p_rib_r1.addOrReplaceChild("rib_low_r1", CubeListBuilder.create()
                .texOffs(110, 148).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, -1.187F));
        PartDefinition p_rib_r2 = p_ribs_r.addOrReplaceChild("rib_r2", CubeListBuilder.create()
                .texOffs(290, 106).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 17.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.0F, 0.0F, 0.9774F));
        p_rib_r2.addOrReplaceChild("rib_low_r2", CubeListBuilder.create()
                .texOffs(494, 129).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, -1.187F));
        PartDefinition p_rib_r3 = p_ribs_r.addOrReplaceChild("rib_r3", CubeListBuilder.create()
                .texOffs(478, 129).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 14.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -19.0F, 0.0F, 0.0F, 0.9774F));
        p_rib_r3.addOrReplaceChild("rib_low_r3", CubeListBuilder.create()
                .texOffs(400, 148).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0F, 0.0F, -1.187F));
        PartDefinition p_heart = p_chest.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(94, 129).addBox(-5.0F, -5.0F, -4.0F, 10.0F, 10.0F, 8.0F), PartPose.offset(0.0F, 13.0F, -10.0F));
        p_heart.addOrReplaceChild("heart_cog0", CubeListBuilder.create()
                .texOffs(436, 80).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_heart.addOrReplaceChild("heart_cog1", CubeListBuilder.create()
                .texOffs(452, 80).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_heart.addOrReplaceChild("heart_cog2", CubeListBuilder.create()
                .texOffs(468, 80).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        p_heart.addOrReplaceChild("heart_cog3", CubeListBuilder.create()
                .texOffs(484, 80).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.356F));
        p_heart.addOrReplaceChild("heart_core", CubeListBuilder.create()
                .texOffs(0, 148).addBox(-5.0F, -5.0F, -3.5F, 10.0F, 10.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_arm_l = p_chest.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(486, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(10.0F, 8.0F, -18.0F, 0.4887F, 0.0F, -0.1745F));
        PartDefinition p_forearm_l = p_arm_l.addOrReplaceChild("forearm_l", CubeListBuilder.create()
                .texOffs(192, 106).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 17.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, -1.361F, 0.0F, 0.0F));
        p_forearm_l.addOrReplaceChild("claw_l0", CubeListBuilder.create()
                .texOffs(504, 46).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(362, 165).addBox(-0.5F, 7.0F, -3.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(-2.6F, 15.0F, 0.0F, 0.4887F, 0.0F, 0.2443F));
        p_forearm_l.addOrReplaceChild("claw_l1", CubeListBuilder.create()
                .texOffs(302, 165).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(370, 165).addBox(-0.5F, 7.0F, -3.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.4887F, 0.0F, 0.0F));
        p_forearm_l.addOrReplaceChild("claw_l2", CubeListBuilder.create()
                .texOffs(310, 165).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(378, 165).addBox(-0.5F, 7.0F, -3.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(2.6F, 15.0F, 0.0F, 0.4887F, 0.0F, -0.2443F));
        PartDefinition p_arm_r = p_chest.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(114, 80).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 19.0F, 6.0F), PartPose.offsetAndRotation(-10.0F, 8.0F, -18.0F, 0.4887F, 0.0F, 0.1745F));
        PartDefinition p_forearm_r = p_arm_r.addOrReplaceChild("forearm_r", CubeListBuilder.create()
                .texOffs(212, 106).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 17.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, -1.361F, 0.0F, 0.0F));
        p_forearm_r.addOrReplaceChild("claw_r0", CubeListBuilder.create()
                .texOffs(318, 165).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(386, 165).addBox(-0.5F, 7.0F, -3.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(-2.6F, 15.0F, 0.0F, 0.4887F, 0.0F, 0.2443F));
        p_forearm_r.addOrReplaceChild("claw_r1", CubeListBuilder.create()
                .texOffs(326, 165).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(394, 165).addBox(-0.5F, 7.0F, -3.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.4887F, 0.0F, 0.0F));
        p_forearm_r.addOrReplaceChild("claw_r2", CubeListBuilder.create()
                .texOffs(334, 165).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(402, 165).addBox(-0.5F, 7.0F, -3.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(2.6F, 15.0F, 0.0F, 0.4887F, 0.0F, -0.2443F));
        PartDefinition p_neck = p_chest.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(304, 80).addBox(-5.0F, -5.0F, -13.0F, 10.0F, 10.0F, 14.0F)
                .texOffs(486, 148).addBox(-1.5F, -11.0F, -11.0F, 3.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -21.0F, -0.4887F, 0.0F, 0.0F));
        PartDefinition p_neck2 = p_neck.addOrReplaceChild("neck2", CubeListBuilder.create()
                .texOffs(48, 106).addBox(-4.5F, -4.5F, -12.0F, 9.0F, 9.0F, 13.0F)
                .texOffs(190, 165).addBox(-1.5F, -10.0F, -9.0F, 3.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, -0.1745F, 0.0F, 0.0F));
        PartDefinition p_head = p_neck2.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(176, 46).addBox(-9.0F, -8.0F, -14.0F, 18.0F, 14.0F, 17.0F)
                .texOffs(132, 165).addBox(6.2F, -5.0F, -12.0F, 3.0F, 6.0F, 7.0F)
                .texOffs(48, 179).addBox(7.4F, -3.0F, -10.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(152, 165).addBox(-9.2F, -5.0F, -12.0F, 3.0F, 6.0F, 7.0F)
                .texOffs(58, 179).addBox(-9.4F, -3.0F, -10.0F, 2.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -11.0F, 0.5934F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("muzzle", CubeListBuilder.create()
                .texOffs(0, 80).addBox(-8.0F, -6.0F, -8.0F, 16.0F, 10.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -14.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("muzzle_tip", CubeListBuilder.create()
                .texOffs(54, 129).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -21.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("fang_l0", CubeListBuilder.create()
                .texOffs(0, 179).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(8.5F, 6.0F, -11.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("fang_l1", CubeListBuilder.create()
                .texOffs(8, 179).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(6.1F, 6.0F, -14.6F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("fang_l2", CubeListBuilder.create()
                .texOffs(16, 179).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(3.7F, 6.0F, -18.2F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("fang_r0", CubeListBuilder.create()
                .texOffs(24, 179).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-8.5F, 6.0F, -11.0F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("fang_r1", CubeListBuilder.create()
                .texOffs(32, 179).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-6.1F, 6.0F, -14.6F, 0.0F, 0.7854F, 0.0F));
        p_head.addOrReplaceChild("fang_r2", CubeListBuilder.create()
                .texOffs(40, 179).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-3.7F, 6.0F, -18.2F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(306, 106).addBox(-7.0F, 0.0F, -15.0F, 14.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jaw_tip", CubeListBuilder.create()
                .texOffs(412, 148).addBox(-5.0F, -1.5F, -5.0F, 10.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 1.5F, -15.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_mask = p_head.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(466, 165).addBox(12.0F, -10.0F, -5.6F, 8.0F, 5.0F, 2.0F)
                .texOffs(68, 179).addBox(14.0F, -9.0F, -6.2F, 4.0F, 2.0F, 1.0F)
                .texOffs(486, 165).addBox(-20.0F, -10.0F, -5.6F, 8.0F, 5.0F, 2.0F)
                .texOffs(78, 179).addBox(-18.0F, -9.0F, -6.2F, 4.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -25.0F, -0.1047F, 0.0F, 0.0F));
        p_mask.addOrReplaceChild("plate_main", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-19.0F, -19.0F, -4.0F, 38.0F, 38.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_mask.addOrReplaceChild("plate_brow", CubeListBuilder.create()
                .texOffs(138, 80).addBox(-25.0F, -8.0F, -4.0F, 50.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -14.0F, -1.0F, 0.1745F, 0.0F, 0.0F));
        p_mask.addOrReplaceChild("plate_chin", CubeListBuilder.create()
                .texOffs(454, 46).addBox(-8.0F, -8.0F, -5.0F, 16.0F, 16.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 21.0F, -2.0F, -0.2094F, 0.0F, 0.7854F));
        p_mask.addOrReplaceChild("ridge", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-5.0F, -17.0F, -5.0F, 10.0F, 34.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
        p_mask.addOrReplaceChild("ridge_low", CubeListBuilder.create()
                .texOffs(406, 106).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 13.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 17.0F, -4.0F, 0.2443F, 0.7854F, 0.0F));
        PartDefinition p_nose_horn = p_mask.addOrReplaceChild("nose_horn", CubeListBuilder.create()
                .texOffs(476, 106).addBox(-3.0F, -12.0F, -3.0F, 6.0F, 13.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 3.0F, -9.0F, 0.4887F, 0.7854F, 0.0F));
        p_nose_horn.addOrReplaceChild("nose_horn2", CubeListBuilder.create()
                .texOffs(226, 165).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition p_cheek_l = p_mask.addOrReplaceChild("cheek_l", CubeListBuilder.create(), PartPose.offsetAndRotation(21.0F, -1.0F, 3.0F, 0.0F, -0.4538F, 0.0F));
        p_cheek_l.addOrReplaceChild("cheek_plate_l", CubeListBuilder.create()
                .texOffs(342, 46).addBox(-11.0F, -11.0F, -3.0F, 22.0F, 22.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_cheek_l.addOrReplaceChild("cheek_spur_l", CubeListBuilder.create()
                .texOffs(346, 129).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(13.0F, 5.0F, 1.0F, 0.0F, 0.0F, -0.6632F));
        PartDefinition p_horn_l = p_mask.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(122, 148).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 7.0F, 9.0F), PartPose.offsetAndRotation(17.0F, -20.0F, -2.0F, -0.9076F, -0.2443F, 0.0F));
        PartDefinition p_horn_b_l = p_horn_l.addOrReplaceChild("horn_b_l", CubeListBuilder.create()
                .texOffs(136, 106).addBox(-3.5F, -15.0F, -3.5F, 7.0F, 15.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.2443F, 0.7854F, 0.0F));
        PartDefinition p_horn_c_l = p_horn_b_l.addOrReplaceChild("horn_c_l", CubeListBuilder.create()
                .texOffs(390, 129).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.2094F, 0.0F, 0.1396F));
        p_horn_c_l.addOrReplaceChild("horn_d_l", CubeListBuilder.create()
                .texOffs(242, 165).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.1745F, 0.0F, 0.1396F));
        PartDefinition p_cheek_r = p_mask.addOrReplaceChild("cheek_r", CubeListBuilder.create(), PartPose.offsetAndRotation(-21.0F, -1.0F, 3.0F, 0.0F, 0.4538F, 0.0F));
        p_cheek_r.addOrReplaceChild("cheek_plate_r", CubeListBuilder.create()
                .texOffs(398, 46).addBox(-11.0F, -11.0F, -3.0F, 22.0F, 22.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_cheek_r.addOrReplaceChild("cheek_spur_r", CubeListBuilder.create()
                .texOffs(368, 129).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(-13.0F, 5.0F, 1.0F, 0.0F, 0.0F, 0.6632F));
        PartDefinition p_horn_r = p_mask.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(158, 148).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 7.0F, 9.0F), PartPose.offsetAndRotation(-17.0F, -20.0F, -2.0F, -0.9076F, 0.2443F, 0.0F));
        PartDefinition p_horn_b_r = p_horn_r.addOrReplaceChild("horn_b_r", CubeListBuilder.create()
                .texOffs(164, 106).addBox(-3.5F, -15.0F, -3.5F, 7.0F, 15.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.2443F, -0.7854F, 0.0F));
        PartDefinition p_horn_c_r = p_horn_b_r.addOrReplaceChild("horn_c_r", CubeListBuilder.create()
                .texOffs(410, 129).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.2094F, 0.0F, -0.1396F));
        p_horn_c_r.addOrReplaceChild("horn_d_r", CubeListBuilder.create()
                .texOffs(254, 165).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.1745F, 0.0F, -0.1396F));
        PartDefinition p_frill = p_mask.addOrReplaceChild("frill", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -10.0F, 8.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition p_frill0 = p_frill.addOrReplaceChild("frill0", CubeListBuilder.create()
                .texOffs(246, 46).addBox(-10.0F, -27.0F, -2.0F, 20.0F, 27.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.292F));
        p_frill0.addOrReplaceChild("scute0", CubeListBuilder.create()
                .texOffs(130, 129).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -27.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill1 = p_frill.addOrReplaceChild("frill1", CubeListBuilder.create()
                .texOffs(438, 0).addBox(-10.0F, -30.0F, -2.0F, 20.0F, 30.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6458F));
        p_frill1.addOrReplaceChild("scute1", CubeListBuilder.create()
                .texOffs(166, 129).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill2 = p_frill.addOrReplaceChild("frill2", CubeListBuilder.create()
                .texOffs(320, 0).addBox(-10.0F, -31.0F, -2.0F, 20.0F, 31.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_frill2.addOrReplaceChild("scute2", CubeListBuilder.create()
                .texOffs(202, 129).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -31.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill3 = p_frill.addOrReplaceChild("frill3", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-10.0F, -30.0F, -2.0F, 20.0F, 30.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6458F));
        p_frill3.addOrReplaceChild("scute3", CubeListBuilder.create()
                .texOffs(238, 129).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_frill4 = p_frill.addOrReplaceChild("frill4", CubeListBuilder.create()
                .texOffs(294, 46).addBox(-10.0F, -27.0F, -2.0F, 20.0F, 27.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.292F));
        p_frill4.addOrReplaceChild("scute4", CubeListBuilder.create()
                .texOffs(274, 129).addBox(-6.5F, -6.5F, -2.5F, 13.0F, 13.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -27.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_tail0 = p_body.addOrReplaceChild("tail0", CubeListBuilder.create()
                .texOffs(64, 80).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 9.0F, -0.1047F, 0.0F, 0.0F));
        p_tail0.addOrReplaceChild("tail_fin0", CubeListBuilder.create()
                .texOffs(370, 148).addBox(-1.5F, -9.0F, -3.0F, 3.0F, 9.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.5F, 6.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition p_tail1 = p_tail0.addOrReplaceChild("tail1", CubeListBuilder.create()
                .texOffs(352, 80).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, 0.06981F, 0.0F, 0.0F));
        p_tail1.addOrReplaceChild("tail_fin1", CubeListBuilder.create()
                .texOffs(90, 165).addBox(-1.5F, -8.0F, -3.0F, 3.0F, 8.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 6.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition p_tail2 = p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(92, 106).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, 0.08727F, 0.0F, 0.0F));
        p_tail2.addOrReplaceChild("tail_fin2", CubeListBuilder.create()
                .texOffs(172, 165).addBox(-1.5F, -7.0F, -3.0F, 3.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 6.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
                .texOffs(232, 106).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, 0.05236F, 0.0F, 0.0F));
        p_tail3.addOrReplaceChild("tail_fin3", CubeListBuilder.create()
                .texOffs(208, 165).addBox(-1.5F, -6.0F, -3.0F, 3.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -2.5F, 6.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition p_tail4 = p_tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
                .texOffs(0, 129).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, -0.06981F, 0.0F, 0.0F));
        p_tail4.addOrReplaceChild("tail_fin4", CubeListBuilder.create()
                .texOffs(266, 165).addBox(-1.5F, -5.0F, -3.0F, 3.0F, 5.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -1.5F, 6.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition p_tail5 = p_tail4.addOrReplaceChild("tail5", CubeListBuilder.create()
                .texOffs(310, 129).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, -0.1047F, 0.0F, 0.0F));
        p_tail5.addOrReplaceChild("tail_fin5", CubeListBuilder.create()
                .texOffs(284, 165).addBox(-1.5F, -4.0F, -3.0F, 3.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 6.0F, -0.3491F, 0.0F, 0.0F));
        p_tail5.addOrReplaceChild("tail_club", CubeListBuilder.create()
                .texOffs(366, 106).addBox(-5.0F, -5.0F, -3.0F, 10.0F, 10.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 15.0F, 0.0F, 0.0F, 0.7854F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
