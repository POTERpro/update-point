package com.example.simplewaypoints;

import com.example.simplewaypoints.screen.WaypointListScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class WaypointsClient implements ClientModInitializer {
	public static final String MOD_ID = "simplewaypoints";
	private static KeyMapping openKey;
	private static KeyMapping quickKey;
	private static boolean wasDead;

	@Override
	public void onInitializeClient() {
		WaypointManager.load();

		openKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.simplewaypoints.open", InputConstants.KEY_B, KeyMapping.Category.MISC));
		quickKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.simplewaypoints.quick", InputConstants.KEY_N, KeyMapping.Category.MISC));

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "waypoints"), WaypointHud::extract);
		WaypointCommands.register();

		ClientTickEvents.END_CLIENT_TICK.register(WaypointsClient::onTick);
	}

	private static void onTick(Minecraft mc) {
		if (mc.player == null) {
			ViewTracker.reset();
			wasDead = false;
			return;
		}
		ViewTracker.tick(mc.player);

		// метка смерти: ставится один раз в момент гибели, старая метка смерти заменяется
		boolean dead = mc.player.getHealth() <= 0.0f;
		if (dead && !wasDead) {
			WaypointManager.addAtPlayer(mc,
					Component.translatable("simplewaypoints.death_name").getString(), 0xAA0000, true);
		}
		wasDead = dead;

		while (openKey.consumeClick()) {
			if (mc.gui.screen() == null) {
				mc.gui.setScreen(new WaypointListScreen());
			}
		}
		while (quickKey.consumeClick()) {
			if (mc.gui.screen() == null) {
				String name = Component.translatable("simplewaypoints.default_name").getString()
						+ " " + (WaypointManager.all().size() + 1);
				WaypointManager.addAtPlayer(mc, name, WaypointManager.nextColor(), false);
			}
		}
	}
}
