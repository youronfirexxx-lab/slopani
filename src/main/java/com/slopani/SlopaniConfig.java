package com.slopani;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SlopaniConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("slopani.json");

	public static SlopaniConfig INSTANCE = new SlopaniConfig();

	public boolean enabled = true;
	public String preset = "Classic Spin";

	/** Animate the main hand / off hand. */
	public boolean mainHand = true;
	public boolean offHand = true;

	/** Play when the held item type changes (e.g. something swapped into your hand). */
	public boolean triggerOnItemChange = true;
	/** Also play when you scroll to a slot holding the same kind of item as before. */
	public boolean replayOnSameItem = true;
	/** Don't animate an empty hand. */
	public boolean skipEmptyHand = true;

	/** Scales every offset, spin, arc, scale change and wobble. */
	public float intensity = 1.0f;
	/** Playback speed multiplier. 2 = twice as fast. */
	public float speed = 1.0f;

	public Params params = Presets.get("Classic Spin");

	public void applyPreset(String name) {
		Params p = Presets.get(name);
		if (p != null) {
			params = p;
			preset = name;
		}
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				SlopaniConfig c = GSON.fromJson(Files.readString(FILE), SlopaniConfig.class);
				if (c != null) {
					if (c.params == null) c.params = Presets.get("Classic Spin");
					if (c.params.easing == null) c.params.easing = Easing.EASE_OUT;
					if (c.preset == null) c.preset = Presets.CUSTOM;
					INSTANCE = c;
				}
			} else {
				save();
			}
		} catch (Exception e) {
			System.err.println("[Slopani] Could not read config, using defaults: " + e);
			INSTANCE = new SlopaniConfig();
		}
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(INSTANCE));
		} catch (IOException e) {
			System.err.println("[Slopani] Could not save config: " + e);
		}
	}
}
