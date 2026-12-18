package com.henriquegabriel.fendas;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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
    public static final ModConfigSpec.IntValue WAVES = BUILDER
            .comment("Ondas de monstros antes do boss")
            .defineInRange("ondas", 2, 0, 10);
    public static final ModConfigSpec.IntValue WAVE_SIZE = BUILDER
            .comment("Monstros por onda")
            .defineInRange("monstrosPorOnda", 4, 1, 20);
    public static final ModConfigSpec.IntValue RANDOM_WAVES = BUILDER
            .comment("Ondas de monstros dificeis nas fendas aleatorias")
            .defineInRange("ondasAleatorias", 3, 1, 10);
    public static final ModConfigSpec.IntValue RANDOM_WAVE_SIZE = BUILDER
            .comment("Monstros por onda nas fendas aleatorias")
            .defineInRange("monstrosPorOndaAleatoria", 5, 1, 20);
    public static final ModConfigSpec.IntValue CORRUPTION_RADIUS = BUILDER
            .comment("Raio da corrupcao, em blocos (0 desliga)")
            .defineInRange("raioDaCorrupcao", 8, 0, 24);

    public static final ModConfigSpec.BooleanValue RANDOM_BIOMES = BUILDER
            .comment("Fendas aleatorias so surgem nos biomas do seu tipo (lista 'biomas' de cada tipo). Nao vale para fendas de territorio")
            .define("fendasAleatoriasPorBioma", true);
    public static final ModConfigSpec.BooleanValue SHOW_BAR = BUILDER
            .comment("Mostra a barra de vida da fenda para quem esta perto (cor e formato mudam por tipo)")
            .define("barraDeVida", true);
    public static final ModConfigSpec.IntValue CORE_HITS = BUILDER
            .comment("Acertos no nucleo instavel (visto com o Monoculo do Cacador) para fechar uma fenda aleatoria antes da hora")
            .defineInRange("acertosNoNucleo", 5, 1, 100);
    public static final ModConfigSpec.DoubleValue CORE_REWARD = BUILDER
            .comment("Parte da recompensa dada quando uma fenda aleatoria e fechada pelo nucleo (0.5 = metade)")
            .defineInRange("recompensaPeloNucleo", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.IntValue REWARD_XP = BUILDER
            .comment("Pontos de experiencia dados ao derrotar o boss de uma fenda")
            .defineInRange("experienciaDaRecompensa", 500, 0, 100000);

    private static final Map<RiftType, ModConfigSpec.ConfigValue<List<? extends String>>> BOSSES = new EnumMap<>(RiftType.class);
    private static final Map<RiftType, ModConfigSpec.ConfigValue<List<? extends String>>> MINIONS = new EnumMap<>(RiftType.class);
    private static final Map<RiftType, ModConfigSpec.ConfigValue<List<? extends String>>> ELITES = new EnumMap<>(RiftType.class);
    private static final Map<RiftType, ModConfigSpec.ConfigValue<List<? extends String>>> BIOMES = new EnumMap<>(RiftType.class);
    private static final Map<RiftType, ModConfigSpec.ConfigValue<List<? extends String>>> RANDOM_REWARDS = new EnumMap<>(RiftType.class);
    private static final Map<RiftType, ModConfigSpec.ConfigValue<List<? extends String>>> REWARDS = new EnumMap<>(RiftType.class);

    static {
        for (RiftType type : RiftType.values()) {
            BUILDER.comment(type.displayName).push(type.id());
            BOSSES.put(type, BUILDER.comment("IDs dos bosses que saem deste tipo de fenda")
                    .defineListAllowEmpty("bosses", type.bosses, () -> "minecraft:zombie", v -> v instanceof String));
            MINIONS.put(type, BUILDER.comment("IDs dos monstros das ondas deste tipo de fenda")
                    .defineListAllowEmpty("monstros", type.minions, () -> "minecraft:zombie", v -> v instanceof String));
            REWARDS.put(type, BUILDER.comment("Recompensas ao derrotar o boss, no formato id*min-max@chance (ex: cataclysm:ignitium_ingot*1-3@50)")
                    .defineListAllowEmpty("recompensas", type.rewards, () -> "minecraft:diamond", v -> v instanceof String));
            ELITES.put(type, BUILDER.comment("Monstros mais dificeis das fendas aleatorias (sem boss)")
                    .defineListAllowEmpty("elites", type.elites, () -> "minecraft:zombie", v -> v instanceof String));
            RANDOM_REWARDS.put(type, BUILDER.comment("Recompensas ao limpar uma fenda aleatoria, no formato id*min-max@chance")
                    .defineListAllowEmpty("recompensasAleatorias", type.randomRewards, () -> "minecraft:diamond", v -> v instanceof String));
            BIOMES.put(type, BUILDER.comment("Biomas onde a fenda ALEATORIA deste tipo pode surgir: ids (minecraft:desert) ou tags com # (#c:is_desert). Lista vazia = qualquer bioma. Nao vale para fendas de territorio")
                    .defineListAllowEmpty("biomas", type.defaultBiomes(), () -> "#c:is_plains", v -> v instanceof String));
            BUILDER.pop();
        }
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static List<? extends String> bosses(RiftType type) {
        return BOSSES.get(type).get();
    }

    public static List<? extends String> minions(RiftType type) {
        return MINIONS.get(type).get();
    }

    public static List<? extends String> biomes(RiftType type) {
        return BIOMES.get(type).get();
    }

    public static List<? extends String> elites(RiftType type) {
        return ELITES.get(type).get();
    }

    public static List<? extends String> randomRewards(RiftType type) {
        return RANDOM_REWARDS.get(type).get();
    }

    public static List<? extends String> rewards(RiftType type) {
        return REWARDS.get(type).get();
    }

    private FendasConfig() {
    }
}
