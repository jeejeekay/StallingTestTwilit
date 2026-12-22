package IGoByJake.forlornfossil.client.model;

import IGoByJake.forlornfossil.boss.BossMove.Stage;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Poses the fossil from the move it is making: wind-up, move, recovery. All angles are added to the resting pose. */
public class FossilModel extends HierarchicalModel<FossilBoss> {
    private static final float DEG = Mth.DEG_TO_RAD;
    private final ModelPart root, body, torso, chest, neck, neck2, head, jaw, mask, frill, heart, ribsL, ribsR;
    private final ModelPart[] thigh, shin, ankle, foot, arm, forearm, tail = new ModelPart[6];

    public FossilModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        torso = body.getChild("torso");
        chest = torso.getChild("chest");
        neck = chest.getChild("neck");
        neck2 = neck.getChild("neck2");
        head = neck2.getChild("head");
        jaw = head.getChild("jaw");
        mask = head.getChild("mask");
        frill = mask.getChild("frill");
        heart = chest.getChild("heart");
        ribsL = chest.getChild("ribs_l");
        ribsR = chest.getChild("ribs_r");
        thigh = pair(body, body, "thigh_");
        shin = pair(thigh[0], thigh[1], "shin_");
        ankle = pair(shin[0], shin[1], "ankle_");
        foot = pair(ankle[0], ankle[1], "foot_");
        arm = pair(chest, chest, "arm_");
        forearm = pair(arm[0], arm[1], "forearm_");
        ModelPart t = body;
        for (int i = 0; i < 6; i++) tail[i] = t = t.getChild("tail" + i);
    }

    private static ModelPart[] pair(ModelPart l, ModelPart r, String name) {
        return new ModelPart[]{l.getChild(name + "l"), r.getChild(name + "r")};
    }

    @Override
    public ModelPart root() {
        return root;
    }

    static float ease(float t) {
        return t * t * (3 - 2 * t);
    }

    /** How deep in a held pose it is: eases in over the wind-up, holds, eases out over the recovery. */
    private static float hold(Stage stage, float p) {
        return stage == Stage.WINDUP ? ease(p) : stage == Stage.ACTIVE ? 1 : 1 - ease(p);
    }

    @Override
    public void setupAnim(FossilBoss e, float swing, float amount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        mask.visible = e.hasMask();
        heart.zRot = age * 0.08F;
        float breath = Mth.sin(age * 0.07F);
        chest.xRot += breath * 0.02F;
        neck.xRot += breath * 0.03F;
        for (int i = 0; i < 6; i++) {
            tail[i].yRot += Mth.sin(age * 0.06F - i * 0.6F) * 0.07F;
            tail[i].xRot += Mth.sin(age * 0.045F - i * 0.5F) * 0.03F;
        }
        jaw.xRot += 0.03F + breath * 0.03F;
        walk(swing * 0.42F, Math.min(1, amount));
        if (!e.hasMask()) {                                        // sightless: the head sways, listening
            head.yRot += Mth.sin(age * 0.09F) * 0.35F;
            head.zRot += Mth.sin(age * 0.09F + 0.7F) * 0.25F;
            chest.xRot += 0.08F;
        }
        if (e.move() == null) return;
        Stage stage = e.stage();
        float p = e.stageProgress(age - e.tickCount), h = hold(stage, p);
        switch (e.move().id) {
            case "wake" -> wake(stage, p, age);
            case "charge" -> {
                lowerFace(h);
                if (stage == Stage.WINDUP) {                       // paws the ground
                    float s = Mth.sin(p * Mth.PI * 6);
                    thigh[0].xRot += Math.max(0, s) * 0.55F;
                    shin[0].xRot += Math.max(0, -s) * 0.5F;
                    body.z += h * 5;
                    frill.xRot -= h * 0.25F;
                }
            }
            case "stagger" -> {
                float in = stage == Stage.WINDUP ? 1 : h;
                lowerFace(in);
                head.zRot += Mth.sin(age * 0.5F) * 0.16F * in;
                body.zRot += Mth.sin(age * 0.25F) * 0.05F * in;
                jaw.xRot += 0.35F * in;
                crouch(in * 0.6F);
            }
            case "sweep" -> {
                float turn = stage == Stage.WINDUP ? -ease(p) * 0.9F : stage == Stage.ACTIVE ? -0.9F + ease(p) * (Mth.TWO_PI + 0.9F) : 0;
                body.yRot += turn;
                float bend = stage == Stage.RECOVER ? 0 : stage == Stage.WINDUP ? ease(p) : 1 - p * 0.5F;
                for (int i = 0; i < 6; i++) tail[i].yRot -= bend * 0.22F * (stage == Stage.WINDUP ? -1 : 1);
                crouch(bend * 0.4F);
            }
            case "stomp" -> {
                float up = stage == Stage.WINDUP ? ease(p) : stage == Stage.ACTIVE ? Math.max(0, 1 - p * 9) : 0;
                rear(up);
                if (stage == Stage.ACTIVE) crouch((1 - p) * 0.8F);
            }
            case "rattle", "shriek", "death" -> {
                float roar = stage == Stage.WINDUP ? ease(p) * 0.6F : stage == Stage.ACTIVE ? 1 : 1 - ease(p);
                if (e.move().id.equals("death")) fallApart(stage, p, age);
                neck.xRot -= roar * 0.45F;
                head.xRot -= roar * 0.25F;
                jaw.xRot += roar * (0.6F + Mth.sin(age * 2.4F) * 0.08F);
                for (int i = 0; i < 6; i++) tail[i].yRot += Mth.sin(age * 1.6F - i) * 0.12F * roar;
                arm[0].zRot -= roar * 0.5F;
                arm[1].zRot += roar * 0.5F;
                frill.xRot += Mth.sin(age * 2.4F) * 0.05F * roar;
            }
            case "curl" -> fold(ease(p));
            case "unfurl" -> {
                if (stage == Stage.WINDUP) fold(1 - ease(Mth.clamp(p * 2 - 1, 0, 1)));
                else {
                    jaw.xRot += h * 0.7F;
                    neck.xRot -= h * 0.4F;
                }
            }
            case "pounce" -> {
                if (stage == Stage.WINDUP) {
                    crouch(ease(p));
                    body.z += p * 6;
                } else if (stage == Stage.ACTIVE) reach(1);
                else crouch(1 - ease(p));
            }
            case "lodged" -> {                                     // claws in the wall, ribs sprung open round the heart
                reach(h);
                float pull = Mth.sin(age * 0.9F) * h;
                body.xRot += pull * 0.05F;
                head.xRot -= pull * 0.15F;
                ribsL.zRot -= h * 0.75F;
                ribsR.zRot += h * 0.75F;
                float beat = 1 + h * 0.35F + Math.max(0, Mth.sin(age * 0.7F)) * 0.25F * h;
                heart.xScale = heart.yScale = heart.zScale = beat;
                heart.y += h * 4;
            }
            case "swipe" -> {
                float a = stage == Stage.WINDUP ? -ease(p) : stage == Stage.ACTIVE ? -1 + 2.2F * ease(p) : 1.2F * (1 - ease(p));
                for (int i = 0; i < 2; i++) {
                    float s = i == 0 ? 1 : -1;
                    arm[i].xRot -= 0.9F * Math.abs(a);
                    arm[i].zRot += s * a * -0.9F;
                    forearm[i].xRot += 0.7F * Math.abs(a);
                }
                torso.xRot += a * 0.2F;
            }
            default -> {
            }
        }
    }

    private void walk(float s, float a) {
        for (int i = 0; i < 2; i++) {
            float at = s + i * Mth.PI, lift = Math.max(0, Mth.cos(at));
            thigh[i].xRot -= Mth.sin(at) * 0.6F * a;
            shin[i].xRot += lift * 0.7F * a;
            ankle[i].xRot -= lift * 0.35F * a;
            foot[i].xRot += (Mth.sin(at) * 0.5F - lift * 0.2F) * a;
        }
        body.y += Mth.cos(s * 2) * 1.6F * a;
        body.zRot += Mth.sin(s) * 0.05F * a;
        chest.yRot += Mth.sin(s) * 0.07F * a;
        neck.xRot += Mth.cos(s * 2) * 0.05F * a;
        for (int i = 0; i < 6; i++) tail[i].yRot += Mth.sin(s - i * 0.5F) * 0.07F * a;
    }

    /** Face to the ground, flat side forward. */
    private void lowerFace(float a) {
        torso.xRot += a * 0.24F;
        chest.xRot += a * 0.22F;
        neck.xRot += a * 0.62F;
        neck2.xRot += a * 0.22F;
        head.xRot -= a * 1.22F;
        for (int i = 0; i < 6; i++) tail[i].xRot += a * 0.07F;
        arm[0].xRot += a * 0.6F;
        arm[1].xRot += a * 0.6F;
    }

    private void crouch(float a) {
        body.y += a * 9;
        for (int i = 0; i < 2; i++) {
            thigh[i].xRot -= a * 0.42F;
            shin[i].xRot += a * 0.72F;
            ankle[i].xRot -= a * 0.3F;
        }
    }

    private void rear(float a) {
        body.xRot -= a * 0.5F;
        body.y -= a * 3;
        for (int i = 0; i < 2; i++) thigh[i].xRot += a * 0.5F;
        arm[0].xRot -= a * 0.6F;
        arm[1].xRot -= a * 0.6F;
        tail[0].xRot += a * 0.35F;
    }

    private void reach(float a) {
        body.xRot -= a * 0.32F;
        for (int i = 0; i < 2; i++) {
            arm[i].xRot -= a * 1.35F;
            forearm[i].xRot += a * 1.05F;
            thigh[i].xRot += a * 0.32F;
        }
        neck.xRot -= a * 0.2F;
        jaw.xRot += a * 0.5F;
    }

    private void fold(float a) {
        crouch(a);
        torso.xRot += a * 0.9F;
        chest.xRot += a * 0.9F;
        neck.xRot += a * 0.9F;
        neck2.xRot += a * 0.7F;
        for (int i = 0; i < 6; i++) tail[i].xRot -= a * 0.55F;
        body.xRot += a * 1.2F;
    }

    private void wake(Stage stage, float p, float age) {
        float down = stage == Stage.WINDUP ? 1 - ease(p) : 0;
        body.y += down * 74;                                       // up out of the dust
        body.xRot -= down * 0.5F;
        if (stage == Stage.WINDUP) body.xRot += Mth.sin(age * 1.7F) * 0.03F;
        else {
            float r = stage == Stage.ACTIVE ? 1 : 1 - ease(p);
            neck.xRot -= r * 0.45F;
            jaw.xRot += r * (0.55F + Mth.sin(age * 2.4F) * 0.08F);
            frill.xRot -= r * 0.2F;
        }
    }

    private void fallApart(Stage stage, float p, float age) {
        float a = stage == Stage.WINDUP ? 0 : stage == Stage.ACTIVE ? p : 1;
        if (stage == Stage.WINDUP) body.zRot += Mth.sin(age * 2) * 0.04F;
        crouch(Math.min(1, a * 2));
        body.y += a * a * 34;
        ribsL.zRot -= a * 1.1F;
        ribsR.zRot += a * 1.1F;
        neck.xRot += a * 1.5F;
        head.zRot += a * 0.9F;
        for (int i = 0; i < 6; i++) tail[i].xRot -= a * 0.16F;
        arm[0].zRot -= a;
        arm[1].zRot += a;
        float beat = Math.max(0.05F, 1 - a);
        heart.xScale = heart.yScale = heart.zScale = beat;
    }
}
