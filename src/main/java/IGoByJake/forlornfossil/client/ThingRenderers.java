package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Everything a boss throws, plants, spawns or sets alight. The solid ones share one model of loose pieces ("things"). */
public final class ThingRenderers {
    private ThingRenderers() {
    }

    private interface Draws<T> {
        void draw(T e, float partial, float age, Pieces.Sink out);
    }

    private static class Thing<T extends Entity> extends LooseRenderer<T> {
        private final Draws<T> how;

        Thing(EntityRendererProvider.Context context, float shadow, Draws<T> how) {
            super(context, ClientSetup.THINGS, "things", shadow);
            this.how = how;
        }

        @Override
        protected void pieces(T e, float partial, float age, Pieces.Sink out) {
            how.draw(e, partial, age, out);
        }

        @Override
        protected RenderType look(T e, ResourceLocation texture) {
            return e instanceof Shot s && s.kind() == Shot.Kind.FROTH ? RenderType.entityTranslucent(texture) : super.look(e, texture);
        }
    }

    public static EntityRenderer<Shot> shot(EntityRendererProvider.Context c) {
        return new Thing<>(c, 0.3F, Shot::draw);
    }

    public static EntityRenderer<Prop> prop(EntityRendererProvider.Context c) {
        return new Thing<>(c, 0.8F, Prop::draw);
    }

    public static EntityRenderer<Critter> critter(EntityRendererProvider.Context c) {
        return new Thing<>(c, 0.4F, Critter::draw);
    }

    /** Only a mark and lifted ground are drawn; everything else about a field is particles. */
    public static class Fields extends Thing<Field> {
        public Fields(EntityRendererProvider.Context context) {
            super(context, 0, Field::draw);
        }

        @Override
        public void render(Field e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            if (e.kind() == Field.MARK) Warning.draw(e.level(), e.getPosition(partial), e.side(), e.reach(), e.done(partial), e.tickCount, pose, buffers);
            else if (e.kind() == Field.LANE) Warning.lane(e, partial, pose, buffers);
            else if (e.kind() == Field.FAN) Warning.fan(e, partial, pose, buffers);
            else if (e.kind() == Field.HEAP || e.kind() == Field.RIPPLE) super.render(e, yaw, partial, pose, buffers, light);
        }
    }

    /** Particles, all of it: see {@link Ray}. */
    public static class Rays extends EntityRenderer<Ray> {
        public Rays(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(Ray e) {
            return LooseRenderer.texture("things");
        }

        @Override
        public void render(Ray e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        }
    }
}
