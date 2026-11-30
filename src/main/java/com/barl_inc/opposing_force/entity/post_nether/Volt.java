package com.barl_inc.opposing_force.entity.post_nether;

import com.barl_inc.opposing_force.client.particle.VoltDischargeParticleOptions;
import com.barl_inc.opposing_force.entity.projectile.ElectricCharge;
import com.barl_inc.opposing_force.registry.OFMobEffects;
import com.barl_inc.opposing_force.registry.OFDamageTypes;
import com.barl_inc.opposing_force.registry.OFSoundEvents;
import com.platypushasnohat.sinew.client.animation.SmoothAnimationState;
import com.platypushasnohat.sinew.entity.ai.control.SwimmingMoveControl;
import com.platypushasnohat.sinew.entity.ai.goal.SwimWanderGoal;
import com.platypushasnohat.sinew.entity.ai.navigation.SmoothAmphibiousNavigation;
import com.platypushasnohat.sinew.entity.base.AnimatedMonster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Volt extends AnimatedMonster implements PowerableMob {

    private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(Volt.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDimensions SWIMMING_DIMENSIONS = EntityDimensions.scalable(1.0F, 0.75F).withEyeHeight(0.625F);

    public static final byte TWITCH_EVENT = 68;
    public static final byte TWITCH_2_EVENT = 69;

    public static final int SHOOT_ANIMATION = 1;
    public static final int JUMP_ANIMATION = 2;
    public static final int FALL_ANIMATION = 3;
    public static final int LAND_ANIMATION = 4;

    public final SmoothAnimationState swimAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState shootAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState shootSwimAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState jumpAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState fallAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState landAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState twitchAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState twitch2AnimationState = new SmoothAnimationState();

    private int leapCooldown;
    private int leapTicks;
    private int twitchTicks;
    private int twitch2Ticks;
    private boolean wasOnGround;
    private boolean wasInWater;
    private boolean isLandNavigator;
    private List<List<Vec3>> discharge = List.of();
    private Vec3 dischargeOrigin = Vec3.ZERO;
    private int dischargeTicks;
    private final Set<Integer> dischargeHits = new HashSet<>();

    public Volt(EntityType<? extends Volt> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
        this.switchNavigator(true);
        this.xpReward = 10;
        this.leapCooldown = 40 + this.getRandom().nextInt(20);
    }

    public static AttributeSupplier.Builder registerAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.21F)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new VoltLeapGoal(this));
        this.goalSelector.addGoal(2, new VoltShootGoal(this));
        this.goalSelector.addGoal(2, new VoltSwimAttackGoal(this));
        this.goalSelector.addGoal(3, new SwimWanderGoal(this, 1.0D, 10) {
            @Override
            public boolean canUse() {
                return super.canUse() && Volt.this.isInWater();
            }

            @Override
            public boolean canContinueToUse() {
                return super.canContinueToUse() && Volt.this.isInWater();
            }
        });
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D) {
            @Override
            public boolean canUse() {
                return super.canUse() && !Volt.this.isInWater();
            }

            @Override
            public boolean canContinueToUse() {
                return super.canContinueToUse() && !Volt.this.isInWater();
            }
        });
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new VoltBodyRotationControl(this);
    }

    private void switchNavigator(boolean onLand) {
        if (onLand) {
            this.moveControl = new MoveControl(this);
            this.lookControl = new LookControl(this);
            this.navigation = this.createNavigation(this.level());
            this.isLandNavigator = true;
        } else {
            this.moveControl = new SwimmingMoveControl(this, 85, 10, 0.2F, false);
            this.lookControl = new SmoothSwimmingLookControl(this, 10);
            this.navigation = new SmoothAmphibiousNavigation(this, this.level());
            this.isLandNavigator = false;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGED, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putBoolean("Charged", this.isPowered());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.entityData.set(CHARGED, compoundTag.getBoolean("Charged"));
    }

    @Override
    public boolean isPowered() {
        return this.entityData.get(CHARGED);
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
        this.entityData.set(CHARGED, true);
        this.heal(this.getMaxHealth());
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return level.getFluidState(pos).is(FluidTags.WATER) ? 10.0F : level.getPathfindingCostFromLightLevels(pos);
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        return false;
    }

    @Override
    public boolean isPushedByFluid(FluidType type) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            if (this.horizontalCollision && this.isEyeInFluid(FluidTags.WATER) && this.isPathFinding()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.05D, 0.0D));
            }
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(DamageTypeTags.IS_FALL) || source.is(OFDamageTypes.ELECTRIC) || source.is(OFDamageTypes.ELECTRIFIED);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.wasInWater ? SWIMMING_DIMENSIONS.scale(this.getScale()) : super.getDefaultDimensions(pose);
    }

    @Override
    public void refreshDimensions() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        boolean water = this.isInWater();
        if (water != this.wasInWater) {
            this.wasInWater = water;
            this.refreshDimensions();
        }
        if (water == this.isLandNavigator) {
            this.switchNavigator(!water);
        }
        if (this.onGround() && !this.wasOnGround) {
            this.playSound(OFSoundEvents.VOLT_SQUISH.get(), 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
        }
        this.wasOnGround = this.onGround();
        if (this.twitchTicks > 0) {
            this.twitchTicks--;
        }
        if (this.twitch2Ticks > 0) {
            this.twitch2Ticks--;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        }
        if (this.leapTicks > 0) {
            this.leapTicks--;
        }
        this.tickLeapAnimation();
        this.tickDischarge();
        if (this.isPowered() && this.tickCount % 100 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(2.0F);
        }
        if (this.getAnimationState() == 0 && !this.isInWater() && this.twitchTicks <= 0 && this.twitch2Ticks <= 0) {
            int roll = this.random.nextInt(500);
            if (roll == 0) {
                this.level().broadcastEntityEvent(this, TWITCH_EVENT);
                this.twitchTicks = 20;
            } else if (roll == 1) {
                this.level().broadcastEntityEvent(this, TWITCH_2_EVENT);
                this.twitch2Ticks = 20;
            }
        }
    }

    private void tickLeapAnimation() {
        int state = this.getAnimationState();
        if (state == JUMP_ANIMATION && this.leapTicks <= 0) {
            this.setAnimationState(FALL_ANIMATION);
            this.leapTicks = 100;
        } else if (state == FALL_ANIMATION && (this.isInWater() || this.leapTicks <= 0)) {
            this.setAnimationState(0);
        } else if (state == FALL_ANIMATION && this.onGround()) {
            this.setAnimationState(LAND_ANIMATION);
            this.leapTicks = 10;
        } else if (state == LAND_ANIMATION && this.leapTicks <= 0) {
            this.setAnimationState(0);
        }
    }

    public void shootCharge(LivingEntity target) {
        Vec3 mouth = this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(0.6D)).add(0.0D, this.getBbHeight() * 0.7D, 0.0D);
        Vec3 direction = target.getBoundingBox().getCenter().subtract(mouth);
        ElectricCharge charge = new ElectricCharge(this.level(), this);
        charge.setPos(mouth.x, mouth.y, mouth.z);
        charge.shoot(direction.x, direction.y, direction.z, this.isPowered() ? 0.8F : 0.5F, 2.0F);
        this.level().addFreshEntity(charge);
    }

    public void shootDischarge(Vec3 aimPos) {
        Vec3 origin = this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(0.6D)).add(0.0D, this.getBbHeight() * 0.7D, 0.0D);
        Vec3 aim = aimPos.subtract(origin);
        if (aim.lengthSqr() < 1.0E-4D) {
            aim = Vec3.directionFromRotation(this.getXRot(), this.getYRot());
        }
        double length = Mth.clamp(aim.length() + 1.5D, 4.0D, 12.0D);
        long seed = this.random.nextLong();
        this.discharge = createDischarge(seed, aim, length);
        this.dischargeOrigin = origin;
        this.dischargeTicks = 30;
        this.dischargeHits.clear();
        ((ServerLevel) this.level()).sendParticles(new VoltDischargeParticleOptions(seed, (float) aim.x, (float) aim.y, (float) aim.z, (float) length), origin.x, origin.y, origin.z, 0, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private void tickDischarge() {
        if (this.dischargeTicks > 0) {
            this.dischargeTicks--;
            AABB area = new AABB(this.dischargeOrigin, this.dischargeOrigin).inflate(13.0D);
            for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, area, this::canDischargeHit)) {
                if (this.touchesDischarge(living.getBoundingBox(), (30 - this.dischargeTicks) * 3.0D)) {
                    this.dischargeHits.add(living.getId());
                    if (living.hurt(OFDamageTypes.causeElectricDamage(this.level().registryAccess(), this, this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                        living.addEffect(new MobEffectInstance(OFMobEffects.ELECTRIFIED, 300, 0), this);
                    }
                }
            }
        }
    }

    private boolean canDischargeHit(LivingEntity living) {
        return living != this && living.isAlive() && !living.isSpectator() && !(living instanceof Volt) && !this.isAlliedTo(living) && !(living instanceof Player player && player.isCreative()) && !this.dischargeHits.contains(living.getId());
    }

    private boolean touchesDischarge(AABB box, double reach) {
        boolean touching = false;
        for (int i = 0; i < this.discharge.size() && !touching; i++) {
            List<Vec3> line = this.discharge.get(i);
            for (int j = 0; j + 1 < line.size() && !touching && line.get(j + 1).length() <= reach; j++) {
                Vec3 from = this.dischargeOrigin.add(line.get(j));
                Vec3 to = this.dischargeOrigin.add(line.get(j + 1));
                touching = box.contains(from) || box.clip(from, to).isPresent();
            }
        }
        return touching;
    }

    public static List<List<Vec3>> createDischarge(long seed, Vec3 direction, double length) {
        RandomSource random = RandomSource.create(seed);
        List<List<Vec3>> lines = new ArrayList<>();
        addDischargeLine(lines, random, Vec3.ZERO, direction.normalize(), length, 0);
        return lines;
    }

    private static void addDischargeLine(List<List<Vec3>> lines, RandomSource random, Vec3 start, Vec3 direction, double length, int depth) {
        Vec3 axisA = Math.abs(direction.y) > 0.99D ? new Vec3(1.0D, 0.0D, 0.0D) : direction.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 axisB = direction.cross(axisA).normalize();
        int segments = Math.max(2, Mth.ceil(length / 0.5D));
        double jitter = depth == 0 ? 0.3D : 0.22D;
        List<Vec3> line = new ArrayList<>();
        line.add(start);
        lines.add(line);
        for (int i = 1; i <= segments; i++) {
            double along = length * i / segments;
            Vec3 point = start.add(direction.scale(along));
            if (i < segments) {
                point = point.add(axisA.scale((random.nextDouble() - 0.5D) * jitter * 2.0D)).add(axisB.scale((random.nextDouble() - 0.5D) * jitter * 2.0D));
            }
            line.add(point);
            if (depth < 1 && i > 2 && i < segments - 2 && random.nextFloat() < 0.15F) {
                double angle = random.nextDouble() * Mth.TWO_PI;
                Vec3 side = axisA.scale(Math.cos(angle)).add(axisB.scale(Math.sin(angle)));
                double spread = 0.6D + random.nextDouble() * 0.5D;
                Vec3 branchDirection = direction.scale(Math.cos(spread)).add(side.scale(Math.sin(spread))).normalize();
                double branchLength = (length - along) * (0.45D + random.nextDouble() * 0.3D) + 1.0D;
                addDischargeLine(lines, random, point, branchDirection, branchLength, depth + 1);
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == TWITCH_EVENT) {
            this.twitchTicks = 20;
        } else if (id == TWITCH_2_EVENT) {
            this.twitch2Ticks = 20;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void setupAnimationStates() {
        boolean water = this.isInWater();
        int state = this.getAnimationState();
        this.idleAnimationState.animateWhen(!water && state == 0, this.tickCount);
        this.walkAnimationState.animateWhen(!water && state == 0, this.tickCount);
        this.swimAnimationState.animateWhen(water, this.tickCount);
        this.shootAnimationState.animateWhen(!water && state == SHOOT_ANIMATION, this.tickCount);
        this.shootSwimAnimationState.animateWhen(water && state == SHOOT_ANIMATION, this.tickCount);
        this.jumpAnimationState.animateWhen(state == JUMP_ANIMATION, this.tickCount);
        this.fallAnimationState.animateWhen(state == FALL_ANIMATION, this.tickCount);
        this.landAnimationState.animateWhen(state == LAND_ANIMATION, this.tickCount);
        this.twitchAnimationState.animateWhen(this.twitchTicks > 0, this.tickCount);
        this.twitch2AnimationState.animateWhen(this.twitch2Ticks > 0, this.tickCount);
    }

    @Override
    public void calculateEntityAnimation(boolean flying) {
        float length = (float) Mth.length(this.getX() - this.xo, this.isInWater() ? this.getY() - this.yo : 0.0F, this.getZ() - this.zo);
        float speed = Math.min(length * 6.0F, 1.0F);
        this.walkAnimation.update(speed, 0.4F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return OFSoundEvents.VOLT_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return OFSoundEvents.VOLT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return OFSoundEvents.VOLT_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(OFSoundEvents.VOLT_SQUISH.get(), 0.1F, 1.0F);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    public static boolean checkVoltSpawnRules(EntityType<Volt> entityType, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        boolean dry = level.getFluidState(pos).isEmpty();
        boolean storm = dry && level.getLevel().isThundering() && level.canSeeSky(pos) && checkMonsterSpawnRules(entityType, level, spawnType, pos, random);
        boolean underground = dry && (pos.getY() < 0 || MobSpawnType.isSpawner(spawnType)) && checkUndergroundMonsterSpawnRules(entityType, level, spawnType, pos, random);
        boolean ocean = !dry && level.getLevel().isThundering() && level.getBiome(pos).is(BiomeTags.IS_OCEAN) && level.getDifficulty() != Difficulty.PEACEFUL && random.nextInt(4) == 0;
        return storm || underground || ocean;
    }

    public static boolean isValidSpawnPosition(LevelReader level, BlockPos pos, @Nullable EntityType<?> entityType) {
        boolean oceanFloor = level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
        return oceanFloor || SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, pos, entityType);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    private static class VoltBodyRotationControl extends BodyRotationControl {

        private final Mob mob;

        public VoltBodyRotationControl(Mob mob) {
            super(mob);
            this.mob = mob;
        }

        @Override
        public void clientTick() {
            this.mob.yBodyRot = this.mob.getYRot();
            this.mob.yHeadRot = Mth.rotateIfNecessary(this.mob.yHeadRot, this.mob.yBodyRot, (float) this.mob.getMaxHeadYRot());
        }
    }

    private static class VoltLeapGoal extends Goal {

        private final Volt volt;

        public VoltLeapGoal(Volt volt) {
            this.volt = volt;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.volt.getTarget();
            return target != null && target.isAlive() && this.volt.leapCooldown <= 0 && this.volt.onGround() && !this.volt.isInWater() && this.volt.getAnimationState() == 0 && this.volt.distanceToSqr(target) < 30.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.volt.onGround() && !this.volt.isInWater();
        }

        @Override
        public void start() {
            LivingEntity target = this.volt.getTarget();
            if (target != null) {
                double angle = Mth.atan2(target.getZ() - this.volt.getZ(), target.getX() - this.volt.getX()) + (this.volt.getRandom().nextFloat() * 150.0F - 75.0F) * Mth.DEG_TO_RAD;
                Vec3 movement = this.volt.getDeltaMovement().add(Math.cos(angle) * 1.5D, 0.0D, Math.sin(angle) * 1.5D);
                this.volt.setDeltaMovement(movement.x, 0.9D, movement.z);
                this.volt.playSound(OFSoundEvents.VOLT_SQUISH.get(), 0.2F, 1.0F);
                this.volt.getNavigation().stop();
                this.volt.setAnimationState(JUMP_ANIMATION);
                this.volt.leapTicks = 10;
                this.volt.leapCooldown = 40 + this.volt.getRandom().nextInt(20);
            }
        }

        @Override
        public void tick() {
            LivingEntity target = this.volt.getTarget();
            if (target != null) {
                this.volt.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }
    }

    private static class VoltShootGoal extends Goal {

        private final Volt volt;
        private int cooldown;
        private int timer;

        public VoltShootGoal(Volt volt) {
            this.volt = volt;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.volt.getTarget();
            return target != null && target.isAlive() && !this.volt.isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.volt.setAggressive(true);
            this.cooldown = 20;
            this.timer = 0;
        }

        @Override
        public void stop() {
            this.volt.setAggressive(false);
            if (this.volt.getAnimationState() == SHOOT_ANIMATION) {
                this.volt.setAnimationState(0);
            }
            this.volt.getNavigation().stop();
            this.timer = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.volt.getTarget();
            if (target != null) {
                this.volt.lookAt(target, 30.0F, 30.0F);
                this.volt.getLookControl().setLookAt(target, 30.0F, 30.0F);
                if (this.timer > 0) {
                    this.tickShot(target);
                } else {
                    this.tickWait(target);
                }
            }
        }

        private void tickWait(LivingEntity target) {
            boolean sight = this.volt.getSensing().hasLineOfSight(target);
            if (this.volt.onGround() && this.cooldown > 0) {
                this.cooldown--;
            }
            if (!sight || target.isInWater()) {
                if (this.volt.tickCount % 10 == 0) {
                    this.volt.getNavigation().moveTo(target, 1.1D);
                }
            } else {
                this.volt.getNavigation().stop();
            }
            if (this.cooldown <= 0 && sight && this.volt.onGround() && this.volt.getAnimationState() == 0) {
                this.timer = 1;
                this.volt.setAnimationState(SHOOT_ANIMATION);
                this.volt.getNavigation().stop();
            }
        }

        private void tickShot(LivingEntity target) {
            this.timer++;
            this.volt.getNavigation().stop();
            if (this.timer == 10) {
                this.volt.playSound(OFSoundEvents.VOLT_SHOOT.get(), 3.0F, 1.0F / (this.volt.getRandom().nextFloat() * 0.4F + 0.8F));
            }
            if (this.timer == 12) {
                this.volt.shootCharge(target);
            }
            if (this.timer > 20) {
                this.timer = 0;
                this.cooldown = 24;
                this.volt.setAnimationState(0);
            }
        }
    }

    private static class VoltSwimAttackGoal extends Goal {

        private final Volt volt;
        private int direction;
        private int flipTicks;
        private int repathTicks;
        private int cooldown;
        private int timer;
        private Vec3 aimPos = Vec3.ZERO;

        public VoltSwimAttackGoal(Volt volt) {
            this.volt = volt;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.volt.getTarget();
            return target != null && target.isAlive() && this.volt.isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.direction = this.volt.getRandom().nextBoolean() ? 1 : -1;
            this.flipTicks = 60 + this.volt.getRandom().nextInt(80);
            this.repathTicks = 0;
            this.cooldown = 30 + this.volt.getRandom().nextInt(30);
            this.timer = 0;
        }

        @Override
        public void stop() {
            this.volt.getNavigation().stop();
            if (this.volt.getAnimationState() == SHOOT_ANIMATION) {
                this.volt.setAnimationState(0);
            }
            this.timer = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.volt.getTarget();
            if (target != null) {
                if (this.timer <= 3) {
                    this.volt.getLookControl().setLookAt(target, 30.0F, 30.0F);
                }
                if (this.timer > 0) {
                    this.tickShot(target);
                } else {
                    this.tickCircle(target);
                }
            }
        }

        private void tickCircle(LivingEntity target) {
            this.flipTicks--;
            if (this.flipTicks <= 0) {
                this.direction = -this.direction;
                this.flipTicks = 60 + this.volt.getRandom().nextInt(80);
            }
            this.repathTicks--;
            if (this.repathTicks <= 0) {
                this.repathTicks = 5;
                double angle = Mth.atan2(this.volt.getZ() - target.getZ(), this.volt.getX() - target.getX()) + this.direction * 35.0F * Mth.DEG_TO_RAD;
                double x = target.getX() + Math.cos(angle) * 4.0D;
                double z = target.getZ() + Math.sin(angle) * 4.0D;
                this.volt.getNavigation().moveTo(x, target.getY(0.5D), z, 1.2D);
            }
            if (this.cooldown > 0) {
                this.cooldown--;
            }
            if (this.cooldown <= 0 && this.volt.distanceToSqr(target) < 100.0D && this.volt.getSensing().hasLineOfSight(target)) {
                this.timer = 1;
                this.volt.setAnimationState(SHOOT_ANIMATION);
                this.volt.getNavigation().stop();
            }
        }

        private void tickShot(LivingEntity target) {
            this.timer++;
            this.volt.getNavigation().stop();
            this.volt.setDeltaMovement(this.volt.getDeltaMovement().scale(0.8D));
            if (this.timer <= 3) {
                this.volt.lookAt(target, 30.0F, 30.0F);
                this.aimPos = target.getBoundingBox().getCenter();
            } else {
                this.volt.getLookControl().setLookAt(this.aimPos);
            }
            if (this.timer == 10) {
                this.volt.playSound(OFSoundEvents.VOLT_SHOOT.get(), 3.0F, 1.0F / (this.volt.getRandom().nextFloat() * 0.4F + 0.8F));
            }
            if (this.timer == 12) {
                this.volt.shootDischarge(this.aimPos);
            }
            if (this.timer > 20) {
                this.timer = 0;
                this.cooldown = 50 + this.volt.getRandom().nextInt(30);
                this.volt.setAnimationState(0);
            }
        }
    }
}