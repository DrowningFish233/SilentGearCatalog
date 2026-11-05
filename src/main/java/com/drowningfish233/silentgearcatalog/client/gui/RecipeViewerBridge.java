package com.drowningfish233.silentgearcatalog.client.gui;

import com.drowningfish233.silentgearcatalog.compat.emi.EmiRecipeViewer;
import com.drowningfish233.silentgearcatalog.compat.jei.JeiRecipeViewer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public final class RecipeViewerBridge {

    private static final String EMI_MOD_ID = "emi";
    private static final String JEI_MOD_ID = "jei";

    private RecipeViewerBridge() {}

    public static boolean isAvailable() {
        return ModList.get().isLoaded(EMI_MOD_ID) || hasJei();
    }

    public static boolean showRecipes(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (ModList.get().isLoaded(EMI_MOD_ID) && EmiRecipeViewer.showRecipes(stack)) {
            return true;
        }
        return hasJei() && JeiRecipeViewer.showRecipes(stack);
    }

    public static boolean showUses(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (ModList.get().isLoaded(EMI_MOD_ID) && EmiRecipeViewer.showUses(stack)) {
            return true;
        }
        return hasJei() && JeiRecipeViewer.showUses(stack);
    }

    private static boolean hasJei() {
        return ModList.get().isLoaded(JEI_MOD_ID) && JeiRecipeViewer.isReady();
    }
}
