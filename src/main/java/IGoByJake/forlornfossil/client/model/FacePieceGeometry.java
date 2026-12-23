package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class FacePieceGeometry {
    private FacePieceGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_piece0 = root.addOrReplaceChild("piece0", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_fp_horn0 = p_piece0.addOrReplaceChild("fp_horn0", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 14.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.1745F, 0.0F, 0.2443F));
        PartDefinition p_fp_hb0 = p_fp_horn0.addOrReplaceChild("fp_hb0", CubeListBuilder.create()
                .texOffs(96, 38).addBox(-4.0F, -15.0F, -4.0F, 8.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.2094F, 0.7854F, 0.0F));
        p_fp_hb0.addOrReplaceChild("fp_hc0", CubeListBuilder.create()
                .texOffs(232, 0).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 14.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition p_piece2 = root.addOrReplaceChild("piece2", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_fp_frill0 = p_piece2.addOrReplaceChild("fp_frill0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-14.0F, -30.0F, -3.0F, 28.0F, 32.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.1396F, 0.0F, -0.1745F));
        p_fp_frill0.addOrReplaceChild("fp_fs0", CubeListBuilder.create()
                .texOffs(160, 38).addBox(-7.0F, -7.0F, -3.5F, 14.0F, 14.0F, 7.0F), PartPose.offsetAndRotation(6.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_fp_frill0.addOrReplaceChild("fp_fe0", CubeListBuilder.create()
                .texOffs(20, 64).addBox(-5.0F, -5.0F, -2.5F, 10.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(-9.0F, -24.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_piece1 = root.addOrReplaceChild("piece1", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_fp_horn1 = p_piece1.addOrReplaceChild("fp_horn1", CubeListBuilder.create()
                .texOffs(48, 38).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 14.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.1745F, 0.0F, -0.2443F));
        PartDefinition p_fp_hb1 = p_fp_horn1.addOrReplaceChild("fp_hb1", CubeListBuilder.create()
                .texOffs(128, 38).addBox(-4.0F, -15.0F, -4.0F, 8.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.2094F, 0.7854F, 0.0F));
        p_fp_hb1.addOrReplaceChild("fp_hc1", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-2.5F, -13.0F, -2.5F, 5.0F, 14.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition p_piece3 = root.addOrReplaceChild("piece3", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_fp_frill1 = p_piece3.addOrReplaceChild("fp_frill1", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-14.0F, -30.0F, -3.0F, 28.0F, 32.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.1396F, 0.0F, 0.1745F));
        p_fp_frill1.addOrReplaceChild("fp_fs1", CubeListBuilder.create()
                .texOffs(202, 38).addBox(-7.0F, -7.0F, -3.5F, 14.0F, 14.0F, 7.0F), PartPose.offsetAndRotation(-6.0F, -30.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_fp_frill1.addOrReplaceChild("fp_fe1", CubeListBuilder.create()
                .texOffs(50, 64).addBox(-5.0F, -5.0F, -2.5F, 10.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(9.0F, -24.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition p_piece4 = root.addOrReplaceChild("piece4", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition p_fp_beak = p_piece4.addOrReplaceChild("fp_beak", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
        p_fp_beak.addOrReplaceChild("fp_bk", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-12.0F, -12.0F, -4.0F, 24.0F, 24.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        p_fp_beak.addOrReplaceChild("fp_ridge", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-4.0F, -14.0F, -4.0F, 8.0F, 26.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -12.0F, -4.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
