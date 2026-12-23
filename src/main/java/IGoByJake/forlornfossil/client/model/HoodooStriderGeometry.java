package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class HoodooStriderGeometry {
    private HoodooStriderGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_trunk = root.addOrReplaceChild("trunk", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.0F, -9.0F, -20.0F, 22.0F, 18.0F, 40.0F)
                .texOffs(150, 97).addBox(-7.0F, -11.0F, -14.0F, 14.0F, 3.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_trunk.addOrReplaceChild("tk_round", CubeListBuilder.create()
                .texOffs(124, 0).addBox(-10.0F, -10.0F, -18.0F, 20.0F, 20.0F, 35.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_trunk.addOrReplaceChild("tk_keel", CubeListBuilder.create()
                .texOffs(410, 58).addBox(-7.0F, -4.0F, -12.0F, 14.0F, 12.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -10.0F, 0.4538F, 0.0F, 0.0F));
        p_trunk.addOrReplaceChild("tk_heart", CubeListBuilder.create()
                .texOffs(208, 154).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 12.0F, -13.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_plume = root.addOrReplaceChild("plume", CubeListBuilder.create()
                .texOffs(330, 58).addBox(-4.0F, -1.0F, -30.0F, 8.0F, 2.0F, 32.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_plume.addOrReplaceChild("pl_tip", CubeListBuilder.create()
                .texOffs(282, 154).addBox(-3.0F, -0.9F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -30.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition p_cervical = root.addOrReplaceChild("cervical", CubeListBuilder.create()
                .texOffs(446, 129).addBox(-4.0F, -4.0F, -10.0F, 8.0F, 8.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_cervical.addOrReplaceChild("cv_ring", CubeListBuilder.create()
                .texOffs(484, 129).addBox(-4.4F, -4.4F, -2.0F, 9.0F, 9.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 129).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 10.0F, 15.0F)
                .texOffs(306, 154).addBox(4.2F, -4.0F, -6.0F, 2.0F, 3.0F, 4.0F)
                .texOffs(318, 154).addBox(-6.4F, -4.0F, -6.0F, 2.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_head.addOrReplaceChild("hd_top", CubeListBuilder.create()
                .texOffs(156, 129).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -1.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_hd_bill = p_head.addOrReplaceChild("hd_bill", CubeListBuilder.create()
                .texOffs(424, 97).addBox(-3.0F, -3.0F, -20.0F, 6.0F, 5.0F, 21.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -8.0F, 0.05236F, 0.0F, 0.0F));
        p_hd_bill.addOrReplaceChild("hd_bill2", CubeListBuilder.create()
                .texOffs(200, 129).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 18.0F), PartPose.offset(0.0F, -0.4F, -19.0F));
        p_head.addOrReplaceChild("hd_crest_l", CubeListBuilder.create()
                .texOffs(320, 97).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 3.0F, 24.0F), PartPose.offsetAndRotation(2.0F, -5.0F, 4.0F, -0.4189F, -0.1745F, 0.2443F));
        p_head.addOrReplaceChild("hd_crest_r", CubeListBuilder.create()
                .texOffs(372, 97).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 3.0F, 24.0F), PartPose.offsetAndRotation(-2.0F, -5.0F, 4.0F, -0.4189F, 0.1745F, -0.2443F));
        root.addOrReplaceChild("bill", CubeListBuilder.create()
                .texOffs(54, 129).addBox(-2.5F, -0.5F, -20.0F, 5.0F, 3.0F, 22.0F)
                .texOffs(478, 97).addBox(-1.5F, -0.3F, -33.0F, 3.0F, 2.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_drumstick = root.addOrReplaceChild("drumstick", CubeListBuilder.create()
                .texOffs(322, 0).addBox(-6.0F, -7.0F, -24.0F, 12.0F, 14.0F, 26.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_drumstick.addOrReplaceChild("ds_low", CubeListBuilder.create()
                .texOffs(0, 154).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 11.0F), PartPose.offset(0.0F, 0.0F, -22.0F));
        PartDefinition p_drum = root.addOrReplaceChild("drum", CubeListBuilder.create()
                .texOffs(470, 0).addBox(-5.5F, -5.5F, -10.0F, 11.0F, 11.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_drum.addOrReplaceChild("drum_o", CubeListBuilder.create()
                .texOffs(38, 154).addBox(-5.5F, -5.5F, -9.0F, 11.0F, 11.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_drum_pale = root.addOrReplaceChild("drum_pale", CubeListBuilder.create()
                .texOffs(286, 129).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_drum_pale.addOrReplaceChild("drum_pale_o", CubeListBuilder.create()
                .texOffs(478, 58).addBox(-5.0F, -5.0F, -9.0F, 10.0F, 10.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_drum_thin = root.addOrReplaceChild("drum_thin", CubeListBuilder.create()
                .texOffs(74, 154).addBox(-4.0F, -4.0F, -10.0F, 8.0F, 8.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_drum_thin.addOrReplaceChild("drum_thin_o", CubeListBuilder.create()
                .texOffs(152, 154).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_knee = root.addOrReplaceChild("knee", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_knee.addOrReplaceChild("kn", CubeListBuilder.create()
                .texOffs(108, 129).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_knee.addOrReplaceChild("kn2", CubeListBuilder.create()
                .texOffs(244, 129).addBox(-5.5F, -5.5F, -5.0F, 11.0F, 11.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_claw = root.addOrReplaceChild("claw", CubeListBuilder.create()
                .texOffs(110, 154).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 5.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_cl_0 = p_claw.addOrReplaceChild("cl_0", CubeListBuilder.create()
                .texOffs(326, 129).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.0F, -0.4887F, 0.0F));
        p_cl_0.addOrReplaceChild("cl_n0", CubeListBuilder.create()
                .texOffs(228, 154).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.3142F, 0.0F, 0.0F));
        PartDefinition p_cl_1 = p_claw.addOrReplaceChild("cl_1", CubeListBuilder.create()
                .texOffs(366, 129).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 16.0F), PartPose.offset(0.0F, -2.0F, -3.0F));
        p_cl_1.addOrReplaceChild("cl_n1", CubeListBuilder.create()
                .texOffs(246, 154).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.3142F, 0.0F, 0.0F));
        PartDefinition p_cl_2 = p_claw.addOrReplaceChild("cl_2", CubeListBuilder.create()
                .texOffs(406, 129).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.0F, 0.4887F, 0.0F));
        p_cl_2.addOrReplaceChild("cl_n2", CubeListBuilder.create()
                .texOffs(264, 154).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.3142F, 0.0F, 0.0F));
        p_claw.addOrReplaceChild("cl_b", CubeListBuilder.create()
                .texOffs(182, 154).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, -2.0F, 4.0F));
        PartDefinition p_wing = root.addOrReplaceChild("wing", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-3.0F, -5.0F, -37.0F, 5.0F, 9.0F, 39.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_wing.addOrReplaceChild("wg_f0", CubeListBuilder.create()
                .texOffs(276, 97).addBox(-1.0F, -4.0F, -19.0F, 2.0F, 8.0F, 20.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -5.0F, -1.292F, 0.0F, 0.0F));
        p_wing.addOrReplaceChild("wg_f1", CubeListBuilder.create()
                .texOffs(230, 97).addBox(-1.0F, -4.0F, -20.0F, 2.0F, 8.0F, 21.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -12.0F, -1.239F, 0.0F, 0.0F));
        p_wing.addOrReplaceChild("wg_f2", CubeListBuilder.create()
                .texOffs(102, 97).addBox(-1.0F, -4.0F, -21.0F, 2.0F, 8.0F, 22.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -19.0F, -1.187F, 0.0F, 0.0F));
        p_wing.addOrReplaceChild("wg_f3", CubeListBuilder.create()
                .texOffs(52, 97).addBox(-1.0F, -4.0F, -22.0F, 2.0F, 8.0F, 23.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -26.0F, -1.134F, 0.0F, 0.0F));
        p_wing.addOrReplaceChild("wg_f4", CubeListBuilder.create()
                .texOffs(0, 97).addBox(-1.0F, -4.0F, -23.0F, 2.0F, 8.0F, 24.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -33.0F, -1.082F, 0.0F, 0.0F));
        PartDefinition p_pinion = root.addOrReplaceChild("pinion", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_pinion.addOrReplaceChild("pn_0", CubeListBuilder.create()
                .texOffs(398, 0).addBox(-1.0F, -3.0F, -34.0F, 2.0F, 6.0F, 34.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -2.0F, -1.082F, 0.0F, 0.0F));
        p_pinion.addOrReplaceChild("pn_1", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-1.0F, -3.0F, -33.0F, 2.0F, 6.0F, 33.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -5.0F, -0.8727F, 0.0F, 0.0F));
        p_pinion.addOrReplaceChild("pn_2", CubeListBuilder.create()
                .texOffs(70, 58).addBox(-1.0F, -3.0F, -32.0F, 2.0F, 6.0F, 32.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -8.0F, -0.6632F, 0.0F, 0.0F));
        p_pinion.addOrReplaceChild("pn_3", CubeListBuilder.create()
                .texOffs(138, 58).addBox(-1.0F, -3.0F, -31.0F, 2.0F, 6.0F, 31.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -11.0F, -0.4538F, 0.0F, 0.0F));
        p_pinion.addOrReplaceChild("pn_4", CubeListBuilder.create()
                .texOffs(204, 58).addBox(-1.0F, -3.0F, -30.0F, 2.0F, 6.0F, 30.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -14.0F, -0.2443F, 0.0F, 0.0F));
        p_pinion.addOrReplaceChild("pn_5", CubeListBuilder.create()
                .texOffs(268, 58).addBox(-1.0F, -3.0F, -29.0F, 2.0F, 6.0F, 29.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -17.0F, -0.03491F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
