package com.barl_inc.opposing_force.client.render.entity.post_nether;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.client.model.entity.post_nether.ZipModel;
import com.barl_inc.opposing_force.entity.post_nether.Zip;
import com.barl_inc.opposing_force.registry.OFModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ZipRenderer extends MobRenderer<Zip, ZipModel> {

    private static final ResourceLocation TEXTURE_LOCATION = OpposingForce.location("textures/entity/zip/zip.png");

    public ZipRenderer(EntityRendererProvider.Context context) {
        super(context, new ZipModel(context.bakeLayer(OFModelLayers.ZIP)), 0.25F);
    }

    @Override
    protected void setupRotations(Zip zip, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        super.setupRotations(zip, poseStack, bob, yBodyRot, partialTicks, scale);
        float climb = zip.getClimbPitch(partialTicks);
        if (climb > 0.0F) {
            poseStack.translate(0.0F, 0.35F * climb, -0.35F * climb);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F * climb));
            poseStack.translate(0.0F, 0.0F, 0.35F * climb);
            float down = zip.getClimbDown(partialTicks) * climb;
            if (down > 0.0F) {
                poseStack.translate(0.0F, 0.0F, -0.3F);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F * down));
                poseStack.translate(0.0F, 0.0F, 0.3F);
            }
        }
    }

    @Override
    protected int getBlockLightLevel(Zip zip, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(zip, pos), 12);
    }

    @Override
    public ResourceLocation getTextureLocation(Zip zip) {
        return TEXTURE_LOCATION;
    }
}