package com.henriquegabriel.fendas;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;

/**
 * Identifica os monstros e bosses que saíram de uma fenda.
 * Eles não queimam no sol e os trolls do Ice and Fire não viram pedra (ver o pacote mixin).
 */
public final class RiftMobs {
    public static final String TAG = "fendasdocolapso.mob";

    private RiftMobs() {
    }

    public static boolean isRiftMob(Entity entity) {
        if (entity == null) return false;
        if (entity.getTags().contains(TAG)) return true;
        // monstros de versões antigas do mod não têm a tag, mas estão no time da fenda
        return entity.getTeam() instanceof PlayerTeam team && team.getName().startsWith("fendas_");
    }
}
