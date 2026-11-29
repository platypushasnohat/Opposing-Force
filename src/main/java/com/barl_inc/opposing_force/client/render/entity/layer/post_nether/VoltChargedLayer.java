package com.barl_inc.opposing_force.client.render.entity.layer.post_nether;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.client.model.entity.post_nether.VoltModel;
import com.barl_inc.opposing_force.entity.post_nether.Volt;
import com.barl_inc.opposing_force.registry.OFModelLayers;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;

public class VoltChargedLayer extends EnergySwirlLayer<Volt, VoltModel> {

    private static final ResourceLocation TEXTURE_LOCATION = OpposingForce.location("textures/entity/volt/volt_charged.png");

    private final VoltModel model;

    public VoltChargedLayer(RenderLayerParent<Volt, VoltModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new VoltModel(modelSet.bakeLayer(OFModelLayers.VOLT_CHARGED));
    }

    @Override
    protected float xOffset(float tickCount) {
        return tickCount * 0.01F;
    }

    @Override
    protected ResourceLocation getTextureLocation() {
        return TEXTURE_LOCATION;
    }

    @Override
    protected EntityModel<Volt> model() {
        return this.model;
    }
}
