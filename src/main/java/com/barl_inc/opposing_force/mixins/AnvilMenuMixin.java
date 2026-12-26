package com.barl_inc.opposing_force.mixins;

import com.barl_inc.opposing_force.item.ranged.TeslaCannonItem;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {

    @Shadow
    @Final
    private DataSlot cost;

    @Inject(at = @At("TAIL"), method = "createResult")
    private void opposingForce$blockTeslaCannonConflict(CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu) (Object) this;
        if (TeslaCannonItem.hasConflictingEnchantments(menu.getSlot(menu.getResultSlot()).getItem())) {
            menu.getSlot(menu.getResultSlot()).set(ItemStack.EMPTY);
            this.cost.set(0);
        }
    }
}
