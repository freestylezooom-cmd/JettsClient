package com.jett.client;

import com.jett.client.gui.ClickGuiScreen;
import com.jett.client.gui.InventoryHud;
import com.jett.client.module.Module;
import com.jett.client.module.Modules;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public class JettsClient implements ClientModInitializer {
	public static final String MOD_ID = "jettsclient";
	public static KeyMapping OPEN_GUI;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		OPEN_GUI = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.jettsclient.open_gui", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));

		ClientTickEvents.START_CLIENT_TICK.register(mc -> {
			if (mc.player == null || mc.level == null) return;
			while (OPEN_GUI.consumeClick()) {
				if (mc.gui.screen() == null) mc.gui.setScreen(new ClickGuiScreen());
			}
			for (Module m : Modules.ALL) {
				if (m.isEnabled()) m.onTick(mc);
			}
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "inventory"), InventoryHud::extract);

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			Minecraft mc = Minecraft.getInstance();
			if (player == mc.player && mc.player != null && entity instanceof LivingEntity) {
				Modules.AUTO_CRIT.beforeAttack(mc.player);
			}
			return InteractionResult.PASS;
		});
	}
}
