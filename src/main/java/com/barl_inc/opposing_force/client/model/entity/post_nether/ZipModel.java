package com.barl_inc.opposing_force.client.model.entity.post_nether;

import com.barl_inc.opposing_force.client.model.entity.animation.post_nether.ZipAnimations;
import com.barl_inc.opposing_force.entity.post_nether.Zip;
import com.platypushasnohat.sinew.client.model.entity.SinewEntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.EnumSet;
import java.util.Set;

public class ZipModel extends SinewEntityModel<Zip> {

    private static final Set<Direction> PLANE_Z = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> PLANE_Y = EnumSet.of(Direction.DOWN);

    private final ModelPart root;
    private final ModelPart bodyMain;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;

    public ZipModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root.getChild("root");
        this.bodyMain = this.root.getChild("body_main");
        this.body = this.bodyMain.getChild("upper_body").getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    protected void setupAnimations(Zip entity, float limbSwing, float limbSwingAmount, float ageInTicks, float partialTicks, float netHeadYaw, float headPitch) {
        this.animateIdleSmooth(entity.idleSmoothAnimationState, ZipAnimations.IDLE, ageInTicks, partialTicks, limbSwingAmount);
        this.animateWalkSmooth(entity.walkSmoothAnimationState, ZipAnimations.WALK, limbSwing, limbSwingAmount, 1.5F, 2.0F, partialTicks);
        this.animateSmooth(entity.tweakingAnimationState, ZipAnimations.TWEAKING_BLEND, ageInTicks, partialTicks);
        this.animateSmooth(entity.pulsingAnimationState, ZipAnimations.PULSING_BLEND, ageInTicks, partialTicks);
        this.animateSmooth(entity.tailSwipeOneAnimationState, ZipAnimations.TAILSWIPE1, ageInTicks, partialTicks);
        this.animateSmooth(entity.tailSwipeTwoAnimationState, ZipAnimations.TAILSWIPE2, ageInTicks, partialTicks);
        this.animateSmooth(entity.lightningBlastStartAnimationState, ZipAnimations.LIGHTNINGBLAST_BLEND_START, ageInTicks, partialTicks);
        this.animateSmooth(entity.lightningBlastAnimationState, ZipAnimations.LIGHTNINGBLAST_BLEND, ageInTicks, partialTicks);
        this.animateSmooth(entity.climbAnimationState, ZipAnimations.CLIMB, ageInTicks, partialTicks);
        this.animateSmooth(entity.climbIdleAnimationState, ZipAnimations.CLIMB_IDLE, ageInTicks, partialTicks);
        this.animateSmooth(entity.leapStartAnimationState, ZipAnimations.LEAP_START, ageInTicks, partialTicks);
        this.animateSmooth(entity.leapEndAnimationState, ZipAnimations.LEAP_END, ageInTicks, partialTicks);
        float swipeOne = entity.tailSwipeOneAnimationState.factor(partialTicks) > 0.0F ? Mth.wrapDegrees(Zip.getTailSwipeSpin(entity.tailSwipeOneAnimationState.getAccumulatedTime() / 1000.0F)) : 0.0F;
        float swipeTwo = entity.tailSwipeTwoAnimationState.factor(partialTicks) > 0.0F ? -Mth.wrapDegrees(Zip.getTailSwipeSpin(entity.tailSwipeTwoAnimationState.getAccumulatedTime() / 1000.0F)) : 0.0F;
        this.rotatePart(this.bodyMain, 0.0F, (swipeOne + swipeTwo) * Mth.DEG_TO_RAD, 0.0F);
        float bodyYaw = entity.getSegmentYawOffset(1, partialTicks) * Mth.DEG_TO_RAD;
        float lookYaw = Mth.clamp(netHeadYaw, -75.0F, 75.0F) * Mth.DEG_TO_RAD;
        float lookPitch = Mth.clamp(headPitch, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
        this.rotatePart(this.body, 0.0F, bodyYaw, 0.0F);
        float climb = entity.getClimbPitch(partialTicks);
        this.rotatePart(this.head, lookPitch, (lookYaw - bodyYaw) * (1.0F - climb), -lookYaw * climb);
        this.rotatePart(this.tail, 0.0F, entity.getSegmentYawOffset(2, partialTicks) * Mth.DEG_TO_RAD, 0.0F);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body_main = root.addOrReplaceChild("body_main", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, 0.0F));

        PartDefinition upper_body = body_main.addOrReplaceChild("upper_body", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition body = upper_body.addOrReplaceChild("body", CubeListBuilder.create().texOffs(51, 0).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.ZERO);

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(33, 38).addBox(-3.5F, -2.5F, -3.5F, 7.0F, 3.0F, 7.0F), PartPose.offset(0.0F, -2.5F, 0.0F));

        head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(62, 36).addBox(-1.5F, 1.0F, -1.0F, 3.0F, 2.0F, 0.0F, PLANE_Z)
                .texOffs(56, 56).addBox(-1.5F, -2.0F, -1.0F, 3.0F, 3.0F, 2.0F), PartPose.offset(0.0F, -1.5F, -3.5F));

