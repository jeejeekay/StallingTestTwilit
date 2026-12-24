package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.moon.Mirage;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** The same as the Crescent Ray, but it throws no shadow. */
public class MirageRenderer extends LooseRenderer<Mirage> {
    public MirageRenderer(EntityRendererProvider.Context context) {
        super(context, ClientSetup.of(ForlornFossil.CRESCENT_RAY), "crescent_ray", 0);
    }

    @Override
    protected boolean ready(Mirage e) {
        return e.tickCount > 1;
    }

    @Override
    protected float solid(Mirage e, float partial) {
        return e.solid(partial);
    }

    @Override
    protected void pieces(Mirage e, float partial, float age, Pieces.Sink out) {
        e.draw(partial, age, out);
    }
}
