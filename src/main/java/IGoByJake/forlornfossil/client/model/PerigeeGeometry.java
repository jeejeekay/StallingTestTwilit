package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class PerigeeGeometry {
    private PerigeeGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_bus = root.addOrReplaceChild("bus", CubeListBuilder.create()
                .texOffs(188, 0).addBox(-11.0F, -10.0F, -14.0F, 22.0F, 20.0F, 26.0F)
                .texOffs(414, 47).addBox(-12.0F, -11.0F, -9.0F, 24.0F, 22.0F, 4.0F)
                .texOffs(0, 89).addBox(-12.0F, -11.0F, 3.0F, 24.0F, 22.0F, 4.0F)
                .texOffs(308, 148).addBox(-4.0F, 9.4F, -12.0F, 8.0F, 3.0F, 8.0F)
                .texOffs(166, 115).addBox(4.0F, -13.0F, -6.0F, 4.0F, 4.0F, 12.0F)
                .texOffs(198, 115).addBox(-8.0F, -13.0F, -6.0F, 4.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_bus.addOrReplaceChild("bs_r", CubeListBuilder.create()
                .texOffs(284, 0).addBox(-10.0F, -10.0F, -12.0F, 20.0F, 20.0F, 22.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_bus.addOrReplaceChild("bs_tankl", CubeListBuilder.create()
                .texOffs(56, 89).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 18.0F), PartPose.offset(10.0F, 7.0F, 2.0F));
        p_bus.addOrReplaceChild("bs_tankr", CubeListBuilder.create()
                .texOffs(108, 89).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 18.0F), PartPose.offset(-10.0F, 7.0F, 2.0F));
        PartDefinition p_truss = root.addOrReplaceChild("truss", CubeListBuilder.create()
                .texOffs(160, 89).addBox(6.0F, -7.0F, -20.0F, 2.0F, 2.0F, 21.0F)
                .texOffs(206, 89).addBox(6.0F, 5.0F, -20.0F, 2.0F, 2.0F, 21.0F)
                .texOffs(252, 89).addBox(-8.0F, -7.0F, -20.0F, 2.0F, 2.0F, 21.0F)
                .texOffs(298, 89).addBox(-8.0F, 5.0F, -20.0F, 2.0F, 2.0F, 21.0F)
                .texOffs(452, 0).addBox(-4.0F, -4.0F, -20.0F, 8.0F, 8.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ts_0 = p_truss.addOrReplaceChild("ts_0", CubeListBuilder.create()
                .texOffs(300, 159).addBox(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 0.7854F));
        p_ts_0.addOrReplaceChild("ts_b0", CubeListBuilder.create()
                .texOffs(332, 159).addBox(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        PartDefinition p_ts_1 = p_truss.addOrReplaceChild("ts_1", CubeListBuilder.create()
                .texOffs(364, 159).addBox(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 0.0F, 0.7854F));
        p_ts_1.addOrReplaceChild("ts_b1", CubeListBuilder.create()
                .texOffs(396, 159).addBox(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        PartDefinition p_ts_2 = p_truss.addOrReplaceChild("ts_2", CubeListBuilder.create()
                .texOffs(428, 159).addBox(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, 0.0F, 0.7854F));
        p_ts_2.addOrReplaceChild("ts_b2", CubeListBuilder.create()
                .texOffs(460, 159).addBox(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        root.addOrReplaceChild("engine", CubeListBuilder.create()
                .texOffs(360, 47).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 13.0F)
                .texOffs(470, 47).addBox(-9.0F, -9.0F, 6.0F, 18.0F, 18.0F, 3.0F)
                .texOffs(230, 115).addBox(-6.0F, -6.0F, 8.0F, 12.0F, 12.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("joint", CubeListBuilder.create()
                .texOffs(286, 115).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 5.0F)
                .texOffs(258, 115).addBox(-2.5F, -2.5F, -7.0F, 5.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_dish = root.addOrReplaceChild("dish", CubeListBuilder.create()
                .texOffs(432, 89).addBox(-6.0F, -6.0F, -4.0F, 12.0F, 12.0F, 9.0F)
                .texOffs(88, 115).addBox(-9.0F, -9.0F, -6.0F, 18.0F, 18.0F, 2.0F)
                .texOffs(476, 115).addBox(-1.0F, -1.0F, -15.0F, 2.0F, 2.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_ds_0 = p_dish.addOrReplaceChild("ds_0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -6.0F));
        PartDefinition p_ds_r0 = p_ds_0.addOrReplaceChild("ds_r0", CubeListBuilder.create()
                .texOffs(148, 148).addBox(-9.0F, -8.0F, -1.0F, 18.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.6632F, 0.0F, 0.0F));
        p_ds_r0.addOrReplaceChild("ds_c0", CubeListBuilder.create()
                .texOffs(406, 136).addBox(-4.0F, -9.0F, -0.8F, 8.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ds_1 = p_dish.addOrReplaceChild("ds_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 1.571F));
        PartDefinition p_ds_r1 = p_ds_1.addOrReplaceChild("ds_r1", CubeListBuilder.create()
                .texOffs(188, 148).addBox(-9.0F, -8.0F, -1.0F, 18.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.6632F, 0.0F, 0.0F));
        p_ds_r1.addOrReplaceChild("ds_c1", CubeListBuilder.create()
                .texOffs(426, 136).addBox(-4.0F, -9.0F, -0.8F, 8.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ds_2 = p_dish.addOrReplaceChild("ds_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 3.142F));
        PartDefinition p_ds_r2 = p_ds_2.addOrReplaceChild("ds_r2", CubeListBuilder.create()
                .texOffs(228, 148).addBox(-9.0F, -8.0F, -1.0F, 18.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.6632F, 0.0F, 0.0F));
        p_ds_r2.addOrReplaceChild("ds_c2", CubeListBuilder.create()
                .texOffs(446, 136).addBox(-4.0F, -9.0F, -0.8F, 8.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_ds_3 = p_dish.addOrReplaceChild("ds_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 4.712F));
        PartDefinition p_ds_r3 = p_ds_3.addOrReplaceChild("ds_r3", CubeListBuilder.create()
                .texOffs(268, 148).addBox(-9.0F, -8.0F, -1.0F, 18.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.6632F, 0.0F, 0.0F));
        p_ds_r3.addOrReplaceChild("ds_c3", CubeListBuilder.create()
                .texOffs(466, 136).addBox(-4.0F, -9.0F, -0.8F, 8.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_dish.addOrReplaceChild("ds_eye", CubeListBuilder.create()
                .texOffs(176, 159).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.7854F, 0.7854F, 0.0F));
        PartDefinition p_ds_beak = p_dish.addOrReplaceChild("ds_beak", CubeListBuilder.create()
                .texOffs(474, 89).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 15.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -6.0F, 0.8727F, 0.0F, 0.0F));
        p_ds_beak.addOrReplaceChild("ds_beak2", CubeListBuilder.create()
                .texOffs(486, 136).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.6981F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(156, 47).addBox(-3.0F, -3.0F, -24.0F, 6.0F, 6.0F, 26.0F)
                .texOffs(344, 89).addBox(-2.0F, 0.0F, -23.0F, 24.0F, 1.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(368, 0).addBox(-2.0F, -2.0F, -37.0F, 4.0F, 4.0F, 38.0F)
                .texOffs(86, 136).addBox(-3.0F, 0.0F, -12.0F, 29.0F, 1.0F, 11.0F)
                .texOffs(390, 115).addBox(-3.0F, 0.0F, -24.0F, 32.0F, 1.0F, 11.0F)
                .texOffs(166, 136).addBox(-3.0F, 0.0F, -36.0F, 29.0F, 1.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.5F, -43.0F, 3.0F, 3.0F, 44.0F)
                .texOffs(0, 148).addBox(-2.0F, 0.0F, -11.0F, 27.0F, 1.0F, 10.0F)
                .texOffs(340, 148).addBox(-2.0F, 0.0F, -21.0F, 24.0F, 1.0F, 9.0F)
                .texOffs(0, 159).addBox(-2.0F, 0.0F, -31.0F, 19.0F, 1.0F, 9.0F)
                .texOffs(472, 148).addBox(-1.0F, 0.0F, -41.0F, 11.0F, 1.0F, 9.0F)
                .texOffs(500, 115).addBox(-1.0F, -1.0F, -46.0F, 2.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(220, 47).addBox(-3.0F, -3.0F, -24.0F, 6.0F, 6.0F, 26.0F)
                .texOffs(0, 115).addBox(-22.0F, 0.0F, -23.0F, 24.0F, 1.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-2.0F, -2.0F, -37.0F, 4.0F, 4.0F, 38.0F)
                .texOffs(246, 136).addBox(-26.0F, 0.0F, -12.0F, 29.0F, 1.0F, 11.0F)
                .texOffs(0, 136).addBox(-29.0F, 0.0F, -24.0F, 32.0F, 1.0F, 11.0F)
                .texOffs(326, 136).addBox(-26.0F, 0.0F, -36.0F, 29.0F, 1.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1.5F, -1.5F, -43.0F, 3.0F, 3.0F, 44.0F)
                .texOffs(74, 148).addBox(-25.0F, 0.0F, -11.0F, 27.0F, 1.0F, 10.0F)
                .texOffs(406, 148).addBox(-22.0F, 0.0F, -21.0F, 24.0F, 1.0F, 9.0F)
                .texOffs(56, 159).addBox(-17.0F, 0.0F, -31.0F, 19.0F, 1.0F, 9.0F)
                .texOffs(112, 159).addBox(-10.0F, 0.0F, -41.0F, 11.0F, 1.0F, 9.0F)
                .texOffs(290, 159).addBox(-1.0F, -1.0F, -46.0F, 2.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("vane", CubeListBuilder.create()
                .texOffs(284, 47).addBox(-5.0F, -0.5F, -30.0F, 10.0F, 1.0F, 28.0F)
                .texOffs(84, 47).addBox(-1.0F, -1.0F, -32.0F, 2.0F, 2.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("strut", CubeListBuilder.create()
                .texOffs(128, 115).addBox(-1.5F, -1.5F, -15.0F, 3.0F, 3.0F, 16.0F)
                .texOffs(224, 159).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_clamp = root.addOrReplaceChild("clamp", CubeListBuilder.create()
                .texOffs(152, 159).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_cm_0 = p_clamp.addOrReplaceChild("cm_0", CubeListBuilder.create()
                .texOffs(312, 115).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, -2.0F, 0.4538F, 0.2793F, 0.0F));
        p_cm_0.addOrReplaceChild("cm_t0", CubeListBuilder.create()
                .texOffs(242, 159).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.8029F, 0.0F, 0.0F));
        PartDefinition p_cm_1 = p_clamp.addOrReplaceChild("cm_1", CubeListBuilder.create()
                .texOffs(338, 115).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.4538F, 0.0F, 0.0F));
        p_cm_1.addOrReplaceChild("cm_t1", CubeListBuilder.create()
                .texOffs(258, 159).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.8029F, 0.0F, 0.0F));
        PartDefinition p_cm_2 = p_clamp.addOrReplaceChild("cm_2", CubeListBuilder.create()
                .texOffs(364, 115).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(2.0F, 0.0F, -2.0F, 0.4538F, -0.2793F, 0.0F));
        p_cm_2.addOrReplaceChild("cm_t2", CubeListBuilder.create()
                .texOffs(274, 159).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.8029F, 0.0F, 0.0F));
        root.addOrReplaceChild("flake", CubeListBuilder.create()
                .texOffs(196, 159).addBox(-3.0F, -0.5F, -4.0F, 6.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
