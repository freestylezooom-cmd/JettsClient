package com.jett.client.gui;

import com.jett.client.module.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Inventory + armor panel drawn on the HUD. */
public final class InventoryHud {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private InventoryHud() {}

	public static void extract(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		if (!Modules.INVENTORY_HUD.isEnabled() || mc.player == null) return;
		Font font = mc.font;

		int x = 6, y = 6, w = 9 * 18 + 8, h = 14 + 18 + 3 * 18 + 8;
		g.fill(x, y, x + w, y + h, Theme.PANEL);
		Theme.border(g, x, y, w, h, Theme.BORDER);
		Theme.snowflake(g, x + 8, y + 7, 3, Theme.ACCENT);
		g.text(font, "Inventory", x + 16, y + 3, Theme.TEXT);

		// Armor row: helmet, chestplate, leggings, boots ... offhand on the right.
		int rowY = y + 14;
		for (int i = 0; i < ARMOR.length; i++) {
			slot(g, font, mc.player.getItemBySlot(ARMOR[i]), x + 4 + i * 18, rowY);
		}
		slot(g, font, mc.player.getOffhandItem(), x + 4 + 8 * 18, rowY);

		// Main inventory (hotbar excluded: slots 9..35).
		int gridY = rowY + 18;
		for (int i = 0; i < 27; i++) {
			slot(g, font, mc.player.getInventory().getItem(9 + i), x + 4 + (i % 9) * 18, gridY + (i / 9) * 18);
		}
	}

	private static void slot(GuiGraphicsExtractor g, Font font, ItemStack stack, int x, int y) {
		g.fill(x, y, x + 17, y + 17, 0x66284A6E);
		if (stack.isEmpty()) return;
		g.item(stack, x + 1, y + 1);
		g.itemDecorations(font, stack, x + 1, y + 1);
	}
}
