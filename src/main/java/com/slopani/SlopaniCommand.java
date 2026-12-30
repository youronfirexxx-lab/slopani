package com.slopani;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.slopani.gui.SlopaniScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

public final class SlopaniCommand {
	private SlopaniCommand() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> d) {
		d.register(ClientCommandManager.literal("slopani")
				.executes(ctx -> {
					ScreenOpener.openLater(new SlopaniScreen());
					return 1;
				})
				.then(ClientCommandManager.literal("toggle").executes(ctx -> {
					SlopaniConfig c = SlopaniConfig.INSTANCE;
					c.enabled = !c.enabled;
					SlopaniConfig.save();
					ctx.getSource().sendFeedback(Component.literal("Slopani " + (c.enabled ? "enabled" : "disabled")));
					return 1;
				}))
				.then(ClientCommandManager.literal("test").executes(ctx -> {
					AnimationController.trigger(0);
					return 1;
				}))
				.then(ClientCommandManager.literal("list").executes(ctx -> {
					ctx.getSource().sendFeedback(Component.literal("Presets: " + String.join(", ", Presets.names())));
					return 1;
				}))
				.then(ClientCommandManager.literal("status").executes(ctx -> {
					SlopaniConfig c = SlopaniConfig.INSTANCE;
					String hook = AnimationController.hookHits > 0
							? "hand render hook is working (" + AnimationController.hookHits + " calls)"
							: "hand render hook has NOT run yet. Hold an item in first person; if this stays 0, the mixin target needs updating.";
					ctx.getSource().sendFeedback(Component.literal(
							"Slopani " + (c.enabled ? "on" : "off") + ", preset: " + c.preset + " - " + hook));
					return 1;
				}))
				.then(ClientCommandManager.literal("preset")
						.then(ClientCommandManager.argument("name", StringArgumentType.greedyString())
								.suggests((ctx, b) -> {
									for (String n : Presets.names()) b.suggest(n);
									return b.buildFuture();
								})
								.executes(ctx -> {
									String wanted = StringArgumentType.getString(ctx, "name").trim();
									for (String n : Presets.names()) {
										if (n.equalsIgnoreCase(wanted)) {
											SlopaniConfig.INSTANCE.applyPreset(n);
											SlopaniConfig.save();
											AnimationController.trigger(0);
											ctx.getSource().sendFeedback(Component.literal("Preset: " + n));
											return 1;
										}
									}
									ctx.getSource().sendFeedback(Component.literal("Unknown preset. Try /slopani list"));
									return 0;
								}))));
	}
}
