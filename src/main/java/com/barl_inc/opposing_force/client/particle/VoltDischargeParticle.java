package com.barl_inc.opposing_force.client.particle;

import com.barl_inc.opposing_force.client.render.ElectricArcRendering;
import com.barl_inc.opposing_force.client.render.entity.ElectricChargeRenderer;
import com.barl_inc.opposing_force.entity.post_nether.Volt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class VoltDischargeParticle extends Particle {

    private final List<List<Vec3>> lines;
    private final double length;

    protected VoltDischargeParticle(ClientLevel level, double x, double y, double z, VoltDischargeParticleOptions options) {
        super(level, x, y, z);
        this.lifetime = 30;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
        this.length = options.length();
        this.lines = Volt.createDischarge(options.seed(), new Vec3(options.dirX(), options.dirY(), options.dirZ()), this.length);
        this.setBoundingBox(new AABB(x, y, z, x, y, z).inflate(this.length + 1.0D));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float time = this.age + partialTicks;
        double reach = time * 3.0D;
        float alpha = (1.0F - Mth.clamp((time - 18.0F) / 12.0F, 0.0F, 1.0F)) * (0.8F + this.random.nextFloat() * 0.2F);
        if (alpha > 0.0F) {
            Vec3 cameraPos = camera.getPosition();
            Vec3 toCamera = cameraPos.subtract(this.x, this.y, this.z);
            PoseStack poseStack = new PoseStack();
            poseStack.translate(this.x - cameraPos.x, this.y - cameraPos.y, this.z - cameraPos.z);
            Matrix4f pose = poseStack.last().pose();
            VertexConsumer consumer = ElectricArcRendering.getBuffer();
            for (int i = 0; i < this.lines.size(); i++) {
                List<Vec3> visible = new ArrayList<>();
                for (Vec3 point : this.lines.get(i)) {
                    if (point.length() <= reach) {
                        visible.add(point);
                    }
                }
                if (visible.size() > 1) {
                    for (float[] layer : ElectricChargeRenderer.LAYERS) {
                        ElectricChargeRenderer.drawArc(consumer, pose, toCamera, visible, (i == 0 ? 0.07F : 0.045F) * layer[0], layer[1], layer[2], layer[3], layer[4] * alpha);
                    }
                }
            }
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    public static class Factory implements ParticleProvider<VoltDischargeParticleOptions> {

        @Override
        public Particle createParticle(VoltDischargeParticleOptions options, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new VoltDischargeParticle(level, x, y, z, options);
        }
    }
}