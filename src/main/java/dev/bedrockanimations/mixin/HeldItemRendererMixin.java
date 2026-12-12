package dev.bedrockanimations.mixin;

import dev.bedrockanimations.BedrockConfig;
import dev.bedrockanimations.BedrockSwing;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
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
}
