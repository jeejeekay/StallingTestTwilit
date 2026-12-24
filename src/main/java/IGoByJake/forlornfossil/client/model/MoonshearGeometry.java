package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class MoonshearGeometry {
    private MoonshearGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("seg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.0F, -9.0F, -28.0F, 22.0F, 18.0F, 30.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("seg_back", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-7.0F, -11.0F, -27.0F, 14.0F, 4.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("spot", CubeListBuilder.create()
                .texOffs(106, 90).addBox(-3.0F, -2.6F, -1.0F, 6.0F, 5.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-18.0F, -6.0F, -12.0F, 36.0F, 12.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_head_back = root.addOrReplaceChild("head_back", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-16.0F, -9.0F, -10.0F, 32.0F, 5.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head_back.addOrReplaceChild("hb_b", CubeListBuilder.create()
                .texOffs(60, 73).addBox(-12.0F, -1.0F, -9.0F, 24.0F, 4.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -10.0F, 0.2793F, 0.0F, 0.0F));
        PartDefinition p_mouth = root.addOrReplaceChild("mouth", CubeListBuilder.create()
                .texOffs(426, 73).addBox(-8.0F, -4.0F, -13.0F, 16.0F, 8.0F, 3.0F)
                .texOffs(266, 90).addBox(-6.0F, -2.0F, -13.6F, 12.0F, 4.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_mouth.addOrReplaceChild("mt_0", CubeListBuilder.create()
                .texOffs(462, 90).addBox(-1.2F, 0.0F, -1.5F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-6.0F, -3.4F, -13.0F, 0.4189F, 0.0F, 0.1047F));
        p_mouth.addOrReplaceChild("mt_1", CubeListBuilder.create()
                .texOffs(426, 90).addBox(-1.2F, 0.0F, -1.5F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, -3.4F, -13.0F, 0.4189F, 0.0F, 0.05236F));
        p_mouth.addOrReplaceChild("mt_2", CubeListBuilder.create()
                .texOffs(504, 73).addBox(-1.2F, 0.0F, -1.5F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -3.4F, -13.0F, 0.4189F, 0.0F, 0.0F));
        p_mouth.addOrReplaceChild("mt_3", CubeListBuilder.create()
                .texOffs(434, 90).addBox(-1.2F, 0.0F, -1.5F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(3.0F, -3.4F, -13.0F, 0.4189F, 0.0F, -0.05236F));
        p_mouth.addOrReplaceChild("mt_4", CubeListBuilder.create()
                .texOffs(470, 90).addBox(-1.2F, 0.0F, -1.5F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(6.0F, -3.4F, -13.0F, 0.4189F, 0.0F, -0.1047F));
        PartDefinition p_lip = root.addOrReplaceChild("lip", CubeListBuilder.create()
                .texOffs(380, 73).addBox(-7.0F, 0.0F, -8.0F, 14.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_lip.addOrReplaceChild("lt_0", CubeListBuilder.create()
                .texOffs(234, 90).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-4.5F, 0.5F, -7.0F, -0.3491F, 0.0F, -0.07854F));
        p_lip.addOrReplaceChild("lt_1", CubeListBuilder.create()
                .texOffs(242, 90).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-1.5F, 0.5F, -7.0F, -0.3491F, 0.0F, -0.02618F));
        p_lip.addOrReplaceChild("lt_2", CubeListBuilder.create()
                .texOffs(250, 90).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(1.5F, 0.5F, -7.0F, -0.3491F, 0.0F, 0.02618F));
        p_lip.addOrReplaceChild("lt_3", CubeListBuilder.create()
                .texOffs(258, 90).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(4.5F, 0.5F, -7.0F, -0.3491F, 0.0F, 0.07854F));
        root.addOrReplaceChild("palp_a", CubeListBuilder.create()
                .texOffs(354, 73).addBox(-1.6F, -1.6F, -9.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("palp_b", CubeListBuilder.create()
                .texOffs(490, 48).addBox(-1.2F, -1.2F, -7.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("palp_c", CubeListBuilder.create()
                .texOffs(294, 90).addBox(-0.8F, -0.8F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler_a", CubeListBuilder.create()
                .texOffs(464, 73).addBox(-1.2F, -1.2F, -7.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler_b", CubeListBuilder.create()
                .texOffs(484, 73).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler_c", CubeListBuilder.create()
                .texOffs(48, 90).addBox(-0.7F, -0.7F, -7.0F, 1.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_blade0_l = root.addOrReplaceChild("blade0_l", CubeListBuilder.create()
                .texOffs(418, 0).addBox(-6.5F, -2.0F, -15.0F, 13.0F, 4.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade0_l.addOrReplaceChild("btl03", CubeListBuilder.create()
                .texOffs(306, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-5.46F, 0.0F, -4.5F, 0.0F, 1.152F, 0.0F));
        p_blade0_l.addOrReplaceChild("btl06", CubeListBuilder.create()
                .texOffs(318, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-5.46F, 0.0F, -9.0F, 0.0F, 1.152F, 0.0F));
        p_blade0_l.addOrReplaceChild("btl09", CubeListBuilder.create()
                .texOffs(330, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-5.46F, 0.0F, -13.5F, 0.0F, 1.152F, 0.0F));
        root.addOrReplaceChild("edge0_l", CubeListBuilder.create()
                .texOffs(476, 0).addBox(4.1F, -2.8F, -14.0F, 2.0F, 5.0F, 14.0F)
                .texOffs(258, 73).addBox(-8.06F, -2.64F, -4.0F, 16.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_blade1_l = root.addOrReplaceChild("blade1_l", CubeListBuilder.create()
                .texOffs(162, 48).addBox(-7.5F, -1.8F, -15.0F, 15.0F, 3.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade1_l.addOrReplaceChild("btl12", CubeListBuilder.create()
                .texOffs(122, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-6.3F, 0.0F, -3.0F, 0.0F, 1.152F, 0.0F));
        p_blade1_l.addOrReplaceChild("btl15", CubeListBuilder.create()
                .texOffs(136, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-6.3F, 0.0F, -7.5F, 0.0F, 1.152F, 0.0F));
        p_blade1_l.addOrReplaceChild("btl18", CubeListBuilder.create()
                .texOffs(150, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-6.3F, 0.0F, -12.0F, 0.0F, 1.152F, 0.0F));
        root.addOrReplaceChild("edge1_l", CubeListBuilder.create()
                .texOffs(286, 48).addBox(5.1F, -2.6F, -14.0F, 2.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_blade2_l = root.addOrReplaceChild("blade2_l", CubeListBuilder.create()
                .texOffs(382, 48).addBox(-6.0F, -1.6F, -14.0F, 12.0F, 3.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade2_l.addOrReplaceChild("btl22", CubeListBuilder.create()
                .texOffs(164, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-5.04F, 0.0F, -2.8F, 0.0F, 1.152F, 0.0F));
        p_blade2_l.addOrReplaceChild("btl25", CubeListBuilder.create()
                .texOffs(342, 90).addBox(-0.704F, -0.792F, -4.4F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-5.04F, 0.0F, -7.0F, 0.0F, 1.152F, 0.0F));
        p_blade2_l.addOrReplaceChild("btl28", CubeListBuilder.create()
                .texOffs(354, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-5.04F, 0.0F, -11.2F, 0.0F, 1.152F, 0.0F));
        root.addOrReplaceChild("edge2_l", CubeListBuilder.create()
                .texOffs(0, 73).addBox(3.6F, -2.4F, -13.0F, 2.0F, 4.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_blade3_l = root.addOrReplaceChild("blade3_l", CubeListBuilder.create()
                .texOffs(130, 73).addBox(-4.0F, -1.4F, -11.0F, 8.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade3_l.addOrReplaceChild("btl33", CubeListBuilder.create()
                .texOffs(442, 90).addBox(-0.576F, -0.648F, -3.6F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(-3.36F, 0.0F, -3.3F, 0.0F, 1.152F, 0.0F));
        p_blade3_l.addOrReplaceChild("btl37", CubeListBuilder.create()
                .texOffs(478, 90).addBox(-0.48F, -0.54F, -3.0F, 0.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(-3.36F, 0.0F, -7.7F, 0.0F, 1.152F, 0.0F));
        root.addOrReplaceChild("edge3_l", CubeListBuilder.create()
                .texOffs(210, 73).addBox(1.6F, -2.2F, -10.0F, 2.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_point_l = root.addOrReplaceChild("point_l", CubeListBuilder.create()
                .texOffs(0, 90).addBox(-2.7F, -1.0F, -6.0F, 5.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_point_l.addOrReplaceChild("pt_l", CubeListBuilder.create()
                .texOffs(66, 90).addBox(-1.6F, -0.6F, -6.6F, 3.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.5F, 0.0F, 0.2443F, 0.0F));
        PartDefinition p_blade0_r = root.addOrReplaceChild("blade0_r", CubeListBuilder.create()
                .texOffs(104, 48).addBox(-6.5F, -2.0F, -15.0F, 13.0F, 4.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade0_r.addOrReplaceChild("btr03", CubeListBuilder.create()
                .texOffs(366, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(5.46F, 0.0F, -4.5F, 0.0F, -1.152F, 0.0F));
        p_blade0_r.addOrReplaceChild("btr06", CubeListBuilder.create()
                .texOffs(378, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(5.46F, 0.0F, -9.0F, 0.0F, -1.152F, 0.0F));
        p_blade0_r.addOrReplaceChild("btr09", CubeListBuilder.create()
                .texOffs(390, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(5.46F, 0.0F, -13.5F, 0.0F, -1.152F, 0.0F));
        root.addOrReplaceChild("edge0_r", CubeListBuilder.create()
                .texOffs(318, 48).addBox(-6.5F, -2.8F, -14.0F, 2.0F, 5.0F, 14.0F)
                .texOffs(306, 73).addBox(-8.06F, -2.64F, -4.0F, 16.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_blade1_r = root.addOrReplaceChild("blade1_r", CubeListBuilder.create()
                .texOffs(224, 48).addBox(-7.5F, -1.8F, -15.0F, 15.0F, 3.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade1_r.addOrReplaceChild("btr12", CubeListBuilder.create()
                .texOffs(178, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(6.3F, 0.0F, -3.0F, 0.0F, -1.152F, 0.0F));
        p_blade1_r.addOrReplaceChild("btr15", CubeListBuilder.create()
                .texOffs(192, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(6.3F, 0.0F, -7.5F, 0.0F, -1.152F, 0.0F));
        p_blade1_r.addOrReplaceChild("btr18", CubeListBuilder.create()
                .texOffs(206, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(6.3F, 0.0F, -12.0F, 0.0F, -1.152F, 0.0F));
        root.addOrReplaceChild("edge1_r", CubeListBuilder.create()
                .texOffs(350, 48).addBox(-7.5F, -2.6F, -14.0F, 2.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_blade2_r = root.addOrReplaceChild("blade2_r", CubeListBuilder.create()
                .texOffs(436, 48).addBox(-6.0F, -1.6F, -14.0F, 12.0F, 3.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade2_r.addOrReplaceChild("btr22", CubeListBuilder.create()
                .texOffs(220, 90).addBox(-0.8F, -0.9F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(5.04F, 0.0F, -2.8F, 0.0F, -1.152F, 0.0F));
        p_blade2_r.addOrReplaceChild("btr25", CubeListBuilder.create()
                .texOffs(402, 90).addBox(-0.704F, -0.792F, -4.4F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(5.04F, 0.0F, -7.0F, 0.0F, -1.152F, 0.0F));
        p_blade2_r.addOrReplaceChild("btr28", CubeListBuilder.create()
                .texOffs(414, 90).addBox(-0.64F, -0.72F, -4.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(5.04F, 0.0F, -11.2F, 0.0F, -1.152F, 0.0F));
        root.addOrReplaceChild("edge2_r", CubeListBuilder.create()
                .texOffs(30, 73).addBox(-6.0F, -2.4F, -13.0F, 2.0F, 4.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_blade3_r = root.addOrReplaceChild("blade3_r", CubeListBuilder.create()
                .texOffs(170, 73).addBox(-4.0F, -1.4F, -11.0F, 8.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_blade3_r.addOrReplaceChild("btr33", CubeListBuilder.create()
                .texOffs(452, 90).addBox(-0.576F, -0.648F, -3.6F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(3.36F, 0.0F, -3.3F, 0.0F, -1.152F, 0.0F));
        p_blade3_r.addOrReplaceChild("btr37", CubeListBuilder.create()
                .texOffs(486, 90).addBox(-0.48F, -0.54F, -3.0F, 0.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(3.36F, 0.0F, -7.7F, 0.0F, -1.152F, 0.0F));
        root.addOrReplaceChild("edge3_r", CubeListBuilder.create()
                .texOffs(234, 73).addBox(-4.0F, -2.2F, -10.0F, 2.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_point_r = root.addOrReplaceChild("point_r", CubeListBuilder.create()
                .texOffs(24, 90).addBox(-2.7F, -1.0F, -6.0F, 5.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_point_r.addOrReplaceChild("pt_r", CubeListBuilder.create()
                .texOffs(86, 90).addBox(-1.6F, -0.6F, -6.6F, 3.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.5F, 0.0F, -0.2443F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(306, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("ch_a", CubeListBuilder.create()
                .texOffs(362, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.3491F, 0.0F));
        return LayerDefinition.create(mesh, 512, 128);
    }
}
