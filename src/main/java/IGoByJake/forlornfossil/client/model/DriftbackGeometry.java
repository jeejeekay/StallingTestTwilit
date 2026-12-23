package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class DriftbackGeometry {
    private DriftbackGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(240, 143).addBox(-11.0F, -10.0F, -13.0F, 22.0F, 17.0F, 27.0F)
                .texOffs(446, 143).addBox(-9.0F, -8.0F, -25.0F, 18.0F, 13.0F, 13.0F)
                .texOffs(478, 190).addBox(-5.0F, -7.0F, -29.0F, 10.0F, 14.0F, 5.0F)
                .texOffs(234, 232).addBox(3.0F, -13.0F, -17.0F, 10.0F, 5.0F, 16.0F)
                .texOffs(426, 232).addBox(9.6F, -7.0F, -11.0F, 2.0F, 5.0F, 6.0F)
                .texOffs(286, 232).addBox(-13.0F, -13.0F, -17.0F, 10.0F, 5.0F, 16.0F)
                .texOffs(442, 232).addBox(-11.6F, -7.0F, -11.0F, 2.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(236, 190).addBox(-9.0F, -1.0F, -25.0F, 18.0F, 6.0F, 32.0F)
                .texOffs(0, 232).addBox(-7.0F, -2.4F, -24.0F, 14.0F, 2.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("lure", CubeListBuilder.create()
                .texOffs(402, 232).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(336, 190).addBox(-9.0F, -9.0F, -15.0F, 18.0F, 18.0F, 17.0F)
                .texOffs(370, 232).addBox(-4.0F, -13.0F, -11.0F, 8.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("flipper_arm", CubeListBuilder.create()
                .texOffs(200, 83).addBox(-8.0F, -8.0F, -40.0F, 16.0F, 16.0F, 43.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("flipper_l", CubeListBuilder.create()
                .texOffs(0, 143).addBox(-7.0F, -3.5F, -38.0F, 20.0F, 7.0F, 40.0F)
                .texOffs(338, 143).addBox(-6.0F, -2.0F, -74.0F, 16.0F, 4.0F, 38.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("flipper_r", CubeListBuilder.create()
                .texOffs(120, 143).addBox(-13.0F, -3.5F, -38.0F, 20.0F, 7.0F, 40.0F)
                .texOffs(0, 190).addBox(-10.0F, -2.0F, -74.0F, 16.0F, 4.0F, 38.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(456, 0).addBox(-6.0F, -6.0F, -13.0F, 12.0F, 12.0F, 15.0F)
                .texOffs(490, 83).addBox(-1.5F, -14.0F, -9.0F, 3.0F, 9.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(76, 232).addBox(-5.0F, -4.0F, -16.0F, 10.0F, 8.0F, 18.0F)
                .texOffs(132, 232).addBox(-8.0F, -7.0F, -26.0F, 16.0F, 14.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("scute", CubeListBuilder.create()
                .texOffs(256, 0).addBox(-24.0F, -4.0F, -46.0F, 48.0F, 8.0F, 52.0F)
                .texOffs(108, 190).addBox(-15.0F, -9.0F, -34.0F, 30.0F, 6.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("scute_horn", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-24.0F, -4.0F, -46.0F, 48.0F, 8.0F, 52.0F)
                .texOffs(406, 190).addBox(-9.0F, -18.0F, -30.0F, 18.0F, 15.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hump", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-30.0F, -13.0F, -34.0F, 60.0F, 15.0F, 68.0F)
                .texOffs(318, 83).addBox(-20.0F, -20.0F, -23.0F, 40.0F, 8.0F, 46.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(188, 232).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 18.0F, 5.0F)
                .texOffs(338, 232).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 4.0F)
                .texOffs(458, 232).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
