package com.dryspell.client.model;

import com.dryspell.DrySpell;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MeerkatModel extends EntityModel<MeerkatRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(DrySpell.id("meerkat"), "main");

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart leftFrontLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightHindLeg;

	public MeerkatModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.tail = body.getChild("tail");
		this.leftFrontLeg = body.getChild("left_front_leg");
		this.rightFrontLeg = body.getChild("right_front_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightHindLeg = root.getChild("right_hind_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Body pivots at the hips so it can rear up onto its hind legs.
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 9.0F),
				PartPose.offset(0.0F, 19.0F, 2.5F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-2.0F, -3.0F, -3.0F, 4.0F, 3.0F, 3.0F)
						.texOffs(14, 13).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 2.0F, 2.0F)
						.texOffs(22, 13).addBox(-2.5F, -3.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.01F))
						.texOffs(22, 13).addBox(1.5F, -3.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.01F)),
				PartPose.offset(0.0F, -0.5F, -8.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 19).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 7.0F),
				PartPose.offsetAndRotation(0.0F, -0.5F, 1.0F, -0.35F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(16, 19).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offset(1.2F, 2.0F, -6.5F));
		body.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(16, 19).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offset(-1.2F, 2.0F, -6.5F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(20, 19).addBox(-0.75F, 0.0F, -1.0F, 1.5F, 3.0F, 2.0F),
				PartPose.offset(1.3F, 21.0F, 1.5F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(20, 19).mirror().addBox(-0.75F, 0.0F, -1.0F, 1.5F, 3.0F, 2.0F),
				PartPose.offset(-1.3F, 21.0F, 1.5F));
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void setupAnim(MeerkatRenderState state) {
		super.setupAnim(state);
		float walk = state.walkAnimationPos;
		float speed = Math.min(state.walkAnimationSpeed, 1.0F);
		float t = state.ageInTicks;

		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;

		if (state.lookout) {
			// Rear up into the classic sentry pose: body upright, paws tucked, tail propping it up.
			// Sit back on the haunches: lower the hips so the upright body stays joined to the hind legs.
			body.xRot = -1.35F;
			body.y += 1.5F;
			head.xRot += 1.35F;
			head.yRot += Mth.sin(t * 0.07F) * 0.6F;
			leftFrontLeg.xRot = 1.1F;
			rightFrontLeg.xRot = 1.1F;
			tail.xRot = 1.55F;
			leftHindLeg.xRot = -0.35F;
			rightHindLeg.xRot = -0.35F;
		} else {
			leftFrontLeg.xRot = Mth.cos(walk * 1.3F) * 1.2F * speed;
			rightFrontLeg.xRot = Mth.cos(walk * 1.3F + Mth.PI) * 1.2F * speed;
			leftHindLeg.xRot = Mth.cos(walk * 1.3F + Mth.PI) * 1.2F * speed;
			rightHindLeg.xRot = Mth.cos(walk * 1.3F) * 1.2F * speed;
			tail.xRot = -0.35F + Mth.sin(t * 0.1F) * 0.08F;
			tail.yRot = Mth.cos(walk * 0.8F) * 0.3F * speed;
		}

		if (state.hiding) {
			root().y += 9.0F;
		}
	}
}
