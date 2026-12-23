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
                .texOffs(224, 203).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_anchor = root.addOrReplaceChild("anchor", CubeListBuilder.create()
                .texOffs(62, 118).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 26.0F)
                .texOffs(442, 260).addBox(-7.0F, -2.0F, 7.0F, 14.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_anchor.addOrReplaceChild("an_ring", CubeListBuilder.create()
                .texOffs(322, 260).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, 0.0F, 0.7854F, 0.0F));
        p_anchor.addOrReplaceChild("an_l", CubeListBuilder.create()
                .texOffs(104, 225).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 14.0F)
                .texOffs(282, 260).addBox(-3.0F, -2.5F, 9.0F, 6.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(1.0F, 0.0F, -13.0F, 0.0F, 0.8378F, 0.0F));
        p_anchor.addOrReplaceChild("an_r", CubeListBuilder.create()
                .texOffs(138, 225).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 14.0F)
                .texOffs(302, 260).addBox(-3.0F, -2.5F, 9.0F, 6.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(-1.0F, 0.0F, -13.0F, 0.0F, -0.8378F, 0.0F));
        PartDefinition p_harpoon = root.addOrReplaceChild("harpoon", CubeListBuilder.create()
                .texOffs(224, 48).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 34.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_harpoon.addOrReplaceChild("hp_tip", CubeListBuilder.create()
                .texOffs(346, 260).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -15.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(0, 178).addBox(-4.0F, -3.0F, -9.0F, 8.0F, 7.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("bubble", CubeListBuilder.create()
                .texOffs(76, 149).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_mote = root.addOrReplaceChild("mote", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_mote.addOrReplaceChild("mt_a", CubeListBuilder.create()
                .texOffs(52, 260).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        p_mote.addOrReplaceChild("mt_b", CubeListBuilder.create()
                .texOffs(76, 260).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.7854F));
        root.addOrReplaceChild("panel", CubeListBuilder.create()
                .texOffs(0, 149).addBox(-5.0F, -1.0F, -14.0F, 10.0F, 1.0F, 28.0F)
                .texOffs(430, 0).addBox(-1.0F, -0.5F, -18.0F, 2.0F, 1.0F, 36.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_scrap = root.addOrReplaceChild("scrap", CubeListBuilder.create()
                .texOffs(0, 203).addBox(-6.0F, -5.0F, -7.0F, 12.0F, 9.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_scrap.addOrReplaceChild("sc_a", CubeListBuilder.create()
                .texOffs(50, 203).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 18.0F), PartPose.offsetAndRotation(3.0F, -4.0F, 2.0F, 0.3491F, 0.5236F, 0.6981F));
        PartDefinition p_slab = root.addOrReplaceChild("slab", CubeListBuilder.create()
                .texOffs(298, 149).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 10.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_slab.addOrReplaceChild("sl_a", CubeListBuilder.create()
                .texOffs(388, 178).addBox(-7.0F, -5.0F, -7.0F, 14.0F, 9.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.6981F, 0.2443F));
        PartDefinition p_gale = root.addOrReplaceChild("gale", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, -2.0F, -22.0F, 4.0F, 4.0F, 40.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_gale.addOrReplaceChild("gl_0", CubeListBuilder.create()
                .texOffs(476, 260).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, -14.0F));
        p_gale.addOrReplaceChild("gl_1", CubeListBuilder.create()
                .texOffs(0, 273).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 0.8727F));
        p_gale.addOrReplaceChild("gl_2", CubeListBuilder.create()
                .texOffs(32, 273).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 1.745F));
        p_gale.addOrReplaceChild("gl_3", CubeListBuilder.create()
                .texOffs(64, 273).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 10.0F, 0.0F, 0.0F, 2.618F));
        PartDefinition p_spore = root.addOrReplaceChild("spore", CubeListBuilder.create()
                .texOffs(292, 225).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_spore.addOrReplaceChild("sp_o", CubeListBuilder.create()
                .texOffs(324, 225).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.7854F, 0.0F));
        PartDefinition p_acid = root.addOrReplaceChild("acid", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_acid.addOrReplaceChild("ac_o", CubeListBuilder.create()
                .texOffs(356, 225).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.5236F, 0.0F));
        PartDefinition p_splinter = root.addOrReplaceChild("splinter", CubeListBuilder.create()
                .texOffs(444, 178).addBox(-1.5F, -0.5F, -11.0F, 3.0F, 1.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_splinter.addOrReplaceChild("sn_o", CubeListBuilder.create()
                .texOffs(220, 225).addBox(-1.5F, -0.5F, -8.0F, 3.0F, 1.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        PartDefinition p_filing = root.addOrReplaceChild("filing", CubeListBuilder.create()
                .texOffs(244, 149).addBox(-1.5F, -1.5F, -12.0F, 3.0F, 3.0F, 24.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_filing.addOrReplaceChild("fl_o", CubeListBuilder.create()
                .texOffs(370, 260).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_clinker = root.addOrReplaceChild("clinker", CubeListBuilder.create()
                .texOffs(292, 178).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_clinker.addOrReplaceChild("ck_o", CubeListBuilder.create()
                .texOffs(94, 203).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3491F, 0.7854F, 0.1745F));
        PartDefinition p_berg = root.addOrReplaceChild("berg", CubeListBuilder.create()
                .texOffs(268, 84).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_berg.addOrReplaceChild("bg_o", CubeListBuilder.create()
                .texOffs(132, 149).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6109F, 0.5236F, 0.0F));
        root.addOrReplaceChild("icicle", CubeListBuilder.create()
                .texOffs(264, 203).addBox(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 16.0F)
                .texOffs(234, 260).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("toadstool", CubeListBuilder.create()
                .texOffs(304, 203).addBox(-4.0F, -4.0F, -12.0F, 8.0F, 8.0F, 12.0F)
                .texOffs(296, 48).addBox(-14.0F, -14.0F, -20.0F, 28.0F, 28.0F, 7.0F)
                .texOffs(462, 84).addBox(-10.0F, -10.0F, -24.0F, 20.0F, 20.0F, 5.0F)
                .texOffs(466, 149).addBox(-11.0F, -11.0F, -13.2F, 22.0F, 22.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mirror", CubeListBuilder.create()
                .texOffs(32, 225).addBox(-7.0F, -7.0F, -4.0F, 14.0F, 14.0F, 4.0F)
                .texOffs(364, 244).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 9.0F)
                .texOffs(0, 48).addBox(-12.0F, -2.0F, -42.0F, 24.0F, 4.0F, 32.0F)
                .texOffs(302, 118).addBox(-10.0F, -3.0F, -40.0F, 20.0F, 1.0F, 28.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mirror_lit", CubeListBuilder.create()
                .texOffs(68, 225).addBox(-7.0F, -7.0F, -4.0F, 14.0F, 14.0F, 4.0F)
                .texOffs(390, 244).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 9.0F)
                .texOffs(112, 48).addBox(-12.0F, -2.0F, -42.0F, 24.0F, 4.0F, 32.0F)
                .texOffs(398, 118).addBox(-10.0F, -3.0F, -40.0F, 20.0F, 1.0F, 28.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_knot = root.addOrReplaceChild("knot", CubeListBuilder.create()
                .texOffs(388, 225).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_knot.addOrReplaceChild("kt_0", CubeListBuilder.create()
                .texOffs(52, 178).addBox(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_knot.addOrReplaceChild("kt_1", CubeListBuilder.create()
                .texOffs(132, 178).addBox(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.047F, 0.8727F, 0.6981F));
        p_knot.addOrReplaceChild("kt_2", CubeListBuilder.create()
                .texOffs(212, 178).addBox(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.094F, 1.745F, 1.396F));
        PartDefinition p_iceblock = root.addOrReplaceChild("iceblock", CubeListBuilder.create()
                .texOffs(332, 84).addBox(-13.0F, -13.0F, -6.0F, 26.0F, 26.0F, 6.0F)
                .texOffs(366, 48).addBox(-13.0F, -13.0F, -40.0F, 26.0F, 26.0F, 8.0F)
                .texOffs(434, 48).addBox(-13.0F, -13.0F, -33.0F, 6.0F, 6.0F, 28.0F)
                .texOffs(136, 84).addBox(8.0F, -13.0F, -33.0F, 5.0F, 5.0F, 28.0F)
                .texOffs(202, 84).addBox(-13.0F, 8.0F, -33.0F, 5.0F, 5.0F, 28.0F)
                .texOffs(0, 84).addBox(7.0F, 7.0F, -33.0F, 6.0F, 6.0F, 28.0F)
                .texOffs(24, 260).addBox(-3.0F, -12.0F, -14.0F, 5.0F, 3.0F, 9.0F)
                .texOffs(484, 225).addBox(-12.0F, -2.0F, -31.0F, 3.0F, 5.0F, 10.0F)
                .texOffs(484, 203).addBox(9.0F, 0.0F, -16.0F, 3.0F, 4.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_iceblock.addOrReplaceChild("ib_o", CubeListBuilder.create()
                .texOffs(362, 149).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -38.0F, 0.2094F, 0.0F, 0.4189F));
        PartDefinition p_stilt = root.addOrReplaceChild("stilt", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_stilt.addOrReplaceChild("st_0", CubeListBuilder.create()
                .texOffs(0, 118).addBox(-11.0F, -11.0F, -9.0F, 22.0F, 22.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_stilt.addOrReplaceChild("st_1", CubeListBuilder.create()
                .texOffs(188, 149).addBox(-9.5F, -9.5F, -9.0F, 19.0F, 19.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, 0.0F, 0.0F, 0.5411F));
        p_stilt.addOrReplaceChild("st_2", CubeListBuilder.create()
                .texOffs(122, 118).addBox(-10.5F, -10.5F, -9.0F, 21.0F, 21.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -18.0F, 0.0F, 0.0F, 1.082F));
        p_stilt.addOrReplaceChild("st_3", CubeListBuilder.create()
                .texOffs(414, 149).addBox(-8.5F, -8.5F, -9.0F, 17.0F, 17.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -27.0F, 0.0F, 0.0F, 1.623F));
        PartDefinition p_cocoon = root.addOrReplaceChild("cocoon", CubeListBuilder.create()
                .texOffs(270, 0).addBox(-8.0F, -8.0F, -26.0F, 16.0F, 16.0F, 24.0F)
                .texOffs(254, 260).addBox(-3.0F, -9.0F, -18.0F, 6.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_cocoon.addOrReplaceChild("co_o", CubeListBuilder.create()
                .texOffs(184, 0).addBox(-8.0F, -8.0F, -14.0F, 16.0F, 16.0F, 27.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_satellite = root.addOrReplaceChild("satellite", CubeListBuilder.create()
                .texOffs(350, 0).addBox(-9.0F, -9.0F, -11.0F, 18.0F, 18.0F, 22.0F)
                .texOffs(416, 244).addBox(-4.0F, -4.0F, -16.0F, 8.0F, 8.0F, 5.0F)
                .texOffs(96, 273).addBox(-2.0F, -2.0F, 11.0F, 4.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_satellite.addOrReplaceChild("sa_l", CubeListBuilder.create()
                .texOffs(62, 244).addBox(0.0F, -7.0F, -1.0F, 26.0F, 14.0F, 1.0F), PartPose.offset(9.0F, 0.0F, 0.0F));
        p_satellite.addOrReplaceChild("sa_r", CubeListBuilder.create()
                .texOffs(116, 244).addBox(-26.0F, -7.0F, -1.0F, 26.0F, 14.0F, 1.0F), PartPose.offset(-9.0F, 0.0F, 0.0F));
        PartDefinition p_lodestone = root.addOrReplaceChild("lodestone", CubeListBuilder.create()
                .texOffs(68, 84).addBox(-12.0F, -12.0F, -10.0F, 24.0F, 24.0F, 10.0F)
                .texOffs(0, 0).addBox(-9.0F, -9.0F, -40.0F, 18.0F, 18.0F, 30.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_lodestone.addOrReplaceChild("lo_o", CubeListBuilder.create()
                .texOffs(340, 178).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -42.0F, 0.0F, 0.0F, 0.7854F));
        root.addOrReplaceChild("vent", CubeListBuilder.create()
                .texOffs(182, 118).addBox(-12.0F, -12.0F, -6.0F, 24.0F, 24.0F, 6.0F)
                .texOffs(446, 203).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("vent_lid", CubeListBuilder.create()
                .texOffs(138, 203).addBox(-9.0F, -9.0F, -2.0F, 18.0F, 18.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("frozen1", CubeListBuilder.create()
                .texOffs(382, 203).addBox(-5.0F, -6.0F, -3.0F, 10.0F, 14.0F, 6.0F)
                .texOffs(420, 225).addBox(-4.0F, -14.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("frozen2", CubeListBuilder.create()
                .texOffs(242, 118).addBox(-6.0F, -4.0F, -9.0F, 12.0F, 12.0F, 18.0F)
                .texOffs(32, 244).addBox(-4.0F, -8.0F, -14.0F, 8.0F, 9.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("frozen3", CubeListBuilder.create()
                .texOffs(414, 203).addBox(-5.0F, -6.0F, -3.0F, 10.0F, 14.0F, 6.0F)
                .texOffs(452, 225).addBox(-4.0F, -14.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet", CubeListBuilder.create()
                .texOffs(268, 244).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 5.0F, 8.0F)
                .texOffs(172, 273).addBox(-3.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(180, 273).addBox(1.0F, -9.0F, -4.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(494, 178).addBox(-8.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F)
                .texOffs(494, 244).addBox(4.0F, -6.0F, -8.0F, 4.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("crablet_limb", CubeListBuilder.create()
                .texOffs(110, 273).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling", CubeListBuilder.create()
                .texOffs(442, 244).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 9.0F)
                .texOffs(160, 273).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("mothling_limb", CubeListBuilder.create()
                .texOffs(172, 260).addBox(-4.0F, -0.5F, -9.0F, 9.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("dustlet", CubeListBuilder.create()
                .texOffs(100, 260).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(304, 244).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("dustlet_limb", CubeListBuilder.create()
                .texOffs(394, 260).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling", CubeListBuilder.create()
                .texOffs(170, 244).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 8.0F)
                .texOffs(188, 273).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 2.0F, 1.0F)
                .texOffs(502, 48).addBox(-4.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F)
                .texOffs(152, 273).addBox(1.0F, -7.0F, -3.0F, 3.0F, 5.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("batling_limb", CubeListBuilder.create()
                .texOffs(226, 244).addBox(-4.0F, -0.5F, -12.0F, 9.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("sporeling", CubeListBuilder.create()
                .texOffs(0, 260).addBox(-3.0F, -9.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(172, 225).addBox(-6.0F, -14.0F, -6.0F, 12.0F, 5.0F, 12.0F)
                .texOffs(508, 260).addBox(-2.0F, -7.0F, -3.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(198, 273).addBox(1.0F, -7.0F, -3.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("sporeling_limb", CubeListBuilder.create()
                .texOffs(124, 273).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt", CubeListBuilder.create()
                .texOffs(180, 203).addBox(-3.0F, -5.0F, -8.0F, 6.0F, 4.0F, 16.0F)
                .texOffs(208, 260).addBox(-3.5F, -5.5F, -13.0F, 7.0F, 4.0F, 6.0F)
                .texOffs(336, 244).addBox(-1.0F, -5.5F, -6.0F, 2.0F, 1.0F, 12.0F)
                .texOffs(468, 244).addBox(-1.5F, -4.0F, 8.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("newt_limb", CubeListBuilder.create()
                .texOffs(138, 273).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("icebound", CubeListBuilder.create()
                .texOffs(0, 225).addBox(-5.0F, -24.0F, -3.0F, 10.0F, 13.0F, 6.0F)
                .texOffs(0, 244).addBox(-4.0F, -32.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(506, 0).addBox(-2.5F, -29.0F, -4.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(506, 118).addBox(0.5F, -29.0F, -4.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(124, 260).addBox(-8.0F, -24.0F, -9.0F, 3.0F, 3.0F, 9.0F)
                .texOffs(148, 260).addBox(5.0F, -24.0F, -9.0F, 3.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("icebound_limb", CubeListBuilder.create()
                .texOffs(258, 225).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_snowcalf = root.addOrReplaceChild("snowcalf", CubeListBuilder.create()
                .texOffs(396, 84).addBox(-7.0F, -19.0F, -9.0F, 14.0F, 12.0F, 19.0F)
                .texOffs(344, 203).addBox(-5.0F, -20.0F, -16.0F, 10.0F, 11.0F, 9.0F)
                .texOffs(494, 118).addBox(-1.5F, -14.0F, -18.0F, 3.0F, 9.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_snowcalf.addOrReplaceChild("sn_l", CubeListBuilder.create()
                .texOffs(410, 260).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(3.0F, -11.0F, -16.0F, 0.0F, -0.1745F, 0.0F));
        p_snowcalf.addOrReplaceChild("sn_r", CubeListBuilder.create()
                .texOffs(426, 260).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(-3.0F, -11.0F, -16.0F, 0.0F, 0.1745F, 0.0F));
        root.addOrReplaceChild("snowcalf_limb", CubeListBuilder.create()
                .texOffs(198, 244).addBox(-2.5F, -2.5F, -8.0F, 5.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
