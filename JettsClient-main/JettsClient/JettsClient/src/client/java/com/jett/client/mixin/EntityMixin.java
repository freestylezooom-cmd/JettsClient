package com.jett.client.mixin;

import com.jett.client.module.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/** Player ESP: other players get the vanilla glow outline, which renders through walls. */
	@Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
	private void jetts$esp(CallbackInfoReturnable<Boolean> cir) {
		if (Modules.PLAYER_ESP.isEnabled()
			&& (Object) this instanceof AbstractClientPlayer other
			&& other != Minecraft.getInstance().player) {
			cir.setReturnValue(true);
		}
	}

	/** Freecam: mouse movement rotates the camera instead of the player. */
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void jetts$freecamLook(double xo, double yo, CallbackInfo ci) {
		if ((Object) this == Minecraft.getInstance().player && Modules.FREECAM.isEnabled()) {
			Modules.FREECAM.look(xo * 0.15, yo * 0.15);
			ci.cancel();
		}
	}
}
