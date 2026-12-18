package com.henriquegabriel.fendas;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.logging.LogUtils;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/** Regra de bioma das fendas aleatórias. As fendas de território não passam por aqui. */
public final class RiftBiomes {
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private RiftBiomes() {
    }

    /** A regra está ligada e o tipo tem uma lista de biomas (lista vazia = qualquer bioma). */
    public static boolean restricted(RiftType type) {
        return FendasConfig.RANDOM_BIOMES.get() && !FendasConfig.biomes(type).isEmpty();
    }

    /** O bioma está na lista do tipo (ou o tipo não tem restrição). */
    public static boolean allows(RiftType type, Holder<Biome> biome) {
        return !restricted(type) || matches(biome, FendasConfig.biomes(type));
    }

    /** Dos tipos candidatos, os que podem surgir neste bioma. */
    public static List<RiftType> typesFor(Holder<Biome> biome, Collection<RiftType> candidates) {
        return candidates.stream().filter(type -> allows(type, biome)).toList();
    }

    /** Confere o bioma contra ids ("minecraft:desert") e tags ("#c:is_desert"). */
    public static boolean matches(Holder<Biome> biome, List<? extends String> entries) {
        for (Object raw : entries) {
            String entry = String.valueOf(raw).trim();
            boolean tag = entry.startsWith("#");
            ResourceLocation id = ResourceLocation.tryParse(tag ? entry.substring(1) : entry);
            if (id == null) {
                if (WARNED.add(entry)) LogUtils.getLogger().warn("[Fendas] Bioma invalido na configuracao (ignorado): {}", entry);
                continue;
            }
            if (tag ? biome.is(TagKey.create(Registries.BIOME, id)) : biome.is(id)) return true;
        }
        return false;
    }
}
