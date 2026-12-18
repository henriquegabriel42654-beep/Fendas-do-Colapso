package com.henriquegabriel.fendas.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.henriquegabriel.fendas.FendasMod;
import com.henriquegabriel.fendas.RiftType;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

/**
 * Aba "Fendas do Colapso" no JEI. Só é carregada quando o JEI está instalado.
 * Cada Núcleo de Fenda é a entrada das páginas do seu tipo, então "ver usos" (U) num núcleo
 * mostra só a fenda daquele núcleo.
 */
@JeiPlugin
public class FendasJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(FendasMod.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new RiftCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<RiftRecipe> recipes = new ArrayList<>();
        for (RiftType type : RiftType.values()) {
            recipes.add(RiftRecipe.of(type, true));
            recipes.add(RiftRecipe.of(type, false));
        }
        registration.addRecipes(RiftCategory.TYPE, recipes);
    }

    @Override
    public void onRuntimeUnavailable() {
        MobRenderer.clear();
    }
}
