package com.barl_inc.opposing_force.client.render.entity;

import com.barl_inc.opposing_force.client.render.ElectricArcRendering;
import com.barl_inc.opposing_force.entity.projectile.TeslaBolt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class TeslaBoltRenderer extends EntityRenderer<TeslaBolt> {

    private final RandomSource random = RandomSource.create();

    public TeslaBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(TeslaBolt entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Vec3 motion = entity.getDeltaMovement();
        boolean visible = motion.lengthSqr() > 1.0E-4D && !(entity.tickCount < 2 && this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < 9.0D);
        if (visible) {
            float power = entity.getPower();
            double centerX = Mth.lerp(partialTicks, entity.xOld, entity.getX());
            double centerY = Mth.lerp(partialTicks, entity.yOld, entity.getY()) + entity.getBbHeight() / 2.0F;
            double centerZ = Mth.lerp(partialTicks, entity.zOld, entity.getZ());
            Vec3 camera = this.entityRenderDispatcher.camera.getPosition().subtract(centerX, centerY, centerZ);
            this.random.setSeed(entity.getId() * 31L + entity.tickCount);
            List<List<Vec3>> arcs = this.createBolt(motion.normalize().reverse(), 1.0D + 1.9D * power, 0.1D + 0.12D * power);
            poseStack.pushPose();
            poseStack.translate(0.0F, entity.getBbHeight() / 2.0F, 0.0F);
            Matrix4f pose = poseStack.last().pose();
            VertexConsumer consumer = ElectricArcRendering.getBuffer();
            float width = 0.025F + 0.03F * power;
            for (float[] layer : ElectricChargeRenderer.LAYERS) {
                for (List<Vec3> arc : arcs) {
                    ElectricChargeRenderer.drawArc(consumer, pose, camera, arc, width * layer[0], layer[1], layer[2], layer[3], layer[4]);
                }
            }
            poseStack.popPose();
        }
    }

    private List<List<Vec3>> createBolt(Vec3 back, double length, double jitter) {
        List<List<Vec3>> arcs = new ArrayList<>();
        Vec3 axisA = Math.abs(back.y) > 0.99D ? new Vec3(1.0D, 0.0D, 0.0D) : back.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 axisB = back.cross(axisA).normalize();
        int segments = 5;
        List<Vec3> line = new ArrayList<>();
        line.add(Vec3.ZERO);
        for (int i = 1; i <= segments; i++) {
            Vec3 point = back.scale(length * i / segments);
            if (i < segments) {
                point = point.add(axisA.scale((this.random.nextDouble() - 0.5D) * 2.0D * jitter)).add(axisB.scale((this.random.nextDouble() - 0.5D) * 2.0D * jitter));
            }
            line.add(point);
            if (i > 1 && i < segments && this.random.nextFloat() < 0.25F) {
                double angle = this.random.nextDouble() * Mth.TWO_PI;
                Vec3 side = axisA.scale(Math.cos(angle)).add(axisB.scale(Math.sin(angle)));
                List<Vec3> branch = new ArrayList<>();
                branch.add(point);
                branch.add(point.add(back.scale(length * 0.15D)).add(side.scale(jitter * 1.5D)));
                branch.add(point.add(back.scale(length * 0.3D)).add(side.scale(jitter * 2.5D)));
                arcs.add(branch);
            }
        }
        arcs.add(line);
        return arcs;
    }

    @Override
    public ResourceLocation getTextureLocation(TeslaBolt entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}