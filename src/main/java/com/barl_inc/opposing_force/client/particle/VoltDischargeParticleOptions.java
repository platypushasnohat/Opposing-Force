package com.barl_inc.opposing_force.client.particle;

import com.barl_inc.opposing_force.registry.OFParticleTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record VoltDischargeParticleOptions(long seed, float dirX, float dirY, float dirZ, float length) implements ParticleOptions {

    public static final MapCodec<VoltDischargeParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.LONG.fieldOf("seed").forGetter(VoltDischargeParticleOptions::seed),
            Codec.FLOAT.fieldOf("dir_x").forGetter(VoltDischargeParticleOptions::dirX),
            Codec.FLOAT.fieldOf("dir_y").forGetter(VoltDischargeParticleOptions::dirY),
            Codec.FLOAT.fieldOf("dir_z").forGetter(VoltDischargeParticleOptions::dirZ),
            Codec.FLOAT.fieldOf("length").forGetter(VoltDischargeParticleOptions::length)
    ).apply(instance, VoltDischargeParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, VoltDischargeParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, VoltDischargeParticleOptions::seed,
            ByteBufCodecs.FLOAT, VoltDischargeParticleOptions::dirX,
            ByteBufCodecs.FLOAT, VoltDischargeParticleOptions::dirY,
            ByteBufCodecs.FLOAT, VoltDischargeParticleOptions::dirZ,
            ByteBufCodecs.FLOAT, VoltDischargeParticleOptions::length,
            VoltDischargeParticleOptions::new
    );

    @Override
    public ParticleType<?> getType() {
        return OFParticleTypes.VOLT_DISCHARGE.get();
    }
}
