package dev.bedrockanimations.mixin;

import dev.bedrockanimations.BedrockConfig;
import dev.bedrockanimations.BedrockSwing;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ego-Perspektive: Schlagkurve, Item-Pose, Schwungbogen und Item-Wechsel-Animation.
 * Alle Eingriffe sind durch die Config geschützt; bei AUS läuft der Originalcode.
 */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

	/**
	 * renderFirstPersonItem(player, tickProgress, pitch, hand, swingProgress, item, equipProgress, ...):
	 * Float-Parameter in Reihenfolge: tickProgress (0), pitch (1), swingProgress (2), equipProgress (3).
	 */
	@ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private float bedrockanimations$remapSwing(float swingProgress) {
		BedrockConfig config = BedrockConfig.get();
		return config.enabled && config.swingCurve ? BedrockSwing.remap(swingProgress, config.snap) : swingProgress;
	}

	/** Kein erneutes "Hochfahren", wenn sich nur Komponenten (z. B. Haltbarkeit) ändern. */
	@Inject(method = "shouldSkipHandAnimationOnSwap", at = @At("HEAD"), cancellable = true)
	private void bedrockanimations$skipReequip(ItemStack from, ItemStack to, CallbackInfoReturnable<Boolean> cir) {
		BedrockConfig config = BedrockConfig.get();
		if (config.enabled && config.noReequip && ItemStack.areItemsEqual(from, to)) {
			cir.setReturnValue(true);
		}
	}

	/** Item-Pose: Position, Neigung und Größe. Die Seite wird für Links- und Rechtshänder gespiegelt. */
	@Inject(method = "applyEquipOffset", at = @At("TAIL"))
	private void bedrockanimations$pose(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
		BedrockConfig config = BedrockConfig.get();
		if (config.enabled && config.customPose) {
			int side = arm == Arm.RIGHT ? 1 : -1;
			matrices.translate(config.offsetX * side, config.offsetY, config.offsetZ);
			if (config.roll != 0.0F) {
				matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * config.roll));
			}
			if (config.scale != 1.0F) {
				matrices.scale(config.scale, config.scale, config.scale);
			}
		}
	}

	/** Zusätzlicher Schwungbogen, der Richtung Bildmitte läuft und mit dem Schlag mitläuft. */
	@Inject(method = "applySwingOffset", at = @At("TAIL"))
	private void bedrockanimations$sweep(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
		BedrockConfig config = BedrockConfig.get();
		if (config.enabled && config.customPose && config.sweep > 0.0F) {
			int side = arm == Arm.RIGHT ? 1 : -1;
			float s = MathHelper.sin(swingProgress * (float) Math.PI);
			matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * config.sweep * 40.0F * s));
		}
	}
}
