package com.barl_inc.opposing_force.registry.misc;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.item.ranged.TeslaCannonItem;
import com.barl_inc.opposing_force.registry.OFItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

public class OFClientCompat {

    public static void registerCompat() {
        registerItemProperties();
    }

    public static void registerItemProperties() {
        ItemProperties.register(OFItems.CHITIN_LANCE.get(), ResourceLocation.withDefaultNamespace("charging"), (stack, level, living, j) ->  {
            if (living == null) {
                return 0.0F;
            } else {
                return living.getUseItem() == stack ? 1.0F : 0.0F;
            }
        });
        ItemProperties.register(OFItems.BUZZSAW.get(), ResourceLocation.withDefaultNamespace("active"), (stack, level, living, j) ->  {
            if (living == null) {
                return 0.0F;
            } else {
                return living.getUseItem() == stack ? 1.0F : 0.0F;
            }
        });
        ItemProperties.register(OFItems.SPECTRAL_SHIELD.get(), ResourceLocation.withDefaultNamespace("blocking"), (stack, level, living, j) -> {
            if (living == null) {
                return 0.0F;
            } else {
                return living.isUsingItem() && living.getUseItem() == stack ? 1.0F : 0.0F;
            }
        });
        ItemProperties.register(OFItems.TUNING_FORK.get(), ResourceLocation.withDefaultNamespace("charging"), (stack, level, living, j) ->  {
            if (living == null) {
                return 0.0F;
            } else {
                return living.getUseItem() == stack ? 1.0F : 0.0F;
            }
        });
        ItemProperties.register(OFItems.TESLA_CANNON.get(), OpposingForce.location("pull"), (stack, level, living, j) -> {
            if (living == null || living.getUseItem() != stack) {
                return 0.0F;
            } else {
                return TeslaCannonItem.getPowerForTime(living.getTicksUsingItem(), stack, living);
            }
        });
        ItemProperties.register(OFItems.TESLA_CANNON.get(), OpposingForce.location("pulling"), (stack, level, living, j) -> {
            if (living == null) {
                return 0.0F;
            } else {
                return living.isUsingItem() && living.getUseItem() == stack ? 1.0F : 0.0F;
            }
        });
    }
}