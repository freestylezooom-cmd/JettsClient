package com.jett.client.gui;

import com.jett.client.module.Module;
import com.jett.client.module.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;

/** Jett's Client main menu: winter-themed, drawn entirely with fills and text. */
public class ClickGuiScreen extends Screen {
	private static final int W = 470, H = 320, HEADER = 40, SIDEBAR = 100;
	private static final String[] TABS = {"Combat", "Movement", "Render", "Utility"};
	private static final Module.Category[] CATS = {Module.Category.COMBAT, Module.Category.MOVEMENT, Module.Category.RENDER};

	private static int tab = 0;

	private static final int KEY_ENTER = 257, KEY_TAB = 258, KEY_BACKSPACE = 259, KEY_ESCAPE = 256, KEY_RSHIFT = 344;

	private static final class Field {
		final StringBuilder text;
		final int max;
		final boolean numeric;
		Field(String initial, int max, boolean numeric) { this.text = new StringBuilder(initial); this.max = max; this.numeric = numeric; }
	}

	private record Hit(int x, int y, int w, int h, Consumer<Double> action) {}

	private final float[][] flakes = new float[90][5]; // x, y, speed, size, phase
	private boolean flakesReady;
	private long lastNanos = System.nanoTime();
	private final Random random = new Random();

	private final List<Hit> hits = new ArrayList<>();
	private Module sliderModule;
	private int sliderX, sliderW;

	private final Field dupeAmount = new Field("1", 2, true);
	private final Field spawnItem = new Field("diamond", 40, false);
	private final Field spawnAmount = new Field("64", 4, true);
	private Field focused;
	private String status = "";

	public ClickGuiScreen() {
		super(Component.literal("Jett's Client"));
	}

