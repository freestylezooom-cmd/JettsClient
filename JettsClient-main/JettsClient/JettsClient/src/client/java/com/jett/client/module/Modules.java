package com.jett.client.module;

import java.util.List;

public final class Modules {
	public static final AutoCrit AUTO_CRIT = new AutoCrit();
	public static final PlayerEsp PLAYER_ESP = new PlayerEsp();
	public static final Freecam FREECAM = new Freecam();
	public static final Speed SPEED = new Speed();
	public static final Xray XRAY = new Xray();
	public static final InventoryHudModule INVENTORY_HUD = new InventoryHudModule();

	public static final List<Module> ALL = List.of(AUTO_CRIT, PLAYER_ESP, FREECAM, SPEED, XRAY, INVENTORY_HUD);

	private Modules() {}

	public static List<Module> in(Module.Category category) {
		return ALL.stream().filter(m -> m.category == category).toList();
	}
}
