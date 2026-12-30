package com.slopani;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Built-in presets. Add your own by adding a line in the static block. */
public final class Presets {
	private static final Map<String, Params> ALL = new LinkedHashMap<>();

	public static final String CUSTOM = "Custom";

	private Presets() {
	}

	private static Params make(int ms, Easing e, float sx, float sy, float sz,
			float ox, float oy, float oz, float arc, float scale, float wob, float cycles) {
		Params p = new Params();
		p.durationMs = ms;
		p.easing = e;
		p.spinX = sx;
		p.spinY = sy;
		p.spinZ = sz;
		p.offX = ox;
		p.offY = oy;
		p.offZ = oz;
		p.arc = arc;
		p.startScale = scale;
		p.wobbleDeg = wob;
		p.wobbleCycles = cycles;
		return p;
	}

	static {
		//                                  ms    easing             spinX  spinY  spinZ   offX  offY  offZ   arc  scale wobble cycles
		ALL.put("Classic Spin",    make(450, Easing.EASE_OUT,        0,     720,   0,      0,    0,    0,     0,   1f,   0,     0));
		ALL.put("Fast Spin",       make(250, Easing.EASE_OUT,        0,     1080,  0,      0,    0,    0,     0,   1f,   0,     0));
		ALL.put("Backflip",        make(600, Easing.EASE_IN_OUT,    -360,   0,     0,      0,    0,    0,     0.25f, 1f, 0,     0));
		ALL.put("Frontflip",       make(600, Easing.EASE_IN_OUT,     360,   0,     0,      0,    0,    0,     0.25f, 1f, 0,     0));
		ALL.put("Throw and Catch", make(650, Easing.EASE_OUT,        720,   0,     0,      0,    0.5f, -1.3f, 0.35f, 0.6f, 0,   0));
		ALL.put("Toss Up",         make(700, Easing.LINEAR,          360,   0,     0,      0,    0,    0,     0.7f, 1f,  0,     0));
		ALL.put("Yeet",            make(500, Easing.BACK,            0,     0,     720,    1.5f, 0.5f, -1.5f, 0,   0.7f, 0,     0));
		ALL.put("Drop In",         make(450, Easing.BOUNCE,          0,     0,     0,      0,    1.4f, 0,     0,   1f,   0,     0));
		ALL.put("Pop Up",          make(350, Easing.BACK,            0,     0,     0,      0,   -1.0f, 0,     0,   0.2f, 0,     0));
		ALL.put("Jelly",           make(700, Easing.ELASTIC,         0,     0,     0,      0,    0,    0,     0,   0.5f, 12,    5));
		ALL.put("Corkscrew",       make(650, Easing.EASE_OUT,        0,     360,   540,    0,   -0.6f, 0,     0,   1f,   0,     0));
		ALL.put("Slam",            make(350, Easing.BOUNCE,         -60,    0,     0,      0,    1.0f, -0.4f, 0,   1f,   0,     0));
		ALL.put("Cartwheel",       make(600, Easing.EASE_IN_OUT,     0,     0,     360,   -0.8f, 0,    0,     0,   1f,   0,     0));
		ALL.put("Dizzy",           make(900, Easing.EASE_OUT,        0,     360,   720,    0,    0,    0,     0,   1f,   15,    4));
		ALL.put("Flourish",        make(400, Easing.EASE_OUT,        45,    0,    -180,    0.4f, -0.3f, 0,    0,   1f,   0,     0));
		ALL.put("Subtle Flick",    make(250, Easing.EASE_OUT,        30,    0,     0,      0,   -0.25f, 0,    0,   1f,   0,     0));
		ALL.put("None",            make(300, Easing.LINEAR,          0,     0,     0,      0,    0,    0,     0,   1f,   0,     0));
	}

	public static List<String> names() {
		return new ArrayList<>(ALL.keySet());
	}

	public static Params get(String name) {
		Params p = ALL.get(name);
		return p == null ? null : p.copy();
	}

	public static boolean exists(String name) {
		return ALL.containsKey(name);
	}

	/** Returns the preset name offset by {@code delta} steps from {@code current} (wraps around). */
	public static String step(String current, int delta) {
		List<String> n = names();
		int i = n.indexOf(current);
		if (i < 0) i = delta > 0 ? -1 : 0;
		return n.get(Math.floorMod(i + delta, n.size()));
	}
}
