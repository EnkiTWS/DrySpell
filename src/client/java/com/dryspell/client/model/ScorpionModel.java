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

public class ScorpionModel extends EntityModel<ScorpionRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(DrySpell.id("scorpion"), "main");
	private static final float[] LEG_Z = {-3.0F, 0.0F, 3.0F};

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart leftPincer;
	private final ModelPart rightPincer;
	private final ModelPart[] leftLegs = new ModelPart[3];
	private final ModelPart[] rightLegs = new ModelPart[3];
	private final ModelPart tail1;
	private final ModelPart tail2;
	private final ModelPart tail3;
	private final ModelPart stinger;

	public ScorpionModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.leftArm = root.getChild("left_arm");
		this.rightArm = root.getChild("right_arm");
		this.leftPincer = leftArm.getChild("left_pincer");
		this.rightPincer = rightArm.getChild("right_pincer");
		for (int i = 0; i < 3; i++) {
			leftLegs[i] = root.getChild("left_leg_" + i);
			rightLegs[i] = root.getChild("right_leg_" + i);
		}
		this.tail1 = root.getChild("tail1");
		this.tail2 = tail1.getChild("tail2");
		this.tail3 = tail2.getChild("tail3");
		this.stinger = tail3.getChild("stinger");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -2.0F, -5.0F, 9.0F, 4.0F, 11.0F), PartPose.offset(0.0F, 19.5F, 0.0F));
		root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 15).addBox(-3.5F, -1.5F, -4.0F, 7.0F, 3.0F, 4.0F)
				.texOffs(22, 15).addBox(-2.5F, -2.5F, -2.5F, 1.0F, 1.0F, 1.0F)
				.texOffs(22, 15).addBox(1.5F, -2.5F, -2.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 20.0F, -5.0F));

		PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(3.0F, 20.5F, -7.5F, 0.0F, -0.45F, 0.0F));
		leftArm.addOrReplaceChild("left_pincer", CubeListBuilder.create().texOffs(40, 8).addBox(-2.0F, -1.5F, -4.0F, 4.0F, 3.0F, 4.0F)
				.texOffs(40, 15).addBox(-2.0F, -1.0F, -7.0F, 1.0F, 2.0F, 3.0F)
				.texOffs(48, 15).addBox(0.5F, -1.0F, -6.5F, 1.5F, 2.0F, 2.5F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.6F, 0.0F));
		PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 0).mirror().addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(-3.0F, 20.5F, -7.5F, 0.0F, 0.45F, 0.0F));
		rightArm.addOrReplaceChild("right_pincer", CubeListBuilder.create().texOffs(40, 8).mirror().addBox(-2.0F, -1.5F, -4.0F, 4.0F, 3.0F, 4.0F)
				.texOffs(40, 15).mirror().addBox(1.0F, -1.0F, -7.0F, 1.0F, 2.0F, 3.0F)
				.texOffs(48, 15).mirror().addBox(-2.0F, -1.0F, -6.5F, 1.5F, 2.0F, 2.5F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, -0.6F, 0.0F));

		for (int i = 0; i < 3; i++) {
			root.addOrReplaceChild("left_leg_" + i, CubeListBuilder.create().texOffs(0, 24).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
					PartPose.offsetAndRotation(4.0F, 20.0F, LEG_Z[i], 0.0F, 0.0F, 0.55F));
			root.addOrReplaceChild("right_leg_" + i, CubeListBuilder.create().texOffs(0, 24).mirror().addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
					PartPose.offsetAndRotation(-4.0F, 20.0F, LEG_Z[i], 0.0F, 0.0F, -0.55F));
		}

		PartDefinition tail1 = root.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 28).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 19.0F, 5.5F, 0.9F, 0.0F, 0.0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(18, 28).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.2F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, 0.75F, 0.0F, 0.0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(34, 28).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.1F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, 0.7F, 0.0F, 0.0F));
		tail3.addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(0, 36).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.0F)
				.texOffs(12, 36).addBox(-0.5F, -0.5F, 3.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 3.5F, 0.85F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(ScorpionRenderState state) {
		super.setupAnim(state);
		float walk = state.walkAnimationPos;
		float speed = Math.min(state.walkAnimationSpeed, 1.0F);
		float t = state.ageInTicks;

		for (int i = 0; i < 3; i++) {
			float phase = i * 2.1F;
			float swing = Mth.cos(walk * 1.4F + phase) * 0.45F * speed;
			float lift = Math.max(0.0F, Mth.sin(walk * 1.4F + phase)) * 0.35F * speed;
			leftLegs[i].yRot = swing + (i - 1) * 0.35F;
			leftLegs[i].zRot = 0.55F - lift;
			rightLegs[i].yRot = swing - (i - 1) * 0.35F;
			rightLegs[i].zRot = -0.55F + Math.max(0.0F, Mth.sin(walk * 1.4F + phase + Mth.PI)) * 0.35F * speed;
		}

		float snap = state.aggressive ? Math.abs(Mth.sin(t * 0.35F)) * 0.35F : Math.abs(Mth.sin(t * 0.05F)) * 0.12F;
		leftPincer.yRot += -snap;
		rightPincer.yRot += snap;
		leftArm.xRot = Mth.sin(t * 0.06F) * 0.05F;
		rightArm.xRot = Mth.sin(t * 0.06F + 1.0F) * 0.05F;

		float sway = Mth.sin(t * 0.08F) * 0.06F;
		tail1.yRot = sway;
		tail2.xRot += Mth.sin(t * 0.1F) * 0.05F;
		if (state.sting > 0.0F) {
			float s = Mth.sin(state.sting / 10.0F * Mth.PI);
			tail1.xRot -= s * 0.35F;
			tail3.xRot += s * 0.5F;
			stinger.xRot += s * 0.6F;
		}

		if (state.burrowed) {
			// Body sinks under the sand; only the tip of the tail pokes out.
			root().y += 11.0F;
			tail1.xRot = 1.35F;
			tail2.xRot = 0.15F;
			tail3.xRot = 0.15F;
			stinger.xRot = 0.6F + Mth.sin(t * 0.15F) * 0.15F;
		} else if (state.emerge > 0.0F) {
			root().y += state.emerge * 0.9F;
		}
	}
}
