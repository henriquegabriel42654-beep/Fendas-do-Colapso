package com.henriquegabriel.fendas;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Recompensas no formato "id*min-max@chance", por exemplo "cataclysm:ignitium_ingot*1-3@50".
 * Tudo depois do id é opcional (padrão: 1 item, 100% de chance).
 */
public final class RiftRewards {
    private static final Pattern FORMAT = Pattern.compile(
            "^([a-z0-9_.-]+:[a-z0-9_./-]+)(?:\\*(\\d+)(?:-(\\d+))?)?(?:@(\\d+))?$");

    /** Uma linha de recompensa já conferida: o item existe no jogo. */
    public record Entry(Item item, int min, int max, int chance) {
    }

    private RiftRewards() {
    }

    /** Lê as linhas da configuração, ignorando (e avisando no log) as inválidas ou de mods que não estão instalados. */
    public static List<Entry> parse(List<? extends String> lines) {
        List<Entry> entries = new ArrayList<>();
        for (String line : lines) {
            Matcher match = FORMAT.matcher(String.valueOf(line).trim());
            if (!match.matches()) {
                LogUtils.getLogger().warn("[Fendas] Recompensa invalida (ignorada): {}", line);
                continue;
            }
            ResourceLocation key = ResourceLocation.tryParse(match.group(1));
            Item item = key == null ? null : BuiltInRegistries.ITEM.getOptional(key).orElse(null);
            if (item == null) {
                LogUtils.getLogger().warn("[Fendas] Item nao existe (mod faltando?): {}", match.group(1));
                continue;
            }
            int min = match.group(2) == null ? 1 : Integer.parseInt(match.group(2));
            int max = match.group(3) == null ? min : Math.max(min, Integer.parseInt(match.group(3)));
            int chance = match.group(4) == null ? 100 : Math.min(100, Integer.parseInt(match.group(4)));
            entries.add(new Entry(item, min, max, chance));
        }
        return entries;
    }

    public static List<Entry> forRift(RiftType type, boolean territory) {
        return parse(territory ? FendasConfig.rewards(type) : FendasConfig.randomRewards(type));
    }

    public static int experience(boolean territory) {
        return territory ? FendasConfig.REWARD_XP.get() : FendasConfig.REWARD_XP.get() / 3;
    }

    public static void drop(ServerLevel level, RiftType type, Vec3 pos, boolean territory) {
        drop(level, type, pos, territory, 1.0);
    }

    /** Recompensa com uma fração da quantidade (ex.: 0.5 = metade, quando a fenda é fechada pelo núcleo). */
    public static void drop(ServerLevel level, RiftType type, Vec3 pos, boolean territory, double fraction) {
        for (Entry entry : forRift(type, territory)) {
            if (level.random.nextInt(100) >= entry.chance()) continue;

            int count = entry.min() + level.random.nextInt(entry.max() - entry.min() + 1);
            if (fraction < 1.0) {
                double scaled = count * fraction;
                count = (int) Math.floor(scaled);
                if (level.random.nextDouble() < scaled - count) count++;
                if (count <= 0) continue;
            }
            ItemEntity drop = new ItemEntity(level, pos.x, pos.y + 1.0, pos.z, new ItemStack(entry.item(), count));
            drop.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.3, 0.35, (level.random.nextDouble() - 0.5) * 0.3);
            level.addFreshEntity(drop);
        }
        ExperienceOrb.award(level, pos, (int) Math.round(experience(territory) * fraction));
    }
}