	// ------------------------------------------------------------------ rendering

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float deltaTicks) {
		Font font = Minecraft.getInstance().font;
		hits.clear();

		// Slider dragging.
		if (sliderModule != null && sliderW > 0) applySlider(mouseX);

		// Background: deep night gradient + falling snow.
		Theme.gradient(g, 0, 0, this.width, this.height, 0xC0060E20, 0xC01A3556);
		drawSnow(g);

		int x0 = (this.width - W) / 2, y0 = (this.height - H) / 2;
		g.fill(x0, y0, x0 + W, y0 + H, Theme.PANEL);
		Theme.border(g, x0, y0, W, H, Theme.BORDER);

		// Header.
		Theme.gradient(g, x0 + 1, y0 + 1, W - 2, HEADER - 1, 0xFF173B63, 0xFF0F2742);
		Theme.snowflake(g, x0 + 18, y0 + 20, 6, Theme.SNOW);
		Theme.snowflake(g, x0 + W - 18, y0 + 20, 6, Theme.SNOW);
		text(g, font, "J E T T ' S   C L I E N T", x0 + 34, y0 + 12, Theme.TEXT);
		text(g, font, "winter edition", x0 + 34, y0 + 24, Theme.MUTED);
		g.fill(x0 + 1, y0 + HEADER, x0 + W - 1, y0 + HEADER + 1, Theme.BORDER);

		// Sidebar tabs.
		g.fill(x0 + 1, y0 + HEADER + 1, x0 + SIDEBAR, y0 + H - 1, Theme.PANEL_LIGHT);
		for (int i = 0; i < TABS.length; i++) {
			int ty = y0 + HEADER + 10 + i * 30;
			boolean active = i == tab;
			boolean hover = Theme.inside(mouseX, mouseY, x0 + 6, ty, SIDEBAR - 12, 24);
			if (active) g.fill(x0 + 6, ty, x0 + SIDEBAR - 6, ty + 24, Theme.ACCENT_DARK);
			else if (hover) g.fill(x0 + 6, ty, x0 + SIDEBAR - 6, ty + 24, 0x55407FB0);
			if (active) g.fill(x0 + 6, ty, x0 + 9, ty + 24, Theme.ACCENT);
			text(g, font, TABS[i], x0 + 16, ty + 8, active ? Theme.TEXT : Theme.MUTED);
			final int idx = i;
			hits.add(new Hit(x0 + 6, ty, SIDEBAR - 12, 24, mx -> { tab = idx; focused = null; }));
		}

		// Content.
		int cx = x0 + SIDEBAR + 12, cy = y0 + HEADER + 12, cw = W - SIDEBAR - 24;
		if (tab < CATS.length) drawModules(g, font, cx, cy, cw, mouseX, mouseY, Modules.in(CATS[tab]));
		else drawUtility(g, font, cx, cy, cw, mouseX, mouseY);

		// Footer.
		text(g, font, "Right Shift closes this menu", x0 + 12, y0 + H - 14, Theme.MUTED);
		if (!status.isEmpty()) text(g, font, status, x0 + SIDEBAR + 12, y0 + H - 14, Theme.ACCENT);
	}

	private void drawModules(GuiGraphicsExtractor g, Font font, int x, int y, int w, int mx, int my, List<Module> modules) {
		for (Module m : modules) {
			int rowH = m.valueLabel != null ? 58 : 36;
			boolean hover = Theme.inside(mx, my, x, y, w, 34);
			g.fill(x, y, x + w, y + rowH - 2, hover ? 0xEE1B4468 : 0xEE112B48);
			Theme.border(g, x, y, w, rowH - 2, m.isEnabled() ? Theme.ACCENT : 0xFF27496E);

			text(g, font, m.name, x + 10, y + 7, Theme.TEXT);
			text(g, font, m.description, x + 10, y + 20, Theme.MUTED);

			// Toggle pill.
			int px = x + w - 42, py = y + 10;
			g.fill(px, py, px + 30, py + 14, m.isEnabled() ? Theme.ACCENT_DARK : Theme.OFF);
			Theme.border(g, px, py, 30, 14, m.isEnabled() ? Theme.ACCENT : 0xFF3C587A);
			int kx = m.isEnabled() ? px + 17 : px + 3;
			g.fill(kx, py + 3, kx + 10, py + 11, m.isEnabled() ? Theme.SNOW : Theme.MUTED);
			hits.add(new Hit(x, y, w, 34, d -> m.toggle()));

			if (m.valueLabel != null) {
				int sy = y + 38, sx = x + 10, sw = w - 90;
				text(g, font, String.format(Locale.ROOT, "%s: %.2f", m.valueLabel, m.value), x + w - 76, sy - 1, Theme.TEXT);
				g.fill(sx, sy + 3, sx + sw, sy + 7, Theme.OFF);
				float t = (float) ((m.value - m.min) / (m.max - m.min));
				int fx = sx + (int) (sw * Mth.clamp(t, 0f, 1f));
				g.fill(sx, sy + 3, fx, sy + 7, Theme.ACCENT);
				g.fill(fx - 2, sy, fx + 3, sy + 10, Theme.SNOW);
				hits.add(new Hit(sx - 4, sy - 3, sw + 8, 16, d -> { sliderModule = m; sliderX = sx; sliderW = sw; applySlider(d); }));
			}
			y += rowH + 2;
		}
	}

	private void drawUtility(GuiGraphicsExtractor g, Font font, int x, int y, int w, int mx, int my) {
		text(g, font, "Commands for your own server", x, y, Theme.TEXT);
		text(g, font, "Needs the HardcoreHacks plugin and operator permission.", x, y + 12, Theme.MUTED);
		y += 32;

		// Dupe.
		panel(g, x, y, w, 56);
		text(g, font, "Dupe held item", x + 10, y + 8, Theme.TEXT);
		text(g, font, "copies:", x + 10, y + 34, Theme.MUTED);
		field(g, font, dupeAmount, x + 52, y + 29, 40, mx, my);
		button(g, font, "Dupe", x + w - 90, y + 26, 80, 20, mx, my, d -> run("dupe " + clampInt(dupeAmount, 1, 64, 1)));
		y += 66;

		// Spawn item.
		panel(g, x, y, w, 86);
		text(g, font, "Spawn item", x + 10, y + 8, Theme.TEXT);
		text(g, font, "item id:", x + 10, y + 34, Theme.MUTED);
		field(g, font, spawnItem, x + 58, y + 29, 150, mx, my);
		text(g, font, "amount:", x + 10, y + 60, Theme.MUTED);
		field(g, font, spawnAmount, x + 58, y + 55, 50, mx, my);
		button(g, font, "Spawn", x + w - 90, y + 52, 80, 20, mx, my, d -> spawn());
	}

	private void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, 0xEE112B48);
		Theme.border(g, x, y, w, h, 0xFF27496E);
	}

	private void button(GuiGraphicsExtractor g, Font font, String label, int x, int y, int w, int h, int mx, int my, Consumer<Double> action) {
		boolean hover = Theme.inside(mx, my, x, y, w, h);
		g.fill(x, y, x + w, y + h, hover ? Theme.ACCENT : Theme.ACCENT_DARK);
		Theme.border(g, x, y, w, h, Theme.BORDER);
		text(g, font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, Theme.TEXT);
		hits.add(new Hit(x, y, w, h, action));
	}

	private void field(GuiGraphicsExtractor g, Font font, Field f, int x, int y, int w, int mx, int my) {
		boolean isFocused = focused == f;
		g.fill(x, y, x + w, y + 16, 0xFF081525);
		Theme.border(g, x, y, w, 16, isFocused ? Theme.ACCENT : 0xFF3C587A);
		String shown = f.text.toString();
		boolean caret = isFocused && (System.currentTimeMillis() / 500) % 2 == 0;
		text(g, font, shown + (caret ? "_" : ""), x + 4, y + 4, Theme.TEXT);
		hits.add(new Hit(x, y, w, 16, d -> focused = f));
	}

	private void drawSnow(GuiGraphicsExtractor g) {
		long now = System.nanoTime();
		float dt = Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
		lastNanos = now;
		float time = now / 1_000_000_000f;

		if (!flakesReady) {
			for (float[] f : flakes) respawn(f, true);
			flakesReady = true;
		}
		for (float[] f : flakes) {
			f[1] += f[2] * dt;
			f[0] += (float) Math.sin(time * 0.8f + f[4]) * 12f * dt;
			if (f[1] > this.height + 4) respawn(f, false);
			int size = (int) f[3];
			int alpha = size >= 3 ? 0xFF : size == 2 ? 0xCC : 0x99;
			int color = (alpha << 24) | 0xFFFFFF;
			int fx = (int) f[0], fy = (int) f[1];
			if (size >= 3) Theme.snowflake(g, fx, fy, 2, color);
			else g.fill(fx, fy, fx + size, fy + size, color);
		}
	}

	private void respawn(float[] f, boolean anywhere) {
		f[0] = random.nextFloat() * this.width;
		f[1] = anywhere ? random.nextFloat() * this.height : -4;
		f[2] = 14 + random.nextFloat() * 36;
		f[3] = 1 + random.nextInt(3);
		f[4] = random.nextFloat() * 6.28f;
	}

	private static void text(GuiGraphicsExtractor g, Font font, String s, int x, int y, int color) {
		g.text(font, s, x, y, color);
	}

	// ------------------------------------------------------------------ actions

	private void applySlider(double mouseX) {
		Module m = sliderModule;
		double t = Mth.clamp((mouseX - sliderX) / sliderW, 0.0, 1.0);
		double v = m.min + (m.max - m.min) * t;
		m.value = Math.round(v * 100.0) / 100.0;
	}

	private void run(String command) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		mc.player.connection.sendCommand(command);
		status = "Sent /" + command;
	}

	private void spawn() {
		String id = spawnItem.text.toString().trim().toLowerCase(Locale.ROOT);
		if (id.isEmpty()) { status = "Enter an item id first."; return; }
		run("spawnitem " + id + " " + clampInt(spawnAmount, 1, 2304, 1));
	}

	private static int clampInt(Field f, int lo, int hi, int fallback) {
		try {
			return Mth.clamp(Integer.parseInt(f.text.toString().trim()), lo, hi);
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	// ------------------------------------------------------------------ input

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		if (click.button() != 0) return super.mouseClicked(click, doubled);
		double mx = click.x(), my = click.y();
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit h = hits.get(i);
			if (Theme.inside(mx, my, h.x(), h.y(), h.w(), h.h())) {
				focused = null;
				h.action().accept(mx);
				return true;
			}
		}
		focused = null;
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent click) {
		sliderModule = null;
		return super.mouseReleased(click);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		if (focused != null) {
			if (key == KEY_BACKSPACE) {
				if (focused.text.length() > 0) focused.text.deleteCharAt(focused.text.length() - 1);
				return true;
			}
			if (key == KEY_ENTER) {
				Field f = focused;
				focused = null;
				if (f == dupeAmount) run("dupe " + clampInt(dupeAmount, 1, 64, 1));
				else spawn();
				return true;
			}
			if (key == KEY_TAB) {
				focused = focused == spawnItem ? spawnAmount : spawnItem;
				return true;
			}
			if (key == KEY_ESCAPE) { focused = null; return true; }
			return true; // swallow other keys while typing
		}
		if (key == KEY_RSHIFT) {
			this.onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (focused == null) return super.charTyped(event);
		int cp = event.codepoint();
		char c = (char) cp;
		boolean ok = focused.numeric
			? c >= '0' && c <= '9'
			: (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == ':' || c == '.' || c == '/' || c == '-';
		if (ok && focused.text.length() < focused.max) focused.text.append(c);
		return true;
	}
}
