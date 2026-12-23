package IGoByJake.forlornfossil.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Written by tools/make_models.py; change the model there, not here. */
public final class DireMoleGeometry {
    private DireMoleGeometry() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-27.0F, -24.0F, -30.0F, 54.0F, 48.0F, 33.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(174, 0).addBox(-25.0F, -22.0F, -23.0F, 50.0F, 43.0F, 27.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(328, 0).addBox(-22.0F, -18.0F, -16.0F, 44.0F, 34.0F, 21.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_chest.addOrReplaceChild("ch_hump", CubeListBuilder.create()
                .texOffs(0, 81).addBox(-19.0F, -9.0F, -10.0F, 38.0F, 22.0F, 20.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -12.0F, -0.384F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(310, 81).addBox(-15.0F, -9.0F, -10.0F, 30.0F, 17.0F, 20.0F)
                .texOffs(198, 81).addBox(-19.0F, -13.0F, -6.0F, 38.0F, 22.0F, 18.0F)
                .texOffs(486, 81).addBox(0.5F, 5.0F, -11.0F, 5.0F, 7.0F, 2.0F)
                .texOffs(442, 123).addBox(-5.5F, 5.0F, -11.0F, 5.0F, 7.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(312, 123).addBox(-11.0F, 0.0F, -9.0F, 22.0F, 5.0F, 13.0F)
                .texOffs(456, 123).addBox(-8.0F, -2.0F, -8.6F, 16.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(382, 123).addBox(-5.0F, -5.0F, -2.0F, 10.0F, 10.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(490, 0).addBox(-3.5F, -3.5F, -2.0F, 7.0F, 7.0F, 3.0F)
                .texOffs(500, 81).addBox(-1.0F, -3.0F, -2.6F, 2.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler", CubeListBuilder.create()
                .texOffs(458, 0).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("feeler_tip", CubeListBuilder.create()
                .texOffs(412, 123).addBox(-1.5F, -1.5F, -11.0F, 3.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(116, 81).addBox(-8.0F, -8.0F, -21.0F, 16.0F, 16.0F, 25.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(410, 81).addBox(-9.0F, -8.0F, -17.0F, 18.0F, 16.0F, 20.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p_hand = root.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(132, 123).addBox(-10.0F, -5.0F, -11.0F, 20.0F, 10.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        p_hand.addOrReplaceChild("hn_0", CubeListBuilder.create()
                .texOffs(200, 123).addBox(-4.5F, -2.5F, -19.0F, 9.0F, 5.0F, 19.0F), PartPose.offsetAndRotation(-7.0F, 0.4F, -8.0F, -0.06981F, 0.1571F, 0.2793F));
        p_hand.addOrReplaceChild("hn_1", CubeListBuilder.create()
                .texOffs(0, 123).addBox(-4.5F, -2.5F, -25.0F, 9.0F, 5.0F, 25.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -8.0F, -0.06981F, 0.0F, 0.0F));
        p_hand.addOrReplaceChild("hn_2", CubeListBuilder.create()
                .texOffs(256, 123).addBox(-4.5F, -2.5F, -19.0F, 9.0F, 5.0F, 19.0F), PartPose.offsetAndRotation(7.0F, 0.4F, -8.0F, -0.06981F, -0.1571F, -0.2793F));
        root.addOrReplaceChild("clod", CubeListBuilder.create()
                .texOffs(68, 123).addBox(-8.0F, -6.0F, -8.0F, 16.0F, 12.0F, 16.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
