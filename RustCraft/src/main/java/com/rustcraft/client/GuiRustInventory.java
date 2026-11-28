package com.rustcraft.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;

/**
 * Rust-like inventory: equipment column, 9x3 backpack, belt row, 2x2 crafting.
 * Uses the vanilla player container, so it works with any server.
 */
public class GuiRustInventory extends GuiContainer {
    private static final int W = 330;
    private static final int H = 132;
    private static final int ACCENT = 0xFFCD412B;

    private final EntityPlayer player;

    public GuiRustInventory(EntityPlayer player) {
        super(player.inventoryContainer);
        this.player = player;
        this.xSize = W;
        this.ySize = H;
    }

    @Override
    public void initGui() {
        super.initGui();
        layoutSlots();
    }

    private void layoutSlots() {
        for (Slot s : inventorySlots.inventorySlots) {
            int n = s.slotNumber;
            if (n == 0) {                       // crafting output
                s.xPos = 304; s.yPos = 40;
            } else if (n <= 4) {                // crafting grid 2x2
                int i = n - 1;
                s.xPos = 262 + (i % 2) * 18;
                s.yPos = 31 + (i / 2) * 18;
            } else if (n <= 8) {                // armor: head, chest, legs, feet
                s.xPos = 10;
                s.yPos = 28 + (n - 5) * 18;
            } else if (n <= 35) {               // backpack 9x3
                int i = n - 9;
                s.xPos = 90 + (i % 9) * 18;
                s.yPos = 31 + (i / 9) * 18;
            } else if (n <= 44) {               // belt
                s.xPos = 90 + (n - 36) * 18;
                s.yPos = 100;
            } else {                            // off hand
                s.xPos = 10;
                s.yPos = 104;
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    private void panel(int x, int y, int w, int h) {
        drawRect(x, y, x + w, y + h, 0xD0141414);
        drawRect(x, y, x + w, y + 1, 0xFF3A3A3A);
        drawRect(x, y + h - 1, x + w, y + h, 0xFF3A3A3A);
        drawRect(x, y, x + 1, y + h, 0xFF3A3A3A);
        drawRect(x + w - 1, y, x + w, y + h, 0xFF3A3A3A);
        drawRect(x + 1, y + 1, x + w - 1, y + 13, 0xFF1E1E1E);
        drawRect(x + 1, y + 13, x + w - 1, y + 14, ACCENT);
    }

    private void cell(int x, int y, int border) {
        drawRect(x, y, x + 18, y + 18, border);
        drawRect(x + 1, y + 1, x + 17, y + 17, 0xFF222222);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int l = guiLeft;
        int t = guiTop;
        panel(l + 4, t + 4, 78, 124);     // equipment
        panel(l + 84, t + 4, 170, 124);   // inventory + belt
        panel(l + 256, t + 4, 70, 124);   // crafting

        for (Slot s : inventorySlots.inventorySlots) {
            boolean selected = s.slotNumber >= 36 && s.slotNumber <= 44
                    && s.slotNumber - 36 == player.inventory.currentItem;
            cell(l + s.xPos - 1, t + s.yPos - 1, selected ? ACCENT : 0xFF4A4A4A);
        }
        GuiInventory.drawEntityOnScreen(l + 52, t + 100, 28,
                (float) (l + 52) - mouseX, (float) (t + 100 - 45) - mouseY, mc.player);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        int color = 0xFFD0D0D0;
        fontRenderer.drawString(I18n.format("rustcraft.gui.equipment"), 8, 6, color);
        fontRenderer.drawString(I18n.format("rustcraft.gui.inventory"), 88, 6, color);
        fontRenderer.drawString(I18n.format("rustcraft.gui.belt"), 88, 89, color);
        fontRenderer.drawString(I18n.format("rustcraft.gui.crafting"), 260, 6, color);
        fontRenderer.drawString(">>", 288, 44, 0xFF888888);
    }
}
