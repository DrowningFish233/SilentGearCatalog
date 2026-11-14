package com.drowningfish233.silentgearcatalog.client.gui;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Screen that opens at a comfortable GUI scale and restores the user's scale on close.
 *
 * <p>The catalog layout is designed for a logical screen of at least 520x300 GUI
 * units. On a 1080p display Minecraft's "Auto" GUI scale is 4, which leaves only
 * 480x270 units, so the catalog used to extend past the screen edges. Instead of
 * scaling the pose and every mouse coordinate (which introduced offsets in some
 * screens), this class simply switches the window to GUI scale 3 while the screen
 * is open and restores the scale derived from the user's option when it closes.</p>
 *
 * <p>GUI scale 3 is preferred; if the current window is too small for the layout
 * even at scale 3, the largest fitting scale is used instead. The state is
 * restored in {@link #removed()} and re-applied from {@link #resize(Minecraft, int, int)}
 * so resizing the window or toggling fullscreen does not break the layout.</p>
 */
public abstract class GuiScaleScreen extends Screen {
    private static final int PREFERRED_GUI_SCALE = 3;
    private static final int MIN_LOGICAL_WIDTH = 520;
    private static final int MIN_LOGICAL_HEIGHT = 300;

    private boolean guiScaleApplied;
    private double previousGuiScale = 1.0D;

    protected GuiScaleScreen(Component title) {
        super(title);
    }

    @Override
    public void added() {
        super.added();
        this.applyGuiScale();
    }

    @Override
    protected void init() {
        this.applyGuiScale();
        Window window = Minecraft.getInstance().getWindow();
        this.width = window.getGuiScaledWidth();
        this.height = window.getGuiScaledHeight();
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        this.applyGuiScale();
        super.resize(minecraft,
                minecraft.getWindow().getGuiScaledWidth(),
                minecraft.getWindow().getGuiScaledHeight());
    }

    @Override
    public void removed() {
        this.restoreGuiScale();
        super.removed();
    }

    private void applyGuiScale() {
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        if (!this.guiScaleApplied) {
            this.previousGuiScale = window.getGuiScale();
            this.guiScaleApplied = true;
        }

        int target = this.targetGuiScale(window);
        if (Double.compare(window.getGuiScale(), target) != 0) {
            window.setGuiScale(target);
        }
    }

    /**
     * Prefer GUI scale 3, but fall back to 2 or 1 on windows where 3 would not
     * leave enough logical space for the catalog's minimum panel and toolbar.
     */
    private int targetGuiScale(Window window) {
        int target = PREFERRED_GUI_SCALE;
        while (target > 1) {
            int logicalWidth = (int) Math.ceil((double) window.getWidth() / target);
            int logicalHeight = (int) Math.ceil((double) window.getHeight() / target);
            if (logicalWidth >= MIN_LOGICAL_WIDTH && logicalHeight >= MIN_LOGICAL_HEIGHT) {
                break;
            }
            target--;
        }
        return target;
    }

    private void restoreGuiScale() {
        if (!this.guiScaleApplied) {
            return;
        }
        this.guiScaleApplied = false;

        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        if (minecraft.options != null) {
            int restored = window.calculateScale(
                    minecraft.options.guiScale().get(),
                    minecraft.isEnforceUnicode()
            );
            window.setGuiScale(restored);
        } else {
            window.setGuiScale(this.previousGuiScale);
        }
    }
}
