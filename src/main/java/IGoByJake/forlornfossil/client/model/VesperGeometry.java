package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class VesperGeometry {
    private VesperGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(376, 0).addBox(-10.0F, -10.0F, -12.0F, 20.0F, 20.0F, 22.0F)
                .texOffs(146, 198).addBox(-9.0F, 7.0F, -4.0F, 18.0F, 3.0F, 2.0F)
                .texOffs(186, 198).addBox(-7.5F, 6.8F, 1.0F, 15.0F, 3.0F, 2.0F)
                .texOffs(220, 198).addBox(-6.0F, 6.6F, 6.0F, 12.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch", CubeListBuilder.create()
                .texOffs(0, 49).addBox(-10.0F, -10.0F, -11.85F, 20.0F, 20.0F, 22.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_chest.addOrReplaceChild("ch_mane", CubeListBuilder.create()
                .texOffs(460, 0).addBox(-8.0F, -6.0F, -5.0F, 16.0F, 14.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -11.0F, 0.4189F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_heart", CubeListBuilder.create()
                .texOffs(476, 186).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 8.0F, -9.0F, 0.5236F, 0.7854F, 0.0F));
        PartDefinition p_belly = root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(396, 49).addBox(-7.5F, -7.5F, -20.0F, 15.0F, 15.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_belly.addOrReplaceChild("bl", CubeListBuilder.create()
                .texOffs(0, 91).addBox(-7.5F, -7.5F, -19.85F, 15.0F, 15.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(466, 91).addBox(-5.0F, -5.0F, -7.0F, 10.0F, 10.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_r", CubeListBuilder.create()
                .texOffs(458, 127).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 10.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(416, 91).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 10.0F, 13.0F)
                .texOffs(450, 155).addBox(-4.0F, -3.0F, -12.0F, 8.0F, 6.0F, 6.0F)
                .texOffs(504, 186).addBox(4.0F, -3.5F, -6.6F, 2.0F, 2.0F, 2.0F)
                .texOffs(248, 198).addBox(-6.2F, -3.5F, -6.6F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_r", CubeListBuilder.create()
                .texOffs(468, 49).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 10.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hd_leaf", CubeListBuilder.create()
                .texOffs(492, 127).addBox(-3.0F, -6.0F, -1.0F, 6.0F, 8.0F, 2.0F)
                .texOffs(502, 155).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -11.0F, -0.3491F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_fang_l", CubeListBuilder.create()
                .texOffs(504, 91).addBox(-0.7F, 0.0F, -0.7F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(2.6F, 3.0F, -11.0F, 0.1396F, 0.0F, -0.08727F));
        p_head.addOrReplaceChild("hd_fang_r", CubeListBuilder.create()
                .texOffs(508, 91).addBox(-0.7F, 0.0F, -0.7F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-2.6F, 3.0F, -11.0F, 0.1396F, 0.0F, 0.08727F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 155).addBox(-3.5F, -1.0F, -11.0F, 7.0F, 3.0F, 13.0F)
                .texOffs(508, 127).addBox(-3.0F, -2.4F, -10.6F, 1.0F, 2.0F, 1.0F)
                .texOffs(508, 155).addBox(2.0F, -2.4F, -10.6F, 1.0F, 2.0F, 1.0F)
                .texOffs(56, 198).addBox(-2.0F, -1.4F, -9.0F, 4.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_l = root.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(212, 127).addBox(-5.0F, -1.0F, -18.0F, 10.0F, 2.0F, 19.0F)
                .texOffs(366, 127).addBox(-3.5F, -1.6F, -17.0F, 7.0F, 1.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ear_l.addOrReplaceChild("er_tl", CubeListBuilder.create()
                .texOffs(0, 198).addBox(-3.5F, -0.9F, -3.5F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -18.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(72, 91).addBox(-3.0F, -3.0F, -28.0F, 6.0F, 6.0F, 30.0F)
                .texOffs(0, 127).addBox(0.0F, 0.0F, -27.0F, 26.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore_l = root.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(196, 0).addBox(-2.0F, -2.0F, -40.0F, 4.0F, 4.0F, 41.0F)
                .texOffs(312, 155).addBox(0.0F, 0.0F, -14.0F, 40.0F, 1.0F, 14.0F)
                .texOffs(72, 155).addBox(0.0F, 0.0F, -27.0F, 46.0F, 1.0F, 14.0F)
                .texOffs(0, 171).addBox(0.0F, 0.0F, -40.0F, 40.0F, 1.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fore_l.addOrReplaceChild("fr_thumbl", CubeListBuilder.create()
                .texOffs(478, 155).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -39.0F, -0.5236F, -0.8727F, 0.0F));
        PartDefinition p_hand_l = root.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -46.0F, 2.0F, 2.0F, 47.0F)
                .texOffs(324, 171).addBox(0.0F, 0.0F, -11.0F, 40.0F, 1.0F, 11.0F)
                .texOffs(426, 171).addBox(0.0F, 0.0F, -22.0F, 32.0F, 1.0F, 11.0F)
                .texOffs(188, 186).addBox(0.0F, 0.0F, -33.0F, 22.0F, 1.0F, 11.0F)
                .texOffs(392, 186).addBox(0.0F, 0.0F, -43.0F, 11.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hand_l.addOrReplaceChild("hn_fl0", CubeListBuilder.create()
                .texOffs(84, 49).addBox(-0.7F, -0.7F, -40.0F, 1.0F, 1.0F, 40.0F), PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, 1.361F, 0.0F));
        p_hand_l.addOrReplaceChild("hn_fl1", CubeListBuilder.create()
                .texOffs(248, 49).addBox(-0.7F, -0.7F, -36.0F, 1.0F, 1.0F, 36.0F), PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, 0.9076F, 0.0F));
        root.addOrReplaceChild("web_l", CubeListBuilder.create()
                .texOffs(216, 91).addBox(-9.0F, 0.0F, -31.0F, 18.0F, 1.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_r = root.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(270, 127).addBox(-5.0F, -1.0F, -18.0F, 10.0F, 2.0F, 19.0F)
                .texOffs(412, 127).addBox(-3.5F, -1.6F, -17.0F, 7.0F, 1.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_ear_r.addOrReplaceChild("er_tr", CubeListBuilder.create()
                .texOffs(28, 198).addBox(-3.5F, -0.9F, -3.5F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -18.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(144, 91).addBox(-3.0F, -3.0F, -28.0F, 6.0F, 6.0F, 30.0F)
                .texOffs(106, 127).addBox(-26.0F, 0.0F, -27.0F, 26.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_fore_r = root.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(286, 0).addBox(-2.0F, -2.0F, -40.0F, 4.0F, 4.0F, 41.0F)
                .texOffs(108, 171).addBox(-40.0F, 0.0F, -14.0F, 40.0F, 1.0F, 14.0F)
                .texOffs(192, 155).addBox(-46.0F, 0.0F, -27.0F, 46.0F, 1.0F, 14.0F)
                .texOffs(216, 171).addBox(-40.0F, 0.0F, -40.0F, 40.0F, 1.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_fore_r.addOrReplaceChild("fr_thumbr", CubeListBuilder.create()
                .texOffs(320, 186).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -39.0F, -0.5236F, 0.8727F, 0.0F));
        PartDefinition p_hand_r = root.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.0F, -1.0F, -46.0F, 2.0F, 2.0F, 47.0F)
                .texOffs(0, 186).addBox(-40.0F, 0.0F, -11.0F, 40.0F, 1.0F, 11.0F)
                .texOffs(102, 186).addBox(-32.0F, 0.0F, -22.0F, 32.0F, 1.0F, 11.0F)
                .texOffs(254, 186).addBox(-22.0F, 0.0F, -33.0F, 22.0F, 1.0F, 11.0F)
                .texOffs(434, 186).addBox(-11.0F, 0.0F, -43.0F, 11.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hand_r.addOrReplaceChild("hn_fr0", CubeListBuilder.create()
                .texOffs(166, 49).addBox(-0.7F, -0.7F, -40.0F, 1.0F, 1.0F, 40.0F), PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, -1.361F, 0.0F));
        p_hand_r.addOrReplaceChild("hn_fr1", CubeListBuilder.create()
                .texOffs(322, 49).addBox(-0.7F, -0.7F, -36.0F, 1.0F, 1.0F, 36.0F), PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, -0.9076F, 0.0F));
        root.addOrReplaceChild("web_r", CubeListBuilder.create()
                .texOffs(316, 91).addBox(-9.0F, 0.0F, -31.0F, 18.0F, 1.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(420, 155).addBox(-2.0F, -2.0F, -10.0F, 4.0F, 4.0F, 11.0F)
                .texOffs(344, 186).addBox(-7.0F, 0.0F, -10.0F, 14.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(40, 155).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(328, 127).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_claw = root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(80, 198).addBox(-2.0F, -1.5F, -3.0F, 4.0F, 3.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_claw.addOrReplaceChild("cl_0", CubeListBuilder.create()
                .texOffs(98, 198).addBox(-0.7F, -0.7F, -7.0F, 1.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(-1.6F, 0.0F, -2.0F, 0.3491F, 0.2443F, 0.0F));
        p_claw.addOrReplaceChild("cl_1", CubeListBuilder.create()
                .texOffs(114, 198).addBox(-0.7F, -0.7F, -7.0F, 1.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.3491F, 0.0F, 0.0F));
        p_claw.addOrReplaceChild("cl_2", CubeListBuilder.create()
                .texOffs(130, 198).addBox(-0.7F, -0.7F, -7.0F, 1.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(1.6F, 0.0F, -2.0F, 0.3491F, -0.2443F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
