package com.barl_inc.opposing_force.registry;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.client.particle.ShockerBoltParticleOptions;
import com.barl_inc.opposing_force.client.particle.VoltDischargeParticleOptions;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class OFParticleTypes {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPE = DeferredRegister.create(Registries.PARTICLE_TYPE, OpposingForce.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LASER_DUST = PARTICLE_TYPE.register("laser_dust", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LASER_IMPACT = PARTICLE_TYPE.register("laser_impact", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LASER_SWEEP = PARTICLE_TYPE.register("laser_sweep", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ACID = PARTICLE_TYPE.register("acid", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FIRE_BREATH = PARTICLE_TYPE.register("fire_breath", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SPORE_CLOUD = PARTICLE_TYPE.register("spore_cloud", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BULLET_TRAIL = PARTICLE_TYPE.register("bullet_trail", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BULLET_IMPACT = PARTICLE_TYPE.register("bullet_impact", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HERO_SWEEP = PARTICLE_TYPE.register("hero_sweep", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SPECTRAL_SWEEP = PARTICLE_TYPE.register("spectral_sweep", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SMALL_SOUL_FIRE_FLAME = PARTICLE_TYPE.register("small_soul_fire_flame", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHOCKWAVE = PARTICLE_TYPE.register("shockwave", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SMALL_SHOCKWAVE = PARTICLE_TYPE.register("small_shockwave", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BRICK_SPORE_CLOUD = PARTICLE_TYPE.register("brick_spore_cloud", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GUN_FLASH = PARTICLE_TYPE.register("gun_flash", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LASER_FLASH = PARTICLE_TYPE.register("laser_flash", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BULLET_SMOKE = PARTICLE_TYPE.register("bullet_smoke", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MANIA_SPARKLE = PARTICLE_TYPE.register("mania_sparkle", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ELECTRIC_ARC = PARTICLE_TYPE.register("electric_arc", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ELECTRIC_BOLT = PARTICLE_TYPE.register("electric_bolt", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ELITE_MANIA_SPARKLE = PARTICLE_TYPE.register("elite_mania_sparkle", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HERO_SPARKLE = PARTICLE_TYPE.register("hero_sparkle", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> KIRIN_STEP = PARTICLE_TYPE.register("kirin_step", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> KIRIN_SMOKE = PARTICLE_TYPE.register("kirin_smoke", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> KIRIN_RING = PARTICLE_TYPE.register("kirin_ring", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LIGHTNING_CALL = PARTICLE_TYPE.register("lightning_call", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, ParticleType<ShockerBoltParticleOptions>> SHOCKER_BOLT = PARTICLE_TYPE.register("shocker_bolt", () -> new ParticleType<>(true) {
        @Override
        public MapCodec<ShockerBoltParticleOptions> codec() {
            return ShockerBoltParticleOptions.CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ShockerBoltParticleOptions> streamCodec() {
            return ShockerBoltParticleOptions.STREAM_CODEC;
        }
    });
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PINK_ELECTRIC_ARC = PARTICLE_TYPE.register("pink_electric_arc", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, ParticleType<VoltDischargeParticleOptions>> VOLT_DISCHARGE = PARTICLE_TYPE.register("volt_discharge", () -> new ParticleType<>(true) {
        @Override
        public MapCodec<VoltDischargeParticleOptions> codec() {
            return VoltDischargeParticleOptions.CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, VoltDischargeParticleOptions> streamCodec() {
            return VoltDischargeParticleOptions.STREAM_CODEC;
        }
    });
}
