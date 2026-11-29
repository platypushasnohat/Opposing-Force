package com.barl_inc.opposing_force.client.render.entity.layer.post_nether;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.client.model.entity.post_nether.VoltModel;
import com.barl_inc.opposing_force.entity.post_nether.Volt;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class VoltGlowLayer extends RenderLayer<Volt, VoltModel> {

    private static final RenderType GLOW = RenderType.eyes(OpposingForce.location("textures/entity/volt/volt_glow.png"));

    public VoltGlowLayer(RenderLayerParent<Volt, VoltModel> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Volt volt, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!volt.isInvisible()) {
            this.getParentModel().renderToBuffer(poseStack, buffer.getBuffer(GLOW), packedLight, LivingEntityRenderer.getOverlayCoords(volt, 0.0F));
        }
    }
}
