package com.henriquegabriel.fendas;

import java.util.List;

import net.minecraft.core.BlockPos;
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

        spawnNear(level, players.get(level.getRandom().nextInt(players.size())));
    }

    public static boolean spawnNear(ServerLevel level, ServerPlayer player) {
        List<? extends String> bosses = FendasConfig.BOSSES.get();
        if (bosses.isEmpty() || level.getDifficulty() == Difficulty.PEACEFUL) return false;

        RandomSource random = level.getRandom();
        int min = FendasConfig.MIN_DISTANCE.get();
        int max = Math.max(min, FendasConfig.MAX_DISTANCE.get());

        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = min + random.nextInt(max - min + 1);
            int x = player.getBlockX() + (int) (Math.cos(angle) * distance);
            int z = player.getBlockZ() + (int) (Math.sin(angle) * distance);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;

            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (!level.getWorldBorder().isWithinBounds(pos) || !level.getFluidState(pos.below()).isEmpty()) continue;

            RiftEntity rift = FendasMod.RIFT.get().create(level);
            if (rift == null) return false;
            rift.moveTo(x + 0.5, pos.getY(), z + 0.5, 0.0F, 0.0F);
            rift.configure(bosses.get(random.nextInt(bosses.size())), 16);
            rift.expireAt(level.getGameTime() + FendasConfig.LIFETIME.get() * 1200L);
            level.addFreshEntity(rift);

            Component message = Component.literal("§5Uma fenda se abriu perto de X: " + x + " Z: " + z);
            level.players().forEach(p -> p.sendSystemMessage(message));
            return true;
        }
        return false;
    }
}
