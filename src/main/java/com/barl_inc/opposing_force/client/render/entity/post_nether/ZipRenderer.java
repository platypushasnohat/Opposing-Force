package com.barl_inc.opposing_force.client.render.entity.post_nether;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.client.model.entity.post_nether.ZipModel;
import com.barl_inc.opposing_force.entity.post_nether.Zip;
import com.barl_inc.opposing_force.registry.OFModelLayers;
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
    protected int getBlockLightLevel(Zip zip, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(zip, pos), 12);
    }

    @Override
    public ResourceLocation getTextureLocation(Zip zip) {
        return TEXTURE_LOCATION;
    }
}