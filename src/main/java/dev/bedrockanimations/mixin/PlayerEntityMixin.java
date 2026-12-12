package dev.bedrockanimations.mixin;

import dev.bedrockanimations.BedrockConfig;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Bedrock kennt keinen Angriffs-Cooldown. In Java senkt dieser das Item nach jedem Schlag ab
 * und zeigt den Cooldown-Indikator am Fadenkreuz. Hier wird der Wert nur für den lokalen
 * Client-Spieler auf "voll geladen" gesetzt, der (integrierte) Server bleibt unverändert.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

	@Inject(method = "getAttackCooldownProgress", at = @At("HEAD"), cancellable = true)
	private void bedrockanimations$noCooldownVisuals(float baseTime, CallbackInfoReturnable<Float> cir) {
		BedrockConfig config = BedrockConfig.get();
		if (config.enabled && config.noCooldownDip && (Object) this instanceof ClientPlayerEntity) {
			cir.setReturnValue(1.0F);
		}
	}
}
