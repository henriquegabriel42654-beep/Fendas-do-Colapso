package com.henriquegabriel.fendas;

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

    private RiftRewards() {
    }

    public static void drop(ServerLevel level, RiftType type, Vec3 pos, boolean territory) {
        for (String entry : territory ? FendasConfig.rewards(type) : FendasConfig.randomRewards(type)) {
            Matcher match = FORMAT.matcher(entry.trim());
            if (!match.matches()) {
                LogUtils.getLogger().warn("[Fendas] Recompensa invalida (ignorada): {}", entry);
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
            int chance = match.group(4) == null ? 100 : Integer.parseInt(match.group(4));
            if (level.random.nextInt(100) >= chance) continue;

            int count = min + level.random.nextInt(max - min + 1);
            ItemEntity drop = new ItemEntity(level, pos.x, pos.y + 1.0, pos.z, new ItemStack(item, count));
            drop.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.3, 0.35, (level.random.nextDouble() - 0.5) * 0.3);
            level.addFreshEntity(drop);
        }
        ExperienceOrb.award(level, pos, territory ? FendasConfig.REWARD_XP.get() : FendasConfig.REWARD_XP.get() / 3);
    }
}
