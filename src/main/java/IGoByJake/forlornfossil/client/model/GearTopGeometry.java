package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class GearTopGeometry {
    private GearTopGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_top = root.addOrReplaceChild("top", CubeListBuilder.create()
                .texOffs(220, 0).addBox(-3.0F, 1.5F, -3.0F, 6.0F, 2.0F, 6.0F)
                .texOffs(244, 0).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 1.0F, 3.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        p_top.addOrReplaceChild("tooth0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_top.addOrReplaceChild("tooth1", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, 0.0F));
        p_top.addOrReplaceChild("tooth2", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, 0.0F));
        p_top.addOrReplaceChild("tooth3", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.346F, 0.0F));
        p_top.addOrReplaceChild("tooth4", CubeListBuilder.create()
                .texOffs(176, 0).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.795F, 0.0F));
        p_top.addOrReplaceChild("tooth5", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.244F, 0.0F));
        p_top.addOrReplaceChild("tooth6", CubeListBuilder.create()
                .texOffs(44, 23).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.693F, 0.0F));
        p_top.addOrReplaceChild("ring0", CubeListBuilder.create()
                .texOffs(88, 23).addBox(-3.5F, -2.0F, -8.5F, 7.0F, 4.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_top.addOrReplaceChild("ring1", CubeListBuilder.create()
                .texOffs(136, 23).addBox(-3.5F, -2.0F, -8.5F, 7.0F, 4.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        p_top.addOrReplaceChild("ring2", CubeListBuilder.create()
                .texOffs(184, 23).addBox(-3.5F, -2.0F, -8.5F, 7.0F, 4.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_top.addOrReplaceChild("ring3", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-3.5F, -2.0F, -8.5F, 7.0F, 4.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.178F, 0.0F));
        p_top.addOrReplaceChild("deck0", CubeListBuilder.create()
                .texOffs(48, 46).addBox(-6.0F, -3.0F, -6.0F, 12.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_top.addOrReplaceChild("deck1", CubeListBuilder.create()
                .texOffs(96, 46).addBox(-6.0F, -3.0F, -6.0F, 12.0F, 2.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_top.addOrReplaceChild("cap", CubeListBuilder.create()
                .texOffs(232, 23).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
