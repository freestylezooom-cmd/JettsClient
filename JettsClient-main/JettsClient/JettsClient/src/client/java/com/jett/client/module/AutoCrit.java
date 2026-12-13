package com.jett.client.module;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/** Sends the small "packet crit" hop right before each melee attack. */
public class AutoCrit extends Module {
	public AutoCrit() {
		super("Auto Crit", "Every hit on the ground lands as a critical.", Category.COMBAT);
	}

	/** Called by the attack callback before the attack goes out. */
	public void beforeAttack(LocalPlayer p) {
		if (!isEnabled()) return;
		if (!p.onGround() || p.isInWater() || p.isInLava() || p.onClimbable() || p.isPassenger()) return;

		double x = p.getX(), y = p.getY(), z = p.getZ();
		p.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.0625, z, false, false));
		p.connection.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
	}
}
