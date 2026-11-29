package com.barl_inc.opposing_force.client.render.entity.post_nether;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.client.model.entity.post_nether.VoltModel;
import com.barl_inc.opposing_force.client.render.entity.layer.post_nether.VoltChargedLayer;
import com.barl_inc.opposing_force.client.render.entity.layer.post_nether.VoltGlowLayer;
import com.barl_inc.opposing_force.entity.post_nether.Volt;
import com.barl_inc.opposing_force.registry.OFModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class VoltRenderer extends MobRenderer<Volt, VoltModel> {

    private static final ResourceLocation TEXTURE_LOCATION = OpposingForce.location("textures/entity/volt/volt.png");

    public VoltRenderer(EntityRendererProvider.Context context) {
        super(context, new VoltModel(context.bakeLayer(OFModelLayers.VOLT)), 0.5F);
        this.addLayer(new VoltGlowLayer(this));
        this.addLayer(new VoltChargedLayer(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(Volt volt) {
        return TEXTURE_LOCATION;
    }
}
