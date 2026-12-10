package com.dryspell.client.render;

import com.dryspell.DrySpell;
import com.dryspell.client.model.FlamingoModel;
import com.dryspell.client.model.FlamingoRenderState;
import com.dryspell.entity.FlamingoEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class FlamingoRenderer extends MobRenderer<FlamingoEntity, FlamingoRenderState, FlamingoModel> {
	private static final Identifier TEXTURE = DrySpell.id("textures/entity/flamingo/flamingo.png");
	private static final Identifier BABY_TEXTURE = DrySpell.id("textures/entity/flamingo/flamingo_chick.png");

	public FlamingoRenderer(EntityRendererProvider.Context context) {
		super(context, new FlamingoModel(context.bakeLayer(FlamingoModel.LAYER)), 0.4F);
	}

	@Override
	public FlamingoRenderState createRenderState() {
		return new FlamingoRenderState();
	}

	@Override
	public void extractRenderState(FlamingoEntity entity, FlamingoRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.oneLeg = entity.isOnOneLeg();
	}

	@Override
	public Identifier getTextureLocation(FlamingoRenderState state) {
		return state.isBaby ? BABY_TEXTURE : TEXTURE;
	}
}
