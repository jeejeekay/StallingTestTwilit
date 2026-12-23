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
                .texOffs(138, 64).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 26.0F)
                .texOffs(36, 104).addBox(-10.0F, -2.0F, -16.0F, 20.0F, 4.0F, 4.0F, new CubeDeformation(0.06F))
                .texOffs(108, 104).addBox(-6.0F, -2.0F, 8.0F, 12.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("harpoon", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 34.0F)
                .texOffs(84, 104).addBox(-3.0F, -1.0F, -20.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(174, 36).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 7.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("bubble", CubeListBuilder.create()
                .texOffs(192, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mote", CubeListBuilder.create()
                .texOffs(178, 64).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("slab", CubeListBuilder.create()
                .texOffs(110, 36).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 10.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("acid", CubeListBuilder.create()
                .texOffs(210, 64).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("filing", CubeListBuilder.create()
                .texOffs(56, 36).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("clinker", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("egg", CubeListBuilder.create()
                .texOffs(132, 0).addBox(-7.0F, -6.0F, -16.0F, 14.0F, 12.0F, 16.0F)
                .texOffs(226, 88).addBox(-5.0F, -4.0F, -18.0F, 10.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("vent", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-12.0F, -12.0F, -4.0F, 24.0F, 24.0F, 4.0F)
                .texOffs(0, 88).addBox(-7.0F, -7.0F, -6.0F, 14.0F, 14.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("vent_lid", CubeListBuilder.create()
                .texOffs(96, 64).addBox(-9.0F, -9.0F, -2.0F, 18.0F, 18.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet", CubeListBuilder.create()
                .texOffs(102, 88).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 5.0F, 8.0F)
                .texOffs(0, 104).addBox(-8.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F))
                .texOffs(18, 104).addBox(4.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet_limb", CubeListBuilder.create()
                .texOffs(242, 64).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling", CubeListBuilder.create()
                .texOffs(226, 36).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 10.0F)
                .texOffs(160, 104).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling_limb", CubeListBuilder.create()
                .texOffs(190, 88).addBox(-4.0F, -0.5F, -9.0F, 9.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling", CubeListBuilder.create()
                .texOffs(32, 88).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 8.0F)
                .texOffs(248, 0).addBox(-4.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F)
                .texOffs(152, 104).addBox(1.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling_limb", CubeListBuilder.create()
                .texOffs(60, 88).addBox(-4.0F, -0.5F, -12.0F, 9.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt", CubeListBuilder.create()
                .texOffs(48, 64).addBox(-3.0F, -5.0F, -10.0F, 6.0F, 4.0F, 18.0F)
                .texOffs(138, 88).addBox(-1.0F, -6.0F, -6.0F, 2.0F, 1.0F, 12.0F)
                .texOffs(166, 88).addBox(-1.5F, -4.0F, 8.0F, 3.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_limb", CubeListBuilder.create()
                .texOffs(138, 104).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
