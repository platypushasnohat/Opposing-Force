package com.barl_inc.opposing_force.entity.post_nether;

import com.barl_inc.opposing_force.registry.OFItems;
import com.barl_inc.opposing_force.registry.OFParticleTypes;
import com.barl_inc.opposing_force.registry.OFSoundEvents;
import com.barl_inc.opposing_force.utils.OFLightning;
import com.platypushasnohat.sinew.client.animation.SmoothAnimationState;
import com.platypushasnohat.sinew.entity.ai.goal.AttackGoal;
import com.platypushasnohat.sinew.entity.base.AnimatedMonster;
import com.platypushasnohat.sinew.entity.utils.BodyChain;
import com.platypushasnohat.sinew.entity.utils.BodyChainMob;
import com.platypushasnohat.sinew.world.SinewWorldData;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class Zip extends AnimatedMonster implements BodyChainMob {

    public static final int TWEAKING_ANIMATION = 1;
    public static final int PULSING_ANIMATION = 2;
    public static final int TAIL_SWIPE_ONE_ANIMATION = 3;
    public static final int TAIL_SWIPE_TWO_ANIMATION = 4;

    public final SmoothAnimationState idleSmoothAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState walkSmoothAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState tweakingAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState pulsingAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState tailSwipeOneAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState tailSwipeTwoAnimationState = new SmoothAnimationState(0.25F);

    private final BodyChain bodyChain = new BodyChain(1.0F, 0.0F, 0.0F, 0.0F, new float[]{1.0F, 0.6F, 0.35F}, new float[]{0.0F, 0.0F, 0.0F});
    private int idleBlendCooldown;

    public Zip(EntityType<? extends Zip> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder registerAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3F)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ZipAttackGoal(this));
        this.goalSelector.addGoal(2, new ZipIdleBlendGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putInt("IdleBlendCooldown", this.idleBlendCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.idleBlendCooldown = compoundTag.getInt("IdleBlendCooldown");
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && !this.isDeadOrDying()) {
            this.bodyChain.tick(this.yBodyRot, 0.0F, 0.0F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.idleBlendCooldown > 0) {
            this.idleBlendCooldown--;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (SinewWorldData.get(level).hasDragonBeenKilledBefore()) {
            int looting = 0;
            if (source.getEntity() instanceof LivingEntity attacker) {
                looting = EnchantmentHelper.getEnchantmentLevel(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOOTING), attacker);
            }
            if (this.random.nextFloat() < 0.03F + 0.01F * looting) {
                this.spawnAtLocation(new ItemStack(OFItems.ENERGIZED_TUFT.get(), 2));
            }
        }
    }

    @Override
    public void setupAnimationStates() {
        int state = this.getAnimationState();
        this.idleSmoothAnimationState.animateWhen(state < TAIL_SWIPE_ONE_ANIMATION, this.tickCount);
        this.walkSmoothAnimationState.animateWhen(state < TAIL_SWIPE_ONE_ANIMATION, this.tickCount);
        this.tweakingAnimationState.animateWhen(state == TWEAKING_ANIMATION, this.tickCount);
        this.pulsingAnimationState.animateWhen(state == PULSING_ANIMATION, this.tickCount);
        this.tailSwipeOneAnimationState.animateWhen(state == TAIL_SWIPE_ONE_ANIMATION, this.tickCount);
        this.tailSwipeTwoAnimationState.animateWhen(state == TAIL_SWIPE_TWO_ANIMATION, this.tickCount);
    }

    @Override
    public BodyChain getBodyChain() {
        return this.bodyChain;
    }

    @Override
    public float getRenderYaw(float partialTicks) {
        return this.bodyChain.getRenderYaw(partialTicks);
    }

    @Override
    public float getSegmentYawOffset(int index, float partialTicks) {
        return this.bodyChain.getSegmentYawOffset(index, partialTicks);
    }

    @Override
    public float getSegmentPitchOffset(int index, float partialTicks) {
        return this.bodyChain.getSegmentPitchOffset(index, partialTicks, 0.0F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return OFSoundEvents.ZIP_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return OFSoundEvents.ZIP_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return OFSoundEvents.ZIP_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    public static float getTailSwipeSpin(float seconds) {
        float[] times = {0.0F, 0.25F, 0.5F, 0.75F, 1.25F};
        float[] values = {0.0F, 45.0F, 0.0F, -320.0F, -360.0F};
        float clamped = Mth.clamp(seconds, 0.0F, 1.25F);
        int index = 0;
        while (index < 3 && clamped >= times[index + 1]) {
            index++;
        }
        float delta = Mth.clamp((clamped - times[index]) / (times[index + 1] - times[index]), 0.0F, 1.0F);
        return Mth.catmullrom(delta, values[Math.max(index - 1, 0)], values[index], values[index + 1], values[Math.min(index + 2, 4)]);
    }

    private static double getTailSwipeHeight(float seconds) {
        float progress = Mth.clamp((seconds - 0.5F) / 0.25F, 0.0F, 2.0F);
        float half = progress < 1.0F ? progress : 2.0F - progress;
        return half + 4.0F * half * half - 3.0F * half * half * half;
    }

    private static class ZipAttackGoal extends AttackGoal {

        private final Zip zip;
        private final Set<Integer> swipeHits = new HashSet<>();
        private int attackCooldown;
        private float swipeYaw;
        private float swipeDirection;
        private double swipeBaseY;

        public ZipAttackGoal(Zip zip) {
            super(zip);
            this.zip = zip;
        }

        @Override
        public void start() {
            super.start();
            this.attackCooldown = 0;
        }

        @Override
        public void stop() {
            super.stop();
            this.zip.setAnimationState(0);
            this.swipeHits.clear();
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() || this.attackState != 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.zip.getTarget();
            if (this.attackState == 1) {
                this.zip.getNavigation().stop();
                this.tickTailSwipe();
            } else if (target != null) {
                this.lookAtTarget(target, 30.0F, 30.0F);
                this.zip.getNavigation().moveTo(target, 1.2D);
                if (this.attackCooldown > 0) {
                    this.attackCooldown--;
                }
                if (this.attackCooldown <= 0 && this.zip.distanceToSqr(target) <= 6.25D && this.isWithinYRange(target, 2)) {
                    this.attackState = 1;
                    this.timer = 0;
                }
            }
        }

        private void tickTailSwipe() {
            this.timer++;
            if (this.timer == 1) {
                boolean first = this.zip.getRandom().nextBoolean();
                this.zip.setAnimationState(first ? TAIL_SWIPE_ONE_ANIMATION : TAIL_SWIPE_TWO_ANIMATION);
                this.swipeDirection = first ? 1.0F : -1.0F;
                this.swipeYaw = this.zip.yBodyRot;
                this.swipeHits.clear();
            }
            this.zip.setYRot(this.swipeYaw);
            this.zip.yBodyRot = this.swipeYaw;
            if (this.timer == 10) {
                this.swipeBaseY = this.zip.getY();
            }
            if (this.timer > 10 && this.timer <= 20) {
                Vec3 movement = this.zip.getDeltaMovement();
                double height = this.swipeBaseY + getTailSwipeHeight(this.timer / 20.0F);
                this.zip.setDeltaMovement(movement.x * 0.5D, height - this.zip.getY(), movement.z * 0.5D);
            }
            if (this.timer > 10 && this.timer <= 18) {
                this.drawSwipeArc();
            }
            if (this.timer > 11 && this.timer <= 17) {
                this.hitAround();
            }
            if (this.timer >= 30) {
                this.zip.setAnimationState(0);
                this.timer = 0;
                this.attackState = 0;
                this.attackCooldown = 30 + this.zip.getRandom().nextInt(20);
            }
        }

        private Vec3 getTailTip(float seconds) {
            float yaw = this.swipeYaw + 180.0F + (54.0F + getTailSwipeSpin(seconds)) * this.swipeDirection;
            Vec3 direction = Vec3.directionFromRotation(0.0F, yaw).scale(1.5D);
            double height = this.zip.getY() + getTailSwipeHeight(seconds) - getTailSwipeHeight((this.timer - 1) / 20.0F) + 0.2D;
            return new Vec3(this.zip.getX() + direction.x, height, this.zip.getZ() + direction.z);
        }

        private void drawSwipeArc() {
            ServerLevel level = (ServerLevel) this.zip.level();
            for (int i = 0; i < 3; i++) {
                float from = (this.timer - 1) / 20.0F + i / 60.0F;
                Vec3 start = this.getTailTip(from);
                Vec3 reach = this.getTailTip(from + 1.0F / 60.0F).subtract(start);
                OFLightning.sendParticles(level, OFParticleTypes.ELECTRIC_BOLT.get(), start.x, start.y, start.z, 0, reach.x, reach.y, reach.z, 1.0D);
            }
        }

        private void hitAround() {
            double radius = 2.25D;
            float damage = (float) this.zip.getAttributeValue(Attributes.ATTACK_DAMAGE);
            for (LivingEntity living : this.zip.level().getEntitiesOfClass(LivingEntity.class, this.zip.getBoundingBox().inflate(radius, 0.5D, radius), this::canSwipeHit)) {
                double dx = this.zip.getX() - living.getX();
                double dz = this.zip.getZ() - living.getZ();
                if (dx * dx + dz * dz <= (radius + living.getBbWidth() * 0.5D) * (radius + living.getBbWidth() * 0.5D)) {
                    this.swipeHits.add(living.getId());
                    if (living.hurt(this.zip.damageSources().mobAttack(this.zip), damage)) {
                        living.knockback(1.2D, dx, dz);
                        living.hurtMarked = true;
                        this.zip.setLastHurtMob(living);
                    }
                }
            }
        }

        private boolean canSwipeHit(LivingEntity living) {
            return living != this.zip && living.isAlive() && !living.isSpectator() && !(living instanceof Zip) && !this.zip.isAlliedTo(living) && !(living instanceof Player player && player.isCreative()) && !this.swipeHits.contains(living.getId());
        }
    }

    private static class ZipIdleBlendGoal extends Goal {

        private final Zip zip;
        private int timer;

        public ZipIdleBlendGoal(Zip zip) {
            this.zip = zip;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.zip.getAnimationState() == 0 && this.zip.idleBlendCooldown <= 0 && this.zip.getTarget() == null && this.zip.getNavigation().isDone() && this.zip.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D && this.zip.getRandom().nextInt(reducedTickDelay(100)) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.timer < 40 && this.zip.getTarget() == null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.timer = 0;
            this.zip.getNavigation().stop();
            this.zip.setAnimationState(this.zip.getRandom().nextBoolean() ? TWEAKING_ANIMATION : PULSING_ANIMATION);
        }

        @Override
        public void stop() {
            this.zip.setAnimationState(0);
            this.zip.idleBlendCooldown = 200;
        }

        @Override
        public void tick() {
            this.timer++;
        }
    }
}