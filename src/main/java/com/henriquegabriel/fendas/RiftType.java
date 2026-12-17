package com.henriquegabriel.fendas;

import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Tipos de fenda: cada um tem seus bosses, monstros, corrupção e recompensa. */
public enum RiftType {
    ARDENTE("Fenda Ardente", "§6", Blocks.BLACKSTONE, Blocks.MAGMA_BLOCK,
            List.of("cataclysm:ignis", "cataclysm:netherite_monstrosity", "iceandfire:fire_dragon"),
            List.of("cataclysm:ignited_revenant", "cataclysm:ignited_berserker", "minecraft:blaze",
                    "minecraft:wither_skeleton"),
            List.of("cataclysm:ignitium_ingot*1-3", "cataclysm:burning_ashes*1-2", "minecraft:blaze_rod*4-8",
                    "minecraft:netherite_scrap*1-2@60", "cataclysm:lava_power_cell@25",
                    "iceandfire:dragonsteel_fire_ingot@30", "iceandfire:fire_dragon_heart@20"),
            List.of("cataclysm:ignited_berserker", "cataclysm:ignited_revenant", "cataclysm:netherite_ministrosity", "minecraft:wither_skeleton"),
            List.of("cataclysm:ignitium_ingot", "minecraft:blaze_rod*2-4", "cataclysm:burning_ashes@50", "minecraft:netherite_scrap@20"),
            ChatFormatting.GOLD,
            "As brasas da fenda se apagaram..."),
    GELIDA("Fenda Gélida", "§b", Blocks.PACKED_ICE, Blocks.BLUE_ICE,
            List.of("mowziesmobs:frostmaw", "iceandfire:ice_dragon"),
            List.of("minecraft:stray", "iceandfire:troll"),
            List.of("mowziesmobs:ice_crystal*1-2", "minecraft:diamond*2-4", "iceandfire:dragonbone*2-4@60",
                    "minecraft:blue_ice*8-16", "iceandfire:dragonsteel_ice_ingot@30"),
            List.of("iceandfire:troll", "minecraft:stray"),
            List.of("mowziesmobs:ice_crystal@50", "minecraft:diamond*1-2", "minecraft:blue_ice*4-8"),
            ChatFormatting.AQUA,
            "O gelo da fenda se partiu..."),
    DO_VAZIO("Fenda do Vazio", "§5", Blocks.SCULK, Blocks.CRYING_OBSIDIAN,
            List.of("cataclysm:ender_guardian", "cataclysm:the_harbinger", "cataclysm:ender_golem"),
            List.of("cataclysm:endermaptera", "minecraft:enderman", "minecraft:endermite"),
            List.of("cataclysm:void_shard*1-3", "minecraft:ender_pearl*4-8", "minecraft:diamond*1-3",
                    "cataclysm:enderite_ingot@30", "cataclysm:void_core@20", "minecraft:echo_shard@20"),
            List.of("cataclysm:ender_golem", "cataclysm:endermaptera", "minecraft:enderman"),
            List.of("cataclysm:void_shard", "minecraft:ender_pearl*2-4", "minecraft:diamond@40"),
            ChatFormatting.DARK_PURPLE,
            "O vazio da fenda se calou..."),
    ANCESTRAL("Fenda Ancestral", "§a", Blocks.MOSS_BLOCK, Blocks.MUD,
            List.of("mowziesmobs:ferrous_wroughtnaut", "mowziesmobs:umvuthi"),
            List.of("mowziesmobs:umvuthana_raptor", "mowziesmobs:foliaath", "mowziesmobs:grottol"),
            List.of("mowziesmobs:foliaath_seed*2-4", "mowziesmobs:naga_fang*1-2@60", "minecraft:emerald*6-12",
                    "mowziesmobs:glowing_jelly*2-4@50", "mowziesmobs:umvuthana_mask_bliss@10",
                    "mowziesmobs:umvuthana_mask_faith@10"),
            List.of("mowziesmobs:umvuthana_raptor", "mowziesmobs:foliaath", "mowziesmobs:umvuthana"),
            List.of("mowziesmobs:foliaath_seed*1-3", "minecraft:emerald*3-6", "mowziesmobs:naga_fang@30"),
            ChatFormatting.GREEN,
            "Os espíritos antigos da fenda descansaram..."),
    SOMBRIA("Fenda Sombria", "§7", Blocks.SOUL_SOIL, Blocks.SOUL_SAND,
            List.of("iceandfire:dread_lich", "iceandfire:dread_knight"),
            List.of("iceandfire:dread_thrall", "iceandfire:dread_ghoul", "iceandfire:dread_scuttler",
                    "minecraft:skeleton"),
            List.of("iceandfire:dread_shard*2-5", "iceandfire:ectoplasm*3-6", "minecraft:diamond*2-3",
                    "iceandfire:dread_key@10"),
            List.of("iceandfire:dread_ghoul", "iceandfire:dread_scuttler", "iceandfire:dread_thrall"),
            List.of("iceandfire:dread_shard*1-2", "iceandfire:ectoplasm*1-3"),
            ChatFormatting.GRAY,
            "A escuridão da fenda se dissipou...");

    public final String displayName;
    public final String color;
    public final Block corruption;
    public final Block corruptionRare;
    public final List<String> bosses;
    public final List<String> minions;
    public final List<String> rewards;
    public final List<String> elites;
    public final List<String> randomRewards;
    public final ChatFormatting glow;
    public final String closeMessage;

    RiftType(String displayName, String color, Block corruption, Block corruptionRare, List<String> bosses,
            List<String> minions, List<String> rewards, List<String> elites, List<String> randomRewards,
            ChatFormatting glow, String closeMessage) {
        this.displayName = displayName;
        this.color = color;
        this.corruption = corruption;
        this.corruptionRare = corruptionRare;
        this.bosses = bosses;
        this.minions = minions;
        this.rewards = rewards;
        this.elites = elites;
        this.randomRewards = randomRewards;
        this.glow = glow;
        this.closeMessage = closeMessage;
    }

    /**
     * Biomas padrão onde a fenda ALEATÓRIA deste tipo pode surgir: ids de bioma ou tags com "#".
     * As tags "c:" são as comuns do NeoForge, então biomas de outros mods também entram quando marcados nelas.
     */
    public List<String> defaultBiomes() {
        return switch (this) {
            case ARDENTE -> List.of("#c:is_desert", "#c:is_badlands", "#c:is_savanna");
            case GELIDA -> List.of("#c:is_snowy", "#c:is_icy", "#minecraft:is_taiga");
            case DO_VAZIO -> List.of("#c:is_plains", "#c:is_windswept", "#c:is_mushroom", "minecraft:meadow",
                    "minecraft:stony_peaks", "minecraft:stony_shore");
            case ANCESTRAL -> List.of("#c:is_jungle", "minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest",
                    "minecraft:old_growth_birch_forest", "minecraft:cherry_grove");
            case SOMBRIA -> List.of("#c:is_spooky", "#c:is_swamp", "#c:is_dead", "#c:is_wasteland");
        };
    }

    /** Nome usado no arquivo de configuração e no comando. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static RiftType byId(String id, RiftType fallback) {
        for (RiftType type : values()) {
            if (type.id().equals(id)) return type;
        }
        return fallback;
    }

    /** Descobre o tipo pelo boss (usado em /fenda criar). */
    public static RiftType forBoss(String bossId) {
        for (RiftType type : values()) {
            if (FendasConfig.bosses(type).contains(bossId)) return type;
        }
        return DO_VAZIO;
    }
}
