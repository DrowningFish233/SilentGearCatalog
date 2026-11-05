package com.drowningfish233.silentgearcatalog.compat.emi;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.world.item.ItemStack;

public final class EmiRecipeViewer {

    private EmiRecipeViewer() {}

    public static boolean showRecipes(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        EmiApi.displayRecipes(EmiStack.of(stack));
        return true;
    }

    public static boolean showUses(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        EmiApi.displayUses(EmiStack.of(stack));
        return true;
    }
}
