package com.henriquegabriel.fendas.compat.jei;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.slf4j.Logger;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

/** Desenha as criaturas da fenda dentro do JEI, olhando para o mouse, como no inventário. */
final class MobRenderer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, LivingEntity> CACHE = new HashMap<>();
    private static final Set<String> BROKEN = new HashSet<>();
    @Nullable
    private static ClientLevel cachedLevel;

    private MobRenderer() {
    }

    static void clear() {
        CACHE.clear();
        BROKEN.clear();
        cachedLevel = null;
    }

    /** Desenha a criatura na caixa. Se não der, tenta o ovo dela; devolve false se nada foi desenhado. */
    static boolean draw(GuiGraphics graphics, String id, int x, int y, int width, int height, double mouseX, double mouseY) {
        LivingEntity entity = get(id);
        if (entity != null && renderEntity(graphics, id, entity, x, y, width, height, mouseX, mouseY)) return true;

        Optional<EntityType<?>> type = EntityType.byString(id);
        SpawnEggItem egg = type.map(SpawnEggItem::byId).orElse(null);
        if (egg == null) return false;
        graphics.renderItem(new ItemStack(egg), x + width / 2 - 8, y + height / 2 - 8);
        return true;
    }

    @Nullable
    private static LivingEntity get(String id) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return null;
        if (level != cachedLevel) {
            clear();
            cachedLevel = level;
        }
        if (BROKEN.contains(id)) return null;
        LivingEntity cached = CACHE.get(id);
        if (cached != null) return cached;

        try {
            Entity entity = EntityType.byString(id).map(type -> type.create(level)).orElse(null);
            if (entity instanceof LivingEntity living) {
                CACHE.put(id, living);
                return living;
            }
        } catch (Throwable error) {
            LOGGER.warn("[Fendas] Nao deu para criar {} para mostrar no JEI", id, error);
        }
        BROKEN.add(id);
        return null;
    }

    private static boolean renderEntity(GuiGraphics graphics, String id, LivingEntity entity, int x, int y, int width,
            int height, double mouseX, double mouseY) {
        float entityHeight = Math.max(entity.getBbHeight(), 0.3F);
        float entityWidth = Math.max(entity.getBbWidth(), 0.3F);
        // cabe na caixa pela altura e pela largura (um pouco de folga para asas, caudas etc.)
        float scale = Math.min((height - 4) / entityHeight, (width - 2) / (entityWidth * 1.3F));
        float centerX = x + width / 2.0F;
        float centerY = y + height / 2.0F;
        float yaw = (float) Math.atan((centerX - mouseX) / 40.0);
        float pitch = (float) Math.atan((centerY - mouseY) / 40.0);

        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf camera = new Quaternionf().rotateX(pitch * 20.0F * Mth.DEG_TO_RAD);
        pose.mul(camera);

        float bodyRot = entity.yBodyRot;
        float yRot = entity.getYRot();
        float xRot = entity.getXRot();
        float headRotO = entity.yHeadRotO;
        float headRot = entity.yHeadRot;
        entity.yBodyRot = 180.0F + yaw * 20.0F;
        entity.setYRot(180.0F + yaw * 40.0F);
        entity.setXRot(-pitch * 20.0F);
        entity.yHeadRot = entity.getYRot();
        entity.yHeadRotO = entity.getYRot();

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        PoseStack stack = graphics.pose();
        stack.pushPose();
        boolean drawn = true;
        try {
            stack.translate(centerX, centerY, 50.0F);
            stack.scale(scale, scale, -scale);
            stack.translate(0.0F, entityHeight / 2.0F, 0.0F);
            stack.mulPose(pose);
            Lighting.setupForEntityInInventory();
            dispatcher.overrideCameraOrientation(camera.conjugate(new Quaternionf()).rotateY((float) Math.PI));
            dispatcher.setRenderShadow(false);
            dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 1.0F, stack, graphics.bufferSource(), LightTexture.FULL_BRIGHT);
        } catch (Throwable error) {
            drawn = false;
            BROKEN.add(id);
            CACHE.remove(id);
            LOGGER.warn("[Fendas] Nao deu para desenhar {} no JEI", id, error);
        } finally {
            try {
                graphics.flush();
            } catch (Throwable ignored) {
                // se o desenho quebrou no meio, não deixa o JEI quebrar junto
            }
            dispatcher.setRenderShadow(true);
            stack.popPose();
            Lighting.setupFor3DItems();
            entity.yBodyRot = bodyRot;
            entity.setYRot(yRot);
            entity.setXRot(xRot);
            entity.yHeadRotO = headRotO;
            entity.yHeadRot = headRot;
        }
        return drawn;
    }
}
