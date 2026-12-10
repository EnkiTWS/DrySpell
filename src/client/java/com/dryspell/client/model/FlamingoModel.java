package com.dryspell.client.model;

import com.dryspell.DrySpell;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class FlamingoModel extends EntityModel<FlamingoRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(DrySpell.id("flamingo"), "main");

	private final ModelPart body;
	private final ModelPart neck;
	private final ModelPart upperNeck;
	private final ModelPart head;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public FlamingoModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.neck = body.getChild("neck");
		this.upperNeck = neck.getChild("upper_neck");
		this.head = upperNeck.getChild("head");
		this.leftWing = body.getChild("left_wing");
		this.rightWing = body.getChild("right_wing");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 10.0F)
						.texOffs(0, 16).addBox(-2.0F, -2.5F, 5.0F, 4.0F, 3.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -0.12F, 0.0F, 0.0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -1.5F, -4.5F, -0.35F, 0.0F, 0.0F));
		PartDefinition upper = neck.addOrReplaceChild("upper_neck", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.7F, 0.0F, 0.0F));
		PartDefinition head = upper.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 8).addBox(-1.5F, -3.0F, -2.5F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, -0.3F, 0.0F, 0.0F));
		PartDefinition beak = head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(46, 8).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F),
				PartPose.offset(0.0F, -1.0F, -2.5F));
		beak.addOrReplaceChild("beak_tip", CubeListBuilder.create().texOffs(46, 13).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -0.5F, -2.5F, 0.9F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 22).addBox(0.0F, 0.0F, -4.0F, 1.0F, 5.0F, 10.0F),
				PartPose.offset(3.0F, -2.5F, 0.0F));
		body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-1.0F, 0.0F, -4.0F, 1.0F, 5.0F, 10.0F),
				PartPose.offset(-3.0F, -2.5F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F)
						.texOffs(52, 16).addBox(-1.5F, 13.0F, -2.5F, 3.0F, 0.0F, 3.0F),
				PartPose.offset(1.5F, 11.0F, 0.5F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(56, 0).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F)
						.texOffs(52, 16).mirror().addBox(-1.5F, 13.0F, -2.5F, 3.0F, 0.0F, 3.0F),
				PartPose.offset(-1.5F, 11.0F, 0.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(FlamingoRenderState state) {
		super.setupAnim(state);
		float walk = state.walkAnimationPos;
		float speed = Math.min(state.walkAnimationSpeed, 1.0F);
		float t = state.ageInTicks;

		head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;
		neck.yRot = state.yRot * Mth.DEG_TO_RAD * 0.4F;
		upperNeck.xRot += Mth.sin(t * 0.06F) * 0.05F;

		leftLeg.xRot = Mth.cos(walk * 0.9F) * 0.8F * speed;
		rightLeg.xRot = Mth.cos(walk * 0.9F + Mth.PI) * 0.8F * speed;
		body.y += Math.abs(Mth.sin(walk * 0.9F)) * speed * -0.6F;
		neck.xRot += Mth.sin(walk * 0.9F) * 0.15F * speed;

		if (state.oneLeg) {
			// Balancing on one leg with the neck tucked down over the back.
			rightLeg.xRot = 2.6F;
			rightLeg.z += 2.0F;
			rightLeg.y += 1.0F;
			neck.xRot = 0.6F;
			upperNeck.xRot = -1.9F;
			head.xRot = 0.9F;
			body.zRot = Mth.sin(t * 0.05F) * 0.02F;
		}

		float flap = state.isInWater ? 0.0F : 0.0F;
		leftWing.zRot = -flap;
		rightWing.zRot = flap;
	}
}
