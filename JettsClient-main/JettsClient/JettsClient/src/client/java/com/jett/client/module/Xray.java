package com.jett.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Hides every block except ores and a few valuables; adds client-side night vision so they are visible. */
public class Xray extends Module {
	public Xray() {
		super("Xray", "See ores, debris, spawners and chests through the terrain.", Category.RENDER);
	}

	public static boolean isTarget(BlockState s) {
		return s.is(BlockTags.COAL_ORES) || s.is(BlockTags.IRON_ORES) || s.is(BlockTags.GOLD_ORES)
			|| s.is(BlockTags.COPPER_ORES) || s.is(BlockTags.REDSTONE_ORES) || s.is(BlockTags.LAPIS_ORES)
			|| s.is(BlockTags.DIAMOND_ORES) || s.is(BlockTags.EMERALD_ORES)
			|| s.is(Blocks.NETHER_QUARTZ_ORE) || s.is(Blocks.NETHER_GOLD_ORE) || s.is(Blocks.ANCIENT_DEBRIS)
			|| s.is(Blocks.SPAWNER) || s.is(Blocks.CHEST) || s.is(Blocks.TRAPPED_CHEST) || s.is(Blocks.ENDER_CHEST);
	}

	@Override
	protected void onEnable(Minecraft mc) { reload(mc); }

	@Override
	protected void onDisable(Minecraft mc) {
		if (mc.player != null && mc.player.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(MobEffects.NIGHT_VISION.value()))) {
			mc.player.removeEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(MobEffects.NIGHT_VISION.value()));
		}
		reload(mc);
	}

	private void reload(Minecraft mc) {
		if (mc.levelExtractor != null) mc.execute(mc.levelExtractor::allChanged);
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null) return;
		var nv = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(MobEffects.NIGHT_VISION.value());
		MobEffectInstance current = mc.player.getEffect(nv);
		if (current == null || current.getDuration() < 300) {
			mc.player.addEffect(new MobEffectInstance(nv, 420, 0));
		}
	}
}
