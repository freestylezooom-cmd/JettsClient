package com.jett.client.module;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Detaches the camera from your body. CameraMixin / EntityMixin / KeyboardInputMixin do the hooking. */
public class Freecam extends Module {
	private double x, y, z, px, py, pz;
	private float yaw, pitch, pyaw, ppitch;
	private CameraType previousView = CameraType.FIRST_PERSON;

	public Freecam() {
		super("Freecam", "Fly a camera around while your body stays put.", Category.RENDER);
		slider("Speed", 0.2, 3.0, 1.0);
	}

	@Override
	protected void onEnable(Minecraft mc) {
		if (mc.player == null) { setEnabled(false); return; }
		Vec3 cam = mc.gameRenderer.mainCamera().position();
		x = px = cam.x;
		y = py = cam.y;
		z = pz = cam.z;
		yaw = pyaw = mc.player.getYRot();
		pitch = ppitch = mc.player.getXRot();
		previousView = mc.options.getCameraType();
		mc.options.setCameraType(CameraType.FIRST_PERSON);
	}

	@Override
	protected void onDisable(Minecraft mc) {
		mc.options.setCameraType(previousView);
	}

	/** Mouse look (called from EntityMixin instead of turning the player). */
	public void look(double dYaw, double dPitch) {
		yaw += (float) dYaw;
		pitch = Mth.clamp(pitch + (float) dPitch, -90f, 90f);
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null) return;
		px = x; py = y; pz = z;
		pyaw = yaw; ppitch = pitch;

		// Keep the camera's rotation continuous between ticks.
		double rad = Math.toRadians(yaw);
		double fx = -Math.sin(rad), fz = Math.cos(rad);
		double rx = -Math.cos(rad), rz = -Math.sin(rad);

		float forward = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		float strafe = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
		float vertical = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);

		double s = 0.5 * value;
		double dx = fx * forward + rx * strafe;
		double dz = fz * forward + rz * strafe;
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len > 1) { dx /= len; dz /= len; }

		x += dx * s;
		z += dz * s;
		y += vertical * s;
	}

	public double getX(float pt) { return Mth.lerp((double) pt, px, x); }
	public double getY(float pt) { return Mth.lerp((double) pt, py, y); }
	public double getZ(float pt) { return Mth.lerp((double) pt, pz, z); }
	public float getYaw(float pt) { return Mth.lerp(pt, pyaw, yaw); }
	public float getPitch(float pt) { return Mth.lerp(pt, ppitch, pitch); }
}
