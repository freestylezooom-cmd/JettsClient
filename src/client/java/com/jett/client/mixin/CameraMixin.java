package com.jett.client.mixin;

import com.jett.client.module.Modules;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private boolean detached;

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void jetts$detach(float partialTicks, CallbackInfo ci) {
		if (Modules.FREECAM.isEnabled()) this.detached = true; // draws your body
	}

	@ModifyArgs(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
	private void jetts$position(Args args, @Local(argsOnly = true) float partialTicks) {
		if (Modules.FREECAM.isEnabled()) {
			args.set(0, Modules.FREECAM.getX(partialTicks));
			args.set(1, Modules.FREECAM.getY(partialTicks));
			args.set(2, Modules.FREECAM.getZ(partialTicks));
		}
	}

	@ModifyArgs(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
	private void jetts$rotation(Args args, @Local(argsOnly = true) float partialTicks) {
		if (Modules.FREECAM.isEnabled()) {
			args.set(0, Modules.FREECAM.getYaw(partialTicks));
			args.set(1, Modules.FREECAM.getPitch(partialTicks));
		}
	}

	@ModifyVariable(method = "getMaxZoom", at = @At("HEAD"), argsOnly = true)
	private float jetts$noZoomOut(float dist) {
		return Modules.FREECAM.isEnabled() ? 0f : dist;
	}
}
