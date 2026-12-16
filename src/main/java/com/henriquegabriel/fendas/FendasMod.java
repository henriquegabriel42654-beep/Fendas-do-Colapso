package com.henriquegabriel.fendas;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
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

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    /** Um núcleo de fenda para cada tipo. */
    public static final Map<RiftType, DeferredItem<RiftCoreItem>> CORES = new EnumMap<>(RiftType.class);

    static {
        for (RiftType type : RiftType.values()) {
            CORES.put(type, ITEMS.register("nucleo_" + type.id(),
                    () -> new RiftCoreItem(type, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC))));
        }
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("fendas",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID))
                    .icon(() -> new ItemStack(CORES.get(RiftType.DO_VAZIO).get()))
                    .displayItems((parameters, output) -> CORES.values().forEach(core -> output.accept(core.get())))
                    .build());

    public FendasMod(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, FendasConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(NaturalRifts::onServerTick);
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                FendaCommand.register(event.getDispatcher(), event.getBuildContext()));
    }
}
