package dev.bedrockanimations.mixin;

import dev.bedrockanimations.BedrockConfig;
import dev.bedrockanimations.BedrockSwing;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ego-Perspektive: Schlagkurve und Item-Wechsel-Animation.
 * Alle Eingriffe sind durch {@link BedrockConfig#enabled} geschützt; bei AUS läuft der Originalcode.
 */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

	/**
	 * renderFirstPersonItem(player, tickProgress, pitch, hand, swingProgress, item, equipProgress, ...):
	 * Float-Parameter in Reihenfolge: tickProgress (0), pitch (1), swingProgress (2), equipProgress (3).
	 */
	@ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private float bedrockanimations$remapSwing(float swingProgress) {
		return BedrockConfig.get().enabled ? BedrockSwing.remap(swingProgress) : swingProgress;
	}

	/**
	 * Bedrock spielt die "Item hochfahren"-Animation nicht erneut, wenn sich nur Komponenten
	 * (z. B. Haltbarkeit) ändern. Gilt hier bei gleichem Item-Typ.
	 */
	@Inject(method = "shouldSkipHandAnimationOnSwap", at = @At("HEAD"), cancellable = true)
	private void bedrockanimations$skipReequip(ItemStack from, ItemStack to, CallbackInfoReturnable<Boolean> cir) {
		if (BedrockConfig.get().enabled && ItemStack.areItemsEqual(from, to)) {
			cir.setReturnValue(true);
		}
	}

	/** Bedrock-typische Item-Position: tiefer und weiter am Bildrand. */
	@Inject(method = "applyEquipOffset", at = @At("TAIL"))
	private void bedrockanimations$pose(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
		BedrockConfig config = BedrockConfig.get();
		if (config.enabled) {
			int side = arm == Arm.RIGHT ? 1 : -1;
			matrices.translate(config.offsetX * side, config.offsetY, config.offsetZ);
		}
	}

	/** Zusätzlicher seitlicher Schwungbogen, der mit dem Schlag mitläuft. */
	@Inject(method = "applySwingOffset", at = @At("TAIL"))
	private void bedrockanimations$sweep(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
		BedrockConfig config = BedrockConfig.get();
		if (config.enabled && config.sweep > 0.0F) {
			int side = arm == Arm.RIGHT ? 1 : -1;
			float s = MathHelper.sin(swingProgress * (float) Math.PI);
			matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -config.sweep * 40.0F * s));
		}
	}
}
