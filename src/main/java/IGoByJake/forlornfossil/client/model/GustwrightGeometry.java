package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class GustwrightGeometry {
    private GustwrightGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_breast = root.addOrReplaceChild("breast", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-8.5F, -8.5F, -11.0F, 17.0F, 17.0F, 21.0F)
                .texOffs(0, 142).addBox(-6.0F, 5.0F, -10.0F, 12.0F, 6.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_breast.addOrReplaceChild("br", CubeListBuilder.create()
                .texOffs(178, 0).addBox(-8.5F, -8.5F, -10.85F, 17.0F, 17.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_breast.addOrReplaceChild("br_mantle", CubeListBuilder.create()
                .texOffs(68, 164).addBox(-6.0F, -2.0F, -6.0F, 12.0F, 4.0F, 12.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -1.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_rump = root.addOrReplaceChild("rump", CubeListBuilder.create()
                .texOffs(148, 48).addBox(-7.0F, -7.0F, -20.0F, 14.0F, 14.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rump.addOrReplaceChild("rp", CubeListBuilder.create()
                .texOffs(216, 48).addBox(-7.0F, -7.0F, -19.85F, 14.0F, 14.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(340, 142).addBox(-4.5F, -4.5F, -8.0F, 9.0F, 9.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck.addOrReplaceChild("nk_r", CubeListBuilder.create()
                .texOffs(0, 164).addBox(-4.5F, -4.5F, -7.0F, 9.0F, 9.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(470, 82).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 9.0F, 11.0F)
                .texOffs(204, 164).addBox(-5.4F, -4.4F, -5.0F, 11.0F, 3.0F, 8.0F)
                .texOffs(468, 181).addBox(4.2F, -2.6F, -4.6F, 2.0F, 3.0F, 3.0F)
                .texOffs(478, 181).addBox(-6.2F, -2.6F, -4.6F, 2.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_r", CubeListBuilder.create()
                .texOffs(416, 142).addBox(-4.5F, -4.5F, -5.0F, 9.0F, 9.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_head.addOrReplaceChild("hd_bill", CubeListBuilder.create()
                .texOffs(452, 142).addBox(-1.5F, -1.5F, -14.0F, 3.0F, 3.0F, 15.0F)
                .texOffs(148, 164).addBox(-0.7F, -0.7F, -27.0F, 1.0F, 1.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.06981F, 0.0F, 0.0F));
        root.addOrReplaceChild("bill", CubeListBuilder.create()
                .texOffs(116, 164).addBox(-1.2F, -0.4F, -13.0F, 2.0F, 1.0F, 14.0F)
                .texOffs(178, 164).addBox(-0.5F, -0.2F, -24.0F, 1.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(460, 114).addBox(-1.5F, -0.5F, -20.0F, 3.0F, 1.0F, 21.0F)
                .texOffs(302, 164).addBox(-2.5F, -0.4F, -26.0F, 5.0F, 1.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(202, 114).addBox(-3.0F, -3.0F, -19.0F, 6.0F, 6.0F, 21.0F)
                .texOffs(56, 142).addBox(-1.0F, 0.0F, -19.0F, 21.0F, 1.0F, 19.0F)
                .texOffs(216, 142).addBox(0.0F, -1.0F, -19.0F, 12.0F, 1.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-2.0F, -2.0F, -27.0F, 4.0F, 4.0F, 28.0F)
                .texOffs(392, 82).addBox(0.0F, -1.0F, -27.0F, 12.0F, 1.0F, 27.0F)
                .texOffs(326, 164).addBox(0.0F, 0.0F, -6.0F, 25.0F, 1.0F, 6.0F)
                .texOffs(62, 181).addBox(0.0F, 0.0F, -13.0F, 22.0F, 1.0F, 6.0F)
                .texOffs(388, 164).addBox(0.0F, 0.0F, -20.0F, 25.0F, 1.0F, 6.0F)
                .texOffs(118, 181).addBox(0.0F, 0.0F, -27.0F, 22.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hand_l = root.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(364, 114).addBox(-1.5F, -1.5F, -20.0F, 3.0F, 3.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hand_l.addOrReplaceChild("pf_l0", CubeListBuilder.create()
                .texOffs(78, 114).addBox(-2.2F, -0.3F, -27.0F, 4.0F, 1.0F, 27.0F)
                .texOffs(286, 181).addBox(-1.2F, -0.6F, -31.0F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 1.361F, 0.0F));
        p_hand_l.addOrReplaceChild("pf_l1", CubeListBuilder.create()
                .texOffs(264, 82).addBox(-2.2F, -0.3F, -28.6F, 4.0F, 1.0F, 28.0F)
                .texOffs(300, 181).addBox(-1.2F, -0.6F, -32.6F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.0F, 1.117F, 0.0F));
        p_hand_l.addOrReplaceChild("pf_l2", CubeListBuilder.create()
                .texOffs(128, 82).addBox(-2.2F, -0.3F, -30.2F, 4.0F, 1.0F, 30.0F)
                .texOffs(314, 181).addBox(-1.2F, -0.6F, -34.2F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.8727F, 0.0F));
        p_hand_l.addOrReplaceChild("pf_l3", CubeListBuilder.create()
                .texOffs(352, 48).addBox(-2.2F, -0.3F, -31.8F, 4.0F, 1.0F, 31.0F)
                .texOffs(328, 181).addBox(-1.2F, -0.6F, -35.8F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.6283F, 0.0F));
        p_hand_l.addOrReplaceChild("pf_l4", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-2.2F, -0.3F, -33.4F, 4.0F, 1.0F, 33.0F)
                .texOffs(342, 181).addBox(-1.2F, -0.6F, -37.4F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, 0.384F, 0.0F));
        p_hand_l.addOrReplaceChild("pf_l5", CubeListBuilder.create()
                .texOffs(334, 0).addBox(-2.2F, -0.3F, -35.0F, 4.0F, 1.0F, 35.0F)
                .texOffs(356, 181).addBox(-1.2F, -0.6F, -39.0F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, 0.1396F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(256, 114).addBox(-3.0F, -3.0F, -19.0F, 6.0F, 6.0F, 21.0F)
                .texOffs(136, 142).addBox(-20.0F, 0.0F, -19.0F, 21.0F, 1.0F, 19.0F)
                .texOffs(278, 142).addBox(-12.0F, -1.0F, -19.0F, 12.0F, 1.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(64, 82).addBox(-2.0F, -2.0F, -27.0F, 4.0F, 4.0F, 28.0F)
                .texOffs(0, 114).addBox(-12.0F, -1.0F, -27.0F, 12.0F, 1.0F, 27.0F)
                .texOffs(450, 164).addBox(-25.0F, 0.0F, -6.0F, 25.0F, 1.0F, 6.0F)
                .texOffs(174, 181).addBox(-22.0F, 0.0F, -13.0F, 22.0F, 1.0F, 6.0F)
                .texOffs(0, 181).addBox(-25.0F, 0.0F, -20.0F, 25.0F, 1.0F, 6.0F)
                .texOffs(230, 181).addBox(-22.0F, 0.0F, -27.0F, 22.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hand_r = root.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(412, 114).addBox(-1.5F, -1.5F, -20.0F, 3.0F, 3.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hand_r.addOrReplaceChild("pf_r0", CubeListBuilder.create()
                .texOffs(140, 114).addBox(-2.2F, -0.3F, -27.0F, 4.0F, 1.0F, 27.0F)
                .texOffs(370, 181).addBox(-1.2F, -0.6F, -31.0F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, -1.361F, 0.0F));
        p_hand_r.addOrReplaceChild("pf_r1", CubeListBuilder.create()
                .texOffs(328, 82).addBox(-2.2F, -0.3F, -28.6F, 4.0F, 1.0F, 28.0F)
                .texOffs(384, 181).addBox(-1.2F, -0.6F, -32.6F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.0F, -1.117F, 0.0F));
        p_hand_r.addOrReplaceChild("pf_r2", CubeListBuilder.create()
                .texOffs(196, 82).addBox(-2.2F, -0.3F, -30.2F, 4.0F, 1.0F, 30.0F)
                .texOffs(398, 181).addBox(-1.2F, -0.6F, -34.2F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, -0.8727F, 0.0F));
        p_hand_r.addOrReplaceChild("pf_r3", CubeListBuilder.create()
                .texOffs(422, 48).addBox(-2.2F, -0.3F, -31.8F, 4.0F, 1.0F, 31.0F)
                .texOffs(412, 181).addBox(-1.2F, -0.6F, -35.8F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, -0.6283F, 0.0F));
        p_hand_r.addOrReplaceChild("pf_r4", CubeListBuilder.create()
                .texOffs(74, 48).addBox(-2.2F, -0.3F, -33.4F, 4.0F, 1.0F, 33.0F)
                .texOffs(426, 181).addBox(-1.2F, -0.6F, -37.4F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, -0.384F, 0.0F));
        p_hand_r.addOrReplaceChild("pf_r5", CubeListBuilder.create()
                .texOffs(412, 0).addBox(-2.2F, -0.3F, -35.0F, 4.0F, 1.0F, 35.0F)
                .texOffs(440, 181).addBox(-1.2F, -0.6F, -39.0F, 2.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, -0.1396F, 0.0F));
        root.addOrReplaceChild("ribbon", CubeListBuilder.create()
                .texOffs(254, 0).addBox(-2.5F, -0.4F, -34.0F, 5.0F, 1.0F, 35.0F)
                .texOffs(272, 164).addBox(-3.5F, -0.6F, -40.0F, 7.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ribbon_long", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -0.4F, -46.0F, 4.0F, 1.0F, 47.0F)
                .texOffs(242, 164).addBox(-3.0F, -0.6F, -54.0F, 6.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(378, 142).addBox(-3.0F, -3.0F, -12.0F, 6.0F, 6.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shank", CubeListBuilder.create()
                .texOffs(34, 164).addBox(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_claw = root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(454, 181).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_claw.addOrReplaceChild("cl_0", CubeListBuilder.create()
                .texOffs(490, 0).addBox(-0.6F, -0.6F, -9.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(-1.2F, 0.0F, -1.0F, 0.1745F, 0.4189F, 0.0F));
        p_claw.addOrReplaceChild("cl_1", CubeListBuilder.create()
                .texOffs(492, 48).addBox(-0.6F, -0.6F, -9.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.1745F, 0.0F, 0.0F));
        p_claw.addOrReplaceChild("cl_2", CubeListBuilder.create()
                .texOffs(488, 142).addBox(-0.6F, -0.6F, -9.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(1.2F, 0.0F, -1.0F, 0.1745F, -0.4189F, 0.0F));
        PartDefinition p_twig = root.addOrReplaceChild("twig", CubeListBuilder.create()
                .texOffs(284, 48).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_twig.addOrReplaceChild("tw_o", CubeListBuilder.create()
                .texOffs(310, 114).addBox(-0.6F, -0.6F, -12.0F, 1.0F, 1.0F, 26.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4189F, 0.5236F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
