package com.barl_inc.opposing_force.client.model.entity.post_nether;

import com.barl_inc.opposing_force.client.model.entity.animation.post_nether.VoltAnimations;
import com.barl_inc.opposing_force.entity.post_nether.Volt;
import com.platypushasnohat.sinew.client.model.entity.SinewEntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

public class VoltModel extends SinewEntityModel<Volt> {

    private final ModelPart root;

    public VoltModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root.getChild("root");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    protected void setupAnimations(Volt entity, float limbSwing, float limbSwingAmount, float ageInTicks, float partialTicks, float netHeadYaw, float headPitch) {
        this.animateWalkSmooth(entity.walkAnimationState, VoltAnimations.WALK, limbSwing, limbSwingAmount, 3.0F, 6.0F, partialTicks);
        this.animateIdleSmooth(entity.idleAnimationState, VoltAnimations.IDLE, ageInTicks, partialTicks, limbSwingAmount);
        this.animateSmooth(entity.swimAnimationState, VoltAnimations.SWIM, ageInTicks, partialTicks);
        this.animateSmooth(entity.shootAnimationState, VoltAnimations.SHOCK_LAND, ageInTicks, partialTicks);
        this.animateSmooth(entity.shootSwimAnimationState, VoltAnimations.SHOCK_SWIM, ageInTicks, partialTicks);
        this.animateSmooth(entity.jumpAnimationState, VoltAnimations.JUMP_START, ageInTicks, partialTicks);
        this.animateSmooth(entity.fallAnimationState, VoltAnimations.JUMP_FALL, ageInTicks, partialTicks);
        this.animateSmooth(entity.landAnimationState, VoltAnimations.JUMP_END, ageInTicks, partialTicks);
        this.animateSmooth(entity.twitchAnimationState, VoltAnimations.TWITCH_BLEND1, ageInTicks, partialTicks);
        this.animateSmooth(entity.twitch2AnimationState, VoltAnimations.TWITCH_BLEND2, ageInTicks, partialTicks);
        if (entity.isInWater()) {
            this.root.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;
        }
    }

    public static LayerDefinition createBodyLayer(CubeDeformation deformation) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body_main = root.addOrReplaceChild("body_main", CubeListBuilder.create(), PartPose.offset(0.0F, -17.0F, 0.0F));

        PartDefinition body = body_main.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 15).addBox(-7.5F, -4.0F, -11.5F, 15.0F, 1.0F, 15.0F, deformation)
                .texOffs(0, 60).mirror().addBox(-1.5F, -6.0F, -11.5F, 0.0F, 2.0F, 11.0F, deformation.extend(0.0025F)).mirror(false)
                .texOffs(0, 60).addBox(1.5F, -6.0F, -11.5F, 0.0F, 2.0F, 11.0F, deformation.extend(0.0025F))
                .texOffs(28, 46).addBox(-1.5F, -3.0F, -11.5F, 3.0F, 2.0F, 0.0F, deformation.extend(0.0025F))
                .texOffs(0, 31).addBox(-2.5F, -3.0F, -11.0F, 5.0F, 3.0F, 12.0F, deformation)
                .texOffs(34, 31).addBox(-5.5F, -3.025F, -10.5F, 11.0F, 2.0F, 8.0F, deformation), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("jowls", CubeListBuilder.create().texOffs(60, 15).addBox(-7.5F, 0.0F, -4.0F, 15.0F, 0.0F, 4.0F, deformation.extend(0.01F)), PartPose.offset(0.0F, -3.0F, -11.5F));

        body.addOrReplaceChild("left_crest", CubeListBuilder.create().texOffs(62, 0).addBox(-0.5F, -3.0F, 1.0F, 3.0F, 3.0F, 3.0F, deformation), PartPose.offset(2.0F, -4.0F, -11.5F));

        body.addOrReplaceChild("right_crest", CubeListBuilder.create().texOffs(62, 0).mirror().addBox(-2.5F, -3.0F, 1.0F, 3.0F, 3.0F, 3.0F, deformation).mirror(false), PartPose.offset(-2.0F, -4.0F, -11.5F));

        body.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(60, 53).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 2.0F, 4.0F, deformation.extend(0.01F)), PartPose.offset(0.0F, 0.0F, -9.5F));

        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0.0F, 0.0F, -1.0F, 16.0F, 0.0F, 15.0F, deformation.extend(0.01F)).mirror(false), PartPose.offset(7.5F, -3.0F, -10.5F));

        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0).addBox(-16.0F, 0.0F, -1.0F, 16.0F, 0.0F, 15.0F, deformation.extend(0.01F)), PartPose.offset(-7.5F, -3.0F, -10.5F));

        PartDefinition tail1 = body_main.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(60, 19).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 8.0F, deformation)
                .texOffs(60, 59).addBox(-1.0F, -6.0F, 4.0F, 2.0F, 6.0F, 3.0F, deformation.extend(0.01F))
                .texOffs(37, 44).addBox(0.0F, -10.0F, 2.0F, 0.0F, 5.0F, 10.0F, deformation.extend(0.003F))
                .texOffs(62, 6).addBox(-1.0F, -6.0F, 7.0F, 2.0F, 2.0F, 4.0F, deformation), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition tail_2 = tail1.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(22, 60).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 16.0F, 2.0F, deformation.extend(0.01F))
                .texOffs(52, 56).addBox(0.0F, -2.0F, 0.0F, 0.0F, 5.0F, 4.0F, deformation.extend(0.0025F)), PartPose.offset(0.0F, -5.0F, 11.0F));

        PartDefinition tail3 = tail_2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 46).addBox(-1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 12.0F, deformation)
                .texOffs(30, 63).addBox(-1.0F, 1.0F, -12.0F, 2.0F, 7.0F, 2.0F, deformation.extend(0.01F)), PartPose.offset(0.0F, 14.0F, 0.0F));

        tail3.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(60, 41).addBox(0.0F, -6.0F, 0.0F, 0.0F, 6.0F, 6.0F, deformation.extend(0.0025F)), PartPose.offset(0.0F, 8.0F, -10.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}
