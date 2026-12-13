package com.jett.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Winter palette + tiny drawing helpers (everything is plain fills, so it is version-proof). */
public final class Theme {
	public static final int DIM = 0xB0040A16;
	public static final int PANEL = 0xEA0C1B30;
	public static final int PANEL_LIGHT = 0xEA14304F;
	public static final int BORDER = 0xFF8FD3FF;
	public static final int ACCENT = 0xFF6EC8FF;
	public static final int ACCENT_DARK = 0xFF2C7FB8;
	public static final int TEXT = 0xFFEAF6FF;
	public static final int MUTED = 0xFF8FA9C4;
	public static final int OFF = 0xFF2A3F5C;
	public static final int SNOW = 0xFFFFFFFF;

	private Theme() {}

	public static void border(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
		g.fill(x, y, x + w, y + 1, color);
		g.fill(x, y + h - 1, x + w, y + h, color);
		g.fill(x, y, x + 1, y + h, color);
		g.fill(x + w - 1, y, x + w, y + h, color);
	}

	public static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	/** Vertical gradient built from thin strips. */
	public static void gradient(GuiGraphicsExtractor g, int x, int y, int w, int h, int top, int bottom) {
		int steps = Math.max(1, Math.min(h, 48));
		for (int i = 0; i < steps; i++) {
			float t = i / (float) steps;
			int y0 = y + (int) (h * i / (float) steps);
			int y1 = y + (int) (h * (i + 1) / (float) steps);
			g.fill(x, y0, x + w, y1, lerp(top, bottom, t));
		}
	}

	public static int lerp(int a, int b, float t) {
		int ca = (int) (((a >>> 24) & 0xFF) + (((b >>> 24) & 0xFF) - ((a >>> 24) & 0xFF)) * t);
		int cr = (int) (((a >>> 16) & 0xFF) + (((b >>> 16) & 0xFF) - ((a >>> 16) & 0xFF)) * t);
		int cg = (int) (((a >>> 8) & 0xFF) + (((b >>> 8) & 0xFF) - ((a >>> 8) & 0xFF)) * t);
		int cb = (int) ((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
		return (ca << 24) | (cr << 16) | (cg << 8) | cb;
	}

	/** A little pixel snowflake (plus + diagonals) used in the header. */
	public static void snowflake(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
		g.fill(cx - r, cy, cx + r + 1, cy + 1, color);
		g.fill(cx, cy - r, cx + 1, cy + r + 1, color);
		for (int i = 1; i <= r - 1; i++) {
			g.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, color);
			g.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, color);
			g.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, color);
			g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, color);
		}
	}
}
