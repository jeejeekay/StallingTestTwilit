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
        float partial = age - e.tickCount, rate = e.turnRate(partial);
        // feet step for the ground covered and for every degree turned, so it never slides round on the spot
        walk(swing * 0.42F + e.turnedInAll(partial) * 0.085F, Math.max(Math.min(1, amount), Math.min(0.8F, Math.abs(rate) / 4.5F)));
        turn(e, rate, headYaw, partial);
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
            case "sweep" -> sweep(stage, p);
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

    /** A turn runs through the body: head, neck and chest go first, the hips lean and follow, the tail comes last. */
    private void turn(FossilBoss e, float rate, float headYaw, float partial) {
        float look = Mth.clamp(headYaw, -70, 70) * DEG;
        chest.yRot += look * 0.16F;
        neck.yRot += look * 0.3F;
        neck2.yRot += look * 0.24F;
        head.yRot += look * 0.2F;
        head.zRot += look * 0.12F;
        float lean = Mth.clamp(rate * 0.022F, -0.2F, 0.2F);
        body.zRot -= lean;
        for (int i = 0; i < 2; i++) thigh[i].zRot += lean;          // the feet stay flat while the body leans
        float hips = Mth.clamp(e.yawAgo(2.5F, partial) * DEG, -0.35F, 0.35F);
        body.yRot += hips;                                         // hips a little behind, chest makes up for it
        torso.yRot -= hips * 0.6F;
        chest.yRot -= hips * 0.4F;
        body.y += Math.min(1, Math.abs(rate) / 6) * 2.5F;            // sinks to push off
        float before = e.yawAgo(2.5F, partial);
        for (int i = 0; i < 6; i++) {                              // each piece of tail points where the one in front of it was
            float then = e.yawAgo(2.5F + (i + 1) * 1.7F, partial);
            tail[i].yRot += Mth.clamp((then - before) * DEG, -0.5F, 0.5F);
            before = then;
        }
    }

    /** Coil, whip, unwind. The hips throw the tail, and the throw travels out along it. */
    private void sweep(Stage stage, float p) {
        float t = stage == Stage.WINDUP ? ease(p) : 1 + (stage == Stage.ACTIVE ? p : 1 + p);      // 0-1 coil, 1-2 whip, 2-3 unwind
        float hips = sweepAt(t, 0);
        body.yRot += hips * 0.75F;
        torso.yRot -= hips * 0.45F;
        chest.yRot -= hips * 0.35F;
        neck.yRot -= hips * 0.3F;
        head.yRot -= hips * 0.25F;
        body.zRot += hips * 0.16F;
        for (int i = 0; i < 6; i++) {
            tail[i].yRot += sweepAt(t - 0.07F * (i + 1), 0) * 0.52F;
            tail[i].xRot += (t < 2 ? Math.min(1, t) : 3 - t) * 0.05F;
        }
        for (int i = 0; i < 2; i++) {                              // plants one foot, steps round with the other
            float s = i == 0 ? 1 : -1;
            thigh[i].yRot -= hips * 0.55F;
            thigh[i].xRot += s * hips * 0.35F;
            shin[i].xRot += Math.max(0, s * hips) * 0.5F;
        }
        crouch((t < 1 ? t : t < 2 ? 1 - 0.4F * (t - 1) : 0.6F * (3 - t)) * 0.7F);
    }

    private static float sweepAt(float t, float rest) {
        if (t <= 0) return rest;
        if (t < 1) return -ease(t) * 0.8F;
        if (t < 2) return -0.8F + 2.1F * ease(t - 1);
        return t < 3 ? 1.3F * (1 - ease(t - 2)) : rest;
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
