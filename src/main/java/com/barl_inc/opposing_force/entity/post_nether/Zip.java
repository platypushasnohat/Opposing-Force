package com.barl_inc.opposing_force.entity.post_nether;

import com.barl_inc.opposing_force.registry.OFDamageTypes;
import com.barl_inc.opposing_force.registry.OFItems;
import com.barl_inc.opposing_force.registry.OFMobEffects;
import com.barl_inc.opposing_force.registry.OFParticleTypes;
import com.barl_inc.opposing_force.registry.OFSoundEvents;
import com.barl_inc.opposing_force.registry.datapack.tags.OFBlockTags;
import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.utils.OFLightning;
import com.platypushasnohat.sinew.client.animation.SmoothAnimationState;
import com.platypushasnohat.sinew.entity.ai.goal.AttackGoal;
import com.platypushasnohat.sinew.entity.base.AnimatedMonster;
import com.platypushasnohat.sinew.entity.utils.BodyChain;
import com.platypushasnohat.sinew.entity.utils.BodyChainMob;
import com.platypushasnohat.sinew.world.SinewWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Zip extends AnimatedMonster implements BodyChainMob {

    private static final EntityDataAccessor<Byte> CLIMB_FACE = SynchedEntityData.defineId(Zip.class, EntityDataSerializers.BYTE);

    public static final int TWEAKING_ANIMATION = 1;
    public static final int PULSING_ANIMATION = 2;
    public static final int TAIL_SWIPE_ONE_ANIMATION = 3;
    public static final int TAIL_SWIPE_TWO_ANIMATION = 4;
    public static final int LIGHTNING_BLAST_START_ANIMATION = 5;
    public static final int LIGHTNING_BLAST_ANIMATION = 6;
    public static final int LEAP_START_ANIMATION = 7;
    public static final int LEAP_END_ANIMATION = 8;

    private static final ResourceLocation BLAST_STUN = OpposingForce.location("zip_blast_stun");

    public final SmoothAnimationState idleSmoothAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState walkSmoothAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState tweakingAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState pulsingAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState tailSwipeOneAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState tailSwipeTwoAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState lightningBlastStartAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState lightningBlastAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState climbAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState climbIdleAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState leapStartAnimationState = new SmoothAnimationState(0.25F);
    public final SmoothAnimationState leapEndAnimationState = new SmoothAnimationState(0.25F);

    private final BodyChain bodyChain = new BodyChain(1.0F, 0.0F, 0.0F, 0.0F, new float[]{1.0F, 0.6F, 0.35F}, new float[]{0.0F, 0.0F, 0.0F});
    private ZipAttackGoal attackGoal;
    private int idleBlendCooldown;
    private int climbCooldown;
    private double climbVelocity;
    private float climbDown;
    private float climbPitch;
    private float climbPitchO;
    private float climbDownO;
    private boolean climbingDown;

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
        this.attackGoal = new ZipAttackGoal(this);
        this.goalSelector.addGoal(1, this.attackGoal);
        this.goalSelector.addGoal(2, new ZipClimbGoal(this));
        this.goalSelector.addGoal(2, new ZipIdleBlendGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CLIMB_FACE, (byte) -1);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new ZipBodyRotationControl(this);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putInt("IdleBlendCooldown", this.idleBlendCooldown);
        compoundTag.putInt("ClimbCooldown", this.climbCooldown);
        compoundTag.putByte("ClimbFace", this.entityData.get(CLIMB_FACE));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.idleBlendCooldown = compoundTag.getInt("IdleBlendCooldown");
        this.climbCooldown = compoundTag.getInt("ClimbCooldown");
        if (compoundTag.contains("ClimbFace")) {
            this.entityData.set(CLIMB_FACE, compoundTag.getByte("ClimbFace"));
        }
    }

    public boolean isClimbing() {
        return this.entityData.get(CLIMB_FACE) >= 0;
    }

    public Direction getClimbFace() {
        return Direction.from3DDataValue(Math.max(this.entityData.get(CLIMB_FACE), 2));
    }

    public void startClimbing(Direction face) {
        this.entityData.set(CLIMB_FACE, (byte) face.get3DDataValue());
        this.climbVelocity = 0.0D;
        this.setNoGravity(true);
        this.getNavigation().stop();
    }

    public void stopClimbing() {
        this.entityData.set(CLIMB_FACE, (byte) -1);
        this.climbVelocity = 0.0D;
        this.setNoGravity(false);
    }

    public float getClimbPitch(float partialTicks) {
        return Mth.lerp(partialTicks, this.climbPitchO, this.climbPitch);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (this.getAnimationState() == LEAP_END_ANIMATION && this.distanceToSqr(x, y, z) > 4.0D) {
            this.lerpSteps = 0;
            this.setPos(x, y, z);
            this.setYRot(yRot);
            this.setXRot(xRot);
            this.yBodyRot = yRot;
            this.yBodyRotO = yRot;
            this.yHeadRot = yRot;
            this.yHeadRotO = yRot;
            this.setOldPosAndRot();
        } else {
            super.lerpTo(x, y, z, yRot, xRot, steps);
        }
    }

    @Nullable
    public ClimbSpot findClimbSpot(int range) {
        ClimbSpot best = null;
        double bestDistance = Double.MAX_VALUE;
        BlockPos origin = this.blockPosition();
        Level level = this.level();
        for (BlockPos log : BlockPos.betweenClosed(origin.offset(-range, -2, -range), origin.offset(range, 2, range))) {
            if (level.getBlockState(log).is(OFBlockTags.ZIP_CLIMBABLE) && level.getBlockState(log.above()).is(OFBlockTags.ZIP_CLIMBABLE)) {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    BlockPos stand = log.relative(side);
                    double distance = stand.distToCenterSqr(this.position());
                    boolean open = level.getBlockState(stand).getCollisionShape(level, stand).isEmpty() && level.getBlockState(stand.above()).getCollisionShape(level, stand.above()).isEmpty();
                    boolean ground = level.getBlockState(stand.below()).isFaceSturdy(level, stand.below(), Direction.UP);
                    if (distance < bestDistance && open && ground) {
                        best = new ClimbSpot(log.immutable(), stand.immutable(), side.getOpposite());
                        bestDistance = distance;
                    }
                }
            }
        }
        return best;
    }

    public boolean approachClimbSpot(ClimbSpot spot, double speed) {
        boolean started = false;
        double flush = 0.49D - this.getBbWidth() * 0.5D;
        double wantedX = spot.stand().getX() + 0.5D + spot.face().getStepX() * flush;
        double wantedZ = spot.stand().getZ() + 0.5D + spot.face().getStepZ() * flush;
        double dx = wantedX - this.getX();
        double dz = wantedZ - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        AABB contact = this.getBoundingBox().expandTowards(spot.face().getStepX() * 0.1D, 0.0D, spot.face().getStepZ() * 0.1D);
        if (distance < 0.15D && this.touchesClimbable(contact)) {
            this.startClimbing(spot.face());
            started = true;
        } else if (distance < 2.0D && distance > 0.01D) {
            this.getNavigation().stop();
            double slide = Math.min(0.15D * speed, distance);
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(dx / distance * slide, motion.y, dz / distance * slide);
            this.getLookControl().setLookAt(wantedX + spot.face().getStepX(), this.getEyeY(), wantedZ + spot.face().getStepZ());
        } else if (this.getNavigation().isDone()) {
            this.getNavigation().moveTo(spot.stand().getX() + 0.5D, spot.stand().getY(), spot.stand().getZ() + 0.5D, speed);
        }
        return started;
    }

    public boolean canClimbHigher() {
        AABB contact = this.getClimbContactBox(0.0D);
        return this.touchesClimbable(new AABB(contact.minX, contact.maxY - 0.1D, contact.minZ, contact.maxX, contact.maxY + 0.3D, contact.maxZ));
    }

    public float getClimbDown(float partialTicks) {
        return Mth.lerp(partialTicks, this.climbDownO, this.climbDown);
    }

    public boolean touchesClimbable(AABB box) {
        boolean touching = false;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (!touching && this.level().getBlockState(pos).is(OFBlockTags.ZIP_CLIMBABLE) && box.intersects(new AABB(pos))) {
                touching = true;
            }
        }
        return touching;
    }

    public AABB getClimbContactBox(double yOffset) {
        Direction face = this.getClimbFace();
        return this.getBoundingBox().move(0.0D, yOffset, 0.0D).expandTowards(face.getStepX() * 0.5D, 0.0D, face.getStepZ() * 0.5D);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isClimbing() && this.isEffectiveAi()) {
            Direction face = this.getClimbFace();
            Vec3 motion = this.getDeltaMovement();
            this.move(MoverType.SELF, new Vec3(motion.x + face.getStepX() * 0.1D, this.climbVelocity, motion.z + face.getStepZ() * 0.1D));
            this.setDeltaMovement(motion.x * 0.6D, 0.0D, motion.z * 0.6D);
            this.fallDistance = 0.0F;
            if (!this.touchesClimbable(this.getClimbContactBox(0.0D)) || (this.climbVelocity < 0.0D && this.onGround())) {
                this.stopClimbing();
            }
            this.calculateEntityAnimation(false);
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && !this.isDeadOrDying()) {
            this.bodyChain.tick(this.yBodyRot, 0.0F, 0.0F);
            if (this.getY() < this.yo - 0.01D) {
                this.climbingDown = true;
            } else if (this.getY() > this.yo + 0.01D || !this.isClimbing()) {
                this.climbingDown = false;
            }
            this.climbPitchO = this.climbPitch;
            this.climbPitch = Mth.approach(this.climbPitch, this.isClimbing() ? 1.0F : 0.0F, 0.2F);
            this.climbDownO = this.climbDown;
            this.climbDown = Mth.approach(this.climbDown, this.climbingDown ? 1.0F : 0.0F, 0.15F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.idleBlendCooldown > 0) {
            this.idleBlendCooldown--;
        }
        if (this.climbCooldown > 0) {
            this.climbCooldown--;
        }
    }

    @Override
    public void die(DamageSource source) {
        if (this.isClimbing()) {
            this.stopClimbing();
        }
        if (this.attackGoal != null) {
            this.attackGoal.releaseStunned();
        }
        super.die(source);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.attackGoal != null) {
            this.attackGoal.releaseStunned();
        }
        super.remove(reason);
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
        boolean swiping = state == TAIL_SWIPE_ONE_ANIMATION || state == TAIL_SWIPE_TWO_ANIMATION;
        boolean leaping = state == LEAP_START_ANIMATION || state == LEAP_END_ANIMATION;
        boolean climbing = this.isClimbing() && state != LEAP_START_ANIMATION;
        boolean climbMoving = Math.abs(this.getY() - this.yo) > 0.01D;
        this.idleSmoothAnimationState.animateWhen(!swiping && !leaping && !this.isClimbing(), this.tickCount);
        this.walkSmoothAnimationState.animateWhen(!swiping && !leaping && !this.isClimbing(), this.tickCount);
        this.climbAnimationState.animateWhen(climbing && climbMoving, this.tickCount);
        this.climbIdleAnimationState.animateWhen(climbing && !climbMoving, this.tickCount);
        this.leapStartAnimationState.animateWhen(state == LEAP_START_ANIMATION, this.tickCount);
        this.leapEndAnimationState.animateWhen(state == LEAP_END_ANIMATION, this.tickCount);
        this.tweakingAnimationState.animateWhen(state == TWEAKING_ANIMATION, this.tickCount);
        this.pulsingAnimationState.animateWhen(state == PULSING_ANIMATION, this.tickCount);
        this.tailSwipeOneAnimationState.animateWhen(state == TAIL_SWIPE_ONE_ANIMATION, this.tickCount);
        this.tailSwipeTwoAnimationState.animateWhen(state == TAIL_SWIPE_TWO_ANIMATION, this.tickCount);
        this.lightningBlastStartAnimationState.animateWhen(state == LIGHTNING_BLAST_START_ANIMATION, this.tickCount);
        this.lightningBlastAnimationState.animateWhen(state == LIGHTNING_BLAST_ANIMATION, this.tickCount);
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
        private final Set<LivingEntity> stunned = new HashSet<>();
        private int attackCooldown;
        private int blastCooldown;
        private int outOfRangeTicks;
        private int leapCooldown;
        private int leapPhase;
        private double leapHeight;
        private Vec3 leapTarget = Vec3.ZERO;
        @Nullable
        private ClimbSpot leapSpot;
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
            this.blastCooldown = 0;
        }

        @Override
        public void stop() {
            super.stop();
            this.zip.setAnimationState(0);
            this.swipeHits.clear();
            this.releaseStunned();
            if (this.attackState == 3 && this.zip.isClimbing()) {
                this.zip.stopClimbing();
            }
            this.attackState = 0;
        }

        @Override
        public boolean canUse() {
            return super.canUse() && !this.zip.isClimbing();
        }

        @Override
        public boolean canContinueToUse() {
            return (super.canContinueToUse() && !this.zip.isClimbing()) || this.attackState != 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.zip.getTarget();
            if (this.attackState == 1) {
                this.zip.getNavigation().stop();
                this.tickTailSwipe();
            } else if (this.attackState == 2) {
                this.zip.getNavigation().stop();
                this.tickLightningBlast(target);
            } else if (this.attackState == 3) {
                this.tickLeap(target);
            } else if (target != null) {
                this.lookAtTarget(target, 30.0F, 30.0F);
                this.zip.getNavigation().moveTo(target, 1.2D);
                if (this.attackCooldown > 0) {
                    this.attackCooldown--;
                }
                if (this.blastCooldown > 0) {
                    this.blastCooldown--;
                }
                if (this.leapCooldown > 0) {
                    this.leapCooldown--;
                }
                boolean canLeap = false;
                if (this.leapCooldown <= 0 && this.zip.tickCount % 20 == 0 && this.zip.distanceToSqr(target) <= 400.0D) {
                    this.leapSpot = this.zip.findClimbSpot(12);
                    canLeap = this.leapSpot != null;
                }
                boolean canSwipe = this.attackCooldown <= 0 && this.zip.distanceToSqr(target) <= 6.25D && this.isWithinYRange(target, 2);
                boolean canBlast = this.blastCooldown <= 0 && this.isInBlastRange(target);
                if (canLeap) {
                    this.attackState = 3;
                    this.leapPhase = 0;
                    this.timer = 0;
                } else if (canBlast && (!canSwipe || this.zip.getRandom().nextBoolean())) {
                    this.attackState = 2;
                    this.timer = 0;
                } else if (canSwipe) {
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

        private void tickLightningBlast(@Nullable LivingEntity target) {
            this.timer++;
            if (this.timer == 1) {
                this.zip.setAnimationState(LIGHTNING_BLAST_START_ANIMATION);
                this.swipeYaw = target != null ? this.getYawTo(target) : this.zip.yBodyRot;
                this.outOfRangeTicks = 0;
            }
            if (target != null) {
                this.swipeYaw = Mth.approachDegrees(this.swipeYaw, this.getYawTo(target), 6.0F);
            }
            this.zip.setYRot(this.swipeYaw);
            this.zip.yBodyRot = this.swipeYaw;
            this.zip.yHeadRot = this.swipeYaw;
            if (this.timer == 21) {
                this.zip.setAnimationState(LIGHTNING_BLAST_ANIMATION);
            }
            boolean targetInRange = target != null && target.isAlive() && this.isInBlastRange(target);
            this.outOfRangeTicks = targetInRange ? 0 : this.outOfRangeTicks + 1;
            if (this.timer > 20) {
                this.tickBlastHits((this.timer - 21) % 10 == 0);
            }
            if (this.timer >= 80 || (this.timer > 20 && this.outOfRangeTicks > 5)) {
                this.zip.setAnimationState(0);
                this.timer = 0;
                this.attackState = 0;
                this.attackCooldown = 20 + this.zip.getRandom().nextInt(10);
                this.blastCooldown = 160 + this.zip.getRandom().nextInt(80);
                this.releaseStunned();
            }
        }

        private void tickLeap(@Nullable LivingEntity target) {
            this.timer++;
            if (this.leapPhase == 0) {
                if (this.leapSpot != null && this.zip.approachClimbSpot(this.leapSpot, 1.4D)) {
                    this.leapPhase = 1;
                    this.timer = 0;
                    this.leapHeight = this.leapSpot.log().getY() + 3 + this.zip.getRandom().nextInt(3);
                } else if (this.timer > 100 || this.leapSpot == null) {
                    this.endLeap();
                }
            } else if (this.leapPhase == 1) {
                this.zip.climbVelocity = 0.3D;
                if (!this.zip.isClimbing()) {
                    this.endLeap();
                } else if (this.zip.getY() >= this.leapHeight || !this.zip.canClimbHigher() || this.zip.verticalCollision) {
                    this.zip.climbVelocity = 0.0D;
                    this.leapPhase = 4;
                    this.timer = 0;
                }
            } else if (this.leapPhase == 4) {
                this.zip.climbVelocity = 0.0D;
                if (!this.zip.isClimbing() || target == null || this.timer > 40) {
                    this.endLeap();
                } else if (this.canLeapTo(target.position())) {
                    this.zip.setAnimationState(LEAP_START_ANIMATION);
                    this.leapTarget = target.position();
                    this.leapPhase = 2;
                    this.timer = 0;
                }
            } else if (this.leapPhase == 2) {
                this.zip.climbVelocity = 0.0D;
                if (!this.zip.isClimbing()) {
                    this.endLeap();
                } else if (this.timer >= 10 && !this.canLeapTo(this.leapTarget)) {
                    this.endLeap();
                } else if (this.timer >= 10) {
                    this.leapTeleport();
                    this.leapPhase = 3;
                    this.timer = 0;
                }
            } else if (this.timer >= 10) {
                this.endLeap();
            }
        }

        private boolean canLeapTo(Vec3 to) {
            Vec3 from = this.zip.position().add(0.0D, this.zip.getBbHeight() * 0.5D, 0.0D);
            Vec3 end = to.add(0.0D, 0.5D, 0.0D);
            return this.zip.level().clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.zip)).getType() == HitResult.Type.MISS;
        }

        private void leapTeleport() {
            ServerLevel level = (ServerLevel) this.zip.level();
            Vec3 from = this.zip.position();
            Vec3 to = this.leapTarget;
            float yaw = (float) (Mth.atan2(to.z - from.z, to.x - from.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.zip.stopClimbing();
            this.zip.setAnimationState(LEAP_END_ANIMATION);
            this.zip.teleportTo(to.x, to.y, to.z);
            this.zip.setYRot(yaw);
            this.zip.yBodyRot = yaw;
            this.zip.yHeadRot = yaw;
            this.zip.setDeltaMovement(Vec3.ZERO);
            Vec3 reach = to.subtract(from);
            for (int i = 0; i < 3; i++) {
                double offset = (i - 1) * 0.15D;
                OFLightning.sendParticles(level, OFParticleTypes.ELECTRIC_BOLT.get(), from.x, from.y + 0.5D + offset, from.z, 0, reach.x, reach.y, reach.z, 1.0D);
            }
            OFLightning.burst(level, to.x, to.y, to.z, 6, 1.0D, 8, 1.5F);
            float damage = (float) this.zip.getAttributeValue(Attributes.ATTACK_DAMAGE);
            this.swipeHits.clear();
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.zip.getBoundingBox().inflate(1.5D, 1.0D, 1.5D), this::canSwipeHit)) {
                if (living.hurt(this.zip.damageSources().mobAttack(this.zip), damage)) {
                    living.knockback(0.8D, this.zip.getX() - living.getX(), this.zip.getZ() - living.getZ());
                    living.hurtMarked = true;
                    this.zip.setLastHurtMob(living);
                }
            }
        }

        private void endLeap() {
            if (this.zip.isClimbing()) {
                this.zip.stopClimbing();
            }
            this.zip.setAnimationState(0);
            this.attackState = 0;
            this.timer = 0;
            this.leapSpot = null;
            this.attackCooldown = 20;
            this.leapCooldown = 140 + this.zip.getRandom().nextInt(61);
        }

        private float getYawTo(LivingEntity living) {
            return (float) (Mth.atan2(living.getZ() - this.zip.getZ(), living.getX() - this.zip.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        }

        private boolean isInBlastRange(LivingEntity living) {
            Vec3 forward = Vec3.directionFromRotation(0.0F, this.attackState == 2 ? this.swipeYaw : this.getYawTo(living));
            Vec3 offset = new Vec3(living.getX() - this.zip.getX(), 0.0D, living.getZ() - this.zip.getZ());
            double reach = 7.0D + living.getBbWidth() * 0.5D;
            boolean facing = offset.lengthSqr() < 0.25D || offset.normalize().dot(forward) >= 0.7071D;
            return offset.lengthSqr() <= reach * reach && facing && Math.abs(living.getY() - this.zip.getY()) <= 4.0D && this.zip.hasLineOfSight(living);
        }

        private void tickBlastHits(boolean damageTick) {
            ServerLevel level = (ServerLevel) this.zip.level();
            Vec3 forward = Vec3.directionFromRotation(0.0F, this.swipeYaw);
            Vec3 side = new Vec3(-forward.z, 0.0D, forward.x);
            Vec3 hands = this.zip.position().add(forward.scale(0.35D)).add(0.0D, 0.45D, 0.0D);
            List<LivingEntity> hit = this.zip.level().getEntitiesOfClass(LivingEntity.class, this.zip.getBoundingBox().inflate(7.5D, 4.0D, 7.5D), this::canBlastHit);
            Set<LivingEntity> stillStunned = new HashSet<>();
            for (LivingEntity living : hit) {
                for (int i = 0; i < 2; i++) {
                    Vec3 hand = hands.add(side.scale(i == 0 ? 0.2D : -0.2D));
                    Vec3 point = new Vec3(living.getX() + (this.zip.getRandom().nextDouble() - 0.5D) * living.getBbWidth(), living.getY() + this.zip.getRandom().nextDouble() * living.getBbHeight(), living.getZ() + (this.zip.getRandom().nextDouble() - 0.5D) * living.getBbWidth());
                    Vec3 reach = point.subtract(hand);
                    OFLightning.sendParticles(level, OFParticleTypes.ELECTRIC_BOLT.get(), hand.x, hand.y, hand.z, 0, reach.x, reach.y, reach.z, 1.0D);
                }
                if (damageTick && living.hurt(OFDamageTypes.causeElectricDamage(level.registryAccess(), this.zip, this.zip), 1.2F)) {
                    living.addEffect(new MobEffectInstance(OFMobEffects.ELECTRIFIED, 200, 0), this.zip);
                }
                if (living.hasEffect(OFMobEffects.ELECTRIFIED)) {
                    stillStunned.add(living);
                    this.stun(living);
                }
            }
            for (LivingEntity living : this.stunned) {
                if (!stillStunned.contains(living)) {
                    this.unstun(living);
                }
            }
            this.stunned.clear();
            this.stunned.addAll(stillStunned);
            if (damageTick) {
                level.playSound(null, hands.x, hands.y, hands.z, OFSoundEvents.ELECTRIC_CHARGE_DISSIPATE.get(), SoundSource.HOSTILE, 0.6F, 1.4F + this.zip.getRandom().nextFloat() * 0.3F);
            }
        }

        private boolean canBlastHit(LivingEntity living) {
            return living != this.zip && living.isAlive() && !living.isSpectator() && !(living instanceof Zip) && !this.zip.isAlliedTo(living) && !(living instanceof Player player && player.isCreative()) && this.isInBlastRange(living);
        }

        private void stun(LivingEntity living) {
            AttributeInstance speed = living.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && !speed.hasModifier(BLAST_STUN)) {
                speed.addTransientModifier(new AttributeModifier(BLAST_STUN, -0.8D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            AttributeInstance jump = living.getAttribute(Attributes.JUMP_STRENGTH);
            if (jump != null && !jump.hasModifier(BLAST_STUN)) {
                jump.addTransientModifier(new AttributeModifier(BLAST_STUN, -0.6D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        private void unstun(LivingEntity living) {
            AttributeInstance speed = living.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.removeModifier(BLAST_STUN);
            }
            AttributeInstance jump = living.getAttribute(Attributes.JUMP_STRENGTH);
            if (jump != null) {
                jump.removeModifier(BLAST_STUN);
            }
        }

        public void releaseStunned() {
            for (LivingEntity living : this.stunned) {
                this.unstun(living);
            }
            this.stunned.clear();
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

    public record ClimbSpot(BlockPos log, BlockPos stand, Direction face) {
    }

    private static class ZipBodyRotationControl extends BodyRotationControl {

        private final Zip zip;

        public ZipBodyRotationControl(Zip zip) {
            super(zip);
            this.zip = zip;
        }

        @Override
        public void clientTick() {
            if (this.zip.isClimbing()) {
                float yaw = Mth.approachDegrees(this.zip.yBodyRot, this.zip.getClimbFace().toYRot(), 15.0F);
                this.zip.yBodyRot = yaw;
                this.zip.setYRot(yaw);
                this.zip.yHeadRot = Mth.clamp(Mth.wrapDegrees(this.zip.yHeadRot - yaw), -75.0F, 75.0F) + yaw;
            } else {
                super.clientTick();
            }
        }
    }

    private static class ZipClimbGoal extends Goal {

        private final Zip zip;
        private ClimbSpot spot = new ClimbSpot(BlockPos.ZERO, BlockPos.ZERO, Direction.NORTH);
        private int phase;
        private int timer;
        private int perchTicks;
        private double targetY;

        public ZipClimbGoal(Zip zip) {
            this.zip = zip;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            boolean found = this.zip.isClimbing();
            if (!found && this.zip.climbCooldown <= 0 && this.zip.getTarget() == null && this.zip.onGround() && this.zip.getAnimationState() == 0 && this.zip.getRandom().nextInt(reducedTickDelay(60)) == 0) {
                ClimbSpot foundSpot = this.zip.findClimbSpot(8);
                if (foundSpot != null) {
                    this.spot = foundSpot;
                    found = true;
                }
            }
            return found;
        }

        @Override
        public boolean canContinueToUse() {
            return this.phase == 0 ? this.timer < 100 && this.zip.getTarget() == null : this.zip.isClimbing();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.timer = 0;
            if (this.zip.isClimbing()) {
                this.phase = 2;
                this.perchTicks = 100 + this.zip.getRandom().nextInt(200);
            } else {
                this.phase = 0;
                this.zip.getNavigation().moveTo(this.spot.stand().getX() + 0.5D, this.spot.stand().getY(), this.spot.stand().getZ() + 0.5D, 1.0D);
            }
        }

        @Override
        public void stop() {
            if (this.zip.isClimbing()) {
                this.zip.stopClimbing();
            }
            this.zip.climbCooldown = 400 + this.zip.getRandom().nextInt(400);
        }

        @Override
        public void tick() {
            this.timer++;
            if (this.phase == 0) {
                this.tickApproach();
            } else if (this.phase == 1) {
                boolean canGoHigher = this.zip.canClimbHigher();
                this.zip.climbVelocity = 0.18D;
                if (this.zip.getTarget() != null) {
                    this.phase = 3;
                } else if (this.zip.getY() >= this.targetY || !canGoHigher || this.zip.verticalCollision) {
                    this.phase = 2;
                    this.timer = 0;
                    this.perchTicks = 100 + this.zip.getRandom().nextInt(200);
                }
            } else if (this.phase == 2) {
                this.zip.climbVelocity = 0.0D;
                if (this.timer >= this.perchTicks || this.zip.getTarget() != null) {
                    this.phase = 3;
                }
            } else {
                this.zip.climbVelocity = -0.18D;
            }
        }

        private void tickApproach() {
            if (this.zip.approachClimbSpot(this.spot, 1.0D)) {
                this.phase = 1;
                this.timer = 0;
                this.targetY = this.spot.log().getY() + 2 + this.zip.getRandom().nextInt(5);
            }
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
            return !this.zip.isClimbing() && this.zip.getAnimationState() == 0 && this.zip.idleBlendCooldown <= 0 && this.zip.getTarget() == null && this.zip.getNavigation().isDone() && this.zip.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D && this.zip.getRandom().nextInt(reducedTickDelay(100)) == 0;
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