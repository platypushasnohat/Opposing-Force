package com.barl_inc.opposing_force.entity.projectile;

import com.barl_inc.opposing_force.registry.OFDamageTypes;
import com.barl_inc.opposing_force.registry.OFEntities;
import com.barl_inc.opposing_force.registry.OFMobEffects;
import com.barl_inc.opposing_force.registry.OFParticleTypes;
import com.barl_inc.opposing_force.registry.OFSoundEvents;
import com.barl_inc.opposing_force.utils.OFLightning;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class TeslaBolt extends ThrowableProjectile {

    private static final EntityDataAccessor<Float> POWER = SynchedEntityData.defineId(TeslaBolt.class, EntityDataSerializers.FLOAT);

    private double traveled;

    public TeslaBolt(EntityType<? extends TeslaBolt> entityType, Level level) {
        super(entityType, level);
    }

    public TeslaBolt(Level level, LivingEntity shooter, float power) {
        super(OFEntities.TESLA_BOLT.get(), shooter, level);
        this.setPower(power);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(POWER, 1.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("Power", this.getPower());
        compoundTag.putDouble("Traveled", this.traveled);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.setPower(compoundTag.getFloat("Power"));
        this.traveled = compoundTag.getDouble("Traveled");
    }

    public float getPower() {
        return this.entityData.get(POWER);
    }

    public void setPower(float power) {
        this.entityData.set(POWER, power);
    }

    public double getRange() {
        float power = this.getPower();
        return 2.0D + 38.0D * power * power * power * power;
    }

    private float getFalloff() {
        return 1.0F - 0.25F * (float) Math.min(this.traveled / 40.0D, 1.0D);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0D;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isRemoved()) {
            this.traveled += this.position().distanceTo(new Vec3(this.xo, this.yo, this.zo));
            this.setDeltaMovement(this.getDeltaMovement().scale(1.0F / 0.99F));
            if (!this.level().isClientSide && (this.traveled >= this.getRange() || this.tickCount >= 100 || this.isInWater())) {
                this.burst(this.position(), null);
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide && !this.isRemoved()) {
            LivingEntity struck = null;
            if (result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
                struck = living;
                Entity owner = this.getOwner();
                living.hurt(this.damageSources().mobProjectile(this, owner instanceof LivingEntity shooter ? shooter : null), 12.0F * this.getPower() * this.getFalloff());
            }
            this.burst(result.getLocation(), struck);
        }
    }

    private void burst(Vec3 center, @Nullable LivingEntity struck) {
        ServerLevel level = (ServerLevel) this.level();
        Entity owner = this.getOwner();
        float damage = 6.0F * this.getPower() * this.getFalloff();
        level.playSound(null, center.x, center.y, center.z, OFSoundEvents.ELECTRIC_CHARGE_DISSIPATE.get(), SoundSource.NEUTRAL, 2.0F, 1.0F + this.random.nextFloat() * 0.3F);
        for (int i = 0; i < 10 + Mth.ceil(6.0F * this.getPower()); i++) {
            Vec3 spark = new Vec3(this.random.nextDouble() - 0.5D, this.random.nextDouble() - 0.5D, this.random.nextDouble() - 0.5D).normalize().scale(1.0D + this.random.nextDouble() * 1.8D * this.getPower());
            OFLightning.sendParticles(level, OFParticleTypes.ELECTRIC_BOLT.get(), center.x, center.y, center.z, 0, spark.x, spark.y, spark.z, 1.0D);
        }
        if (struck != null) {
            this.shock(struck, damage, owner);
        }
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().move(center.subtract(this.position())).inflate(6.0D), living -> living != struck && this.canChainTo(living, owner) && living.getBoundingBox().getCenter().distanceToSqr(center) <= 36.0D)) {
            Vec3 reach = living.getBoundingBox().getCenter().subtract(center);
            OFLightning.sendParticles(level, OFParticleTypes.ELECTRIC_BOLT.get(), center.x, center.y, center.z, 0, reach.x, reach.y, reach.z, 1.0D);
            this.shock(living, damage * 0.5F, owner);
        }
        this.discard();
    }

    private boolean canChainTo(LivingEntity living, @Nullable Entity owner) {
        return living.isAlive() && !living.isSpectator() && living != owner && !(owner != null && living.isAlliedTo(owner)) && !(living instanceof Player player && player.isCreative());
    }

    private void shock(LivingEntity living, float damage, @Nullable Entity owner) {
        living.hurt(OFDamageTypes.causeElectricDamage(this.level().registryAccess(), this, owner), damage);
        living.addEffect(new MobEffectInstance(OFMobEffects.ELECTRIFIED, 200, 0), owner);
    }
}