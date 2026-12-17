package com.henriquegabriel.fendas.compat.jei;

import java.util.List;

import com.henriquegabriel.fendas.FendasConfig;
import com.henriquegabriel.fendas.NaturalRifts;
import com.henriquegabriel.fendas.RiftBiomes;
import com.henriquegabriel.fendas.RiftRewards;
import com.henriquegabriel.fendas.RiftType;

/** Uma página do JEI: um tipo de fenda, de território (com boss) ou aleatória (sem boss). */
public record RiftRecipe(RiftType type, boolean territory, List<String> mobs, List<String> bosses,
        List<RiftRewards.Entry> rewards, int waves, int waveSize, int experience, List<String> biomes) {

    /** Monta a página a partir da configuração, mostrando só criaturas e itens que existem no jogo. */
    public static RiftRecipe of(RiftType type, boolean territory) {
        List<? extends String> mobIds;
        if (territory) {
            mobIds = FendasConfig.minions(type);
        } else {
            // igual à fenda de verdade: sem elites configurados, usa os monstros comuns
            mobIds = FendasConfig.elites(type).isEmpty() ? FendasConfig.minions(type) : FendasConfig.elites(type);
        }
        return new RiftRecipe(type, territory,
                NaturalRifts.existing(mobIds),
                territory ? NaturalRifts.availableBosses(type) : List.of(),
                RiftRewards.forRift(type, territory),
                territory ? FendasConfig.WAVES.get() : FendasConfig.RANDOM_WAVES.get(),
                territory ? FendasConfig.WAVE_SIZE.get() : FendasConfig.RANDOM_WAVE_SIZE.get(),
                RiftRewards.experience(territory),
                // só as fendas aleatórias seguem a regra de bioma; lista vazia = qualquer bioma
                !territory && RiftBiomes.restricted(type)
                        ? FendasConfig.biomes(type).stream().map(String::valueOf).toList()
                        : List.of());
    }
}
