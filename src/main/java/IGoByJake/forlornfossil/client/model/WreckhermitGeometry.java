package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class WreckhermitGeometry {
    private WreckhermitGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("carapace", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-18.0F, -8.0F, -20.0F, 36.0F, 13.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("coil", CubeListBuilder.create()
                .texOffs(118, 117).addBox(-8.0F, -8.0F, -12.0F, 16.0F, 16.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("coil_tip", CubeListBuilder.create()
                .texOffs(112, 149).addBox(-5.0F, -5.0F, -12.0F, 10.0F, 10.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("face", CubeListBuilder.create()
                .texOffs(0, 177).addBox(-8.0F, -5.0F, -7.0F, 16.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stalk", CubeListBuilder.create()
                .texOffs(132, 177).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 13.0F)
                .texOffs(192, 177).addBox(-3.0F, -3.0F, -17.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(200, 47).addBox(-0.5F, -0.5F, -26.0F, 1.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("palp", CubeListBuilder.create()
                .texOffs(226, 0).addBox(-1.5F, -1.5F, -10.0F, 3.0F, 3.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("femur", CubeListBuilder.create()
                .texOffs(130, 47).addBox(-3.0F, -3.0F, -28.0F, 6.0F, 6.0F, 29.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tibia", CubeListBuilder.create()
                .texOffs(0, 149).addBox(-2.5F, -2.5F, -22.0F, 5.0F, 5.0F, 23.0F)
                .texOffs(164, 177).addBox(-1.5F, -1.5F, -32.0F, 3.0F, 3.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-4.0F, -4.0F, -25.0F, 8.0F, 8.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wrist", CubeListBuilder.create()
                .texOffs(136, 83).addBox(-4.5F, -4.5F, -23.0F, 9.0F, 9.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("claw_l", CubeListBuilder.create()
                .texOffs(140, 0).addBox(-11.0F, -9.0F, -17.0F, 22.0F, 18.0F, 21.0F)
                .texOffs(68, 47).addBox(1.0F, -7.0F, -38.0F, 9.0F, 14.0F, 22.0F)
                .texOffs(202, 83).addBox(0.0F, -4.0F, -34.0F, 2.0F, 8.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("finger_l", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-5.0F, -5.0F, -24.0F, 8.0F, 10.0F, 26.0F)
                .texOffs(158, 149).addBox(2.0F, -3.0F, -21.0F, 2.0F, 6.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("claw_r", CubeListBuilder.create()
                .texOffs(176, 117).addBox(-6.0F, -5.0F, -14.0F, 12.0F, 11.0F, 17.0F)
                .texOffs(60, 117).addBox(-7.0F, -4.0F, -36.0F, 6.0F, 8.0F, 23.0F)
                .texOffs(196, 149).addBox(-2.0F, -2.0F, -33.0F, 2.0F, 4.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("finger_r", CubeListBuilder.create()
                .texOffs(0, 117).addBox(-2.0F, -4.0F, -23.0F, 5.0F, 7.0F, 25.0F)
                .texOffs(52, 177).addBox(-3.0F, -2.0F, -20.0F, 2.0F, 4.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("link", CubeListBuilder.create()
                .texOffs(234, 117).addBox(-1.5F, -0.5F, -7.0F, 3.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(68, 83).addBox(-2.0F, -2.0F, -16.0F, 4.0F, 4.0F, 30.0F)
                .texOffs(0, 197).addBox(-11.0F, -2.0F, -18.0F, 22.0F, 4.0F, 5.0F, new CubeDeformation(0.06F))
                .texOffs(54, 197).addBox(-9.0F, -2.0F, 8.0F, 18.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(56, 149).addBox(-4.0F, -4.0F, -14.0F, 8.0F, 8.0F, 20.0F)
                .texOffs(88, 177).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 6.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
