package com.drowningfish233.silentgearcatalog.compat.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class JeiRecipeViewer {

    @Nullable
    private static IJeiRuntime runtime;

    private JeiRecipeViewer() {}

    static void attach(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    public static boolean isReady() {
        return runtime != null;
    }

    public static boolean showRecipes(ItemStack stack) {
        return show(stack, RecipeIngredientRole.OUTPUT);
    }

    public static boolean showUses(ItemStack stack) {
        return show(stack, RecipeIngredientRole.INPUT);
    }

    private static boolean show(ItemStack stack, RecipeIngredientRole role) {
        if (stack.isEmpty() || runtime == null) {
            return false;
        }
        IJeiHelpers helpers = runtime.getJeiHelpers();
        if (helpers == null) {
            return false;
        }
        IFocus<?> focus = helpers.getFocusFactory()
                .createFocus(role, VanillaTypes.ITEM_STACK, stack.copy());
        runtime.getRecipesGui().show(focus);
        return true;
    }
}
