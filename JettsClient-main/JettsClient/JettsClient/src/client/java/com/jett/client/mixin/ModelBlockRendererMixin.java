package com.jett.client.mixin;

import com.jett.client.module.Modules;
import com.jett.client.module.Xray;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
	/** Xray: ores draw every face, everything else draws nothing. */
	@Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
	private static void jetts$xray(BlockAndTintGetter level, BlockState state, Direction direction, BlockPos neighborPos, CallbackInfoReturnable<Boolean> cir) {
		if (Modules.XRAY.isEnabled()) {
			cir.setReturnValue(Xray.isTarget(state));
		}
	}
}
