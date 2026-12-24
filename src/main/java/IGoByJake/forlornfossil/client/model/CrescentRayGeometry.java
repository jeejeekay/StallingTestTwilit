package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class CrescentRayGeometry {
    private CrescentRayGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(240, 62).addBox(-9.0F, -8.0F, -12.0F, 18.0F, 14.0F, 26.0F)
                .texOffs(368, 107).addBox(-7.0F, -10.0F, -8.0F, 14.0F, 4.0F, 20.0F)
                .texOffs(224, 136).addBox(-5.0F, -11.0F, 2.0F, 10.0F, 4.0F, 12.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(156, 107).addBox(-7.0F, 5.0F, -10.0F, 14.0F, 3.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("moon", CubeListBuilder.create()
                .texOffs(124, 62).addBox(-18.0F, -11.0F, -11.0F, 36.0F, 22.0F, 22.0F)
                .texOffs(206, 0).addBox(-11.0F, -18.0F, -11.0F, 22.0F, 36.0F, 22.0F, new CubeDeformation(0.06F))
                .texOffs(90, 0).addBox(-11.0F, -11.0F, -18.0F, 22.0F, 22.0F, 36.0F, new CubeDeformation(0.12F))
                .texOffs(402, 0).addBox(-15.5F, -15.5F, -7.0F, 31.0F, 31.0F, 14.0F)
                .texOffs(0, 62).addBox(-15.5F, -7.0F, -15.5F, 31.0F, 14.0F, 31.0F, new CubeDeformation(0.06F))
                .texOffs(0, 0).addBox(-7.0F, -15.5F, -15.5F, 14.0F, 31.0F, 31.0F, new CubeDeformation(0.12F))
                .texOffs(294, 0).addBox(-13.5F, -13.5F, -13.5F, 27.0F, 27.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(268, 136).addBox(-6.0F, -5.0F, -8.0F, 12.0F, 7.0F, 9.0F)
                .texOffs(272, 154).addBox(-4.6F, -6.4F, -6.0F, 9.0F, 3.0F, 7.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(236, 154).addBox(-5.0F, 0.0F, -8.0F, 10.0F, 2.0F, 8.0F)
                .texOffs(482, 154).addBox(-4.0F, -0.8F, -7.4F, 8.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(500, 107).addBox(-1.0F, -1.3F, -2.4F, 2.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_lobe_l = root.addOrReplaceChild("lobe_l", CubeListBuilder.create()
                .texOffs(474, 107).addBox(-1.6F, -3.0F, -9.0F, 3.0F, 6.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_lobe_l.addOrReplaceChild("lb_l", CubeListBuilder.create()
                .texOffs(482, 136).addBox(-1.2F, -2.2F, -8.0F, 2.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.4F, 0.0F, 0.384F, 0.0F));
        root.addOrReplaceChild("wing0_l", CubeListBuilder.create()
                .texOffs(328, 62).addBox(-1.0F, -3.5F, -13.0F, 16.0F, 7.0F, 26.0F)
                .texOffs(116, 136).addBox(0.0F, -4.7F, -12.0F, 14.0F, 5.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim0_l", CubeListBuilder.create()
                .texOffs(304, 154).addBox(0.0F, -3.1F, -15.4F, 14.0F, 5.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars0_l", CubeListBuilder.create()
                .texOffs(504, 136).addBox(7.118F, -5.1F, 9.367F, 2.0F, 1.0F, 2.0F)
                .texOffs(508, 0).addBox(3.442F, -5.1F, 9.339F, 1.0F, 1.0F, 1.0F)
                .texOffs(460, 167).addBox(5.118F, -5.1F, 1.144F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing1_l", CubeListBuilder.create()
                .texOffs(0, 107).addBox(-1.0F, -3.0F, -11.0F, 16.0F, 6.0F, 23.0F)
                .texOffs(336, 136).addBox(0.0F, -4.2F, -10.0F, 14.0F, 4.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim1_l", CubeListBuilder.create()
                .texOffs(414, 154).addBox(0.0F, -2.6F, -13.4F, 14.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars1_l", CubeListBuilder.create()
                .texOffs(388, 167).addBox(2.856F, -4.6F, -1.562F, 2.0F, 1.0F, 2.0F)
                .texOffs(464, 167).addBox(10.01F, -4.6F, 3.204F, 1.0F, 1.0F, 1.0F)
                .texOffs(468, 167).addBox(2.941F, -4.6F, 1.147F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing2_l", CubeListBuilder.create()
                .texOffs(228, 107).addBox(-1.0F, -2.5F, -9.0F, 16.0F, 5.0F, 19.0F)
                .texOffs(436, 136).addBox(0.0F, -3.7F, -8.0F, 14.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim2_l", CubeListBuilder.create()
                .texOffs(0, 167).addBox(0.0F, -2.1F, -11.4F, 14.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars2_l", CubeListBuilder.create()
                .texOffs(396, 167).addBox(10.05F, -4.1F, 5.221F, 2.0F, 1.0F, 2.0F)
                .texOffs(472, 167).addBox(7.153F, -4.1F, -0.7319F, 1.0F, 1.0F, 1.0F)
                .texOffs(476, 167).addBox(2.539F, -4.1F, 0.3804F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing3_l", CubeListBuilder.create()
                .texOffs(0, 136).addBox(-1.0F, -2.0F, -6.0F, 15.0F, 4.0F, 14.0F)
                .texOffs(156, 154).addBox(0.0F, -3.2F, -5.0F, 13.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim3_l", CubeListBuilder.create()
                .texOffs(204, 167).addBox(0.0F, -1.6F, -8.4F, 13.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars3_l", CubeListBuilder.create()
                .texOffs(404, 167).addBox(7.626F, -3.6F, 4.597F, 2.0F, 1.0F, 2.0F)
                .texOffs(480, 167).addBox(8.981F, -3.6F, -1.048F, 1.0F, 1.0F, 1.0F)
                .texOffs(484, 167).addBox(4.701F, -3.6F, 4.398F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing4_l", CubeListBuilder.create()
                .texOffs(68, 154).addBox(-1.0F, -1.5F, -4.0F, 13.0F, 3.0F, 9.0F)
                .texOffs(68, 167).addBox(0.0F, -2.7F, -3.0F, 11.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim4_l", CubeListBuilder.create()
                .texOffs(268, 167).addBox(0.0F, -1.1F, -6.4F, 11.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars4_l", CubeListBuilder.create()
                .texOffs(412, 167).addBox(8.092F, -3.1F, -0.3412F, 2.0F, 1.0F, 2.0F)
                .texOffs(488, 167).addBox(6.222F, -3.1F, 2.309F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_lobe_r = root.addOrReplaceChild("lobe_r", CubeListBuilder.create()
                .texOffs(310, 136).addBox(-1.6F, -3.0F, -9.0F, 3.0F, 6.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_lobe_r.addOrReplaceChild("lb_r", CubeListBuilder.create()
                .texOffs(46, 154).addBox(-1.2F, -2.2F, -8.0F, 2.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.4F, 0.0F, -0.384F, 0.0F));
        root.addOrReplaceChild("wing0_r", CubeListBuilder.create()
                .texOffs(412, 62).addBox(-15.0F, -3.5F, -13.0F, 16.0F, 7.0F, 26.0F)
                .texOffs(170, 136).addBox(-14.0F, -4.7F, -12.0F, 14.0F, 5.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim0_r", CubeListBuilder.create()
                .texOffs(338, 154).addBox(-14.0F, -3.1F, -15.4F, 14.0F, 5.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars0_r", CubeListBuilder.create()
                .texOffs(420, 167).addBox(-5.63F, -5.1F, -1.251F, 2.0F, 1.0F, 2.0F)
                .texOffs(492, 167).addBox(-11.59F, -5.1F, -5.202F, 1.0F, 1.0F, 1.0F)
                .texOffs(496, 167).addBox(-3.867F, -5.1F, 8.779F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing1_r", CubeListBuilder.create()
                .texOffs(78, 107).addBox(-15.0F, -3.0F, -11.0F, 16.0F, 6.0F, 23.0F)
                .texOffs(386, 136).addBox(-14.0F, -4.2F, -10.0F, 14.0F, 4.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim1_r", CubeListBuilder.create()
                .texOffs(448, 154).addBox(-14.0F, -2.6F, -13.4F, 14.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars1_r", CubeListBuilder.create()
                .texOffs(428, 167).addBox(-9.384F, -4.6F, -0.7108F, 2.0F, 1.0F, 2.0F)
                .texOffs(500, 167).addBox(-3.858F, -4.6F, -3.562F, 1.0F, 1.0F, 1.0F)
                .texOffs(504, 167).addBox(-5.999F, -4.6F, 5.224F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing2_r", CubeListBuilder.create()
                .texOffs(298, 107).addBox(-15.0F, -2.5F, -9.0F, 16.0F, 5.0F, 19.0F)
                .texOffs(0, 154).addBox(-14.0F, -3.7F, -8.0F, 14.0F, 4.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim2_r", CubeListBuilder.create()
                .texOffs(34, 167).addBox(-14.0F, -2.1F, -11.4F, 14.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars2_r", CubeListBuilder.create()
                .texOffs(436, 167).addBox(-2.569F, -4.1F, 1.839F, 2.0F, 1.0F, 2.0F)
                .texOffs(508, 167).addBox(-2.238F, -4.1F, -3.068F, 1.0F, 1.0F, 1.0F)
                .texOffs(0, 173).addBox(-5.926F, -4.1F, 0.3019F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing3_r", CubeListBuilder.create()
                .texOffs(58, 136).addBox(-14.0F, -2.0F, -6.0F, 15.0F, 4.0F, 14.0F)
                .texOffs(196, 154).addBox(-13.0F, -3.2F, -5.0F, 13.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim3_r", CubeListBuilder.create()
                .texOffs(236, 167).addBox(-13.0F, -1.6F, -8.4F, 13.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars3_r", CubeListBuilder.create()
                .texOffs(444, 167).addBox(-6.157F, -3.6F, -0.05652F, 2.0F, 1.0F, 2.0F)
                .texOffs(4, 173).addBox(-7.678F, -3.6F, 0.2058F, 1.0F, 1.0F, 1.0F)
                .texOffs(8, 173).addBox(-2.113F, -3.6F, 2.375F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing4_r", CubeListBuilder.create()
                .texOffs(112, 154).addBox(-12.0F, -1.5F, -4.0F, 13.0F, 3.0F, 9.0F)
                .texOffs(98, 167).addBox(-11.0F, -2.7F, -3.0F, 11.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim4_r", CubeListBuilder.create()
                .texOffs(296, 167).addBox(-11.0F, -1.1F, -6.4F, 11.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("stars4_r", CubeListBuilder.create()
                .texOffs(452, 167).addBox(-6.711F, -3.1F, 3.441F, 2.0F, 1.0F, 2.0F)
                .texOffs(12, 173).addBox(-6.769F, -3.1F, 2.368F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(436, 107).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tail_blade = root.addOrReplaceChild("tail_blade", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail_blade.addOrReplaceChild("tb_0", CubeListBuilder.create()
                .texOffs(356, 167).addBox(-3.4F, -0.8F, -1.3F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-9.456F, 0.0F, -6.612F, 0.0F, -0.9076F, 0.0F));
        p_tail_blade.addOrReplaceChild("tb_1", CubeListBuilder.create()
                .texOffs(128, 167).addBox(-3.4F, -0.8F, -2.6F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-5.26F, 0.0F, -3.214F, 0.0F, -0.4538F, 0.0F));
        p_tail_blade.addOrReplaceChild("tb_2", CubeListBuilder.create()
                .texOffs(372, 154).addBox(-3.4F, -0.8F, -3.9F, 6.0F, 1.0F, 7.0F), PartPose.offset(0.0F, 0.0F, -2.0F));
        p_tail_blade.addOrReplaceChild("tb_3", CubeListBuilder.create()
                .texOffs(150, 167).addBox(-3.4F, -0.8F, -2.6F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(5.26F, 0.0F, -3.214F, 0.0F, 0.4538F, 0.0F));
        p_tail_blade.addOrReplaceChild("tb_4", CubeListBuilder.create()
                .texOffs(372, 167).addBox(-3.4F, -0.8F, -1.3F, 6.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(9.456F, 0.0F, -6.612F, 0.0F, 0.9076F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("ch_0", CubeListBuilder.create()
                .texOffs(324, 167).addBox(-2.4F, -0.9F, -1.5F, 5.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(-8.56F, 0.2188F, 0.0F, 0.0F, 0.0F, -1.257F));
        p_charm.addOrReplaceChild("ch_1", CubeListBuilder.create()
                .texOffs(172, 167).addBox(-2.4F, -1.8F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-6.688F, -3.022F, 0.0F, 0.0F, 0.0F, -0.8378F));
        p_charm.addOrReplaceChild("ch_2", CubeListBuilder.create()
                .texOffs(496, 62).addBox(-2.4F, -2.7F, -1.5F, 5.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(-3.661F, -5.222F, 0.0F, 0.0F, 0.0F, -0.4189F));
        p_charm.addOrReplaceChild("ch_3", CubeListBuilder.create()
                .texOffs(492, 0).addBox(-2.4F, -3.6F, -1.5F, 5.0F, 7.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, -6.0F, 0.0F));
        p_charm.addOrReplaceChild("ch_4", CubeListBuilder.create()
                .texOffs(398, 154).addBox(-2.4F, -2.7F, -1.5F, 5.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(3.661F, -5.222F, 0.0F, 0.0F, 0.0F, 0.4189F));
        p_charm.addOrReplaceChild("ch_5", CubeListBuilder.create()
                .texOffs(188, 167).addBox(-2.4F, -1.8F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(6.688F, -3.022F, 0.0F, 0.0F, 0.0F, 0.8378F));
        p_charm.addOrReplaceChild("ch_6", CubeListBuilder.create()
                .texOffs(340, 167).addBox(-2.4F, -0.9F, -1.5F, 5.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(8.56F, 0.2188F, 0.0F, 0.0F, 0.0F, 1.257F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
