package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class DriftbackGeometry {
    private DriftbackGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(256, 0).addBox(-19.0F, -19.94F, -17.5F, 38.0F, 30.0F, 35.0F)
                .texOffs(414, 144).addBox(-15.0F, -17.94F, -35.2F, 30.0F, 26.0F, 21.0F)
                .texOffs(90, 195).addBox(-10.5F, -15.65F, -49.17F, 21.0F, 28.0F, 16.0F)
                .texOffs(958, 425).addBox(4.1F, -12.2F, -50.42F, 3.0F, 2.0F, 4.0F)
                .texOffs(972, 425).addBox(-7.1F, -12.2F, -50.42F, 3.0F, 2.0F, 4.0F)
                .texOffs(916, 405).addBox(16.95F, -11.73F, -15.37F, 3.0F, 7.0F, 9.0F)
                .texOffs(940, 405).addBox(-19.95F, -11.73F, -15.37F, 3.0F, 7.0F, 9.0F)
                .texOffs(784, 425).addBox(16.45F, -12.23F, -11.87F, 4.0F, 8.0F, 2.0F)
                .texOffs(796, 425).addBox(-20.45F, -12.23F, -11.87F, 4.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd1", CubeListBuilder.create()
                .texOffs(164, 195).addBox(-14.0F, -6.5F, -15.0F, 28.0F, 13.0F, 30.0F), PartPose.offsetAndRotation(0.0F, -22.07F, 9.882F, 0.32F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd4", CubeListBuilder.create()
                .texOffs(964, 0).addBox(-7.5F, -12.5F, -6.0F, 15.0F, 25.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 8.235F, -51.06F, 0.35F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd5", CubeListBuilder.create()
                .texOffs(400, 382).addBox(-4.0F, -6.5F, -4.0F, 8.0F, 13.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 21.41F, -49.41F, 0.6F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd6", CubeListBuilder.create()
                .texOffs(650, 144).addBox(-5.0F, -3.0F, -20.0F, 10.0F, 6.0F, 40.0F), PartPose.offsetAndRotation(0.0F, -19.11F, -26.35F, 0.2F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd7", CubeListBuilder.create()
                .texOffs(944, 83).addBox(-5.0F, -10.5F, -14.0F, 10.0F, 21.0F, 28.0F), PartPose.offsetAndRotation(19.11F, 3.294F, 1.647F, 0.0F, -0.08F, 0.0F));
        p_head.addOrReplaceChild("hd8", CubeListBuilder.create()
                .texOffs(338, 144).addBox(-5.0F, -10.5F, -14.0F, 10.0F, 21.0F, 28.0F), PartPose.offsetAndRotation(-19.11F, 3.294F, 1.647F, 0.0F, 0.08F, 0.0F));
        p_head.addOrReplaceChild("hd9", CubeListBuilder.create()
                .texOffs(278, 317).addBox(-5.0F, -3.5F, -13.0F, 10.0F, 7.0F, 26.0F), PartPose.offsetAndRotation(15.81F, -15.48F, -11.53F, 0.16F, 0.2F, 0.0F));
        p_head.addOrReplaceChild("hd10", CubeListBuilder.create()
                .texOffs(350, 317).addBox(-5.0F, -3.5F, -13.0F, 10.0F, 7.0F, 26.0F), PartPose.offsetAndRotation(-15.81F, -15.48F, -11.53F, 0.16F, -0.2F, 0.0F));
        p_head.addOrReplaceChild("hd11", CubeListBuilder.create()
                .texOffs(950, 195).addBox(-5.0F, -5.0F, -12.5F, 10.0F, 10.0F, 25.0F), PartPose.offsetAndRotation(14.82F, -18.12F, 21.41F, 0.42F, -0.35F, 0.0F));
        p_head.addOrReplaceChild("hd12", CubeListBuilder.create()
                .texOffs(908, 279).addBox(-5.0F, -5.0F, -12.5F, 10.0F, 10.0F, 25.0F), PartPose.offsetAndRotation(-14.82F, -18.12F, 21.41F, 0.42F, 0.35F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(516, 144).addBox(-15.5F, 9.823F, -27.88F, 31.0F, 10.0F, 36.0F)
                .texOffs(724, 317).addBox(-11.5F, 8.823F, -42.94F, 23.0F, 12.0F, 20.0F)
                .texOffs(0, 240).addBox(-10.0F, 7.394F, -32.82F, 20.0F, 3.0F, 36.0F)
                .texOffs(934, 317).addBox(12.31F, 10.82F, -14.79F, 7.0F, 8.0F, 23.0F)
                .texOffs(124, 351).addBox(-19.31F, 10.82F, -14.79F, 7.0F, 8.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw2", CubeListBuilder.create()
                .texOffs(454, 405).addBox(-6.5F, -4.0F, -5.0F, 13.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 12.19F, -44.47F, -0.3F, 0.0F, 0.0F));
        root.addOrReplaceChild("worm", CubeListBuilder.create()
                .texOffs(660, 425).addBox(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(862, 144).addBox(-18.0F, -14.0F, -14.98F, 36.0F, 28.0F, 17.0F)
                .texOffs(256, 144).addBox(-13.0F, -17.5F, -13.98F, 26.0F, 35.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_neck_scute = root.addOrReplaceChild("neck_scute", CubeListBuilder.create()
                .texOffs(162, 382).addBox(-8.0F, -22.9F, -13.75F, 16.0F, 8.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck_scute.addOrReplaceChild("ns1", CubeListBuilder.create()
                .texOffs(822, 405).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -24.3F, -5.4F, -0.4F, 0.0F, 0.0F));
        p_neck_scute.addOrReplaceChild("ns2", CubeListBuilder.create()
                .texOffs(722, 425).addBox(-2.5F, -3.5F, -2.5F, 5.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -29.16F, -3.51F, -0.4F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_0", CubeListBuilder.create()
                .texOffs(174, 83).addBox(-11.5F, -10.0F, -37.5F, 23.0F, 20.0F, 41.0F)
                .texOffs(302, 83).addBox(-8.5F, -12.0F, -35.0F, 17.0F, 24.0F, 36.0F)
                .texOffs(388, 351).addBox(-7.5F, -14.0F, -28.5F, 15.0F, 4.0F, 25.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_1", CubeListBuilder.create()
                .texOffs(750, 144).addBox(-14.0F, -8.5F, -24.8F, 28.0F, 17.0F, 28.0F)
                .texOffs(0, 195).addBox(-10.0F, -10.0F, -23.3F, 20.0F, 20.0F, 25.0F)
                .texOffs(222, 382).addBox(-9.0F, -12.4F, -19.5F, 18.0F, 4.0F, 17.0F)
                .texOffs(158, 425).addBox(-4.0F, -14.5F, -16.5F, 8.0F, 3.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_2", CubeListBuilder.create()
                .texOffs(628, 240).addBox(-16.5F, -6.5F, -22.1F, 33.0F, 13.0F, 25.0F)
                .texOffs(0, 279).addBox(-12.0F, -8.0F, -20.6F, 24.0F, 16.0F, 22.0F)
                .texOffs(384, 405).addBox(-10.0F, -10.1F, -17.5F, 20.0F, 3.0F, 15.0F)
                .texOffs(686, 425).addBox(-4.5F, -12.5F, -14.5F, 9.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_3", CubeListBuilder.create()
                .texOffs(422, 317).addBox(-17.0F, -5.0F, -19.4F, 34.0F, 10.0F, 22.0F)
                .texOffs(112, 317).addBox(-13.0F, -6.5F, -18.4F, 26.0F, 13.0F, 20.0F)
                .texOffs(0, 425).addBox(-9.0F, -8.5F, -14.4F, 18.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_arm_4 = root.addOrReplaceChild("arm_4", CubeListBuilder.create()
                .texOffs(74, 382).addBox(-15.0F, -4.0F, -12.0F, 30.0F, 8.0F, 14.0F)
                .texOffs(0, 382).addBox(-12.0F, -5.4F, -11.5F, 24.0F, 10.0F, 13.0F)
                .texOffs(742, 425).addBox(-6.5F, -7.3F, -9.0F, 13.0F, 3.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_arm_4.addOrReplaceChild("a43", CubeListBuilder.create()
                .texOffs(196, 425).addBox(-2.0F, -2.5F, -4.5F, 4.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(-12.0F, 0.8F, -11.4F, 0.1F, 0.26F, 0.0F));
        p_arm_4.addOrReplaceChild("a44", CubeListBuilder.create()
                .texOffs(988, 405).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(-6.0F, 0.8F, -13.2F, 0.1F, 0.13F, 0.0F));
        p_arm_4.addOrReplaceChild("a45", CubeListBuilder.create()
                .texOffs(886, 405).addBox(-2.0F, -2.5F, -5.5F, 4.0F, 5.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.8F, -15.0F, 0.1F, -0.0F, 0.0F));
        p_arm_4.addOrReplaceChild("a46", CubeListBuilder.create()
                .texOffs(60, 425).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(6.0F, 0.8F, -13.2F, 0.1F, -0.13F, 0.0F));
        p_arm_4.addOrReplaceChild("a47", CubeListBuilder.create()
                .texOffs(222, 425).addBox(-2.0F, -2.5F, -4.5F, 4.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(12.0F, 0.8F, -11.4F, 0.1F, -0.26F, 0.0F));
        root.addOrReplaceChild("soft_1", CubeListBuilder.create()
                .texOffs(96, 405).addBox(-10.5F, -10.7F, -19.8F, 21.0F, 1.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("soft_2", CubeListBuilder.create()
                .texOffs(688, 405).addBox(-12.0F, -8.5F, -17.6F, 24.0F, 1.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("soft_3", CubeListBuilder.create()
                .texOffs(88, 425).addBox(-11.0F, -6.8F, -14.9F, 22.0F, 1.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(204, 317).addBox(-11.0F, -9.0F, -12.9F, 22.0F, 18.0F, 15.0F)
                .texOffs(958, 240).addBox(-7.5F, -10.0F, -12.4F, 15.0F, 20.0F, 14.0F)
                .texOffs(768, 405).addBox(-7.5F, -13.3F, -11.4F, 15.0F, 5.0F, 12.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl3", CubeListBuilder.create()
                .texOffs(994, 317).addBox(-2.5F, -5.5F, -4.0F, 5.0F, 11.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -16.74F, -4.05F, -0.35F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl4", CubeListBuilder.create()
                .texOffs(1008, 382).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -22.95F, -1.89F, -0.35F, 0.0F, 0.0F));
        PartDefinition p_tail_tip = root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(832, 279).addBox(-9.0F, -7.5F, -18.1F, 18.0F, 15.0F, 20.0F)
                .texOffs(468, 351).addBox(-6.0F, -5.5F, -33.3F, 12.0F, 11.0F, 18.0F)
                .texOffs(292, 382).addBox(-6.0F, -11.14F, -17.45F, 12.0F, 5.0F, 16.0F)
                .texOffs(174, 405).addBox(-3.5F, -3.5F, -42.45F, 7.0F, 7.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail_tip.addOrReplaceChild("tt3", CubeListBuilder.create()
                .texOffs(964, 405).addBox(-2.5F, -4.5F, -3.5F, 5.0F, 9.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -12.96F, -5.4F, -0.4F, 0.0F, 0.0F));
        p_tail_tip.addOrReplaceChild("tt4", CubeListBuilder.create()
                .texOffs(248, 425).addBox(-2.0F, -4.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -9.99F, -20.25F, -0.4F, 0.0F, 0.0F));
        PartDefinition p_scute = root.addOrReplaceChild("scute", CubeListBuilder.create()
                .texOffs(790, 0).addBox(-24.5F, -11.5F, -29.8F, 49.0F, 23.0F, 38.0F)
                .texOffs(376, 240).addBox(-18.0F, -17.92F, -18.9F, 36.0F, 11.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scute.addOrReplaceChild("sce2", CubeListBuilder.create()
                .texOffs(510, 195).addBox(-15.0F, -9.0F, -12.0F, 30.0F, 18.0F, 24.0F), PartPose.offsetAndRotation(0.0F, -4.32F, -32.4F, -0.34F, 0.0F, 0.0F));
        p_scute.addOrReplaceChild("sce3", CubeListBuilder.create()
                .texOffs(322, 351).addBox(-7.5F, -6.0F, -9.0F, 15.0F, 12.0F, 18.0F), PartPose.offsetAndRotation(0.0F, -11.88F, -51.3F, -0.34F, 0.0F, 0.0F));
        PartDefinition p_scute_horn = root.addOrReplaceChild("scute_horn", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-24.5F, -11.5F, -29.8F, 49.0F, 23.0F, 38.0F)
                .texOffs(502, 240).addBox(-18.0F, -17.92F, -18.9F, 36.0F, 11.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scute_horn.addOrReplaceChild("scn2", CubeListBuilder.create()
                .texOffs(0, 144).addBox(-15.0F, -9.0F, -16.5F, 30.0F, 18.0F, 33.0F), PartPose.offsetAndRotation(0.0F, -4.32F, -32.4F, -0.34F, 0.0F, 0.0F));
        p_scute_horn.addOrReplaceChild("scn3", CubeListBuilder.create()
                .texOffs(754, 279).addBox(-7.5F, -6.0F, -12.0F, 15.0F, 12.0F, 24.0F), PartPose.offsetAndRotation(0.0F, -12.83F, -55.08F, -0.34F, 0.0F, 0.0F));
        PartDefinition p_rim1 = root.addOrReplaceChild("rim1", CubeListBuilder.create()
                .texOffs(596, 83).addBox(-24.5F, 10.16F, -152.0F, 49.0F, 16.0F, 38.0F)
                .texOffs(810, 317).addBox(-18.0F, 7.662F, -141.6F, 36.0F, 5.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim1.addOrReplaceChild("r12", CubeListBuilder.create()
                .texOffs(852, 240).addBox(-14.5F, -7.0F, -12.0F, 29.0F, 14.0F, 24.0F), PartPose.offsetAndRotation(0.0F, 16.22F, -153.5F, -0.2F, 0.0F, 0.0F));
        p_rim1.addOrReplaceChild("r13", CubeListBuilder.create()
                .texOffs(616, 351).addBox(-7.5F, -5.5F, -8.5F, 15.0F, 11.0F, 17.0F), PartPose.offsetAndRotation(0.0F, 12.97F, -168.6F, -0.2F, 0.0F, 0.0F));
        PartDefinition p_rim2 = root.addOrReplaceChild("rim2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim2.addOrReplaceChild("r20", CubeListBuilder.create()
                .texOffs(402, 0).addBox(-23.0F, -5.0F, -25.5F, 46.0F, 10.0F, 51.0F), PartPose.offsetAndRotation(0.0F, 14.59F, -133.0F, 0.47F, 0.0F, 0.0F));
        p_rim2.addOrReplaceChild("r21", CubeListBuilder.create()
                .texOffs(112, 240).addBox(-16.0F, -2.0F, -17.0F, 32.0F, 4.0F, 34.0F), PartPose.offsetAndRotation(0.0F, 9.297F, -130.3F, 0.47F, 0.0F, 0.0F));
        p_rim2.addOrReplaceChild("r22", CubeListBuilder.create()
                .texOffs(630, 317).addBox(-13.0F, -5.5F, -10.5F, 26.0F, 11.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 24.32F, -158.9F, 0.1F, 0.0F, 0.0F));
        p_rim2.addOrReplaceChild("r23", CubeListBuilder.create()
                .texOffs(968, 351).addBox(-6.5F, -4.5F, -7.0F, 13.0F, 9.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 22.7F, -171.9F, -0.1F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim3", CubeListBuilder.create()
                .texOffs(92, 279).addBox(-21.0F, 7.649F, -137.3F, 42.0F, 10.0F, 27.0F)
                .texOffs(212, 405).addBox(-13.5F, 6.135F, -130.2F, 27.0F, 2.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_rim3_out = root.addOrReplaceChild("rim3_out", CubeListBuilder.create()
                .texOffs(450, 279).addBox(-25.0F, 18.46F, -158.4F, 50.0F, 10.0F, 26.0F)
                .texOffs(500, 405).addBox(-16.0F, 16.95F, -151.3F, 32.0F, 2.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim3_out.addOrReplaceChild("ro2", CubeListBuilder.create()
                .texOffs(528, 351).addBox(-13.0F, -5.0F, -9.0F, 26.0F, 10.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 24.86F, -162.2F, -0.12F, 0.0F, 0.0F));
        p_rim3_out.addOrReplaceChild("ro3", CubeListBuilder.create()
                .texOffs(348, 382).addBox(-6.5F, -4.0F, -6.5F, 13.0F, 8.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 22.7F, -173.0F, -0.12F, 0.0F, 0.0F));
        PartDefinition p_rim4 = root.addOrReplaceChild("rim4", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim4.addOrReplaceChild("r40", CubeListBuilder.create()
                .texOffs(618, 195).addBox(-26.5F, -5.0F, -15.0F, 53.0F, 10.0F, 30.0F), PartPose.offsetAndRotation(0.0F, 31.89F, -158.9F, 0.55F, 0.0F, 0.0F));
        p_rim4.addOrReplaceChild("r41", CubeListBuilder.create()
                .texOffs(744, 351).addBox(-18.5F, -2.0F, -9.5F, 37.0F, 4.0F, 19.0F), PartPose.offsetAndRotation(0.0F, 26.49F, -158.9F, 0.55F, 0.0F, 0.0F));
        p_rim4.addOrReplaceChild("r42", CubeListBuilder.create()
                .texOffs(534, 317).addBox(-13.5F, -5.5F, -10.5F, 27.0F, 11.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 31.35F, -173.0F, -0.1F, 0.0F, 0.0F));
        p_rim4.addOrReplaceChild("r43", CubeListBuilder.create()
                .texOffs(968, 144).addBox(-7.0F, -4.5F, -7.0F, 14.0F, 9.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 29.19F, -185.9F, -0.15F, 0.0F, 0.0F));
        PartDefinition p_rim1_horn = root.addOrReplaceChild("rim1_horn", CubeListBuilder.create()
                .texOffs(770, 83).addBox(-24.5F, 10.16F, -152.0F, 49.0F, 16.0F, 38.0F)
                .texOffs(0, 351).addBox(-18.0F, 7.662F, -141.6F, 36.0F, 5.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim1_horn.addOrReplaceChild("r1h2", CubeListBuilder.create()
                .texOffs(126, 144).addBox(-14.5F, -7.0F, -18.0F, 29.0F, 14.0F, 36.0F), PartPose.offsetAndRotation(0.0F, 16.22F, -153.5F, -0.2F, 0.0F, 0.0F));
        p_rim1_horn.addOrReplaceChild("r1h3", CubeListBuilder.create()
                .texOffs(368, 279).addBox(-7.5F, -5.5F, -13.0F, 15.0F, 11.0F, 26.0F), PartPose.offsetAndRotation(0.0F, 12.97F, -171.9F, -0.2F, 0.0F, 0.0F));
        PartDefinition p_rim2_horn = root.addOrReplaceChild("rim2_horn", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim2_horn.addOrReplaceChild("r2h0", CubeListBuilder.create()
                .texOffs(596, 0).addBox(-23.0F, -5.0F, -25.5F, 46.0F, 10.0F, 51.0F), PartPose.offsetAndRotation(0.0F, 14.59F, -133.0F, 0.47F, 0.0F, 0.0F));
        p_rim2_horn.addOrReplaceChild("r2h1", CubeListBuilder.create()
                .texOffs(244, 240).addBox(-16.0F, -2.0F, -17.0F, 32.0F, 4.0F, 34.0F), PartPose.offsetAndRotation(0.0F, 9.297F, -130.3F, 0.47F, 0.0F, 0.0F));
        p_rim2_horn.addOrReplaceChild("r2h2", CubeListBuilder.create()
                .texOffs(396, 195).addBox(-13.0F, -5.5F, -15.5F, 26.0F, 11.0F, 31.0F), PartPose.offsetAndRotation(0.0F, 24.32F, -158.9F, 0.1F, 0.0F, 0.0F));
        p_rim2_horn.addOrReplaceChild("r2h3", CubeListBuilder.create()
                .texOffs(254, 351).addBox(-6.5F, -4.5F, -10.5F, 13.0F, 9.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 22.7F, -174.6F, -0.1F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim3_horn", CubeListBuilder.create()
                .texOffs(230, 279).addBox(-21.0F, 7.649F, -137.3F, 42.0F, 10.0F, 27.0F)
                .texOffs(298, 405).addBox(-13.5F, 6.135F, -130.2F, 27.0F, 2.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_rim3_out_horn = root.addOrReplaceChild("rim3_out_horn", CubeListBuilder.create()
                .texOffs(602, 279).addBox(-25.0F, 18.46F, -158.4F, 50.0F, 10.0F, 26.0F)
                .texOffs(594, 405).addBox(-16.0F, 16.95F, -151.3F, 32.0F, 2.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim3_out_horn.addOrReplaceChild("roh2", CubeListBuilder.create()
                .texOffs(744, 240).addBox(-13.0F, -5.0F, -14.0F, 26.0F, 10.0F, 28.0F), PartPose.offsetAndRotation(0.0F, 24.86F, -162.2F, -0.12F, 0.0F, 0.0F));
        p_rim3_out_horn.addOrReplaceChild("roh3", CubeListBuilder.create()
                .texOffs(680, 351).addBox(-6.5F, -4.0F, -9.5F, 13.0F, 8.0F, 19.0F), PartPose.offsetAndRotation(0.0F, 22.7F, -175.7F, -0.12F, 0.0F, 0.0F));
        PartDefinition p_rim4_horn = root.addOrReplaceChild("rim4_horn", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_rim4_horn.addOrReplaceChild("r4h0", CubeListBuilder.create()
                .texOffs(784, 195).addBox(-26.5F, -5.0F, -15.0F, 53.0F, 10.0F, 30.0F), PartPose.offsetAndRotation(0.0F, 31.89F, -158.9F, 0.55F, 0.0F, 0.0F));
        p_rim4_horn.addOrReplaceChild("r4h1", CubeListBuilder.create()
                .texOffs(856, 351).addBox(-18.5F, -2.0F, -9.5F, 37.0F, 4.0F, 19.0F), PartPose.offsetAndRotation(0.0F, 26.49F, -158.9F, 0.55F, 0.0F, 0.0F));
        p_rim4_horn.addOrReplaceChild("r4h2", CubeListBuilder.create()
                .texOffs(280, 195).addBox(-13.5F, -5.5F, -15.5F, 27.0F, 11.0F, 31.0F), PartPose.offsetAndRotation(0.0F, 31.35F, -173.0F, -0.1F, 0.0F, 0.0F));
        p_rim4_horn.addOrReplaceChild("r4h3", CubeListBuilder.create()
                .texOffs(184, 351).addBox(-7.0F, -4.5F, -10.5F, 14.0F, 9.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 29.19F, -188.6F, -0.15F, 0.0F, 0.0F));
        PartDefinition p_hump = root.addOrReplaceChild("hump", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-30.0F, -13.0F, -34.0F, 60.0F, 15.0F, 68.0F)
                .texOffs(408, 83).addBox(-22.0F, -17.5F, -25.0F, 44.0F, 5.0F, 50.0F)
                .texOffs(0, 317).addBox(-13.0F, -21.0F, -15.0F, 26.0F, 4.0F, 30.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hump.addOrReplaceChild("hs0", CubeListBuilder.create()
                .texOffs(432, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(268, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(6.898F, -4.0F, -34.12F, -0.3491F, -0.2244F, 0.0F));
        p_hump.addOrReplaceChild("hs1", CubeListBuilder.create()
                .texOffs(480, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(296, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(19.33F, -4.0F, -27.36F, -0.3491F, -0.6732F, 0.0F));
        p_hump.addOrReplaceChild("hs2", CubeListBuilder.create()
                .texOffs(528, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(324, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(27.93F, -4.0F, -15.19F, -0.3491F, -1.122F, 0.0F));
        p_hump.addOrReplaceChild("hs3", CubeListBuilder.create()
                .texOffs(576, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(352, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(31.0F, -4.0F, -2.143e-15F, -0.3491F, -1.571F, 0.0F));
        p_hump.addOrReplaceChild("hs4", CubeListBuilder.create()
                .texOffs(624, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(380, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(27.93F, -4.0F, 15.19F, -0.3491F, -2.02F, 0.0F));
        p_hump.addOrReplaceChild("hs5", CubeListBuilder.create()
                .texOffs(672, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(408, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(19.33F, -4.0F, 27.36F, -0.3491F, -2.468F, 0.0F));
        p_hump.addOrReplaceChild("hs6", CubeListBuilder.create()
                .texOffs(720, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(436, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(6.898F, -4.0F, 34.12F, -0.3491F, -2.917F, 0.0F));
        p_hump.addOrReplaceChild("hs7", CubeListBuilder.create()
                .texOffs(768, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(464, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-6.898F, -4.0F, 34.12F, -0.3491F, -3.366F, 0.0F));
        p_hump.addOrReplaceChild("hs8", CubeListBuilder.create()
                .texOffs(816, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(492, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-19.33F, -4.0F, 27.36F, -0.3491F, -3.815F, 0.0F));
        p_hump.addOrReplaceChild("hs9", CubeListBuilder.create()
                .texOffs(864, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(520, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-27.93F, -4.0F, 15.19F, -0.3491F, -4.264F, 0.0F));
        p_hump.addOrReplaceChild("hs10", CubeListBuilder.create()
                .texOffs(912, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(548, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-31.0F, -4.0F, 6.429e-15F, -0.3491F, -4.712F, 0.0F));
        p_hump.addOrReplaceChild("hs11", CubeListBuilder.create()
                .texOffs(960, 382).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(576, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-27.93F, -4.0F, -15.19F, -0.3491F, -5.161F, 0.0F));
        p_hump.addOrReplaceChild("hs12", CubeListBuilder.create()
                .texOffs(0, 405).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(604, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-19.33F, -4.0F, -27.36F, -0.3491F, -5.61F, 0.0F));
        p_hump.addOrReplaceChild("hs13", CubeListBuilder.create()
                .texOffs(48, 405).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(632, 425).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-6.898F, -4.0F, -34.12F, -0.3491F, -6.059F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(978, 279).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 18.0F, 5.0F)
                .texOffs(854, 405).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 4.0F)
                .texOffs(940, 425).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_0", CubeListBuilder.create()
                .texOffs(808, 425).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_1", CubeListBuilder.create()
                .texOffs(830, 425).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_charm.addOrReplaceChild("cm_2", CubeListBuilder.create()
                .texOffs(852, 425).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.094F));
        p_charm.addOrReplaceChild("cm_3", CubeListBuilder.create()
                .texOffs(874, 425).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_charm.addOrReplaceChild("cm_4", CubeListBuilder.create()
                .texOffs(896, 425).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.189F));
        p_charm.addOrReplaceChild("cm_5", CubeListBuilder.create()
                .texOffs(918, 425).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
