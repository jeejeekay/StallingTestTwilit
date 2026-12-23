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
                .texOffs(0, 221).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_anchor = root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(452, 64).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 26.0F)
                .texOffs(104, 271).addBox(-7.0F, -2.0F, 7.0F, 14.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_anchor.addOrReplaceChild("an_ring", CubeListBuilder.create()
                .texOffs(0, 271).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, 0.0F, 0.7854F, 0.0F));
        p_anchor.addOrReplaceChild("an_l", CubeListBuilder.create()
                .texOffs(332, 221).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 14.0F)
                .texOffs(418, 258).addBox(-3.0F, -2.5F, 9.0F, 6.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -13.0F, 0.0F, 0.8378F, 0.0F));
        p_anchor.addOrReplaceChild("an_r", CubeListBuilder.create()
                .texOffs(366, 221).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 14.0F)
                .texOffs(438, 258).addBox(-3.0F, -2.5F, 9.0F, 6.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -13.0F, 0.0F, -0.8378F, 0.0F));
        PartDefinition p_harpoon = root.addOrReplaceChild("harpoon", CubeListBuilder.create()
                .texOffs(380, 64).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_harpoon.addOrReplaceChild("hp_tip", CubeListBuilder.create()
                .texOffs(24, 271).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -15.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(172, 169).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 7.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("bubble", CubeListBuilder.create()
                .texOffs(388, 139).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_mote = root.addOrReplaceChild("mote", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_mote.addOrReplaceChild("mt_a", CubeListBuilder.create()
                .texOffs(188, 258).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_mote.addOrReplaceChild("mt_b", CubeListBuilder.create()
                .texOffs(212, 258).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.7854F));
        root.addOrReplaceChild("panel", CubeListBuilder.create()
                .texOffs(312, 139).addBox(-5.0F, -1.0F, -14.0F, 10.0F, 1.0F, 28.0F)
                .texOffs(80, 64).addBox(-1.0F, -0.5F, -18.0F, 2.0F, 1.0F, 36.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_scrap = root.addOrReplaceChild("scrap", CubeListBuilder.create()
                .texOffs(280, 197).addBox(-6.0F, -5.0F, -7.0F, 12.0F, 9.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scrap.addOrReplaceChild("sc_a", CubeListBuilder.create()
                .texOffs(330, 197).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 18.0F), PartPose.offsetAndRotation(3.0F, -4.0F, 2.0F, 0.3491F, 0.5236F, 0.6981F));
        PartDefinition p_slab = root.addOrReplaceChild("slab", CubeListBuilder.create()
                .texOffs(56, 169).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 10.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_slab.addOrReplaceChild("sl_a", CubeListBuilder.create()
                .texOffs(128, 197).addBox(-7.0F, -5.0F, -7.0F, 14.0F, 9.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.6981F, 0.2443F));
        PartDefinition p_gale = root.addOrReplaceChild("gale", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-2.0F, -2.0F, -22.0F, 4.0F, 4.0F, 40.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_gale.addOrReplaceChild("gl_0", CubeListBuilder.create()
                .texOffs(138, 271).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, -14.0F));
        p_gale.addOrReplaceChild("gl_1", CubeListBuilder.create()
                .texOffs(170, 271).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 0.8727F));
        p_gale.addOrReplaceChild("gl_2", CubeListBuilder.create()
                .texOffs(202, 271).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 1.745F));
        p_gale.addOrReplaceChild("gl_3", CubeListBuilder.create()
                .texOffs(234, 271).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 10.0F, 0.0F, 0.0F, 2.618F));
        PartDefinition p_spore = root.addOrReplaceChild("spore", CubeListBuilder.create()
                .texOffs(34, 241).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_spore.addOrReplaceChild("sp_o", CubeListBuilder.create()
                .texOffs(66, 241).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.7854F, 0.0F));
        PartDefinition p_acid = root.addOrReplaceChild("acid", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_acid.addOrReplaceChild("ac_o", CubeListBuilder.create()
                .texOffs(98, 241).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.5236F, 0.0F));
        PartDefinition p_splinter = root.addOrReplaceChild("splinter", CubeListBuilder.create()
                .texOffs(184, 197).addBox(-1.5F, -0.5F, -11.0F, 3.0F, 1.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_splinter.addOrReplaceChild("sn_o", CubeListBuilder.create()
                .texOffs(448, 221).addBox(-1.5F, -0.5F, -8.0F, 3.0F, 1.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        PartDefinition p_filing = root.addOrReplaceChild("filing", CubeListBuilder.create()
                .texOffs(458, 104).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_filing.addOrReplaceChild("fl_o", CubeListBuilder.create()
                .texOffs(48, 271).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_clinker = root.addOrReplaceChild("clinker", CubeListBuilder.create()
                .texOffs(434, 169).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_clinker.addOrReplaceChild("ck_o", CubeListBuilder.create()
                .texOffs(374, 197).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3491F, 0.7854F, 0.1745F));
        PartDefinition p_berg = root.addOrReplaceChild("berg", CubeListBuilder.create()
                .texOffs(206, 104).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_berg.addOrReplaceChild("bg_o", CubeListBuilder.create()
                .texOffs(444, 139).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6109F, 0.5236F, 0.0F));
        root.addOrReplaceChild("icicle", CubeListBuilder.create()
                .texOffs(40, 221).addBox(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 16.0F)
                .texOffs(370, 258).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("toadstool", CubeListBuilder.create()
                .texOffs(80, 221).addBox(-4.0F, -4.0F, -12.0F, 8.0F, 8.0F, 12.0F)
                .texOffs(0, 104).addBox(-14.0F, -14.0F, -20.0F, 28.0F, 28.0F, 7.0F)
                .texOffs(224, 169).addBox(-10.0F, -10.0F, -24.0F, 20.0F, 20.0F, 5.0F)
                .texOffs(234, 197).addBox(-11.0F, -11.0F, -13.2F, 22.0F, 22.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mirror", CubeListBuilder.create()
                .texOffs(260, 221).addBox(-7.0F, -7.0F, -4.0F, 14.0F, 14.0F, 4.0F)
                .texOffs(486, 221).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 9.0F)
                .texOffs(156, 64).addBox(-12.0F, -2.0F, -42.0F, 24.0F, 4.0F, 32.0F)
                .texOffs(120, 139).addBox(-10.0F, -3.0F, -40.0F, 20.0F, 1.0F, 28.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mirror_lit", CubeListBuilder.create()
                .texOffs(296, 221).addBox(-7.0F, -7.0F, -4.0F, 14.0F, 14.0F, 4.0F)
                .texOffs(60, 258).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 9.0F)
                .texOffs(268, 64).addBox(-12.0F, -2.0F, -42.0F, 24.0F, 4.0F, 32.0F)
                .texOffs(216, 139).addBox(-10.0F, -3.0F, -40.0F, 20.0F, 1.0F, 28.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_knot = root.addOrReplaceChild("knot", CubeListBuilder.create()
                .texOffs(130, 241).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_knot.addOrReplaceChild("kt_0", CubeListBuilder.create()
                .texOffs(274, 169).addBox(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_knot.addOrReplaceChild("kt_1", CubeListBuilder.create()
                .texOffs(354, 169).addBox(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.047F, 0.8727F, 0.6981F));
        p_knot.addOrReplaceChild("kt_2", CubeListBuilder.create()
                .texOffs(0, 197).addBox(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.094F, 1.745F, 1.396F));
        PartDefinition p_iceblock = root.addOrReplaceChild("iceblock", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-13.0F, -13.0F, -38.0F, 26.0F, 26.0F, 38.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_iceblock.addOrReplaceChild("ib_o", CubeListBuilder.create()
                .texOffs(70, 104).addBox(-9.0F, -9.0F, -14.0F, 18.0F, 18.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -30.0F, 0.2094F, 0.0F, 0.4189F));
        PartDefinition p_stilt = root.addOrReplaceChild("stilt", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_stilt.addOrReplaceChild("st_0", CubeListBuilder.create()
                .texOffs(336, 104).addBox(-11.0F, -11.0F, -9.0F, 22.0F, 22.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_stilt.addOrReplaceChild("st_1", CubeListBuilder.create()
                .texOffs(0, 169).addBox(-9.5F, -9.5F, -9.0F, 19.0F, 19.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, 0.0F, 0.0F, 0.5411F));
        p_stilt.addOrReplaceChild("st_2", CubeListBuilder.create()
                .texOffs(398, 104).addBox(-10.5F, -10.5F, -9.0F, 21.0F, 21.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -18.0F, 0.0F, 0.0F, 1.082F));
        p_stilt.addOrReplaceChild("st_3", CubeListBuilder.create()
                .texOffs(120, 169).addBox(-8.5F, -8.5F, -9.0F, 17.0F, 17.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -27.0F, 0.0F, 0.0F, 1.623F));
        PartDefinition p_cocoon = root.addOrReplaceChild("cocoon", CubeListBuilder.create()
                .texOffs(398, 0).addBox(-8.0F, -8.0F, -26.0F, 16.0F, 16.0F, 24.0F)
                .texOffs(390, 258).addBox(-3.0F, -9.0F, -18.0F, 6.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_cocoon.addOrReplaceChild("co_o", CubeListBuilder.create()
                .texOffs(312, 0).addBox(-8.0F, -8.0F, -14.0F, 16.0F, 16.0F, 27.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_satellite = root.addOrReplaceChild("satellite", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-9.0F, -9.0F, -11.0F, 18.0F, 18.0F, 22.0F)
                .texOffs(86, 258).addBox(-4.0F, -4.0F, -16.0F, 8.0F, 8.0F, 5.0F)
                .texOffs(266, 271).addBox(-2.0F, -2.0F, 11.0F, 4.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_satellite.addOrReplaceChild("sa_l", CubeListBuilder.create()
                .texOffs(258, 241).addBox(0.0F, -7.0F, -1.0F, 26.0F, 14.0F, 1.0F), PartPose.offset(9.0F, 0.0F, 0.0F));
        p_satellite.addOrReplaceChild("sa_r", CubeListBuilder.create()
                .texOffs(312, 241).addBox(-26.0F, -7.0F, -1.0F, 26.0F, 14.0F, 1.0F), PartPose.offset(-9.0F, 0.0F, 0.0F));
        PartDefinition p_lodestone = root.addOrReplaceChild("lodestone", CubeListBuilder.create()
                .texOffs(138, 104).addBox(-12.0F, -12.0F, -10.0F, 24.0F, 24.0F, 10.0F)
                .texOffs(128, 0).addBox(-9.0F, -9.0F, -40.0F, 18.0F, 18.0F, 30.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_lodestone.addOrReplaceChild("lo_o", CubeListBuilder.create()
                .texOffs(80, 197).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -42.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("vent", CubeListBuilder.create()
                .texOffs(0, 139).addBox(-12.0F, -12.0F, -6.0F, 24.0F, 24.0F, 6.0F)
                .texOffs(190, 221).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("vent_lid", CubeListBuilder.create()
                .texOffs(418, 197).addBox(-9.0F, -9.0F, -2.0F, 18.0F, 18.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("frozen1", CubeListBuilder.create()
                .texOffs(478, 0).addBox(-5.0F, -6.0F, -3.0F, 10.0F, 14.0F, 6.0F)
                .texOffs(162, 241).addBox(-4.0F, -14.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("frozen2", CubeListBuilder.create()
                .texOffs(60, 139).addBox(-6.0F, -4.0F, -9.0F, 12.0F, 12.0F, 18.0F)
                .texOffs(482, 169).addBox(-4.0F, -8.0F, -14.0F, 8.0F, 9.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("frozen3", CubeListBuilder.create()
                .texOffs(158, 221).addBox(-5.0F, -6.0F, -3.0F, 10.0F, 14.0F, 6.0F)
                .texOffs(194, 241).addBox(-4.0F, -14.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet", CubeListBuilder.create()
                .texOffs(464, 241).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 5.0F, 8.0F)
                .texOffs(334, 271).addBox(-3.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(342, 271).addBox(1.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(458, 258).addBox(-8.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F)
                .texOffs(476, 258).addBox(4.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet_limb", CubeListBuilder.create()
                .texOffs(280, 271).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling", CubeListBuilder.create()
                .texOffs(112, 258).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 9.0F)
                .texOffs(322, 271).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling_limb", CubeListBuilder.create()
                .texOffs(308, 258).addBox(-4.0F, -0.5F, -9.0F, 9.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("dustlet", CubeListBuilder.create()
                .texOffs(236, 258).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(0, 258).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("dustlet_limb", CubeListBuilder.create()
                .texOffs(494, 258).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling", CubeListBuilder.create()
                .texOffs(366, 241).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 8.0F)
                .texOffs(350, 271).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 2.0F, 1.0F)
                .texOffs(504, 197).addBox(-4.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F)
                .texOffs(500, 241).addBox(1.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling_limb", CubeListBuilder.create()
                .texOffs(422, 241).addBox(-4.0F, -0.5F, -12.0F, 9.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("sporeling", CubeListBuilder.create()
                .texOffs(164, 258).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(400, 221).addBox(-6.0F, -14.0F, -6.0F, 12.0F, 5.0F, 12.0F)
                .texOffs(508, 241).addBox(-2.0F, -7.0F, -3.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(372, 271).addBox(1.0F, -7.0F, -3.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("sporeling_limb", CubeListBuilder.create()
                .texOffs(294, 271).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt", CubeListBuilder.create()
                .texOffs(460, 197).addBox(-3.0F, -5.0F, -8.0F, 6.0F, 4.0F, 16.0F)
                .texOffs(344, 258).addBox(-3.5F, -5.5F, -13.0F, 7.0F, 4.0F, 6.0F)
                .texOffs(32, 258).addBox(-1.0F, -5.5F, -6.0F, 2.0F, 1.0F, 12.0F)
                .texOffs(138, 258).addBox(-1.5F, -4.0F, 8.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_limb", CubeListBuilder.create()
                .texOffs(308, 271).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("icebound", CubeListBuilder.create()
                .texOffs(228, 221).addBox(-5.0F, -24.0F, -3.0F, 10.0F, 13.0F, 6.0F)
                .texOffs(226, 241).addBox(-4.0F, -32.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(360, 271).addBox(-2.5F, -29.0F, -4.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(366, 271).addBox(0.5F, -29.0F, -4.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(260, 258).addBox(-8.0F, -24.0F, -9.0F, 3.0F, 3.0F, 9.0F)
                .texOffs(284, 258).addBox(5.0F, -24.0F, -9.0F, 3.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("icebound_limb", CubeListBuilder.create()
                .texOffs(0, 241).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_snowcalf = root.addOrReplaceChild("snowcalf", CubeListBuilder.create()
                .texOffs(270, 104).addBox(-7.0F, -19.0F, -9.0F, 14.0F, 12.0F, 19.0F)
                .texOffs(120, 221).addBox(-5.0F, -20.0F, -16.0F, 10.0F, 11.0F, 9.0F)
                .texOffs(500, 139).addBox(-1.5F, -14.0F, -18.0F, 3.0F, 9.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_snowcalf.addOrReplaceChild("sn_l", CubeListBuilder.create()
                .texOffs(72, 271).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(3.0F, -11.0F, -16.0F, 0.0F, -0.1745F, 0.0F));
        p_snowcalf.addOrReplaceChild("sn_r", CubeListBuilder.create()
                .texOffs(88, 271).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(-3.0F, -11.0F, -16.0F, 0.0F, 0.1745F, 0.0F));
        root.addOrReplaceChild("snowcalf_limb", CubeListBuilder.create()
                .texOffs(394, 241).addBox(-2.5F, -2.5F, -8.0F, 5.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
