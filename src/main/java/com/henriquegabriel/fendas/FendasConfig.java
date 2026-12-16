package com.henriquegabriel.fendas;

import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FendasConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue INTERVAL = BUILDER
            .comment("Minutos entre uma fenda natural e outra")
            .defineInRange("intervaloMinutos", 10, 1, 1000);
    public static final ModConfigSpec.IntValue MIN_DISTANCE = BUILDER
            .comment("Distancia minima do jogador, em blocos")
            .defineInRange("distanciaMinima", 48, 24, 256);
    public static final ModConfigSpec.IntValue MAX_DISTANCE = BUILDER
            .comment("Distancia maxima do jogador, em blocos")
            .defineInRange("distanciaMaxima", 112, 32, 320);
    public static final ModConfigSpec.IntValue MAX_RIFTS = BUILDER
            .comment("Maximo de fendas carregadas ao mesmo tempo")
            .defineInRange("maximoDeFendas", 3, 0, 20);
    public static final ModConfigSpec.IntValue LIFETIME = BUILDER
            .comment("Minutos ate uma fenda nao visitada sumir")
            .defineInRange("duracaoMinutos", 30, 1, 1000);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BOSSES = BUILDER
            .comment("IDs dos bosses que podem sair das fendas")
            .defineListAllowEmpty("bosses", List.of("minecraft:ravager", "minecraft:evoker"),
                    () -> "minecraft:ravager", value -> value instanceof String);

    public static final ModConfigSpec.IntValue WAVES = BUILDER
            .comment("Ondas de monstros antes do boss")
            .defineInRange("ondas", 2, 0, 10);
    public static final ModConfigSpec.IntValue WAVE_SIZE = BUILDER
            .comment("Monstros por onda")
            .defineInRange("monstrosPorOnda", 4, 1, 20);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> WAVE_MOBS = BUILDER
            .comment("IDs dos monstros das ondas")
            .defineListAllowEmpty("monstros",
                    List.of("minecraft:zombie", "minecraft:skeleton", "minecraft:enderman"),
                    () -> "minecraft:zombie", value -> value instanceof String);
    public static final ModConfigSpec.IntValue CORRUPTION_RADIUS = BUILDER
            .comment("Raio da corrupcao, em blocos (0 desliga)")
            .defineInRange("raioDaCorrupcao", 8, 0, 24);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FendasConfig() {
    }
}
