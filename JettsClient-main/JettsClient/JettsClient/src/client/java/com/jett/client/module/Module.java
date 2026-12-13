package com.jett.client.module;

import net.minecraft.client.Minecraft;

/** Base class for every toggleable feature. */
public abstract class Module {
	public enum Category { COMBAT, MOVEMENT, RENDER }

	public final String name;
	public final String description;
	public final Category category;
	private boolean enabled;

	// Optional single slider setting (shown in the GUI when valueLabel != null).
	public String valueLabel;
	public double value, min, max;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	protected void slider(String label, double min, double max, double def) {
		this.valueLabel = label;
		this.min = min;
		this.max = max;
		this.value = def;
	}

	public boolean isEnabled() { return enabled; }

	public void toggle() { setEnabled(!enabled); }

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) return;
		this.enabled = enabled;
		Minecraft mc = Minecraft.getInstance();
		if (enabled) onEnable(mc); else onDisable(mc);
	}

	protected void onEnable(Minecraft mc) {}
	protected void onDisable(Minecraft mc) {}
	/** Called at the start of every client tick while enabled and in a world. */
	public void onTick(Minecraft mc) {}
}
