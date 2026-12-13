package com.jett.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Sets horizontal velocity directly from your WASD input. */
public class Speed extends Module {
	private static final double BASE = 0.28; // roughly vanilla sprint speed, blocks per tick

	public Speed() {
		super("Speed", "Move faster on the ground and in the air.", Category.MOVEMENT);
		slider("Multiplier", 1.0, 5.0, 1.8);
	}

	@Override
	public void onTick(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null || Modules.FREECAM.isEnabled()) return;
		if (p.isInWater() || p.isInLava() || p.isFallFlying() || p.isPassenger() || p.getAbilities().flying) return;

		float forward = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		float strafe = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
		if (forward == 0 && strafe == 0) return;

		double yaw = Math.toRadians(p.getYRot());
		double fx = -Math.sin(yaw), fz = Math.cos(yaw);   // forward
		double rx = -Math.cos(yaw), rz = -Math.sin(yaw);  // right
		double dx = fx * forward + rx * strafe;
		double dz = fz * forward + rz * strafe;
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len == 0) return;

		double speed = BASE * value;
		Vec3 old = p.getDeltaMovement();
		p.setDeltaMovement(dx / len * speed, old.y, dz / len * speed);
	}
}
