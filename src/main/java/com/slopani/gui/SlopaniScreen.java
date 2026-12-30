package com.slopani.gui;

import com.slopani.AnimationController;
import com.slopani.Easing;
import com.slopani.Params;
import com.slopani.Presets;
import com.slopani.SlopaniConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Settings screen. Built only from stock widgets (buttons and sliders) so it doesn't depend on
 * the rendering internals that change between 26.x releases.
 */
public class SlopaniScreen extends Screen {
	private static final int W = 154, H = 20, GAP = 4;

	private int page = 0;
	private static final int PAGES = 2;

	public SlopaniScreen() {
		super(Component.literal("Slopani"));
	}

	private SlopaniConfig cfg() {
		return SlopaniConfig.INSTANCE;
	}

	private void markCustom() {
		cfg().preset = Presets.CUSTOM;
	}

	@Override
	protected void init() {
		int left = this.width / 2 - W - GAP / 2;
		int right = this.width / 2 + GAP / 2;
		int y = 24;

		Button title = Button.builder(Component.literal("Slopani  -  page " + (page + 1) + "/" + PAGES + "  -  " + cfg().preset), b -> {
		}).bounds(left, y, W * 2 + GAP, H).build();
		title.active = false;
		addRenderableWidget(title);
		y += H + GAP + 4;

		if (page == 0) {
			buildGeneralPage(left, right, y);
		} else {
			buildMotionPage(left, right, y);
		}

		int by = this.height - 28;
		addRenderableWidget(Button.builder(Component.literal("< Prev"), b -> {
			page = Math.floorMod(page - 1, PAGES);
			rebuildWidgets();
		}).bounds(left, by, 48, H).build());
		addRenderableWidget(Button.builder(Component.literal("Next >"), b -> {
			page = Math.floorMod(page + 1, PAGES);
			rebuildWidgets();
		}).bounds(left + 52, by, 48, H).build());
		addRenderableWidget(Button.builder(Component.literal("Test"), b -> AnimationController.trigger(0))
				.bounds(left + 104, by, 50, H).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(right, by, W, H).build());
	}

	private void buildGeneralPage(int left, int right, int y) {
		SlopaniConfig c = cfg();

		// Preset picker: [<] [name] [>]
		addRenderableWidget(Button.builder(Component.literal("<"), b -> changePreset(-1))
				.bounds(left, y, 24, H).build());
		addRenderableWidget(Button.builder(Component.literal("Preset: " + c.preset), b -> changePreset(1))
				.bounds(left + 28, y, W * 2 + GAP - 56, H).build());
		addRenderableWidget(Button.builder(Component.literal(">"), b -> changePreset(1))
				.bounds(right + W - 24, y, 24, H).build());
		y += H + GAP;

		addToggle(left, y, "Mod enabled", () -> c.enabled, v -> c.enabled = v);
		addRenderableWidget(Button.builder(Component.literal("Reset preset values"), b -> {
			if (Presets.exists(c.preset)) {
				c.applyPreset(c.preset);
			} else {
				c.applyPreset("Classic Spin");
			}
			AnimationController.trigger(0);
			rebuildWidgets();
		}).bounds(right, y, W, H).build());
		y += H + GAP;

		addToggle(left, y, "Main hand", () -> c.mainHand, v -> c.mainHand = v);
		addToggle(right, y, "Off hand", () -> c.offHand, v -> c.offHand = v);
		y += H + GAP;

		addToggle(left, y, "Play on item change", () -> c.triggerOnItemChange, v -> c.triggerOnItemChange = v);
		addToggle(right, y, "Replay on same item", () -> c.replayOnSameItem, v -> c.replayOnSameItem = v);
		y += H + GAP;

		addToggle(left, y, "Skip empty hand", () -> c.skipEmptyHand, v -> c.skipEmptyHand = v);
		addRenderableWidget(Button.builder(Component.literal("Easing: " + c.params.easing.label), b -> {
			c.params.easing = c.params.easing.next();
			markCustom();
			b.setMessage(Component.literal("Easing: " + c.params.easing.label));
			AnimationController.trigger(0);
		}).bounds(right, y, W, H).build());
		y += H + GAP;

		addSlider(left, y, "Intensity", "x", 0f, 3f, 0.05f, () -> c.intensity, v -> c.intensity = v, false);
		addSlider(right, y, "Speed", "x", 0.25f, 4f, 0.05f, () -> c.speed, v -> c.speed = v, false);
		y += H + GAP;

		addSlider(left, y, "Duration", " ms", 100f, 2000f, 10f,
				() -> (float) c.params.durationMs, v -> c.params.durationMs = Math.round(v), true);
	}

