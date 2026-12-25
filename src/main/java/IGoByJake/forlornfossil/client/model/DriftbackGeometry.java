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
                .texOffs(396, 0).addBox(-19.0F, -19.94F, -17.5F, 38.0F, 30.0F, 35.0F)
                .texOffs(722, 83).addBox(-15.0F, -17.94F, -35.2F, 30.0F, 26.0F, 21.0F)
                .texOffs(206, 144).addBox(-10.5F, -15.65F, -49.17F, 21.0F, 28.0F, 16.0F)
                .texOffs(106, 300).addBox(4.1F, -12.2F, -50.42F, 3.0F, 2.0F, 4.0F)
                .texOffs(120, 300).addBox(-7.1F, -12.2F, -50.42F, 3.0F, 2.0F, 4.0F)
                .texOffs(442, 282).addBox(16.95F, -11.73F, -15.37F, 3.0F, 7.0F, 9.0F)
                .texOffs(466, 282).addBox(-19.95F, -11.73F, -15.37F, 3.0F, 7.0F, 9.0F)
                .texOffs(1012, 83).addBox(16.45F, -12.23F, -11.87F, 4.0F, 8.0F, 2.0F)
                .texOffs(968, 282).addBox(-20.45F, -12.23F, -11.87F, 4.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd1", CubeListBuilder.create()
                .texOffs(280, 144).addBox(-14.0F, -6.5F, -15.0F, 28.0F, 13.0F, 30.0F), PartPose.offsetAndRotation(0.0F, -22.07F, 9.882F, 0.32F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd4", CubeListBuilder.create()
                .texOffs(958, 83).addBox(-7.5F, -12.5F, -6.0F, 15.0F, 25.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 8.235F, -51.06F, 0.35F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd5", CubeListBuilder.create()
                .texOffs(990, 144).addBox(-4.0F, -6.5F, -4.0F, 8.0F, 13.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 21.41F, -49.41F, 0.6F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd6", CubeListBuilder.create()
                .texOffs(0, 144).addBox(-5.0F, -3.0F, -20.0F, 10.0F, 6.0F, 40.0F), PartPose.offsetAndRotation(0.0F, -19.11F, -26.35F, 0.2F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd7", CubeListBuilder.create()
                .texOffs(570, 83).addBox(-5.0F, -10.5F, -14.0F, 10.0F, 21.0F, 28.0F), PartPose.offsetAndRotation(19.11F, 3.294F, 1.647F, 0.0F, -0.08F, 0.0F));
        p_head.addOrReplaceChild("hd8", CubeListBuilder.create()
                .texOffs(646, 83).addBox(-5.0F, -10.5F, -14.0F, 10.0F, 21.0F, 28.0F), PartPose.offsetAndRotation(-19.11F, 3.294F, 1.647F, 0.0F, 0.08F, 0.0F));
        p_head.addOrReplaceChild("hd9", CubeListBuilder.create()
                .texOffs(0, 228).addBox(-5.0F, -3.5F, -13.0F, 10.0F, 7.0F, 26.0F), PartPose.offsetAndRotation(15.81F, -15.48F, -11.53F, 0.16F, 0.2F, 0.0F));
        p_head.addOrReplaceChild("hd10", CubeListBuilder.create()
                .texOffs(72, 228).addBox(-5.0F, -3.5F, -13.0F, 10.0F, 7.0F, 26.0F), PartPose.offsetAndRotation(-15.81F, -15.48F, -11.53F, 0.16F, -0.2F, 0.0F));
        p_head.addOrReplaceChild("hd11", CubeListBuilder.create()
                .texOffs(592, 190).addBox(-5.0F, -5.0F, -12.5F, 10.0F, 10.0F, 25.0F), PartPose.offsetAndRotation(14.82F, -18.12F, 21.41F, 0.42F, -0.35F, 0.0F));
        p_head.addOrReplaceChild("hd12", CubeListBuilder.create()
                .texOffs(662, 190).addBox(-5.0F, -5.0F, -12.5F, 10.0F, 10.0F, 25.0F), PartPose.offsetAndRotation(-14.82F, -18.12F, 21.41F, 0.42F, 0.35F, 0.0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(824, 83).addBox(-15.5F, 9.823F, -27.88F, 31.0F, 10.0F, 36.0F)
                .texOffs(144, 228).addBox(-11.5F, 8.823F, -42.94F, 23.0F, 12.0F, 20.0F)
                .texOffs(752, 144).addBox(-10.0F, 7.394F, -32.82F, 20.0F, 3.0F, 36.0F)
                .texOffs(230, 228).addBox(12.31F, 10.82F, -14.79F, 7.0F, 8.0F, 23.0F)
                .texOffs(290, 228).addBox(-19.31F, 10.82F, -14.79F, 7.0F, 8.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_jaw.addOrReplaceChild("jw2", CubeListBuilder.create()
                .texOffs(920, 261).addBox(-6.5F, -4.0F, -5.0F, 13.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 12.19F, -44.47F, -0.3F, 0.0F, 0.0F));
        root.addOrReplaceChild("worm", CubeListBuilder.create()
                .texOffs(906, 282).addBox(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(100, 144).addBox(-18.0F, -14.0F, -14.98F, 36.0F, 28.0F, 17.0F)
                .texOffs(488, 83).addBox(-13.0F, -17.5F, -13.98F, 26.0F, 35.0F, 15.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_neck_scute = root.addOrReplaceChild("neck_scute", CubeListBuilder.create()
                .texOffs(854, 228).addBox(-8.0F, -22.9F, -13.75F, 16.0F, 8.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_neck_scute.addOrReplaceChild("ns1", CubeListBuilder.create()
                .texOffs(378, 282).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -24.3F, -5.4F, -0.4F, 0.0F, 0.0F));
        p_neck_scute.addOrReplaceChild("ns2", CubeListBuilder.create()
                .texOffs(932, 282).addBox(-2.5F, -3.5F, -2.5F, 5.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -29.16F, -3.51F, -0.4F, 0.0F, 0.0F));
        root.addOrReplaceChild("flipper_arm", CubeListBuilder.create()
                .texOffs(256, 0).addBox(-12.5F, -12.5F, -42.01F, 25.0F, 25.0F, 45.0F)
                .texOffs(126, 190).addBox(-9.5F, -16.13F, -35.3F, 19.0F, 5.0F, 33.0F)
                .texOffs(476, 228).addBox(-5.5F, -18.92F, -31.98F, 11.0F, 4.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_flipper_l = root.addOrReplaceChild("flipper_l", CubeListBuilder.create()
                .texOffs(542, 0).addBox(-12.0F, -13.03F, -41.8F, 24.0F, 19.0F, 46.0F)
                .texOffs(230, 190).addBox(-9.0F, -16.1F, -34.62F, 18.0F, 4.0F, 34.0F)
                .texOffs(546, 228).addBox(-5.5F, -19.16F, -29.8F, 11.0F, 4.0F, 22.0F)
                .texOffs(504, 144).addBox(-16.5F, -7.88F, -69.72F, 33.0F, 12.0F, 29.0F)
                .texOffs(678, 228).addBox(-12.0F, -10.93F, -62.88F, 24.0F, 4.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fll5", CubeListBuilder.create()
                .texOffs(966, 261).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(-13.63F, 1.41F, -69.09F, 0.12F, 0.24F, 0.0F));
        p_flipper_l.addOrReplaceChild("fll6", CubeListBuilder.create()
                .texOffs(0, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(-6.815F, 1.057F, -70.97F, 0.12F, 0.12F, 0.0F));
        p_flipper_l.addOrReplaceChild("fll7", CubeListBuilder.create()
                .texOffs(36, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.705F, -72.85F, 0.12F, -0.0F, 0.0F));
        p_flipper_l.addOrReplaceChild("fll8", CubeListBuilder.create()
                .texOffs(72, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(6.815F, 1.057F, -70.97F, 0.12F, -0.12F, 0.0F));
        p_flipper_l.addOrReplaceChild("fll9", CubeListBuilder.create()
                .texOffs(108, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(13.63F, 1.41F, -69.09F, 0.12F, -0.24F, 0.0F));
        root.addOrReplaceChild("soft_l", CubeListBuilder.create()
                .texOffs(54, 261).addBox(-10.5F, -12.05F, -61.88F, 21.0F, 2.0F, 18.0F)
                .texOffs(970, 228).addBox(-4.0F, -20.27F, -28.3F, 8.0F, 2.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_flipper_r = root.addOrReplaceChild("flipper_r", CubeListBuilder.create()
                .texOffs(682, 0).addBox(-12.0F, -13.03F, -41.8F, 24.0F, 19.0F, 46.0F)
                .texOffs(334, 190).addBox(-9.0F, -16.1F, -34.62F, 18.0F, 4.0F, 34.0F)
                .texOffs(612, 228).addBox(-5.5F, -19.16F, -29.8F, 11.0F, 4.0F, 22.0F)
                .texOffs(628, 144).addBox(-16.5F, -7.88F, -69.72F, 33.0F, 12.0F, 29.0F)
                .texOffs(766, 228).addBox(-12.0F, -10.93F, -62.88F, 24.0F, 4.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("flr5", CubeListBuilder.create()
                .texOffs(144, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(-13.63F, 1.41F, -69.09F, 0.12F, 0.24F, 0.0F));
        p_flipper_r.addOrReplaceChild("flr6", CubeListBuilder.create()
                .texOffs(180, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(-6.815F, 1.057F, -70.97F, 0.12F, 0.12F, 0.0F));
        p_flipper_r.addOrReplaceChild("flr7", CubeListBuilder.create()
                .texOffs(216, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 0.705F, -72.85F, 0.12F, -0.0F, 0.0F));
        p_flipper_r.addOrReplaceChild("flr8", CubeListBuilder.create()
                .texOffs(252, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(6.815F, 1.057F, -70.97F, 0.12F, -0.12F, 0.0F));
        p_flipper_r.addOrReplaceChild("flr9", CubeListBuilder.create()
                .texOffs(288, 282).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(13.63F, 1.41F, -69.09F, 0.12F, -0.24F, 0.0F));
        root.addOrReplaceChild("soft_r", CubeListBuilder.create()
                .texOffs(132, 261).addBox(-10.5F, -12.05F, -61.88F, 21.0F, 2.0F, 18.0F)
                .texOffs(0, 261).addBox(-4.0F, -20.27F, -28.3F, 8.0F, 2.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(902, 190).addBox(-11.0F, -9.0F, -12.9F, 22.0F, 18.0F, 15.0F)
                .texOffs(844, 190).addBox(-7.5F, -10.0F, -12.4F, 15.0F, 20.0F, 14.0F)
                .texOffs(324, 282).addBox(-7.5F, -13.3F, -11.4F, 15.0F, 5.0F, 12.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl3", CubeListBuilder.create()
                .texOffs(996, 0).addBox(-2.5F, -5.5F, -4.0F, 5.0F, 11.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -16.74F, -4.05F, -0.35F, 0.0F, 0.0F));
        p_tail.addOrReplaceChild("tl4", CubeListBuilder.create()
                .texOffs(952, 282).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -22.95F, -1.89F, -0.35F, 0.0F, 0.0F));
        PartDefinition p_tail_tip = root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(516, 190).addBox(-9.0F, -7.5F, -18.1F, 18.0F, 15.0F, 20.0F)
                .texOffs(416, 228).addBox(-6.0F, -5.5F, -33.3F, 12.0F, 11.0F, 18.0F)
                .texOffs(914, 228).addBox(-6.0F, -11.14F, -17.45F, 12.0F, 5.0F, 16.0F)
                .texOffs(882, 261).addBox(-3.5F, -3.5F, -42.45F, 7.0F, 7.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_tail_tip.addOrReplaceChild("tt3", CubeListBuilder.create()
                .texOffs(490, 282).addBox(-2.5F, -4.5F, -3.5F, 5.0F, 9.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -12.96F, -5.4F, -0.4F, 0.0F, 0.0F));
        p_tail_tip.addOrReplaceChild("tt4", CubeListBuilder.create()
                .texOffs(1002, 261).addBox(-2.0F, -4.0F, -3.0F, 4.0F, 8.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -9.99F, -20.25F, -0.4F, 0.0F, 0.0F));
        PartDefinition p_scute = root.addOrReplaceChild("scute", CubeListBuilder.create()
                .texOffs(822, 0).addBox(-24.5F, -11.5F, -29.8F, 49.0F, 23.0F, 38.0F)
                .texOffs(864, 144).addBox(-18.0F, -17.92F, -18.9F, 36.0F, 11.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scute.addOrReplaceChild("sce2", CubeListBuilder.create()
                .texOffs(396, 144).addBox(-15.0F, -9.0F, -12.0F, 30.0F, 18.0F, 24.0F), PartPose.offsetAndRotation(0.0F, -4.32F, -32.4F, -0.34F, 0.0F, 0.0F));
        p_scute.addOrReplaceChild("sce3", CubeListBuilder.create()
                .texOffs(350, 228).addBox(-7.5F, -6.0F, -9.0F, 15.0F, 12.0F, 18.0F), PartPose.offsetAndRotation(0.0F, -11.88F, -51.3F, -0.34F, 0.0F, 0.0F));
        PartDefinition p_scute_horn = root.addOrReplaceChild("scute_horn", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-24.5F, -11.5F, -29.8F, 49.0F, 23.0F, 38.0F)
                .texOffs(0, 190).addBox(-18.0F, -17.92F, -18.9F, 36.0F, 11.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scute_horn.addOrReplaceChild("scn2", CubeListBuilder.create()
                .texOffs(362, 83).addBox(-15.0F, -9.0F, -16.5F, 30.0F, 18.0F, 33.0F), PartPose.offsetAndRotation(0.0F, -4.32F, -32.4F, -0.34F, 0.0F, 0.0F));
        p_scute_horn.addOrReplaceChild("scn3", CubeListBuilder.create()
                .texOffs(438, 190).addBox(-7.5F, -6.0F, -12.0F, 15.0F, 12.0F, 24.0F), PartPose.offsetAndRotation(0.0F, -12.83F, -55.08F, -0.34F, 0.0F, 0.0F));
        PartDefinition p_hump = root.addOrReplaceChild("hump", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-30.0F, -13.0F, -34.0F, 60.0F, 15.0F, 68.0F)
                .texOffs(174, 83).addBox(-22.0F, -17.5F, -25.0F, 44.0F, 5.0F, 50.0F)
                .texOffs(732, 190).addBox(-13.0F, -21.0F, -15.0F, 26.0F, 4.0F, 30.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hump.addOrReplaceChild("hs0", CubeListBuilder.create()
                .texOffs(210, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(514, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(6.898F, -4.0F, -34.12F, -0.3491F, -0.2244F, 0.0F));
        p_hump.addOrReplaceChild("hs1", CubeListBuilder.create()
                .texOffs(258, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(542, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(19.33F, -4.0F, -27.36F, -0.3491F, -0.6732F, 0.0F));
        p_hump.addOrReplaceChild("hs2", CubeListBuilder.create()
                .texOffs(306, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(570, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(27.93F, -4.0F, -15.19F, -0.3491F, -1.122F, 0.0F));
        p_hump.addOrReplaceChild("hs3", CubeListBuilder.create()
                .texOffs(354, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(598, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(31.0F, -4.0F, -2.143e-15F, -0.3491F, -1.571F, 0.0F));
        p_hump.addOrReplaceChild("hs4", CubeListBuilder.create()
                .texOffs(402, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(626, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(27.93F, -4.0F, 15.19F, -0.3491F, -2.02F, 0.0F));
        p_hump.addOrReplaceChild("hs5", CubeListBuilder.create()
                .texOffs(450, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(654, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(19.33F, -4.0F, 27.36F, -0.3491F, -2.468F, 0.0F));
        p_hump.addOrReplaceChild("hs6", CubeListBuilder.create()
                .texOffs(498, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(682, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(6.898F, -4.0F, 34.12F, -0.3491F, -2.917F, 0.0F));
        p_hump.addOrReplaceChild("hs7", CubeListBuilder.create()
                .texOffs(546, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(710, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-6.898F, -4.0F, 34.12F, -0.3491F, -3.366F, 0.0F));
        p_hump.addOrReplaceChild("hs8", CubeListBuilder.create()
                .texOffs(594, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(738, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-19.33F, -4.0F, 27.36F, -0.3491F, -3.815F, 0.0F));
        p_hump.addOrReplaceChild("hs9", CubeListBuilder.create()
                .texOffs(642, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(766, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-27.93F, -4.0F, 15.19F, -0.3491F, -4.264F, 0.0F));
        p_hump.addOrReplaceChild("hs10", CubeListBuilder.create()
                .texOffs(690, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(794, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-31.0F, -4.0F, 6.429e-15F, -0.3491F, -4.712F, 0.0F));
        p_hump.addOrReplaceChild("hs11", CubeListBuilder.create()
                .texOffs(738, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(822, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-27.93F, -4.0F, -15.19F, -0.3491F, -5.161F, 0.0F));
        p_hump.addOrReplaceChild("hs12", CubeListBuilder.create()
                .texOffs(786, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(850, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-19.33F, -4.0F, -27.36F, -0.3491F, -5.61F, 0.0F));
        p_hump.addOrReplaceChild("hs13", CubeListBuilder.create()
                .texOffs(834, 261).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(878, 282).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 5.0F, 8.0F), PartPose.offsetAndRotation(-6.898F, -4.0F, -34.12F, -0.3491F, -6.059F, 0.0F));
        PartDefinition p_charm = root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(976, 190).addBox(-9.0F, -9.0F, -4.0F, 18.0F, 18.0F, 5.0F)
                .texOffs(410, 282).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 4.0F)
                .texOffs(88, 300).addBox(-3.0F, -3.0F, -9.0F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_0", CubeListBuilder.create()
                .texOffs(980, 282).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_charm.addOrReplaceChild("cm_1", CubeListBuilder.create()
                .texOffs(1002, 282).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.047F));
        p_charm.addOrReplaceChild("cm_2", CubeListBuilder.create()
                .texOffs(0, 300).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.094F));
        p_charm.addOrReplaceChild("cm_3", CubeListBuilder.create()
                .texOffs(22, 300).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        p_charm.addOrReplaceChild("cm_4", CubeListBuilder.create()
                .texOffs(44, 300).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.189F));
        p_charm.addOrReplaceChild("cm_5", CubeListBuilder.create()
                .texOffs(66, 300).addBox(-4.0F, -13.0F, -2.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
