package com.dryspell.client.mixin;

import com.dryspell.client.SandstormClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Pulls the fog in and tints it sandy during a sandstorm. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
	@Inject(method = "setupFog", at = @At("RETURN"))
	private void dryspell$sandstormFog(Camera camera, int renderDistance, DeltaTracker deltaTracker, float darkness, ClientLevel level,
			CallbackInfoReturnable<FogData> cir) {
		float strength = SandstormClient.fogStrength(deltaTracker.getGameTimeDeltaPartialTick(false));
		if (strength <= 0.0F) {
			return;
		}
		FogData fog = cir.getReturnValue();
		float end = Mth.lerp(strength, fog.environmentalEnd, 22.0F);
		if (end < fog.environmentalEnd) {
			fog.environmentalStart = Mth.lerp(strength, fog.environmentalStart, -4.0F);
			fog.environmentalEnd = end;
		}
		fog.renderDistanceStart = Math.min(fog.renderDistanceStart, Mth.lerp(strength, fog.renderDistanceStart, 8.0F));
		fog.renderDistanceEnd = Math.min(fog.renderDistanceEnd, Mth.lerp(strength, fog.renderDistanceEnd, 40.0F));
		fog.skyEnd = Math.min(fog.skyEnd, Mth.lerp(strength, fog.skyEnd, 30.0F));
		fog.cloudEnd = Math.min(fog.cloudEnd, Mth.lerp(strength, fog.cloudEnd, 30.0F));
		fog.color.set(
				Mth.lerp(strength, fog.color.x(), 0.80F),
				Mth.lerp(strength, fog.color.y(), 0.66F),
				Mth.lerp(strength, fog.color.z(), 0.44F),
				fog.color.w());
	}
}
