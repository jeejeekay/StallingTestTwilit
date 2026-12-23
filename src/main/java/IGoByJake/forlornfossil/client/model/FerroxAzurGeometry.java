package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class FerroxAzurGeometry {
    private FerroxAzurGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9.0F, -10.0F, -11.0F, 18.0F, 19.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-8.0F, -9.0F, -10.0F, 16.0F, 17.0F, 19.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(148, 0).addBox(-8.5F, -9.5F, -5.0F, 17.0F, 17.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(202, 0).addBox(-6.0F, -7.0F, -8.0F, 12.0F, 14.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(72, 64).addBox(-4.0F, -4.0F, -7.0F, 8.0F, 9.0F, 11.0F)
                .texOffs(74, 85).addBox(-3.0F, -2.0F, -13.0F, 6.0F, 6.0F, 7.0F)
                .texOffs(100, 85).addBox(-5.0F, -6.0F, -7.0F, 10.0F, 3.0F, 9.0F, new CubeDeformation(0.06F))
                .texOffs(248, 0).addBox(3.4F, -2.0F, -5.0F, 1.0F, 2.0F, 3.0F)
                .texOffs(246, 64).addBox(-4.4F, -2.0F, -5.0F, 1.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 85).addBox(-2.4F, -0.5F, -11.0F, 5.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("ear", CubeListBuilder.create()
                .texOffs(84, 100).addBox(-1.5F, -0.5F, -7.0F, 3.0F, 1.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_l = root.addOrReplaceChild("horn_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hr_0l = p_horn_l.addOrReplaceChild("hr_0l", CubeListBuilder.create()
                .texOffs(224, 40).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 13.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 1.292F));
        PartDefinition p_hr_1l = p_hr_0l.addOrReplaceChild("hr_1l", CubeListBuilder.create()
                .texOffs(110, 64).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 12.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 1.082F, 0.0F, -0.384F));
        PartDefinition p_hr_2l = p_hr_1l.addOrReplaceChild("hr_2l", CubeListBuilder.create()
                .texOffs(166, 64).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 1.187F, 0.0F, -0.1396F));
        p_hr_2l.addOrReplaceChild("hr_3l", CubeListBuilder.create()
                .texOffs(34, 85).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 1.047F, 0.0F, 0.2793F));
        PartDefinition p_horn_r = root.addOrReplaceChild("horn_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hr_0r = p_horn_r.addOrReplaceChild("hr_0r", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 13.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, -1.292F));
        PartDefinition p_hr_1r = p_hr_0r.addOrReplaceChild("hr_1r", CubeListBuilder.create()
                .texOffs(138, 64).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 12.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 1.082F, 0.0F, 0.384F));
        PartDefinition p_hr_2r = p_hr_1r.addOrReplaceChild("hr_2r", CubeListBuilder.create()
                .texOffs(190, 64).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 1.187F, 0.0F, 0.1396F));
        p_hr_2r.addOrReplaceChild("hr_3r", CubeListBuilder.create()
                .texOffs(54, 85).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 1.047F, 0.0F, -0.2793F));
        root.addOrReplaceChild("bristle", CubeListBuilder.create()
                .texOffs(138, 85).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 2.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2.5F, -2.5F, -18.0F, 5.0F, 5.0F, 19.0F)
                .texOffs(32, 64).addBox(-4.0F, -4.0F, -10.0F, 8.0F, 8.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(96, 40).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 18.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("thigh", CubeListBuilder.create()
                .texOffs(48, 40).addBox(-3.0F, -3.0F, -17.0F, 6.0F, 6.0F, 18.0F)
                .texOffs(140, 40).addBox(-4.5F, -4.5F, -10.0F, 9.0F, 9.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(182, 40).addBox(-2.0F, -2.0F, -16.0F, 4.0F, 4.0F, 17.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hock", CubeListBuilder.create()
                .texOffs(214, 64).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hoof", CubeListBuilder.create()
                .texOffs(202, 85).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 4.0F, 7.0F)
                .texOffs(106, 100).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hind_hoof", CubeListBuilder.create()
                .texOffs(228, 85).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 4.0F, 7.0F)
                .texOffs(122, 100).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(64, 100).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-2.5F, -2.0F, -5.0F, 5.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("charm", CubeListBuilder.create()
                .texOffs(22, 100).addBox(-8.0F, -2.0F, -2.0F, 16.0F, 5.0F, 5.0F)
                .texOffs(162, 85).addBox(-8.0F, -9.0F, -2.0F, 5.0F, 7.0F, 5.0F)
                .texOffs(182, 85).addBox(3.0F, -9.0F, -2.0F, 5.0F, 7.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
