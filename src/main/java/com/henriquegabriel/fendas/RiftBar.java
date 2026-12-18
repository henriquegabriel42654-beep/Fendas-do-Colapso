package com.henriquegabriel.fendas;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;

/** Barra de vida da fenda, com cor e formato próprios para cada tipo. */
public class RiftBar {
    private static final double SHOW_DISTANCE = 64.0;

    private final ServerBossEvent event;

    public RiftBar(RiftType type) {
        this.event = new ServerBossEvent(Component.literal(type.displayName), color(type), overlay(type));
    }

    private static BossEvent.BossBarColor color(RiftType type) {
        return switch (type) {
            case ARDENTE -> BossEvent.BossBarColor.RED;
            case GELIDA -> BossEvent.BossBarColor.BLUE;
            case DO_VAZIO -> BossEvent.BossBarColor.PURPLE;
            case ANCESTRAL -> BossEvent.BossBarColor.GREEN;
            case SOMBRIA -> BossEvent.BossBarColor.WHITE;
        };
    }

    private static BossEvent.BossBarOverlay overlay(RiftType type) {
        return switch (type) {
            case ARDENTE -> BossEvent.BossBarOverlay.NOTCHED_10;
            case GELIDA -> BossEvent.BossBarOverlay.NOTCHED_6;
            case DO_VAZIO -> BossEvent.BossBarOverlay.PROGRESS;
            case ANCESTRAL -> BossEvent.BossBarOverlay.NOTCHED_12;
            case SOMBRIA -> BossEvent.BossBarOverlay.NOTCHED_20;
        };
    }

    public void update(ServerLevel level, Entity rift, Component name, float progress) {
        event.setName(name);
        event.setProgress(Mth.clamp(progress, 0.0F, 1.0F));
        if (rift.tickCount % 20 == 0) {
            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(rift) <= SHOW_DISTANCE * SHOW_DISTANCE) {
                    event.addPlayer(player);
                } else {
                    event.removePlayer(player);
                }
            }
        }
    }

    public void clear() {
        event.removeAllPlayers();
    }
}
