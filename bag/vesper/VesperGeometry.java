package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class VesperGeometry {
    private VesperGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(376, 0).addBox(-10.0F, -10.0F, -13.0F, 20.0F, 20.0F, 24.0F)
                .texOffs(354, 150).addBox(-5.0F, 7.0F, -14.0F, 10.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(0, 90).addBox(-7.0F, -7.0F, -20.0F, 14.0F, 14.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(464, 0).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 125).addBox(-6.0F, -6.0F, -8.0F, 12.0F, 11.0F, 14.0F)
                .texOffs(278, 150).addBox(-4.0F, -2.0F, -13.0F, 8.0F, 6.0F, 6.0F)
                .texOffs(490, 90).addBox(-3.0F, -9.0F, -13.0F, 6.0F, 8.0F, 1.0F, new CubeDeformation(0.06F))
                .texOffs(506, 0).addBox(1.6F, 4.0F, -13.0F, 1.0F, 5.0F, 1.0F)
                .texOffs(504, 90).addBox(-2.6F, 4.0F, -13.0F, 1.0F, 5.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(174, 150).addBox(-3.5F, -1.0F, -11.0F, 7.0F, 3.0F, 13.0F)
                .texOffs(386, 150).addBox(-2.5F, -1.5F, -10.0F, 5.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(276, 125).addBox(-6.0F, -1.0F, -20.0F, 12.0F, 2.0F, 21.0F)
                .texOffs(74, 150).addBox(-4.0F, -2.0F, -18.0F, 8.0F, 1.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(328, 49).addBox(-3.0F, -3.0F, -28.0F, 6.0F, 6.0F, 30.0F)
                .texOffs(270, 90).addBox(0.0F, 0.0F, -27.0F, 28.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(196, 0).addBox(-2.0F, -2.0F, -40.0F, 4.0F, 4.0F, 41.0F)
                .texOffs(0, 49).addBox(0.0F, 0.0F, -40.0F, 42.0F, 1.0F, 40.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -46.0F, 2.0F, 2.0F, 47.0F)
                .texOffs(52, 125).addBox(0.0F, 0.0F, -22.0F, 34.0F, 1.0F, 22.0F, new CubeDeformation(0.06F))
                .texOffs(408, 125).addBox(0.0F, 0.0F, -42.0F, 17.0F, 1.0F, 20.0F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("web_l", CubeListBuilder.create()
                .texOffs(70, 90).addBox(-9.0F, 0.0F, -31.0F, 18.0F, 1.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(342, 125).addBox(-6.0F, -1.0F, -20.0F, 12.0F, 2.0F, 21.0F)
                .texOffs(124, 150).addBox(-4.0F, -2.0F, -18.0F, 8.0F, 1.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(400, 49).addBox(-3.0F, -3.0F, -28.0F, 6.0F, 6.0F, 30.0F)
                .texOffs(380, 90).addBox(-28.0F, 0.0F, -27.0F, 28.0F, 1.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(286, 0).addBox(-2.0F, -2.0F, -40.0F, 4.0F, 4.0F, 41.0F)
                .texOffs(164, 49).addBox(-42.0F, 0.0F, -40.0F, 42.0F, 1.0F, 40.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.0F, -1.0F, -46.0F, 2.0F, 2.0F, 47.0F)
                .texOffs(164, 125).addBox(-34.0F, 0.0F, -22.0F, 34.0F, 1.0F, 22.0F, new CubeDeformation(0.06F))
                .texOffs(0, 150).addBox(-17.0F, 0.0F, -42.0F, 17.0F, 1.0F, 20.0F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("web_r", CubeListBuilder.create()
                .texOffs(170, 90).addBox(-9.0F, 0.0F, -31.0F, 18.0F, 1.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(482, 125).addBox(-2.0F, -2.0F, -10.0F, 4.0F, 4.0F, 11.0F)
                .texOffs(306, 150).addBox(-7.0F, 0.0F, -10.0F, 14.0F, 1.0F, 10.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(214, 150).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(472, 49).addBox(-2.5F, -2.5F, -13.0F, 5.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(246, 150).addBox(-3.0F, -1.5F, -8.0F, 6.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
