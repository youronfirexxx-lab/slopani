package com.slopani;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class SlopaniClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SlopaniConfig.load();
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			AnimationController.tick(mc);
			ScreenOpener.tick(mc);
		});
		ClientCommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess) -> SlopaniCommand.register(dispatcher));
		System.out.println("[Slopani] Loaded. Use /slopani to open settings.");
	}
}
