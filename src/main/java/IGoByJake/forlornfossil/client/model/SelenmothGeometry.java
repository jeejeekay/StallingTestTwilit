package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class SelenmothGeometry {
    private SelenmothGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("thorax", CubeListBuilder.create()
                .texOffs(304, 0).addBox(-10.0F, -9.0F, -13.0F, 20.0F, 18.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ruff", CubeListBuilder.create()
                .texOffs(334, 83).addBox(-12.0F, -11.0F, -5.0F, 24.0F, 22.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(426, 118).addBox(-6.0F, -5.0F, -7.0F, 12.0F, 11.0F, 12.0F)
                .texOffs(470, 83).addBox(3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 7.0F)
                .texOffs(474, 118).addBox(-9.0F, -4.0F, -8.0F, 6.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("antenna_l", CubeListBuilder.create()
                .texOffs(396, 83).addBox(-5.0F, 0.0F, -28.0F, 11.0F, 1.0F, 26.0F)
                .texOffs(214, 83).addBox(-0.5F, -0.5F, -28.0F, 1.0F, 1.0F, 29.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("antenna_r", CubeListBuilder.create()
                .texOffs(248, 118).addBox(-5.0F, 0.0F, -28.0F, 11.0F, 1.0F, 26.0F)
                .texOffs(274, 83).addBox(-0.5F, -0.5F, -28.0F, 1.0F, 1.0F, 29.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(380, 45).addBox(-8.0F, -8.0F, -17.0F, 16.0F, 16.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ring", CubeListBuilder.create()
                .texOffs(322, 118).addBox(-9.0F, -9.0F, -9.0F, 18.0F, 18.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ring_tip", CubeListBuilder.create()
                .texOffs(376, 118).addBox(-6.0F, -6.0F, -13.0F, 12.0F, 12.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(472, 0).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tarsus", CubeListBuilder.create()
                .texOffs(456, 145).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_arm_l", CubeListBuilder.create()
                .texOffs(448, 45).addBox(-2.0F, -2.0F, -26.0F, 4.0F, 4.0F, 27.0F)
                .texOffs(0, 118).addBox(0.0F, 0.0F, -26.0F, 36.0F, 1.0F, 26.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_mid_l", CubeListBuilder.create()
                .texOffs(396, 0).addBox(-1.5F, -1.5F, -34.0F, 3.0F, 3.0F, 35.0F)
                .texOffs(228, 45).addBox(0.0F, 0.0F, -34.0F, 42.0F, 1.0F, 34.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_tip_l", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-1.0F, -1.0F, -35.0F, 2.0F, 2.0F, 36.0F)
                .texOffs(112, 145).addBox(0.0F, 0.0F, -16.0F, 34.0F, 1.0F, 16.0F, new CubeDeformation(0.06F))
                .texOffs(312, 145).addBox(0.0F, 0.0F, -32.0F, 20.0F, 1.0F, 16.0F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hind_l", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12.0F, 0.0F, -44.0F, 32.0F, 1.0F, 44.0F)
                .texOffs(0, 145).addBox(-2.0F, 0.0F, -62.0F, 10.0F, 1.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_arm_r", CubeListBuilder.create()
                .texOffs(152, 83).addBox(-2.0F, -2.0F, -26.0F, 4.0F, 4.0F, 27.0F)
                .texOffs(124, 118).addBox(-36.0F, 0.0F, -26.0F, 36.0F, 1.0F, 26.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_mid_r", CubeListBuilder.create()
                .texOffs(76, 45).addBox(-1.5F, -1.5F, -34.0F, 3.0F, 3.0F, 35.0F)
                .texOffs(0, 83).addBox(-42.0F, 0.0F, -34.0F, 42.0F, 1.0F, 34.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_tip_r", CubeListBuilder.create()
                .texOffs(152, 45).addBox(-1.0F, -1.0F, -35.0F, 2.0F, 2.0F, 36.0F)
                .texOffs(212, 145).addBox(-34.0F, 0.0F, -16.0F, 34.0F, 1.0F, 16.0F, new CubeDeformation(0.06F))
                .texOffs(384, 145).addBox(-20.0F, 0.0F, -32.0F, 20.0F, 1.0F, 16.0F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hind_r", CubeListBuilder.create()
                .texOffs(152, 0).addBox(-20.0F, 0.0F, -44.0F, 32.0F, 1.0F, 44.0F)
                .texOffs(56, 145).addBox(-8.0F, 0.0F, -62.0F, 10.0F, 1.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
