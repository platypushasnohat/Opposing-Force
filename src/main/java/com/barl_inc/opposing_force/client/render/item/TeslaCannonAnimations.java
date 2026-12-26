package com.barl_inc.opposing_force.client.render.item;

import com.barl_inc.opposing_force.item.ranged.TeslaCannonItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class TeslaCannonAnimations {

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
            int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
            InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            float time = player.getTicksUsingItem() + partialTick;
            float charge = isCharging(player, hand) ? Mth.clamp(time / TeslaCannonItem.getChargeTime(itemInHand, player), 0.0F, 1.0F) : 0.0F;
            float raise = isCharging(player, hand) ? 1.0F : 0.0F;
            poseStack.translate(invert * (0.56F - 0.641864F), -0.58F + raise * 0.06F + equipProcess * -0.6F + Mth.sin(time * 1.3F) * 0.004F * charge, -0.72F + raise * -0.04F);
            poseStack.mulPose(Axis.YP.rotationDegrees(invert * 10.0F));
            return true;
        }
    };

    public static boolean isCharging(LivingEntity entity, InteractionHand hand) {
        return entity.isUsingItem() && entity.getUsedItemHand() == hand && entity.getUseItem().getItem() instanceof TeslaCannonItem;
    }

    public static boolean isHolding(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof TeslaCannonItem || entity.getOffhandItem().getItem() instanceof TeslaCannonItem;
    }

    public static boolean hidesItem(LivingEntity entity, ItemStack stack) {
        return isHolding(entity) && !(stack.getItem() instanceof TeslaCannonItem);
    }

    public static void poseArms(HumanoidModel<?> model, LivingEntity entity) {
        if (isHolding(entity)) {
            poseArm(entity, model, true);
            poseArm(entity, model, false);
        }
    }

    private static void poseArm(LivingEntity entity, HumanoidModel<?> model, boolean left) {
        InteractionHand cannonHand = entity.getMainHandItem().getItem() instanceof TeslaCannonItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        HumanoidArm cannonArm = cannonHand == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
        boolean support = (cannonArm == HumanoidArm.LEFT) != left;
        int invert = left ? -1 : 1;
        ModelPart arm = left ? model.leftArm : model.rightArm;
        ModelPart head = model.head;
        if (isCharging(entity, cannonHand)) {
            arm.xRot = support ? -1.5F + head.xRot : -Mth.HALF_PI + head.xRot + 0.1F;
            arm.yRot = -(support ? 0.55F : 0.45F) * invert + head.yRot;
        } else {
            arm.xRot = support ? -0.75F : -0.85F;
            arm.yRot = -(support ? 0.6F : 0.45F) * invert;
        }
        arm.zRot = 0.0F;
    }
}