package com.drowningfish233.silentgearcatalog.client.gui.screen;

import com.drowningfish233.silentgearcatalog.client.gui.GuiScaleScreen;
import com.drowningfish233.silentgearcatalog.client.gui.RecipeViewerBridge;
import com.drowningfish233.silentgearcatalog.client.gui.TextWrap;
import com.drowningfish233.silentgearcatalog.client.gui.catalog.CatalogDataBuilder;
import com.drowningfish233.silentgearcatalog.client.gui.catalog.CatalogEntry;
import com.drowningfish233.silentgearcatalog.client.gui.catalog.CatalogSnapshot;
import com.drowningfish233.silentgearcatalog.client.gui.catalog.PartData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class TraitMaterialListScreen extends GuiScaleScreen {
    private static final int WINDOW_WIDTH = 360;
    private static final int WINDOW_HEIGHT = 400;
    private static final int ROW_HEIGHT = 28;

    private final Screen parent;
    private final String traitName;
    private final String traitId;
    private final Set<String> partFilter;
    private List<CatalogEntry> materials = new ArrayList<>();
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private int hoveredRow = -1;
    private boolean hoveredRowIcon;
    private boolean catalogReady;

    private int panelX, panelY, panelWidth, panelHeight;
    private int listY, listBottom;
    private List<String> traitDescriptions = new ArrayList<>();

    public TraitMaterialListScreen(Screen parent, String traitName, String traitId) {
        this(parent, traitName, traitId, Set.of());
    }

    public TraitMaterialListScreen(Screen parent, String traitName, String traitId, Set<String> partFilter) {
        super(Component.translatable("trait.silentgearcatalog.materials_with", traitName));
        this.parent = parent;
        this.traitName = traitName;
        this.traitId = traitId;
        this.partFilter = Set.copyOf(partFilter);
        this.traitDescriptions = fetchTraitDescriptions(traitId);
    }

    private List<String> fetchTraitDescriptions(String traitId) {
        CatalogSnapshot snapshot = CatalogDataBuilder.build();
        if (!snapshot.fullyLoaded()) return List.of();
        for (CatalogEntry entry : snapshot.traits()) {
            if (entry.getId().equals(traitId)) {
                return entry.getTraitDescriptions();
            }
        }
        return List.of();
    }

    @Override
    protected void init() {
        super.init();
        this.panelWidth = Math.min(WINDOW_WIDTH, this.width - 20);
        this.panelHeight = Math.min(WINDOW_HEIGHT, this.height - 20);
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = (this.height - this.panelHeight) / 2;
        this.listY = this.panelY + 30;
        this.listBottom = this.panelY + this.panelHeight - 16;

        this.loadMaterials();
        this.maxScroll = Math.max(0, this.materials.size() - this.visibleRows());
    }

    private void loadMaterials() {
        CatalogSnapshot snapshot = CatalogDataBuilder.build();
        this.catalogReady = snapshot.fullyLoaded();
        if (!this.catalogReady) {
            this.materials = new ArrayList<>();
            return;
        }
        this.materials = snapshot.materials().stream()
                .filter(this::hasTraitForActiveParts)
                .collect(Collectors.toList());
    }

    /**
     * 与 CatalogScreen 的部位筛选保持一致：勾选部位后只显示在该部位上真正授予了该词条的材料。
     */
    private boolean hasTraitForActiveParts(CatalogEntry entry) {
        if (this.partFilter.isEmpty()) {
            return entry.getTraitIds().contains(this.traitId);
        }
        for (PartData partData : entry.getPartData()) {
            if (!this.partFilter.contains(partData.partType())) {
                continue;
            }
            for (PartData.TraitData trait : partData.traits()) {
                if (this.traitId.equals(trait.id())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!this.catalogReady) {
            this.loadMaterials();
        }

        graphics.fill(this.panelX, this.panelY, this.panelX + this.panelWidth, this.panelY + this.panelHeight, 0xFF222222);
        graphics.fill(this.panelX + 1, this.panelY + 1, this.panelX + this.panelWidth - 1, this.panelY + this.panelHeight - 1, 0xFF333333);
        graphics.fill(this.panelX, this.panelY, this.panelX + this.panelWidth, this.panelY + 1, 0xFF444444);
        graphics.fill(this.panelX, this.panelY, this.panelX + 1, this.panelY + this.panelHeight, 0xFF444444);

        Component title = Component.translatable("trait.silentgearcatalog.materials_with", this.traitName);
        graphics.drawString(this.font, title, this.panelX + 8, this.panelY + 8, 0xFFFFFF, false);

        int descY = this.panelY + 8;
        if (!this.traitDescriptions.isEmpty()) {
            descY += 14;
            int remaining = 4;
            outer:
            for (String desc : this.traitDescriptions) {
                for (String line : TextWrap.wrap(this.font, desc, this.panelWidth - 20, remaining)) {
                    graphics.drawString(this.font, line, this.panelX + 8, descY, 0x888888, false);
                    descY += 10;
                    if (--remaining <= 0) {
                        break outer;
                    }
                }
            }
            descY += 4;
        }

        Component count = Component.translatable("trait.silentgearcatalog.material_count", this.materials.size());
        graphics.drawString(this.font, count, this.panelX + this.panelWidth - 8 - this.font.width(count.getString()),
                this.panelY + 8, 0x888888, false);

        graphics.fill(this.panelX + 4, descY + 4, this.panelX + this.panelWidth - 4, descY + 5, 0xFF444444);
        this.listY = descY + 10;
        this.listBottom = this.panelY + this.panelHeight - 16;

        this.maxScroll = Math.max(0, this.materials.size() - this.visibleRows());
        this.scrollOffset = clamp(this.scrollOffset, 0, this.maxScroll);

        this.hoveredRow = -1;
        this.hoveredRowIcon = false;
        renderList(graphics, mouseX, mouseY);
        renderClickHint(graphics);

        for (var widget : this.children()) {
            if (widget instanceof net.minecraft.client.gui.components.Renderable renderable) {
                renderable.render(graphics, mouseX, mouseY, partialTick);
            }
        }

        if (this.hoveredRowIcon && this.hoveredRow >= 0 && this.hoveredRow < this.materials.size()) {
            ItemStack stack = this.materials.get(this.hoveredRow).getDisplayStack();
            if (!stack.isEmpty()) {
                graphics.renderTooltip(this.font, stack, mouseX, mouseY);
            }
        }
    }

    private void renderClickHint(GuiGraphics graphics) {
        if (this.materials.isEmpty() || !RecipeViewerBridge.isAvailable()) {
            return;
        }
        Component hint = Component.translatable("trait.silentgearcatalog.hint.click_viewer");
        graphics.drawCenteredString(this.font, hint,
                this.panelX + this.panelWidth / 2,
                this.panelY + this.panelHeight - 12, 0x707070);
    }

    private void renderList(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.materials.isEmpty()) {
            graphics.drawString(this.font, Component.translatable("trait.silentgearcatalog.no_materials"),
                    this.panelX + 8, this.listY + 20, 0x888888, false);
            return;
        }

        int rows = this.visibleRows();
        int end = Math.min(this.materials.size(), this.scrollOffset + rows);

        for (int i = this.scrollOffset; i < end; i++) {
            CatalogEntry entry = this.materials.get(i);
            int rowY = this.listY + (i - this.scrollOffset) * ROW_HEIGHT;

            boolean hovered = mouseX >= this.panelX + 4 && mouseX < this.panelX + this.panelWidth - 4 &&
                    mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (hovered) {
                this.hoveredRow = i;
                this.hoveredRowIcon = mouseX >= this.panelX + 8 && mouseX < this.panelX + 28
                        && mouseY >= rowY + 5 && mouseY < rowY + 25;
            }

            graphics.fill(this.panelX + 4, rowY, this.panelX + this.panelWidth - 4, rowY + ROW_HEIGHT,
                    hovered ? 0x44FFFFFF : (i % 2 == 0 ? 0x22FFFFFF : 0x11FFFFFF));
            graphics.fill(this.panelX + 4, rowY + ROW_HEIGHT - 1,
                    this.panelX + this.panelWidth - 4, rowY + ROW_HEIGHT, 0x22FFFFFF);

            ItemStack stack = entry.getDisplayStack();
            if (!stack.isEmpty()) {
                graphics.renderItem(stack, this.panelX + 8, rowY + 5);
            }

            String name = this.font.plainSubstrByWidth(entry.getName(), this.panelWidth - 80);
            int color = hovered ? 0xFFFFAA : 0xFFFFFF;
            graphics.drawString(this.font, name, this.panelX + 30, rowY + 9, color, false);

            if (entry.getMaterialLevel() > 0) {
                String level = "Lv." + entry.getMaterialLevel();
                graphics.drawString(this.font, level, this.panelX + this.panelWidth - 8 - this.font.width(level),
                        rowY + 9, 0xFFAA00, false);
            }
        }

        if (this.maxScroll > 0) {
            int trackHeight = this.listBottom - this.listY - 2;
            int thumbHeight = Math.max(12, trackHeight * rows / this.materials.size());
            int thumbY = this.listY + 2 + (trackHeight - thumbHeight) * this.scrollOffset / this.maxScroll;
            graphics.fill(this.panelX + this.panelWidth - 6, this.listY + 2,
                    this.panelX + this.panelWidth - 4, this.listBottom - 2, 0x44FFFFFF);
            graphics.fill(this.panelX + this.panelWidth - 6, thumbY,
                    this.panelX + this.panelWidth - 4, thumbY + thumbHeight, 0xCCFFFFFF);
        }
    }

    private int visibleRows() {
        return Math.max(1, (this.listBottom - this.listY - 4) / ROW_HEIGHT);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.hoveredRowIcon) {
            return false;
        }
        if (this.maxScroll > 0) {
            int delta = (int) -scrollY;
            this.scrollOffset = clamp(this.scrollOffset + delta, 0, this.maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX < this.panelX || mouseX > this.panelX + this.panelWidth ||
                mouseY < this.panelY || mouseY > this.panelY + this.panelHeight) {
            this.onClose();
            return true;
        }

        int row = this.rowAt(mouseX, mouseY);
        if (row >= 0 && (button == 0 || button == 1) && RecipeViewerBridge.isAvailable()) {
            ItemStack stack = this.materials.get(row).getDisplayStack();
            boolean handled = button == 0
                    ? RecipeViewerBridge.showRecipes(stack)
                    : RecipeViewerBridge.showUses(stack);
            if (handled) {
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int rowAt(double mouseX, double mouseY) {
        if (this.materials.isEmpty()
                || mouseX < this.panelX + 4 || mouseX >= this.panelX + this.panelWidth - 4
                || mouseY < this.listY || mouseY >= this.listBottom) {
            return -1;
        }
        int row = (int) ((mouseY - this.listY) / ROW_HEIGHT);
        if (row < 0 || row >= this.visibleRows()) {
            return -1;
        }
        int index = this.scrollOffset + row;
        return index >= 0 && index < this.materials.size() ? index : -1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.onClose();
            return true;
        }
        if (RecipeViewerBridge.isAvailable() && this.hoveredRow >= 0 && this.hoveredRow < this.materials.size()
                && (keyCode == GLFW.GLFW_KEY_R || keyCode == GLFW.GLFW_KEY_U)) {
            ItemStack stack = this.materials.get(this.hoveredRow).getDisplayStack();
            boolean handled = keyCode == GLFW.GLFW_KEY_R
                    ? RecipeViewerBridge.showRecipes(stack)
                    : RecipeViewerBridge.showUses(stack);
            if (handled) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
