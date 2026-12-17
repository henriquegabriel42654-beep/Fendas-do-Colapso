package com.henriquegabriel.fendas;

import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Abre fendas sozinhas no Overworld, perto de algum jogador. */
public final class NaturalRifts {
    private NaturalRifts() {
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        int interval = FendasConfig.INTERVAL.get() * 1200;
        if (event.getServer().getTickCount() % interval != 0) return;

        ServerLevel level = event.getServer().overworld();
        List<ServerPlayer> players = level.players().stream().filter(p -> !p.isSpectator()).toList();
        if (players.isEmpty()) return;
        if (level.getEntities(FendasMod.RIFT.get(), rift -> true).size() >= FendasConfig.MAX_RIFTS.get()) return;

        spawnNear(level, players.get(level.getRandom().nextInt(players.size())), null);
    }

    /** Bosses do tipo cujos mods estao instalados. */
    public static List<String> availableBosses(RiftType type) {
        return existing(FendasConfig.bosses(type));
    }

    /** Só os IDs de criaturas que existem no jogo (mods instalados). */
    public static List<String> existing(List<? extends String> ids) {
        return ids.stream()
                .map(String::valueOf)
                .filter(id -> {
                    ResourceLocation key = ResourceLocation.tryParse(id);
                    return key != null && BuiltInRegistries.ENTITY_TYPE.containsKey(key);
                })
                .toList();
    }

    /** Monstros difíceis do tipo cujos mods estão instalados. */
    public static List<String> availableElites(RiftType type) {
        return existing(FendasConfig.elites(type));
    }

    /** Resultado de uma tentativa de abrir fenda aleatória. */
    public enum SpawnResult {
        OPENED,
        PEACEFUL,
        NO_MONSTERS,
        NO_BIOME,
        NO_SPOT
    }

    /**
     * Abre uma fenda aleatória (sem boss) perto do jogador, só num bioma do tipo dela.
     * {@code wanted == null} deixa o bioma escolher o tipo; com um tipo, procura um bioma dele por perto.
     */
    public static SpawnResult spawnNear(ServerLevel level, ServerPlayer player, @Nullable RiftType wanted) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return SpawnResult.PEACEFUL;
        RandomSource random = level.getRandom();

        List<RiftType> candidates = wanted == null
                ? Arrays.stream(RiftType.values()).filter(t -> !availableElites(t).isEmpty()).toList()
                : (availableElites(wanted).isEmpty() ? List.of() : List.of(wanted));
        if (candidates.isEmpty()) return SpawnResult.NO_MONSTERS;

        int min = FendasConfig.MIN_DISTANCE.get();
        int max = Math.max(min, FendasConfig.MAX_DISTANCE.get());
        boolean foundSpot = false;

        for (int attempt = 0; attempt < 48; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = min + random.nextInt(max - min + 1);
            int x = player.getBlockX() + (int) (Math.cos(angle) * distance);
            int z = player.getBlockZ() + (int) (Math.sin(angle) * distance);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;

            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (!level.getWorldBorder().isWithinBounds(pos) || !level.getFluidState(pos.below()).isEmpty()) continue;
            foundSpot = true;

            // cada fenda aleatória só surge nos biomas do tipo dela
            List<RiftType> fits = RiftBiomes.typesFor(level.getBiome(pos), candidates);
            if (fits.isEmpty()) continue;
            RiftType type = fits.get(random.nextInt(fits.size()));

            RiftEntity rift = FendasMod.RIFT.get().create(level);
            if (rift == null) return SpawnResult.NO_SPOT;
            rift.moveTo(x + 0.5, pos.getY(), z + 0.5, 0.0F, 0.0F);
            rift.configure(type, "", 16);
            rift.expireAt(level.getGameTime() + FendasConfig.LIFETIME.get() * 1200L);
            level.addFreshEntity(rift);

            Component message = RiftMessages.announce(type, x, pos.getY(), z);
            level.players().forEach(p -> p.sendSystemMessage(message));
            return SpawnResult.OPENED;
        }
        return foundSpot ? SpawnResult.NO_BIOME : SpawnResult.NO_SPOT;
    }
}
