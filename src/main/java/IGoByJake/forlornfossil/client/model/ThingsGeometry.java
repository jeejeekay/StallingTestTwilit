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
                .texOffs(202, 70).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 26.0F)
                .texOffs(0, 126).addBox(-10.0F, -2.0F, -16.0F, 20.0F, 4.0F, 4.0F, new CubeDeformation(0.06F))
                .texOffs(72, 126).addBox(-6.0F, -2.0F, 8.0F, 12.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("harpoon", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 34.0F)
                .texOffs(48, 126).addBox(-3.0F, -1.0F, -20.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(54, 70).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 7.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_froth = root.addOrReplaceChild("froth", CubeListBuilder.create()
                .texOffs(106, 70).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_froth.addOrReplaceChild("fr_a", CubeListBuilder.create()
                .texOffs(154, 70).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(162, 97).addBox(2.0F, -9.0F, 0.0F, 7.0F, 7.0F, 7.0F)
                .texOffs(190, 97).addBox(-9.0F, 1.0F, -3.0F, 7.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6632F, 0.4189F, 0.3491F));
        PartDefinition p_reef = root.addOrReplaceChild("reef", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.0F, -9.0F, -11.0F, 22.0F, 18.0F, 22.0F)
                .texOffs(90, 97).addBox(-6.0F, -13.0F, -6.0F, 9.0F, 5.0F, 9.0F)
                .texOffs(64, 97).addBox(7.0F, -3.0F, -13.0F, 6.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_reef.addOrReplaceChild("rf_a", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-10.0F, -10.0F, -10.0F, 20.0F, 20.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.6981F, 0.2094F));
        root.addOrReplaceChild("mote", CubeListBuilder.create()
                .texOffs(0, 97).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_earth = root.addOrReplaceChild("earth", CubeListBuilder.create()
                .texOffs(60, 40).addBox(-8.0F, -6.0F, -8.0F, 16.0F, 12.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_earth.addOrReplaceChild("er_turn", CubeListBuilder.create()
                .texOffs(184, 40).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F)
                .texOffs(36, 113).addBox(4.0F, -9.0F, -4.0F, 6.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(1.0F, -1.0F, 1.0F, 0.4189F, 0.6632F, 0.2793F));
        root.addOrReplaceChild("acid", CubeListBuilder.create()
                .texOffs(32, 97).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("filing", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("egg", CubeListBuilder.create()
                .texOffs(124, 40).addBox(-7.0F, -6.0F, -16.0F, 14.0F, 12.0F, 16.0F)
                .texOffs(86, 113).addBox(-5.0F, -4.0F, -18.0F, 10.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet", CubeListBuilder.create()
                .texOffs(0, 113).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 5.0F, 8.0F)
                .texOffs(176, 126).addBox(-3.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(184, 126).addBox(1.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(220, 113).addBox(-8.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F))
                .texOffs(238, 113).addBox(4.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet_limb", CubeListBuilder.create()
                .texOffs(240, 40).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt", CubeListBuilder.create()
                .texOffs(126, 97).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 4.0F, 10.0F)
                .texOffs(164, 113).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 1.0F, 8.0F)
                .texOffs(62, 113).addBox(-1.0F, -6.6F, -4.0F, 2.0F, 1.0F, 10.0F)
                .texOffs(192, 113).addBox(-3.0F, -1.4F, -3.0F, 6.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_newt_head = root.addOrReplaceChild("newt_head", CubeListBuilder.create()
                .texOffs(218, 97).addBox(-5.0F, -4.0F, -8.0F, 10.0F, 4.0F, 9.0F)
                .texOffs(102, 126).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 1.0F, 6.0F)
                .texOffs(60, 134).addBox(-4.0F, -0.2F, -7.6F, 8.0F, 1.0F, 1.0F)
                .texOffs(156, 126).addBox(4.2F, -6.0F, -5.0F, 2.0F, 3.0F, 3.0F)
                .texOffs(192, 126).addBox(4.6F, -6.6F, -5.4F, 1.0F, 2.0F, 2.0F)
                .texOffs(166, 126).addBox(-6.2F, -6.0F, -5.0F, 2.0F, 3.0F, 3.0F)
                .texOffs(198, 126).addBox(-5.6F, -6.6F, -5.4F, 1.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_newt_head.addOrReplaceChild("ng_l0", CubeListBuilder.create()
                .texOffs(204, 126).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -3.0F, 0.0F, 0.0F, -0.4887F, -0.5934F));
        p_newt_head.addOrReplaceChild("ng_l1", CubeListBuilder.create()
                .texOffs(220, 126).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -2.0F, 0.0F, 0.0F, -0.4887F, -0.06981F));
        p_newt_head.addOrReplaceChild("ng_l2", CubeListBuilder.create()
                .texOffs(236, 126).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -1.0F, 0.0F, 0.0F, -0.4887F, 0.4538F));
        p_newt_head.addOrReplaceChild("ng_r0", CubeListBuilder.create()
                .texOffs(0, 134).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -3.0F, 0.0F, 0.0F, 0.4887F, 0.5934F));
        p_newt_head.addOrReplaceChild("ng_r1", CubeListBuilder.create()
                .texOffs(16, 134).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -2.0F, 0.0F, 0.0F, 0.4887F, 0.06981F));
        p_newt_head.addOrReplaceChild("ng_r2", CubeListBuilder.create()
                .texOffs(32, 134).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -1.0F, 0.0F, 0.0F, 0.4887F, -0.4538F));
        root.addOrReplaceChild("newt_jaw", CubeListBuilder.create()
                .texOffs(130, 113).addBox(-4.4F, 0.0F, -7.4F, 9.0F, 1.0F, 8.0F)
                .texOffs(130, 126).addBox(-3.4F, -0.6F, -6.6F, 7.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_tail", CubeListBuilder.create()
                .texOffs(110, 113).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F)
                .texOffs(240, 0).addBox(-0.5F, -4.0F, -5.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_limb", CubeListBuilder.create()
                .texOffs(242, 70).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 5.0F)
                .texOffs(48, 134).addBox(-2.0F, -1.5F, -5.4F, 4.0F, 1.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
