package com.henriquegabriel.fendas;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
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
                        .executes(FendaCommand::random))
                .then(Commands.literal("criar")
                        .then(Commands.argument("boss", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                                .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                                .executes(ctx -> create(ctx, 16))
                                .then(Commands.argument("raio", IntegerArgumentType.integer(4, 64))
                                        .executes(ctx -> create(ctx, IntegerArgumentType.getInteger(ctx, "raio")))))));
    }

    private static int random(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        var player = ctx.getSource().getPlayerOrException();
        var level = player.serverLevel();
        if (level.dimension() == Level.OVERWORLD && NaturalRifts.spawnNear(level, player)) return 1;
        ctx.getSource().sendFailure(Component.literal(
                "Não deu para abrir a fenda. Use no Overworld, fora do Pacífico."));
        return 0;
    }

    private static int create(CommandContext<CommandSourceStack> ctx, int radius) throws CommandSyntaxException {
        String bossId = ResourceArgument.getSummonableEntityType(ctx, "boss").key().location().toString();
        CommandSourceStack source = ctx.getSource();
        RiftEntity rift = FendasMod.RIFT.get().create(source.getLevel());
        if (rift == null) return 0;

        Vec3 pos = source.getPosition();
        rift.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        rift.configure(bossId, radius);
        source.getLevel().addFreshEntity(rift);
        source.sendSuccess(() -> Component.literal("Fenda criada: " + bossId + " (raio " + radius + ")"), true);
        return 1;
    }
}
