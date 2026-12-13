package com.jett.client.module;

/** Flag only: JettsClient's HUD element draws the panel while this is enabled. */
public class InventoryHudModule extends Module {
	public InventoryHudModule() {
		super("Inventory HUD", "Shows your inventory and armor on screen.", Category.RENDER);
		setEnabled(true);
	}
}
