package com.dryspell;

import com.dryspell.registry.ModEffects;
import com.dryspell.registry.ModItems;
import com.dryspell.registry.ModTags;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * In the desert, "rain" is a sandstorm. Players caught out in one without a Dust Veil get parched.
 * (The fog and blowing sand are drawn on the client; see DrySpellClient.)
 */
public final class SandstormEvents {
	private SandstormEvents() {
	}

	public static boolean isSandstormAt(ServerLevel level, BlockPos pos) {
		return level.isRaining() && level.canSeeSky(pos) && level.getBiome(pos).is(ModTags.Biomes.HAS_SANDSTORMS);
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % 100 != 0 || !level.isRaining()) {
				return;
			}
			for (ServerPlayer player : level.players()) {
				if (player.isCreative() || player.isSpectator() || player.hasEffect(ModEffects.THIRST)) {
					continue;
				}
				if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.DUST_VEIL)) {
					continue;
				}
				BlockPos head = BlockPos.containing(player.getEyePosition());
				if (isSandstormAt(level, head) && level.getRandom().nextInt(3) == 0) {
					player.addEffect(new MobEffectInstance(ModEffects.THIRST, 200, 0));
				}
			}
		});
	}
}
