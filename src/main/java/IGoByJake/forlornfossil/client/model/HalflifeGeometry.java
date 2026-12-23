package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class HalflifeGeometry {
    private HalflifeGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, -7.0F, -12.0F, 20.0F, 13.0F, 25.0F)
                .texOffs(170, 38).addBox(-3.0F, -8.0F, -11.0F, 6.0F, 1.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-9.0F, -6.5F, -13.0F, 18.0F, 12.0F, 25.0F)
                .texOffs(0, 67).addBox(-3.0F, -7.5F, -12.0F, 6.0F, 1.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(116, 67).addBox(-9.5F, -6.8F, -5.0F, 19.0F, 12.0F, 10.0F)
                .texOffs(220, 111).addBox(-3.0F, -7.8F, -5.0F, 6.0F, 1.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(58, 67).addBox(-8.0F, -5.5F, -11.0F, 16.0F, 10.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-11.0F, -5.0F, -15.0F, 22.0F, 7.0F, 22.0F)
                .texOffs(234, 91).addBox(5.0F, -8.0F, -9.0F, 5.0F, 4.0F, 6.0F)
                .texOffs(74, 129).addBox(-10.0F, -8.0F, -9.0F, 5.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(88, 38).addBox(-10.0F, -1.0F, -19.0F, 20.0F, 4.0F, 21.0F)
                .texOffs(36, 111).addBox(-8.0F, -2.0F, -17.0F, 16.0F, 1.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("frond", CubeListBuilder.create()
                .texOffs(0, 111).addBox(-1.0F, -1.0F, -15.0F, 2.0F, 2.0F, 16.0F)
                .texOffs(152, 111).addBox(-4.0F, 0.0F, -19.0F, 8.0F, 1.0F, 14.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("gland", CubeListBuilder.create()
                .texOffs(196, 111).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(40, 91).addBox(-1.5F, -1.0F, -16.0F, 3.0F, 2.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tongue_tip", CubeListBuilder.create()
                .texOffs(80, 91).addBox(-1.5F, -1.0F, -16.0F, 3.0F, 2.0F, 17.0F)
                .texOffs(0, 129).addBox(-3.5F, -2.0F, -19.0F, 7.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 91).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(120, 91).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(174, 67).addBox(-3.5F, -3.5F, -14.0F, 7.0F, 7.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(158, 91).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(26, 129).addBox(-3.0F, -3.5F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(96, 129).addBox(-5.0F, -1.0F, -10.0F, 10.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(50, 129).addBox(-3.0F, -3.5F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(132, 129).addBox(-5.0F, -1.0F, -10.0F, 10.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(196, 91).addBox(-4.5F, -5.0F, -9.0F, 9.0F, 9.0F, 10.0F)
                .texOffs(228, 38).addBox(-1.0F, -10.0F, -9.0F, 2.0F, 5.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(212, 0).addBox(-3.0F, -5.0F, -14.0F, 6.0F, 9.0F, 15.0F)
                .texOffs(176, 0).addBox(-1.0F, -9.0F, -17.0F, 2.0F, 15.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(218, 67).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 12.0F, 8.0F)
                .texOffs(100, 111).addBox(-7.0F, 4.0F, -6.0F, 14.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
