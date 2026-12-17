package com.henriquegabriel.fendas;

import java.util.Arrays;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** /fenda criar <boss> [raio] */
public final class FendaCommand {
    private FendaCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(Commands.literal("fenda")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("aleatoria")
                        .executes(ctx -> random(ctx, null))
                        .then(Commands.argument("tipo", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(RiftType.values()).map(RiftType::id), builder))
                                .executes(ctx -> random(ctx, StringArgumentType.getString(ctx, "tipo")))))
                .then(Commands.literal("lista")
                        .executes(FendaCommand::list))
                .then(Commands.literal("tp")
                        .executes(ctx -> teleport(ctx, null))
                        .then(Commands.argument("tipo", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(RiftType.values()).map(RiftType::id), builder))
                                .executes(ctx -> teleport(ctx, StringArgumentType.getString(ctx, "tipo")))))
                .then(Commands.literal("territorio")
                        .executes(ctx -> territory(ctx, null))
                        .then(Commands.argument("tipo", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(RiftType.values()).map(RiftType::id), builder))
                                .executes(ctx -> territory(ctx, StringArgumentType.getString(ctx, "tipo")))))
                .then(Commands.literal("criar")
                        .then(Commands.argument("boss", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                                .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                                .executes(ctx -> create(ctx, 16))
                                .then(Commands.argument("raio", IntegerArgumentType.integer(4, 64))
                                        .executes(ctx -> create(ctx, IntegerArgumentType.getInteger(ctx, "raio")))))));
    }

    private static int random(CommandContext<CommandSourceStack> ctx, String wanted) throws CommandSyntaxException {
        RiftType type = wanted == null ? null : RiftType.byId(wanted, null);
        if (wanted != null && type == null) {
            ctx.getSource().sendFailure(Component.literal("Tipo desconhecido: " + wanted + ". Tipos: "
                    + String.join(", ", Arrays.stream(RiftType.values()).map(RiftType::id).toList())));
            return 0;
        }
        var player = ctx.getSource().getPlayerOrException();
        var level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD) {
            ctx.getSource().sendFailure(Component.literal("Fendas aleatórias só abrem no Overworld."));
            return 0;
        }
        String reason = switch (NaturalRifts.spawnNear(level, player, type)) {
            case OPENED -> null;
            case PEACEFUL -> "No modo Pacífico as fendas não abrem.";
            case NO_MONSTERS -> "Nenhum monstro " + (type == null ? "das fendas" : "da " + type.displayName)
                    + " está instalado. Confira a configuração.";
            case NO_BIOME -> type == null
                    ? "Nenhum bioma por perto aceita fendas aleatórias (de " + FendasConfig.MIN_DISTANCE.get() + " a "
                            + FendasConfig.MAX_DISTANCE.get() + " blocos de você)."
                    : "Não há bioma da " + type.displayName + " por perto (de " + FendasConfig.MIN_DISTANCE.get() + " a "
                            + FendasConfig.MAX_DISTANCE.get() + " blocos de você). Ela só surge em: "
                            + String.join(", ", FendasConfig.biomes(type).stream().map(String::valueOf).toList());
            case NO_SPOT -> "Não achei um lugar para a fenda por perto (água, chunks não carregados ou fora da borda do mundo).";
        };
        if (reason == null) return 1;
        ctx.getSource().sendFailure(Component.literal(reason));
        return 0;
    }

    private static java.util.List<RiftEntity> rifts(net.minecraft.server.level.ServerLevel level, RiftType type) {
        return level.getEntities(FendasMod.RIFT.get(), rift -> true).stream()
                .filter(RiftEntity.class::isInstance)
                .map(RiftEntity.class::cast)
                .filter(rift -> type == null || rift.getRiftType() == type)
                .toList();
    }

    private static int list(CommandContext<CommandSourceStack> ctx) {
        var level = ctx.getSource().getLevel();
        var found = rifts(level, null);
        if (found.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("Nenhuma fenda carregada nesta dimensão."));
            return 0;
        }
        for (RiftEntity rift : found) {
            ctx.getSource().sendSuccess(() -> Component.literal(rift.getRiftType().color + rift.getRiftType().displayName
                    + " §fem ").append(RiftMessages.coords(rift.getBlockX(), rift.getBlockY(), rift.getBlockZ())), false);
        }
        return found.size();
    }

    /** Leva o jogador para perto da fenda mais próxima, logo fora do raio que ativa as ondas. */
    private static int teleport(CommandContext<CommandSourceStack> ctx, String wanted) throws CommandSyntaxException {
        RiftType type = wanted == null ? null : RiftType.byId(wanted, null);
        if (wanted != null && type == null) {
            ctx.getSource().sendFailure(Component.literal("Tipo desconhecido: " + wanted + ". Tipos: "
                    + String.join(", ", Arrays.stream(RiftType.values()).map(RiftType::id).toList())));
            return 0;
        }
        var player = ctx.getSource().getPlayerOrException();
        var level = player.serverLevel();
        RiftEntity nearest = rifts(level, type).stream()
                .min(java.util.Comparator.comparingDouble(rift -> rift.distanceToSqr(player))).orElse(null);
        if (nearest == null) {
            ctx.getSource().sendFailure(Component.literal("Nenhuma fenda"
                    + (type == null ? "" : " " + type.id()) + " carregada nesta dimensão."));
            return 0;
        }
        double angle = level.random.nextDouble() * Math.PI * 2;
        double distance = nearest.getRadius() + 4;
        int x = (int) Math.floor(nearest.getX() + Math.cos(angle) * distance);
        int z = (int) Math.floor(nearest.getZ() + Math.sin(angle) * distance);
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        player.teleportTo(level, x + 0.5, y, z + 0.5, player.getYRot(), player.getXRot());
        ctx.getSource().sendSuccess(() -> Component.literal("Você foi levado até a " + nearest.getRiftType().displayName
                + " (X: " + nearest.getBlockX() + " Z: " + nearest.getBlockZ() + "). Chegue mais perto para ativá-la."), false);
        return 1;
    }

    /** Fenda de território na sua posição, com boss sorteado do tipo. */
    private static int territory(CommandContext<CommandSourceStack> ctx, String wanted) {
        RiftType type = wanted == null ? RiftType.values()[ctx.getSource().getLevel().random.nextInt(RiftType.values().length)]
                : RiftType.byId(wanted, null);
        if (type == null) {
            ctx.getSource().sendFailure(Component.literal("Tipo desconhecido: " + wanted + ". Tipos: "
                    + String.join(", ", Arrays.stream(RiftType.values()).map(RiftType::id).toList())));
            return 0;
        }
        var bosses = NaturalRifts.availableBosses(type);
        if (bosses.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("Nenhum boss da " + type.displayName
                    + " está instalado. Confira a configuração."));
            return 0;
        }
        var level = ctx.getSource().getLevel();
        RiftEntity rift = RiftCoreItem.openTerritory(level, type, ctx.getSource().getPosition(), bosses.get(level.random.nextInt(bosses.size())));
        ctx.getSource().sendSuccess(() -> Component.literal(type.color + type.displayName + " de território aberta."), true);
        return rift == null ? 0 : 1;
    }

    private static int create(CommandContext<CommandSourceStack> ctx, int radius) throws CommandSyntaxException {
        String bossId = ResourceArgument.getSummonableEntityType(ctx, "boss").key().location().toString();
        CommandSourceStack source = ctx.getSource();
        RiftEntity rift = FendasMod.RIFT.get().create(source.getLevel());
        if (rift == null) return 0;

        Vec3 pos = source.getPosition();
        rift.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        rift.configure(RiftType.forBoss(bossId), bossId, radius);
        source.getLevel().addFreshEntity(rift);
        source.sendSuccess(() -> Component.literal("Fenda criada: " + bossId + " (raio " + radius + ")"), true);
        return 1;
    }
}
