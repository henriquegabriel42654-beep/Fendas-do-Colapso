package com.henriquegabriel.fendas;

import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = FendasMod.MODID, dist = Dist.CLIENT)
public class FendasClient {
    public FendasClient(IEventBus modBus) {
        // A fenda não tem modelo ainda: ela é desenhada só com partículas.
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerEntityRenderer(FendasMod.RIFT.get(), NoopRenderer::new));
    }
}
