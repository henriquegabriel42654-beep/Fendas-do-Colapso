package com.henriquegabriel.fendas.compat.jei;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.henriquegabriel.fendas.FendasMod;
import com.henriquegabriel.fendas.RiftRewards;
import com.henriquegabriel.fendas.RiftType;
import com.mojang.blaze3d.vertex.PoseStack;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

/** Página do JEI de um tipo de fenda: núcleo, monstros das ondas, boss e recompensas. */
public class RiftCategory implements IRecipeCategory<RiftRecipe> {
    public static final RecipeType<RiftRecipe> TYPE = RecipeType.create(FendasMod.MODID, "fenda", RiftRecipe.class);

    private static final int WIDTH = 166;
    private static final int HEIGHT = 178;

    private static final int WAVE_LABEL_Y = 22;
    private static final int MOB_Y = 32;
    private static final int MOB_SIZE_W = 26;
    private static final int MOB_SIZE_H = 30;
    private static final int MOB_STEP = 27;
    private static final int MOB_MAX = 6;

    private static final int BOSS_LABEL_Y = 66;
    private static final int BOSS_Y = 76;
    private static final int BOSS_SIZE = 40;
    private static final int BOSS_STEP = 41;
    private static final int BOSS_MAX = 4;

    private static final int REWARD_LABEL_Y = 120;
    private static final int REWARD_Y = 130;
    private static final int REWARD_ROW = 24;
    private static final int REWARDS_PER_ROW = 9;
    private static final int REWARD_MAX = 18;

    private static final int TEXT = 0xFF404040;
    private static final int TEXT_LIGHT = 0xFF6F6F6F;
    private static final int TEXT_WARN = 0xFF9A2A2A;
    private static final int BOSS_BORDER = 0xFFC9A227;

