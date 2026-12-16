package com.henriquegabriel.fendas;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/** Núcleo de fenda: ao usar num bloco, abre uma fenda de território (com boss) daquele tipo. */
public class RiftCoreItem extends Item {
    private final RiftType type;

    public RiftCoreItem(RiftType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public RiftType getRiftType() {
        return type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fendasdocolapso.nucleo.dica_uso").withStyle(ChatFormatting.GRAY));
        if (ModList.get().isLoaded("jei")) {
            tooltip.add(Component.translatable("item.fendasdocolapso.nucleo.dica_jei").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;

        List<String> bosses = NaturalRifts.availableBosses(type);
        if (bosses.isEmpty()) {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.literal("Nenhum boss da " + type.displayName
                        + " está instalado."), true);
            }
            return InteractionResult.FAIL;
        }
        Vec3 pos = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
        RiftEntity rift = openTerritory(level, type, pos, bosses.get(level.random.nextInt(bosses.size())));
        if (rift == null) return InteractionResult.FAIL;

        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    /** Abre uma fenda de território (que não some sozinha). */
    public static RiftEntity openTerritory(ServerLevel level, RiftType type, Vec3 pos, String bossId) {
        RiftEntity rift = FendasMod.RIFT.get().create(level);
        if (rift == null) return null;
        rift.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        rift.configure(type, bossId, 16);
        level.addFreshEntity(rift);
        return rift;
    }
}
