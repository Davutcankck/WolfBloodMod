package com.example.client;

import com.example.WolfBlocks;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.RenderType;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {

	private static KeyMapping PANEL_TUSU;

	private static KeyMapping DONUSUM_TUSU;

	public static boolean panelTusuEslesirMi(int keyCode, int scanCode) {
		return PANEL_TUSU != null && PANEL_TUSU.matches(keyCode, scanCode);
	}

	@Override
	public void onInitializeClient() {
		WolfClientConfig.load();

		DONUSUM_TUSU = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.wolfblood.transform",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_G,
				"category.wolfblood"
		));
		PANEL_TUSU = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.wolfblood.panel",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_P,
				"category.wolfblood"
		));

		WolfClientEffects.register();
		WolfClientState.register();
		WolfLevelClientState.register();

		// Kurt Otu bitki bloğu şeffaf/kesikli (cutout) render katmanında çizilsin
		BlockRenderLayerMap.INSTANCE.putBlock(WolfBlocks.KURT_OTU_BITKISI, RenderType.cutout());

		EntityModelLayerRegistry.registerModelLayer(WolfModelLayers.LYCAN_KULAK, LycanKulakModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(WolfModelLayers.LYCAN_PENCE, LycanPencelerModel::createBodyLayer);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (DONUSUM_TUSU.consumeClick()) {
				if (client.player != null) {
					client.player.connection.sendCommand("kurtadam");
				}
			}
			while (PANEL_TUSU.consumeClick()) {
				if (client.player != null) {
					if (WolfLevelClientState.enfekteMi()) {
						client.setScreen(new KurtPaneliScreen());
					} else {
						client.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Damarlarında henüz kurt kanı yok."), true);
					}
				}
			}
		});
	}
}
