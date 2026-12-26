package com.barl_inc.opposing_force.item.ranged;

import com.barl_inc.opposing_force.entity.projectile.TeslaBolt;
import com.barl_inc.opposing_force.item.utils.OFTooltips;
import com.barl_inc.opposing_force.registry.OFItems;
import com.barl_inc.opposing_force.registry.OFSoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

public class TeslaCannonItem extends ProjectileWeaponItem {

    public TeslaCannonItem(Properties properties) {
        super(properties);
    }

    public static int getChargeTime(ItemStack stack, LivingEntity entity) {
        return Math.max(1, Mth.floor(EnchantmentHelper.modifyCrossbowChargingTime(stack, entity, 1.9F) * 20.0F));
    }

    public static float getPowerForTime(int ticks, ItemStack stack, LivingEntity entity) {
        return Math.min(ticks / (float) getChargeTime(stack, entity), 1.0F);
    }

    public static boolean hasConflictingEnchantments(ItemStack stack) {
        return stack.getItem() instanceof TeslaCannonItem && hasEnchantment(stack, Enchantments.MULTISHOT) && hasEnchantment(stack, Enchantments.QUICK_CHARGE);
    }

    private static boolean hasEnchantment(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return stack.getEnchantments().keySet().stream().anyMatch(holder -> holder.is(enchantment));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        InteractionResultHolder<ItemStack> result;
        if (player.hasInfiniteMaterials() || !player.getProjectile(stack).isEmpty()) {
            player.startUsingItem(hand);
            result = InteractionResultHolder.consume(stack);
        } else {
            result = InteractionResultHolder.fail(stack);
        }
        return result;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        int ticks = this.getUseDuration(stack, entity) - remainingUseDuration;
        int chargeTime = getChargeTime(stack, entity);
        if (!level.isClientSide) {
            if (ticks == Math.round(chargeTime * 0.2F)) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CROSSBOW_LOADING_START, SoundSource.PLAYERS, 0.5F, 1.0F);
            }
            if (ticks == Math.round(chargeTime * 0.5F)) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CROSSBOW_LOADING_MIDDLE, SoundSource.PLAYERS, 0.5F, 1.0F);
            }
            if (ticks == chargeTime) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), OFSoundEvents.TESLA_BOW_CHARGED.get(), SoundSource.PLAYERS, 1.0F, 1.0F / (entity.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        float power = getPowerForTime(this.getUseDuration(stack, entity) - timeLeft, stack, entity);
        if (entity instanceof Player player && power >= 0.1F) {
            ItemStack ammo = player.getProjectile(stack);
            if (!ammo.isEmpty() || player.hasInfiniteMaterials()) {
                List<ItemStack> projectiles = draw(stack, ammo.isEmpty() ? new ItemStack(OFItems.ELECTRIC_CHARGE.get()) : ammo, player);
                if (level instanceof ServerLevel serverLevel && !projectiles.isEmpty()) {
                    this.shoot(serverLevel, player, player.getUsedItemHand(), stack, projectiles, 0.9F + power * 3.6F, 0.5F, power >= 1.0F, null);
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(), OFSoundEvents.TESLA_BOW_SHOOT.get(), SoundSource.PLAYERS, 1.0F, (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F + 1.0F + (1.0F - power) * 0.3F);
                player.awardStat(Stats.ITEM_USED.get(this));
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.add(OFTooltips.description("item.opposing_force.tooltip.uses_electric_charges"));
        OFTooltips.addStats(tooltipComponents, "item.opposing_force.tooltip.when_fully_charged", OFTooltips.rangedDamage(12.0F, 1));
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        return new TeslaBolt(level, shooter, getPowerForTime(this.getUseDuration(weapon, shooter) - shooter.getUseItemRemainingTicks(), weapon, shooter));
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, @Nullable LivingEntity target) {
        projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot() + angle, 0.0F, velocity, inaccuracy);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return stack -> stack.is(OFItems.ELECTRIC_CHARGE.get());
    }

    @Override
    public int getDefaultProjectileRange() {
        return 15;
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        boolean supported;
        if (enchantment.is(Enchantments.MULTISHOT)) {
            supported = !hasEnchantment(stack, Enchantments.QUICK_CHARGE);
        } else if (enchantment.is(Enchantments.QUICK_CHARGE)) {
            supported = !hasEnchantment(stack, Enchantments.MULTISHOT);
        } else {
            supported = !enchantment.is(Enchantments.PIERCING) && super.supportsEnchantment(stack, enchantment);
        }
        return supported;
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.MULTISHOT) || (!enchantment.is(Enchantments.PIERCING) && !enchantment.is(Enchantments.QUICK_CHARGE) && super.isPrimaryItemFor(stack, enchantment));
    }
}