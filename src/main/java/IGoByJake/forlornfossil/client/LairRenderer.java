package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.LairBoss;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Any boss that knows where its own pieces go ({@link LairBoss#draw}). */
public class LairRenderer<T extends LairBoss> extends LooseRenderer<T> {
    private final String name;
    private final Map<String, ResourceLocation> skins = new HashMap<>();

    public LairRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name, float shadow) {
        super(context, layer, name, shadow);
        this.name = name;
    }

    @Override
    protected boolean ready(T e) {
        return e.tickCount > 1;
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return skins.computeIfAbsent(e.skin(), s -> texture(name + s));
    }

    @Override
    protected ResourceLocation glow(T e) {
        return skins.computeIfAbsent(e.skin() + "_glow", s -> texture(name + s));
    }

    @Override
    protected void pieces(T e, float partial, float age, Pieces.Sink out) {
        e.draw(partial, age, out);
    }
}