    /** Caixa de uma criatura. Com {@code id == null}, é a caixa "+N" com as que não couberam. */
    private record Box(int x, int y, int w, int h, @Nullable String id, boolean boss, List<String> hidden) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
        }
    }

    /** Texto dos biomas da página aleatória: as linhas mostradas e todos os nomes (para o balão). */
    private record BiomeText(List<FormattedCharSequence> lines, List<Component> names) {
    }

    private final IDrawable icon;
    private final Map<RiftRecipe, BiomeText> biomeTexts = new IdentityHashMap<>();
    @Nullable
    private ClientLevel biomeLevel;

    public RiftCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(FendasMod.CORES.get(RiftType.DO_VAZIO).get()));
    }

    @Override
    public RecipeType<RiftRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.fendasdocolapso.fendas");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public ResourceLocation getRegistryName(RiftRecipe recipe) {
        return ResourceLocation.fromNamespaceAndPath(FendasMod.MODID,
                recipe.type().id() + (recipe.territory() ? "/territorio" : "/aleatoria"));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RiftRecipe recipe, IFocusGroup focuses) {
        // o núcleo é a "entrada": apertar U nele mostra só as páginas do tipo dele
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(FendasMod.CORES.get(recipe.type()).get()))
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.translatable(recipe.territory()
                        ? "jei.fendasdocolapso.nucleo_territorio"
                        : "jei.fendasdocolapso.nucleo_aleatoria").withStyle(ChatFormatting.GRAY)));

        List<RiftRewards.Entry> rewards = recipe.rewards();
        for (int i = 0; i < Math.min(rewards.size(), REWARD_MAX); i++) {
            RiftRewards.Entry entry = rewards.get(i);
            ItemStack stack = new ItemStack(entry.item());
            stack.setCount(Math.max(1, Math.min(entry.max(), stack.getMaxStackSize())));
            builder.addSlot(RecipeIngredientRole.OUTPUT, rewardX(i), rewardY(i))
                    .setStandardSlotBackground()
                    .addItemStack(stack)
                    .addRichTooltipCallback((view, tooltip) -> {
                        if (entry.min() != entry.max()) {
                            tooltip.add(Component.translatable("jei.fendasdocolapso.quantidade", entry.min(), entry.max())
                                    .withStyle(ChatFormatting.GRAY));
                        }
                        tooltip.add(Component.translatable("jei.fendasdocolapso.chance", entry.chance())
                                .withStyle(entry.chance() < 100 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
                    });
        }
    }

    @Override
    public void draw(RiftRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        int color = typeColor(recipe.type());

        // cabeçalho
        drawFitted(graphics, font, Component.literal(recipe.type().displayName), 22, 1, WIDTH - 22, color);
        drawFitted(graphics, font, Component.translatable(recipe.territory()
                ? "jei.fendasdocolapso.territorio" : "jei.fendasdocolapso.aleatoria"), 22, 11, WIDTH - 22, TEXT_LIGHT);

        // ondas
        drawFitted(graphics, font, Component.translatable(recipe.territory()
                ? "jei.fendasdocolapso.ondas" : "jei.fendasdocolapso.ondas_dificeis", recipe.waves(), recipe.waveSize()),
                0, WAVE_LABEL_Y, WIDTH, TEXT);
        if (recipe.mobs().isEmpty()) {
            drawFitted(graphics, font, Component.translatable("jei.fendasdocolapso.nenhum_monstro"), 2, MOB_Y + 11, WIDTH - 2, TEXT_WARN);
        }

        // boss
        if (recipe.territory()) {
            drawFitted(graphics, font, Component.translatable("jei.fendasdocolapso.boss"), 0, BOSS_LABEL_Y, WIDTH, TEXT);
            if (recipe.bosses().isEmpty()) {
                drawFitted(graphics, font, Component.translatable("jei.fendasdocolapso.nenhum_boss"), 2, BOSS_Y + 16, WIDTH - 2, TEXT_WARN);
            }
        } else {
            int y = BOSS_LABEL_Y;
            for (FormattedCharSequence line : font.split(Component.translatable("jei.fendasdocolapso.sem_boss"), WIDTH)) {
                graphics.drawString(font, line, 0, y, TEXT, false);
                y += 10;
            }
            y = biomeTop(font);
            for (FormattedCharSequence line : biomeText(recipe, font).lines()) {
                graphics.drawString(font, line, 0, y, TEXT_LIGHT, false);
                y += 10;
            }
        }

        for (Box box : boxes(recipe)) {
            drawBox(graphics, font, box, color, mouseX, mouseY);
        }

        // recompensas
        drawFitted(graphics, font, Component.translatable("jei.fendasdocolapso.recompensa", recipe.experience()),
                0, REWARD_LABEL_Y, WIDTH, TEXT);
        List<RiftRewards.Entry> rewards = recipe.rewards();
        if (rewards.isEmpty()) {
            drawFitted(graphics, font, Component.translatable("jei.fendasdocolapso.nenhuma_recompensa"), 2, REWARD_Y + 5, WIDTH - 2, TEXT_WARN);
        }
        for (int i = 0; i < Math.min(rewards.size(), REWARD_MAX); i++) {
            RiftRewards.Entry entry = rewards.get(i);
            String text = entry.min() != entry.max() ? entry.min() + "-" + entry.max() : "";
            if (entry.chance() < 100) text += (text.isEmpty() ? "" : " ") + entry.chance() + "%";
            if (text.isEmpty()) continue;
            drawSmall(graphics, font, text, rewardX(i) + 8, rewardY(i) + 17.5F, entry.chance() < 100 ? 0xFF8A6400 : TEXT_LIGHT);
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RiftRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (!recipe.territory()) {
            Font font = Minecraft.getInstance().font;
            BiomeText text = biomeText(recipe, font);
            int top = biomeTop(font);
            if (!text.names().isEmpty() && mouseX >= 0 && mouseX < WIDTH && mouseY >= top && mouseY < top + text.lines().size() * 10) {
                tooltip.add(Component.translatable("jei.fendasdocolapso.biomas_titulo").withStyle(ChatFormatting.GRAY));
                List<Component> names = text.names();
                for (int i = 0; i < names.size(); i += 3) {
                    tooltip.add(ComponentUtils.formatList(names.subList(i, Math.min(i + 3, names.size())), Component.literal(", "))
                            .copy().withStyle(ChatFormatting.WHITE));
                }
                return;
            }
        }
        for (Box box : boxes(recipe)) {
            if (!box.contains(mouseX, mouseY)) continue;
            if (box.id() == null) {
                tooltip.add(Component.translatable("jei.fendasdocolapso.mais").withStyle(ChatFormatting.GRAY));
                for (String id : box.hidden()) {
                    tooltip.add(name(id).copy().withStyle(box.boss() ? ChatFormatting.GOLD : ChatFormatting.WHITE));
                }
                return;
            }
            tooltip.add(name(box.id()).copy().withStyle(box.boss() ? ChatFormatting.GOLD : ChatFormatting.WHITE));
            String hint = box.boss() ? "jei.fendasdocolapso.dica_boss"
                    : recipe.territory() ? "jei.fendasdocolapso.dica_onda" : "jei.fendasdocolapso.dica_elite";
            tooltip.add(Component.translatable(hint).withStyle(ChatFormatting.GRAY));
            if (Minecraft.getInstance().options.advancedItemTooltips) {
                tooltip.add(Component.literal(box.id()).withStyle(ChatFormatting.DARK_GRAY));
            }
            return;
        }
    }

    /** Onde começa o texto dos biomas na página aleatória (logo abaixo do aviso "sem boss"). */
    private static int biomeTop(Font font) {
        return BOSS_LABEL_Y + font.split(Component.translatable("jei.fendasdocolapso.sem_boss"), WIDTH).size() * 10 + 4;
    }

    private BiomeText biomeText(RiftRecipe recipe, Font font) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != biomeLevel) {
            biomeTexts.clear();
            biomeLevel = level;
        }
        return biomeTexts.computeIfAbsent(recipe, r -> buildBiomeText(r, font));
    }

    private static BiomeText buildBiomeText(RiftRecipe recipe, Font font) {
        // cabe até encostar no título da recompensa
        int maxLines = Math.max(1, (REWARD_LABEL_Y - 9 - biomeTop(font)) / 10 + 1);
        if (recipe.biomes().isEmpty()) {
            return new BiomeText(font.split(Component.translatable("jei.fendasdocolapso.surge_qualquer"), WIDTH), List.of());
        }
        List<Component> names = biomeNames(recipe.biomes());
        if (names.isEmpty()) {
            return new BiomeText(font.split(Component.translatable("jei.fendasdocolapso.biomas_nenhum"), WIDTH), List.of());
        }
        for (int shown = names.size(); shown >= 1; shown--) {
            MutableComponent list = ComponentUtils.formatList(names.subList(0, shown), Component.literal(", ")).copy();
            if (shown < names.size()) {
                list.append(Component.translatable("jei.fendasdocolapso.e_mais", names.size() - shown));
            }
            List<FormattedCharSequence> lines = font.split(Component.translatable("jei.fendasdocolapso.surge_em", list), WIDTH);
            if (lines.size() <= maxLines) return new BiomeText(lines, names);
            if (shown == 1) return new BiomeText(lines.subList(0, maxLines), names);
        }
        return new BiomeText(List.of(), names);
    }

    /** Nomes dos biomas da lista (ids e #tags), sem repetir e só dos que existem no jogo. */
    private static List<Component> biomeNames(List<String> entries) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return entries.stream().map(entry -> (Component) Component.literal(entry)).toList();

        Registry<Biome> registry = level.registryAccess().registryOrThrow(Registries.BIOME);
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        List<Component> unresolvedTags = new ArrayList<>();
        for (String raw : entries) {
            String entry = raw.trim();
            boolean tag = entry.startsWith("#");
            ResourceLocation id = ResourceLocation.tryParse(tag ? entry.substring(1) : entry);
            if (id == null) continue;
            if (tag) {
                int before = ids.size();
                registry.getTag(TagKey.create(Registries.BIOME, id)).ifPresent(set -> set.forEach(
                        holder -> holder.unwrapKey().ifPresent(key -> ids.add(key.location()))));
                // se a tag não chegou ao cliente, mostra o nome dela em vez de sumir com ela
                if (ids.size() == before && registry.getTag(TagKey.create(Registries.BIOME, id)).isEmpty()) {
                    unresolvedTags.add(Component.literal(entry));
                }
            } else if (registry.containsKey(id)) {
                ids.add(id);
            }
        }
        List<Component> names = new ArrayList<>();
        for (ResourceLocation id : ids) {
            names.add(Component.translatable(Util.makeDescriptionId("biome", id)));
        }
        names.addAll(unresolvedTags);
        return names;
    }

    private static List<Box> boxes(RiftRecipe recipe) {
        List<Box> boxes = new ArrayList<>();
        addRow(boxes, recipe.mobs(), MOB_Y, MOB_SIZE_W, MOB_SIZE_H, MOB_STEP, MOB_MAX, false);
        if (recipe.territory()) {
            addRow(boxes, recipe.bosses(), BOSS_Y, BOSS_SIZE, BOSS_SIZE, BOSS_STEP, BOSS_MAX, true);
        }
        return boxes;
    }

    private static void addRow(List<Box> out, List<String> ids, int y, int w, int h, int step, int max, boolean boss) {
        int shown = ids.size() > max ? max - 1 : ids.size();
        for (int i = 0; i < shown; i++) {
            out.add(new Box(i * step, y, w, h, ids.get(i), boss, List.of()));
        }
        if (ids.size() > max) {
            out.add(new Box(shown * step, y, w, h, null, boss, List.copyOf(ids.subList(shown, ids.size()))));
        }
    }

    private static void drawBox(GuiGraphics graphics, Font font, Box box, int color, double mouseX, double mouseY) {
        graphics.fill(box.x(), box.y(), box.x() + box.w(), box.y() + box.h(), box.boss() ? 0x33000000 : 0x22000000);
        graphics.renderOutline(box.x(), box.y(), box.w(), box.h(), box.boss() ? BOSS_BORDER : color);
        if (box.id() == null) {
            String more = "+" + box.hidden().size();
            graphics.drawString(font, more, box.x() + (box.w() - font.width(more)) / 2, box.y() + (box.h() - 8) / 2, TEXT, false);
            return;
        }
        if (!MobRenderer.draw(graphics, box.id(), box.x() + 1, box.y() + 1, box.w() - 2, box.h() - 2, mouseX, mouseY)) {
            graphics.drawString(font, "?", box.x() + (box.w() - font.width("?")) / 2, box.y() + (box.h() - 8) / 2, TEXT, false);
        }
    }

    private static Component name(String id) {
        return EntityType.byString(id).map(EntityType::getDescription).orElse(Component.literal(id));
    }

    private static int rewardX(int index) {
        return 1 + (index % REWARDS_PER_ROW) * 18;
    }

    private static int rewardY(int index) {
        return REWARD_Y + 1 + (index / REWARDS_PER_ROW) * REWARD_ROW;
    }

    /** Texto numa linha; se não couber, é encolhido na horizontal em vez de sair da página. */
    private static void drawFitted(GuiGraphics graphics, Font font, Component text, int x, int y, int maxWidth, int color) {
        int width = font.width(text);
        if (width <= maxWidth) {
            graphics.drawString(font, text, x, y, color, false);
            return;
        }
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale((float) maxWidth / width, 1.0F, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        pose.popPose();
    }

    /** Texto pequeno (metade do tamanho) centralizado em {@code centerX}. */
    private static void drawSmall(GuiGraphics graphics, Font font, String text, float centerX, float y, int color) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(centerX - font.width(text) / 4.0F, y, 0.0F);
        pose.scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        pose.popPose();
    }

    private static int typeColor(RiftType type) {
        return switch (type) {
            case ARDENTE -> 0xFFB34700;
            case GELIDA -> 0xFF1F6F9E;
            case DO_VAZIO -> 0xFF6A1B9A;
            case ANCESTRAL -> 0xFF2E7D32;
            case SOMBRIA -> 0xFF455A64;
        };
    }
}
