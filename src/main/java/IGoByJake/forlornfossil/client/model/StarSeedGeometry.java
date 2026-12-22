package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class StarSeedGeometry {
    private StarSeedGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_seed = root.addOrReplaceChild("seed", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
        p_seed.addOrReplaceChild("sd_turn", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.7854F, 0.0F));
        PartDefinition p_point0 = p_seed.addOrReplaceChild("point0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_point0.addOrReplaceChild("point0_p", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(32, 32).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_point1 = p_seed.addOrReplaceChild("point1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.257F));
        p_point1.addOrReplaceChild("point1_p", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(40, 32).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_point2 = p_seed.addOrReplaceChild("point2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.513F));
        p_point2.addOrReplaceChild("point2_p", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(48, 32).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_point3 = p_seed.addOrReplaceChild("point3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.77F));
        p_point3.addOrReplaceChild("point3_p", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(56, 32).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_point4 = p_seed.addOrReplaceChild("point4", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.027F));
        p_point4.addOrReplaceChild("point4_p", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(0, 44).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_pole0 = p_seed.addOrReplaceChild("pole0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_pole0.addOrReplaceChild("pole0_p", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(8, 44).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_pole1 = p_seed.addOrReplaceChild("pole1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.571F, 0.0F, 0.0F));
        p_pole1.addOrReplaceChild("pole1_p", CubeListBuilder.create()
                .texOffs(16, 32).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(16, 44).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
