package com.dryspell.client.render;

import com.dryspell.DrySpell;
import com.dryspell.client.model.MeerkatModel;
import com.dryspell.client.model.MeerkatRenderState;
import com.dryspell.entity.MeerkatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class MeerkatRenderer extends MobRenderer<MeerkatEntity, MeerkatRenderState, MeerkatModel> {
	private static final Identifier TEXTURE = DrySpell.id("textures/entity/meerkat/meerkat.png");

	public MeerkatRenderer(EntityRendererProvider.Context context) {
		super(context, new MeerkatModel(context.bakeLayer(MeerkatModel.LAYER)), 0.3F);
	}

	@Override
	public MeerkatRenderState createRenderState() {
		return new MeerkatRenderState();
	}

	@Override
	public void extractRenderState(MeerkatEntity entity, MeerkatRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.lookout = entity.isOnLookout();
		state.hiding = entity.isHiding();
		state.tame = entity.isTame();
	}

	@Override
	protected float getShadowRadius(MeerkatRenderState state) {
		return state.hiding ? 0.0F : super.getShadowRadius(state);
	}

	@Override
	public Identifier getTextureLocation(MeerkatRenderState state) {
		return TEXTURE;
	}
}
