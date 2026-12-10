package com.dryspell.client.render;

import com.dryspell.DrySpell;
import com.dryspell.client.model.ScorpionModel;
import com.dryspell.client.model.ScorpionRenderState;
import com.dryspell.entity.ScorpionEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class ScorpionRenderer extends MobRenderer<ScorpionEntity, ScorpionRenderState, ScorpionModel> {
	private static final Identifier TEXTURE = DrySpell.id("textures/entity/scorpion/scorpion.png");

	public ScorpionRenderer(EntityRendererProvider.Context context) {
		super(context, new ScorpionModel(context.bakeLayer(ScorpionModel.LAYER)), 0.6F);
	}

	@Override
	public ScorpionRenderState createRenderState() {
		return new ScorpionRenderState();
	}

	@Override
	public void extractRenderState(ScorpionEntity entity, ScorpionRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.burrowed = entity.isBurrowed();
		state.sting = entity.stingAnimTicks > 0 ? entity.stingAnimTicks - partialTick : 0.0F;
		state.emerge = entity.emergeAnimTicks > 0 ? entity.emergeAnimTicks - partialTick : 0.0F;
		state.aggressive = entity.isAggressive();
	}

	@Override
	protected float getShadowRadius(ScorpionRenderState state) {
		return state.burrowed ? 0.0F : super.getShadowRadius(state);
	}

	@Override
	public Identifier getTextureLocation(ScorpionRenderState state) {
		return TEXTURE;
	}
}
