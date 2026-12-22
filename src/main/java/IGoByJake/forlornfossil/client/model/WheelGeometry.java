package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class WheelGeometry {
    private WheelGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_wheel = root.addOrReplaceChild("wheel", CubeListBuilder.create(), PartPose.offset(0.0F, -20.0F, 0.0F));
        PartDefinition p_seg0 = p_wheel.addOrReplaceChild("seg0", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(60, 178).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_seg0.addOrReplaceChild("spoke_l0", CubeListBuilder.create()
                .texOffs(208, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(7.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
        p_seg0.addOrReplaceChild("spoke_r0", CubeListBuilder.create()
                .texOffs(222, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(-7.0F, -30.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
        PartDefinition p_seg1 = p_wheel.addOrReplaceChild("seg1", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(88, 178).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
        p_seg1.addOrReplaceChild("shard_l1", CubeListBuilder.create()
                .texOffs(186, 126).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_seg1.addOrReplaceChild("shard_r1", CubeListBuilder.create()
                .texOffs(216, 126).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_seg2 = p_wheel.addOrReplaceChild("seg2", CubeListBuilder.create()
                .texOffs(64, 36).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(116, 178).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.047F, 0.0F, 0.0F));
        p_seg2.addOrReplaceChild("spoke_l2", CubeListBuilder.create()
                .texOffs(236, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(7.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
        p_seg2.addOrReplaceChild("spoke_r2", CubeListBuilder.create()
                .texOffs(60, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(-7.0F, -30.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
        PartDefinition p_seg3 = p_wheel.addOrReplaceChild("seg3", CubeListBuilder.create()
                .texOffs(128, 36).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(144, 178).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_seg3.addOrReplaceChild("shard_l3", CubeListBuilder.create()
                .texOffs(0, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_seg3.addOrReplaceChild("shard_r3", CubeListBuilder.create()
                .texOffs(30, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_seg4 = p_wheel.addOrReplaceChild("seg4", CubeListBuilder.create()
                .texOffs(192, 36).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(172, 178).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.094F, 0.0F, 0.0F));
        p_seg4.addOrReplaceChild("spoke_l4", CubeListBuilder.create()
                .texOffs(74, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(7.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
        p_seg4.addOrReplaceChild("spoke_r4", CubeListBuilder.create()
                .texOffs(88, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(-7.0F, -30.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
        PartDefinition p_seg5 = p_wheel.addOrReplaceChild("seg5", CubeListBuilder.create()
                .texOffs(0, 66).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(200, 178).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.618F, 0.0F, 0.0F));
        p_seg5.addOrReplaceChild("shard_l5", CubeListBuilder.create()
                .texOffs(60, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_seg5.addOrReplaceChild("shard_r5", CubeListBuilder.create()
                .texOffs(90, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_seg6 = p_wheel.addOrReplaceChild("seg6", CubeListBuilder.create()
                .texOffs(64, 66).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(228, 178).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.142F, 0.0F, 0.0F));
        p_seg6.addOrReplaceChild("spoke_l6", CubeListBuilder.create()
                .texOffs(102, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(7.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
        p_seg6.addOrReplaceChild("spoke_r6", CubeListBuilder.create()
                .texOffs(116, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(-7.0F, -30.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
        PartDefinition p_seg7 = p_wheel.addOrReplaceChild("seg7", CubeListBuilder.create()
                .texOffs(128, 66).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(0, 202).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.665F, 0.0F, 0.0F));
        p_seg7.addOrReplaceChild("shard_l7", CubeListBuilder.create()
                .texOffs(120, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_seg7.addOrReplaceChild("shard_r7", CubeListBuilder.create()
                .texOffs(150, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_seg8 = p_wheel.addOrReplaceChild("seg8", CubeListBuilder.create()
                .texOffs(192, 66).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(28, 202).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 4.189F, 0.0F, 0.0F));
        p_seg8.addOrReplaceChild("spoke_l8", CubeListBuilder.create()
                .texOffs(130, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(7.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
        p_seg8.addOrReplaceChild("spoke_r8", CubeListBuilder.create()
                .texOffs(144, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(-7.0F, -30.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
        PartDefinition p_seg9 = p_wheel.addOrReplaceChild("seg9", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(56, 202).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 4.712F, 0.0F, 0.0F));
        p_seg9.addOrReplaceChild("shard_l9", CubeListBuilder.create()
                .texOffs(180, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_seg9.addOrReplaceChild("shard_r9", CubeListBuilder.create()
                .texOffs(210, 154).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_seg10 = p_wheel.addOrReplaceChild("seg10", CubeListBuilder.create()
                .texOffs(64, 96).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(84, 202).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 5.236F, 0.0F, 0.0F));
        p_seg10.addOrReplaceChild("spoke_l10", CubeListBuilder.create()
                .texOffs(158, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(7.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
        p_seg10.addOrReplaceChild("spoke_r10", CubeListBuilder.create()
                .texOffs(172, 126).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 22.0F, 4.0F), PartPose.offsetAndRotation(-7.0F, -30.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
        PartDefinition p_seg11 = p_wheel.addOrReplaceChild("seg11", CubeListBuilder.create()
                .texOffs(128, 96).addBox(-7.0F, -39.0F, -9.0F, 14.0F, 12.0F, 18.0F)
                .texOffs(112, 202).addBox(-2.0F, -44.0F, -5.0F, 4.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 5.76F, 0.0F, 0.0F));
        p_seg11.addOrReplaceChild("shard_l11", CubeListBuilder.create()
                .texOffs(0, 178).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_seg11.addOrReplaceChild("shard_r11", CubeListBuilder.create()
                .texOffs(30, 178).addBox(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-8.0F, -33.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p_hub = p_wheel.addOrReplaceChild("hub", CubeListBuilder.create()
                .texOffs(192, 96).addBox(-9.0F, -7.0F, -7.0F, 18.0F, 14.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hub.addOrReplaceChild("hub_cog0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -15.0F, -3.0F, 12.0F, 30.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hub.addOrReplaceChild("hub_cog1", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-6.0F, -15.0F, -3.0F, 12.0F, 30.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_hub.addOrReplaceChild("hub_cog2", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-6.0F, -15.0F, -3.0F, 12.0F, 30.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_hub.addOrReplaceChild("hub_cog3", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-6.0F, -15.0F, -3.0F, 12.0F, 30.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        p_hub.addOrReplaceChild("hub_core", CubeListBuilder.create()
                .texOffs(0, 126).addBox(-8.0F, -7.0F, -7.0F, 16.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
