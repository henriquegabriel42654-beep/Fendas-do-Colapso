package com.henriquegabriel.fendas;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(FendasMod.MODID)
public class FendasMod {
    public static final String MODID = "fendasdocolapso";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<RiftEntity>> RIFT =
            ENTITIES.register("fenda", () -> EntityType.Builder.<RiftEntity>of(RiftEntity::new, MobCategory.MISC)
                    .sized(1.0F, 2.0F)
                    .clientTrackingRange(8)
                    .build("fenda"));

    public FendasMod(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, FendasConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(NaturalRifts::onServerTick);
        ENTITIES.register(modBus);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                FendaCommand.register(event.getDispatcher(), event.getBuildContext()));
    }
}
