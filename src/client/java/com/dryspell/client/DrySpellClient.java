package com.dryspell.client;

import com.dryspell.client.model.FlamingoModel;
import com.dryspell.client.model.MeerkatModel;
import com.dryspell.client.model.ScorpionModel;
import com.dryspell.client.render.FlamingoRenderer;
import com.dryspell.client.render.MeerkatRenderer;
import com.dryspell.client.render.ScorpionRenderer;
import com.dryspell.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

public class DrySpellClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(ScorpionModel.LAYER, ScorpionModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(MeerkatModel.LAYER, MeerkatModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(FlamingoModel.LAYER, FlamingoModel::createBodyLayer);

		EntityRendererRegistry.register(ModEntities.SCORPION, ScorpionRenderer::new);
		EntityRendererRegistry.register(ModEntities.MEERKAT, MeerkatRenderer::new);
		EntityRendererRegistry.register(ModEntities.FLAMINGO, FlamingoRenderer::new);

		ClientTickEvents.END_CLIENT_TICK.register(SandstormClient::tick);
	}
}
