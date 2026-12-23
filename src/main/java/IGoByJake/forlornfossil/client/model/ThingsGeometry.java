package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class ThingsGeometry {
    private ThingsGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("cannonball", CubeListBuilder.create()
                .texOffs(196, 70).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 26.0F)
                .texOffs(190, 111).addBox(-10.0F, -2.0F, -16.0F, 20.0F, 4.0F, 4.0F, new CubeDeformation(0.06F))
                .texOffs(24, 124).addBox(-6.0F, -2.0F, 8.0F, 12.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("harpoon", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 34.0F)
                .texOffs(0, 124).addBox(-3.0F, -1.0F, -20.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 7.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_froth = root.addOrReplaceChild("froth", CubeListBuilder.create()
                .texOffs(52, 70).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_froth.addOrReplaceChild("fr_a", CubeListBuilder.create()
                .texOffs(100, 70).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(126, 95).addBox(2.0F, -9.0F, 0.0F, 7.0F, 7.0F, 7.0F)
                .texOffs(154, 95).addBox(-9.0F, 1.0F, -3.0F, 7.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6632F, 0.4189F, 0.3491F));
        PartDefinition p_reef = root.addOrReplaceChild("reef", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.0F, -9.0F, -11.0F, 22.0F, 18.0F, 22.0F)
                .texOffs(90, 95).addBox(-6.0F, -13.0F, -6.0F, 9.0F, 5.0F, 9.0F)
                .texOffs(64, 95).addBox(7.0F, -3.0F, -13.0F, 6.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_reef.addOrReplaceChild("rf_a", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-10.0F, -10.0F, -10.0F, 20.0F, 20.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.6981F, 0.2094F));
        root.addOrReplaceChild("mote", CubeListBuilder.create()
                .texOffs(0, 95).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("slab", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 10.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("acid", CubeListBuilder.create()
                .texOffs(32, 95).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("filing", CubeListBuilder.create()
                .texOffs(120, 40).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("egg", CubeListBuilder.create()
                .texOffs(60, 40).addBox(-7.0F, -6.0F, -16.0F, 14.0F, 12.0F, 16.0F)
                .texOffs(166, 111).addBox(-5.0F, -4.0F, -18.0F, 10.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet", CubeListBuilder.create()
                .texOffs(42, 111).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 5.0F, 8.0F)
                .texOffs(66, 124).addBox(-3.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(74, 124).addBox(1.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(238, 40).addBox(-8.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F))
                .texOffs(236, 70).addBox(4.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet_limb", CubeListBuilder.create()
                .texOffs(240, 0).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling", CubeListBuilder.create()
                .texOffs(182, 95).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 10.0F)
                .texOffs(54, 124).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling_limb", CubeListBuilder.create()
                .texOffs(130, 111).addBox(-4.0F, -0.5F, -9.0F, 9.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling", CubeListBuilder.create()
                .texOffs(210, 95).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 8.0F)
                .texOffs(238, 111).addBox(-4.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F)
                .texOffs(246, 111).addBox(1.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling_limb", CubeListBuilder.create()
                .texOffs(0, 111).addBox(-4.0F, -0.5F, -12.0F, 9.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt", CubeListBuilder.create()
                .texOffs(148, 70).addBox(-3.0F, -5.0F, -10.0F, 6.0F, 4.0F, 18.0F)
                .texOffs(78, 111).addBox(-1.0F, -6.0F, -6.0F, 2.0F, 1.0F, 12.0F)
                .texOffs(106, 111).addBox(-1.5F, -4.0F, 8.0F, 3.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_limb", CubeListBuilder.create()
                .texOffs(238, 95).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