	private void buildMotionPage(int left, int right, int y) {
		Params p = cfg().params;

		addSlider(left, y, "Spin X (flip)", "\u00b0", -1440f, 1440f, 15f, () -> p.spinX, v -> p.spinX = v, true);
		addSlider(right, y, "Spin Y (coin)", "\u00b0", -1440f, 1440f, 15f, () -> p.spinY, v -> p.spinY = v, true);
		y += H + GAP;
		addSlider(left, y, "Spin Z (roll)", "\u00b0", -1440f, 1440f, 15f, () -> p.spinZ, v -> p.spinZ = v, true);
		addSlider(right, y, "Arc height", "", 0f, 2f, 0.05f, () -> p.arc, v -> p.arc = v, true);
		y += H + GAP;
		addSlider(left, y, "Start offset X", "", -3f, 3f, 0.05f, () -> p.offX, v -> p.offX = v, true);
		addSlider(right, y, "Start offset Y", "", -3f, 3f, 0.05f, () -> p.offY, v -> p.offY = v, true);
		y += H + GAP;
		addSlider(left, y, "Start offset Z (depth)", "", -3f, 3f, 0.05f, () -> p.offZ, v -> p.offZ = v, true);
		addSlider(right, y, "Start size", "x", 0.05f, 3f, 0.05f, () -> p.startScale, v -> p.startScale = v, true);
		y += H + GAP;
		addSlider(left, y, "Wobble angle", "\u00b0", 0f, 60f, 1f, () -> p.wobbleDeg, v -> p.wobbleDeg = v, true);
		addSlider(right, y, "Wobble cycles", "", 0f, 12f, 0.5f, () -> p.wobbleCycles, v -> p.wobbleCycles = v, true);
		y += H + GAP;
		addRenderableWidget(Button.builder(Component.literal("Easing: " + p.easing.label), b -> {
			p.easing = p.easing.next();
			markCustom();
			b.setMessage(Component.literal("Easing: " + p.easing.label));
			AnimationController.trigger(0);
		}).bounds(left, y, W * 2 + GAP, H).build());
	}

	private void changePreset(int delta) {
		String next = Presets.step(cfg().preset, delta);
		cfg().applyPreset(next);
		AnimationController.trigger(0);
		rebuildWidgets();
	}

	private void addToggle(int x, int y, String label, Supplier<Boolean> get, Consumer<Boolean> set) {
		addRenderableWidget(Button.builder(toggleText(label, get.get()), b -> {
			boolean nv = !get.get();
			set.accept(nv);
			b.setMessage(toggleText(label, nv));
		}).bounds(x, y, W, H).build());
	}

	private static Component toggleText(String label, boolean on) {
		return Component.literal(label + ": " + (on ? "ON" : "OFF"));
	}

	private void addSlider(int x, int y, String label, String unit, float min, float max, float step,
			Supplier<Float> get, Consumer<Float> set, boolean marksCustom) {
		addRenderableWidget(new FloatSlider(x, y, W, H, label, unit, min, max, step, get, set, marksCustom));
	}

	@Override
	public void removed() {
		SlopaniConfig.save();
	}

	private class FloatSlider extends AbstractSliderButton {
		private final String label, unit;
		private final float min, max, step;
		private final Consumer<Float> set;
		private final boolean marksCustom;

		FloatSlider(int x, int y, int w, int h, String label, String unit, float min, float max, float step,
				Supplier<Float> get, Consumer<Float> set, boolean marksCustom) {
			super(x, y, w, h, Component.empty(), (clamp(get.get(), min, max) - min) / (max - min));
			this.label = label;
			this.unit = unit;
			this.min = min;
			this.max = max;
			this.step = step;
			this.set = set;
			this.marksCustom = marksCustom;
			updateMessage();
		}

		private float current() {
			float v = min + (float) this.value * (max - min);
			return Math.round(v / step) * step;
		}

		@Override
		protected void updateMessage() {
			float v = current();
			String s = (step >= 1f) ? String.valueOf(Math.round(v)) : String.format("%.2f", v);
			setMessage(Component.literal(label + ": " + s + unit));
		}

		@Override
		protected void applyValue() {
			set.accept(current());
			if (marksCustom) markCustom();
		}
	}

	private static float clamp(float v, float lo, float hi) {
		return Math.max(lo, Math.min(hi, v));
	}
}
