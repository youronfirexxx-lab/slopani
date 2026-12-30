package com.slopani.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.slopani.AnimationController;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Wraps the first-person "draw one hand + its item" method with our transform.
 *
 * Mojang renamed this class/method a few times between 1.21 and 26.x, and I could not check the exact
 * 26.3 names without the game jar. So this is @Pseudo and lists every known name; the ones that don't
 * exist are skipped. Arguments are captured by type, so the exact parameter list doesn't matter.
 * "/slopani status" tells you whether the hook actually attached.
 */
@Pseudo
@Mixin(targets = {
		"net.minecraft.client.renderer.ItemInHandRenderer",
		"net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer",
		"net.minecraft.client.renderer.item.FirstPersonHandsAndItemsRenderer",
		"net.minecraft.client.renderer.entity.FirstPersonHandsAndItemsRenderer"
}, remap = false)
public abstract class HandRenderMixin {

	@Inject(method = { "submitArmWithItem", "renderArmWithItem" }, at = @At("HEAD"), require = 0, remap = false)
	private void slopani$begin(CallbackInfo ci,
			@Local(argsOnly = true) PoseStack poseStack,
			@Local(argsOnly = true) InteractionHand hand,
			@Local(argsOnly = true) ItemStack stack) {
		AnimationController.begin(poseStack, hand, stack);
	}

	@Inject(method = { "submitArmWithItem", "renderArmWithItem" }, at = @At("RETURN"), require = 0, remap = false)
	private void slopani$end(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
		AnimationController.end(poseStack);
	}
}
