package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class KilnbackGeometry {
    private KilnbackGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(270, 100).addBox(-15.0F, -4.0F, -8.0F, 30.0F, 8.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("foot_tip", CubeListBuilder.create()
                .texOffs(0, 136).addBox(-11.0F, -3.0F, -8.0F, 22.0F, 7.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("scar", CubeListBuilder.create()
                .texOffs(354, 136).addBox(-9.0F, -1.0F, -7.0F, 18.0F, 2.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("nape", CubeListBuilder.create()
                .texOffs(76, 136).addBox(-7.0F, -7.0F, -8.0F, 14.0F, 13.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(210, 100).addBox(-7.0F, -5.0F, -10.0F, 14.0F, 9.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(302, 136).addBox(-6.0F, -0.6F, -13.0F, 12.0F, 4.0F, 14.0F)
                .texOffs(52, 159).addBox(-4.0F, -1.6F, -12.0F, 8.0F, 1.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stalk", CubeListBuilder.create()
                .texOffs(468, 0).addBox(-1.5F, -1.5F, -16.0F, 3.0F, 3.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(90, 159).addBox(-2.5F, -2.5F, -3.5F, 5.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(418, 136).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-17.0F, -25.0F, -25.0F, 34.0F, 50.0F, 50.0F)
                .texOffs(168, 0).addBox(-22.0F, -17.0F, -18.0F, 44.0F, 34.0F, 36.0F)
                .texOffs(328, 0).addBox(-25.0F, -9.0F, -10.0F, 50.0F, 18.0F, 20.0F)
                .texOffs(178, 136).addBox(-26.0F, -4.0F, -5.0F, 52.0F, 8.0F, 10.0F)
                .texOffs(72, 100).addBox(-14.0F, -8.0F, -29.0F, 28.0F, 26.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("spire", CubeListBuilder.create()
                .texOffs(138, 100).addBox(-9.0F, -34.0F, -5.0F, 18.0F, 12.0F, 18.0F)
                .texOffs(446, 136).addBox(-6.0F, -35.0F, -2.0F, 12.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("vent_hot", CubeListBuilder.create()
                .texOffs(362, 100).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 16.0F, 8.0F)
                .texOffs(0, 159).addBox(-5.0F, -5.0F, -5.4F, 10.0F, 10.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("vent_cold", CubeListBuilder.create()
                .texOffs(410, 100).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 16.0F, 8.0F)
                .texOffs(26, 159).addBox(-5.0F, -5.0F, -5.4F, 10.0F, 10.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-9.0F, -9.0F, -9.0F, 18.0F, 18.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(458, 100).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(122, 136).addBox(-7.0F, 2.0F, -7.0F, 14.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
