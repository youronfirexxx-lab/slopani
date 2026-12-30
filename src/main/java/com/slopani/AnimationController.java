package com.slopani;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/** Detects "item pulled out" events and applies the animation transform while rendering. */
public final class AnimationController {
	private static final long[] START = new long[2]; // 0 = main hand, 1 = off hand (0 = not playing)

	private static boolean initialised = false;
	private static int ticksSinceJoin = 0;
	private static int lastSlot = -1;
	private static Item lastMain = null;
	private static Item lastOff = null;

	/** True if we pushed the pose stack for the current hand render and must pop it. */
	private static boolean pushed = false;

	/** How many times the render hook has run. Shown by "/slopani status" to confirm the mixin works. */
	public static long hookHits = 0;

	private AnimationController() {
	}

	public static void trigger(int hand) {
		START[hand] = System.currentTimeMillis();
	}

	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null) {
			initialised = false;
			START[0] = START[1] = 0;
			return;
		}

		int slot = player.getInventory().getSelectedSlot();
		ItemStack main = player.getMainHandItem();
		ItemStack off = player.getOffhandItem();

		if (!initialised) {
			initialised = true;
			ticksSinceJoin = 0;
			lastSlot = slot;
			lastMain = main.getItem();
			lastOff = off.getItem();
			return;
		}

		// Ignore the burst of inventory syncs right after joining a world / server.
		if (ticksSinceJoin < 20) {
			ticksSinceJoin++;
			lastSlot = slot;
			lastMain = main.getItem();
			lastOff = off.getItem();
			return;
		}

		SlopaniConfig cfg = SlopaniConfig.INSTANCE;

		boolean slotChanged = slot != lastSlot;
		boolean itemChanged = main.getItem() != lastMain;
		if (cfg.enabled && cfg.mainHand) {
			if (slotChanged && (cfg.replayOnSameItem || itemChanged)) {
				trigger(0);
			} else if (!slotChanged && itemChanged && cfg.triggerOnItemChange) {
				trigger(0);
			}
		}

		if (cfg.enabled && cfg.offHand && off.getItem() != lastOff) {
			trigger(1);
		}

		lastSlot = slot;
		lastMain = main.getItem();
		lastOff = off.getItem();
	}

	/**
	 * Called at the start of first-person hand rendering. Pushes and transforms the pose stack if an
	 * animation is active for this hand. Must be paired with {@link #end(PoseStack)}.
	 */
	public static void begin(PoseStack pose, InteractionHand hand, ItemStack stack) {
		hookHits++;
		pushed = false;

		SlopaniConfig cfg = SlopaniConfig.INSTANCE;
		if (!cfg.enabled) return;

		int idx = hand == InteractionHand.MAIN_HAND ? 0 : 1;
		long start = START[idx];
		if (start == 0) return;
		if (stack.isEmpty() && cfg.skipEmptyHand) return;

		Params p = cfg.params;
		float duration = Math.max(50, p.durationMs);
		float elapsed = (System.currentTimeMillis() - start) * Math.max(0.1f, cfg.speed);
		if (elapsed >= duration) {
			START[idx] = 0;
			return;
		}

		float t = elapsed / duration;
		float e = p.easing.apply(t);
		float rem = 1f - e;
		float k = cfg.intensity;

		Minecraft mc = Minecraft.getInstance();
		HumanoidArm mainArm = mc.player != null ? mc.player.getMainArm() : HumanoidArm.RIGHT;
		boolean rightSide = (hand == InteractionHand.MAIN_HAND) == (mainArm == HumanoidArm.RIGHT);
		float side = rightSide ? 1f : -1f;

		// Rough position of the held item in view space; we rotate around it.
		final float pivotX = 0.45f * side, pivotY = -0.35f, pivotZ = -0.7f;

		float arc = p.arc * k * (float) Math.sin(Math.PI * t);
		float wobble = p.wobbleDeg * k * (float) Math.sin(2 * Math.PI * p.wobbleCycles * t) * (1f - t);
		float scale = 1f + (p.startScale - 1f) * k * rem;
		if (scale < 0.01f) scale = 0.01f;

		pose.pushPose();
		pushed = true;

		pose.translate(p.offX * k * rem * side, p.offY * k * rem + arc, p.offZ * k * rem);
		pose.translate(pivotX, pivotY, pivotZ);
		pose.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(p.spinY * k * rem * side)));
		pose.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(p.spinX * k * rem)));
		pose.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees((p.spinZ * k * rem + wobble) * side)));
		pose.scale(scale, scale, scale);
		pose.translate(-pivotX, -pivotY, -pivotZ);
	}

	public static void end(PoseStack pose) {
		if (pushed) {
			pose.popPose();
			pushed = false;
		}
	}
}
