package com.slopani;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Opens a screen. Minecraft moved setScreen around in the 26.x releases (Minecraft -> Gui), so this
 * tries both places by reflection instead of hard-linking to one.
 */
public final class ScreenOpener {
	private static Screen pending = null;

	private ScreenOpener() {
	}

	/** Open on the next client tick (so closing the chat box doesn't immediately close our screen). */
	public static void openLater(Screen screen) {
		pending = screen;
	}

	public static void tick(Minecraft mc) {
		if (pending != null) {
			Screen s = pending;
			pending = null;
			open(mc, s);
		}
	}

	private static void open(Minecraft mc, Screen screen) {
		try {
			Method m = Minecraft.class.getMethod("setScreen", Screen.class);
			m.invoke(mc, screen);
			return;
		} catch (ReflectiveOperationException ignored) {
		}
		try {
			Object gui;
			try {
				Field f = Minecraft.class.getField("gui");
				gui = f.get(mc);
			} catch (NoSuchFieldException e) {
				gui = Minecraft.class.getMethod("gui").invoke(mc);
			}
			gui.getClass().getMethod("setScreen", Screen.class).invoke(gui, screen);
		} catch (ReflectiveOperationException e) {
			System.err.println("[Slopani] Could not open settings screen: " + e);
		}
	}
}