        head.addOrReplaceChild("left_brow", CubeListBuilder.create().texOffs(51, 10).addBox(-1.0F, -1.5F, -1.5F, 5.0F, 2.0F, 3.0F), PartPose.offset(2.5F, -2.0F, -3.0F));

        head.addOrReplaceChild("right_brow", CubeListBuilder.create().texOffs(51, 16).addBox(-4.5F, -1.5F, -1.5F, 5.0F, 2.0F, 3.0F), PartPose.offset(-2.0F, -2.0F, -3.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 38).addBox(-2.0F, -17.25F, -0.75F, 4.0F, 18.0F, 12.0F, new CubeDeformation(0.001F))
                .texOffs(0, 0).addBox(-2.0F, -20.25F, -3.75F, 4.0F, 16.0F, 21.0F)
                .texOffs(33, 49).addBox(-2.0F, -17.25F, 11.252F, 4.0F, 7.0F, 7.0F, new CubeDeformation(0.001F)), PartPose.offset(0.0F, 0.25F, 3.25F));

        PartDefinition arm_control = upper_body.addOrReplaceChild("arm_control", CubeListBuilder.create(), PartPose.offset(0.0F, -0.4383F, -0.4129F));

        arm_control.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(51, 22).addBox(-1.0F, 0.0F, -1.5F, 5.0F, 0.0F, 3.0F, PLANE_Y), PartPose.offset(2.5F, 0.0F, 0.0F));

        arm_control.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(51, 26).addBox(-4.0F, 0.0F, -1.5F, 5.0F, 0.0F, 3.0F, PLANE_Y), PartPose.offset(-2.5F, 0.0F, 0.0F));

        PartDefinition leg_control = body_main.addOrReplaceChild("leg_control", CubeListBuilder.create(), PartPose.offset(0.0F, 0.75F, -2.0F));

        PartDefinition leg_left1 = leg_control.addOrReplaceChild("leg_left1", CubeListBuilder.create().texOffs(51, 30).addBox(-1.0F, -1.25F, -1.5F, 2.0F, 3.0F, 3.0F), PartPose.offset(2.5F, 0.5F, 0.0F));

        leg_left1.addOrReplaceChild("leg_left2", CubeListBuilder.create().texOffs(62, 30).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 0.0F, 2.0F, PLANE_Y), PartPose.offset(0.0F, 1.75F, -1.5F));

        PartDefinition leg_right1 = leg_control.addOrReplaceChild("leg_right1", CubeListBuilder.create().texOffs(56, 49).addBox(-1.0F, -1.25F, -1.5F, 2.0F, 3.0F, 3.0F), PartPose.offset(-2.5F, 0.5F, 0.0F));

        leg_right1.addOrReplaceChild("leg_right2", CubeListBuilder.create().texOffs(62, 33).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 0.0F, 2.0F, PLANE_Y), PartPose.offset(0.0F, 1.75F, -1.5F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}