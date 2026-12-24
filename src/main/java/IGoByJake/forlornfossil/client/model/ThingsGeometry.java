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
                .texOffs(196, 98).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 26.0F)
                .texOffs(108, 152).addBox(-10.0F, -2.0F, -16.0F, 20.0F, 4.0F, 4.0F, new CubeDeformation(0.06F))
                .texOffs(0, 161).addBox(-6.0F, -2.0F, 8.0F, 12.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("harpoon", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 34.0F)
                .texOffs(156, 152).addBox(-3.0F, -1.0F, -20.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(0, 98).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 7.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_froth = root.addOrReplaceChild("froth", CubeListBuilder.create()
                .texOffs(52, 98).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_froth.addOrReplaceChild("fr_a", CubeListBuilder.create()
                .texOffs(100, 98).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F)
                .texOffs(162, 123).addBox(2.0F, -9.0F, 0.0F, 7.0F, 7.0F, 7.0F)
                .texOffs(190, 123).addBox(-9.0F, 1.0F, -3.0F, 7.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6632F, 0.4189F, 0.3491F));
        PartDefinition p_reef = root.addOrReplaceChild("reef", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.0F, -9.0F, -11.0F, 22.0F, 18.0F, 22.0F)
                .texOffs(90, 123).addBox(-6.0F, -13.0F, -6.0F, 9.0F, 5.0F, 9.0F)
                .texOffs(64, 123).addBox(7.0F, -3.0F, -13.0F, 6.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_reef.addOrReplaceChild("rf_a", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-10.0F, -10.0F, -10.0F, 20.0F, 20.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.6981F, 0.2094F));
        root.addOrReplaceChild("mote", CubeListBuilder.create()
                .texOffs(222, 70).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_earth = root.addOrReplaceChild("earth", CubeListBuilder.create()
                .texOffs(60, 40).addBox(-8.0F, -6.0F, -8.0F, 16.0F, 12.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_earth.addOrReplaceChild("er_turn", CubeListBuilder.create()
                .texOffs(184, 40).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F)
                .texOffs(36, 139).addBox(4.0F, -9.0F, -4.0F, 6.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(1.0F, -1.0F, 1.0F, 0.4189F, 0.6632F, 0.2793F));
        root.addOrReplaceChild("acid", CubeListBuilder.create()
                .texOffs(0, 123).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_moonorb = root.addOrReplaceChild("moonorb", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_moonorb.addOrReplaceChild("mo_0", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_moonorb.addOrReplaceChild("mo_1", CubeListBuilder.create()
                .texOffs(56, 70).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.3491F, 0.0F));
        p_moonorb.addOrReplaceChild("mo_2", CubeListBuilder.create()
                .texOffs(112, 70).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3491F, 0.7854F, 0.5236F));
        PartDefinition p_slice = root.addOrReplaceChild("slice", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_slice.addOrReplaceChild("sl_0", CubeListBuilder.create()
                .texOffs(198, 161).addBox(-6.5F, -1.0F, -0.9F, 13.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-40.98F, 0.0F, 7.986F, 0.0F, 0.9076F, 0.0F));
        p_slice.addOrReplaceChild("sl_1", CubeListBuilder.create()
                .texOffs(118, 161).addBox(-6.5F, -1.0F, -1.8F, 13.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-32.72F, 0.0F, -0.4116F, 0.0F, 0.6807F, 0.0F));
        p_slice.addOrReplaceChild("sl_2", CubeListBuilder.create()
                .texOffs(180, 152).addBox(-6.5F, -1.0F, -2.7F, 13.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(-22.8F, 0.0F, -6.737F, 0.0F, 0.4538F, 0.0F));
        p_slice.addOrReplaceChild("sl_3", CubeListBuilder.create()
                .texOffs(154, 139).addBox(-6.5F, -1.0F, -3.6F, 13.0F, 2.0F, 7.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-11.7F, 0.0F, -10.67F, 0.0F, 0.2269F, 0.0F));
        p_slice.addOrReplaceChild("sl_4", CubeListBuilder.create()
                .texOffs(62, 139).addBox(-6.5F, -1.0F, -4.5F, 13.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, -12.0F));
        p_slice.addOrReplaceChild("sl_5", CubeListBuilder.create()
                .texOffs(194, 139).addBox(-6.5F, -1.0F, -3.6F, 13.0F, 2.0F, 7.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(11.7F, 0.0F, -10.67F, 0.0F, -0.2269F, 0.0F));
        p_slice.addOrReplaceChild("sl_6", CubeListBuilder.create()
                .texOffs(216, 152).addBox(-6.5F, -1.0F, -2.7F, 13.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(22.8F, 0.0F, -6.737F, 0.0F, -0.4538F, 0.0F));
        p_slice.addOrReplaceChild("sl_7", CubeListBuilder.create()
                .texOffs(150, 161).addBox(-6.5F, -1.0F, -1.8F, 13.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(32.72F, 0.0F, -0.4116F, 0.0F, -0.6807F, 0.0F));
        p_slice.addOrReplaceChild("sl_8", CubeListBuilder.create()
                .texOffs(0, 168).addBox(-6.5F, -1.0F, -0.9F, 13.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(40.98F, 0.0F, 7.986F, 0.0F, -0.9076F, 0.0F));
        PartDefinition p_crystal = root.addOrReplaceChild("crystal", CubeListBuilder.create()
                .texOffs(148, 98).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_crystal.addOrReplaceChild("ct_b", CubeListBuilder.create()
                .texOffs(32, 123).addBox(-2.0F, -2.0F, -6.0F, 5.0F, 5.0F, 11.0F), PartPose.offsetAndRotation(2.0F, 1.0F, 0.0F, 0.0F, 0.2443F, 0.3491F));
        root.addOrReplaceChild("filing", CubeListBuilder.create()
                .texOffs(168, 70).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("egg", CubeListBuilder.create()
                .texOffs(124, 40).addBox(-7.0F, -6.0F, -16.0F, 14.0F, 12.0F, 16.0F)
                .texOffs(130, 139).addBox(-5.0F, -4.0F, -18.0F, 10.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet", CubeListBuilder.create()
                .texOffs(0, 139).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 5.0F, 8.0F)
                .texOffs(182, 161).addBox(-3.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(190, 161).addBox(1.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.06F))
                .texOffs(234, 139).addBox(-8.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F))
                .texOffs(90, 152).addBox(4.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet_limb", CubeListBuilder.create()
                .texOffs(240, 40).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt", CubeListBuilder.create()
                .texOffs(126, 123).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 4.0F, 10.0F)
                .texOffs(34, 152).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 1.0F, 8.0F)
                .texOffs(106, 139).addBox(-1.0F, -6.6F, -4.0F, 2.0F, 1.0F, 10.0F)
                .texOffs(62, 152).addBox(-3.0F, -1.4F, -3.0F, 6.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_newt_head = root.addOrReplaceChild("newt_head", CubeListBuilder.create()
                .texOffs(218, 123).addBox(-5.0F, -4.0F, -8.0F, 10.0F, 4.0F, 9.0F)
                .texOffs(30, 161).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 1.0F, 6.0F)
                .texOffs(122, 168).addBox(-4.0F, -0.2F, -7.6F, 8.0F, 1.0F, 1.0F)
                .texOffs(98, 161).addBox(4.2F, -6.0F, -5.0F, 2.0F, 3.0F, 3.0F)
                .texOffs(228, 161).addBox(4.6F, -6.6F, -5.4F, 1.0F, 2.0F, 2.0F)
                .texOffs(108, 161).addBox(-6.2F, -6.0F, -5.0F, 2.0F, 3.0F, 3.0F)
                .texOffs(234, 161).addBox(-5.6F, -6.6F, -5.4F, 1.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_newt_head.addOrReplaceChild("ng_l0", CubeListBuilder.create()
                .texOffs(240, 161).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -3.0F, 0.0F, 0.0F, -0.4887F, -0.5934F));
        p_newt_head.addOrReplaceChild("ng_l1", CubeListBuilder.create()
                .texOffs(30, 168).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -2.0F, 0.0F, 0.0F, -0.4887F, -0.06981F));
        p_newt_head.addOrReplaceChild("ng_l2", CubeListBuilder.create()
                .texOffs(46, 168).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -1.0F, 0.0F, 0.0F, -0.4887F, 0.4538F));
        p_newt_head.addOrReplaceChild("ng_r0", CubeListBuilder.create()
                .texOffs(62, 168).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -3.0F, 0.0F, 0.0F, 0.4887F, 0.5934F));
        p_newt_head.addOrReplaceChild("ng_r1", CubeListBuilder.create()
                .texOffs(78, 168).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -2.0F, 0.0F, 0.0F, 0.4887F, 0.06981F));
        p_newt_head.addOrReplaceChild("ng_r2", CubeListBuilder.create()
                .texOffs(94, 168).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -1.0F, 0.0F, 0.0F, 0.4887F, -0.4538F));
        root.addOrReplaceChild("newt_jaw", CubeListBuilder.create()
                .texOffs(0, 152).addBox(-4.4F, 0.0F, -7.4F, 9.0F, 1.0F, 8.0F)
                .texOffs(58, 161).addBox(-3.4F, -0.6F, -6.6F, 7.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_tail", CubeListBuilder.create()
                .texOffs(236, 98).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F)
                .texOffs(240, 0).addBox(-0.5F, -4.0F, -5.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_limb", CubeListBuilder.create()
                .texOffs(84, 161).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 5.0F)
                .texOffs(110, 168).addBox(-2.0F, -1.5F, -5.4F, 4.0F, 1.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
