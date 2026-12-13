package com.jett.client.module;

/** Flag only: EntityMixin makes other players glow (outline visible through walls). */
public class PlayerEsp extends Module {
	public PlayerEsp() {
		super("Player ESP", "Outlines other players through walls.", Category.RENDER);
	}
}
