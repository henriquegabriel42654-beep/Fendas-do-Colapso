package com.henriquegabriel.fendas;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class RiftMessages {
    private RiftMessages() {
    }

    /** Coordenadas clicáveis, como no /locate: clicar coloca "/tp @s x ~ z" no chat. */
    public static MutableComponent coords(int x, int y, int z) {
        Style style = Style.EMPTY.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + x + " ~ " + z))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.coordinates.tooltip")));
        return Component.literal("[" + x + ", " + y + ", " + z + "]").withStyle(style);
    }

    public static MutableComponent announce(RiftType type, int x, int y, int z) {
        return Component.literal(type.color + "Uma " + type.displayName + " se abriu em ").append(coords(x, y, z));
    }
}
