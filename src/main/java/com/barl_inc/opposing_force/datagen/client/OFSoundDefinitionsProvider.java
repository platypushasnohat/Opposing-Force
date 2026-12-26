package com.barl_inc.opposing_force.datagen.client;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.registry.OFSoundEvents;
import com.platypushasnohat.sinew.datagen.client.SinewSoundDefinitionsProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class OFSoundDefinitionsProvider extends SinewSoundDefinitionsProvider {

    public OFSoundDefinitionsProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, OpposingForce.MOD_ID, helper);
    }

    @Override
    public void registerSounds() {
        this.registerSound(OFSoundEvents.DICER_HURT,
                sound(OpposingForce.location("mob/dicer/hurt1")),
                sound(OpposingForce.location("mob/dicer/hurt2"))
        );
        this.registerSound(OFSoundEvents.DICER_DEATH,
                sound(OpposingForce.location("mob/dicer/death"))
        );
        this.registerSound(OFSoundEvents.DICER_IDLE,
                sound(OpposingForce.location("mob/dicer/idle1")),
                sound(OpposingForce.location("mob/dicer/idle2"))
        );
        this.registerSound(OFSoundEvents.DICER_STEP,
                sound(OpposingForce.location("mob/dicer/step1")),
                sound(OpposingForce.location("mob/dicer/step2"))
        );
        this.registerSound(OFSoundEvents.DICER_ATTACK,
                sound(OpposingForce.location("mob/dicer/attack"))
        );
        this.registerSound(OFSoundEvents.DICER_DASH_WARN,
                sound(OpposingForce.location("mob/dicer/dash_warn"))
        );
        this.registerSound(OFSoundEvents.DICER_DASH,
                sound(OpposingForce.location("mob/dicer/dash"))
        );
        this.registerSound(OFSoundEvents.DICER_LASER,
                sound(OpposingForce.location("mob/dicer/laser"))
        );
        this.registerSound(OFSoundEvents.DICER_LASER_START,
                sound(OpposingForce.location("mob/dicer/laser_start"))
        );
        this.registerSound(OFSoundEvents.DICER_LASER_END,
                sound(OpposingForce.location("mob/dicer/laser_end"))
        );

        this.registerSound(OFSoundEvents.GHOST_AMBIENT,
                sound(ResourceLocation.withDefaultNamespace("mob/vex/idle1")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("mob/vex/idle2")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("mob/vex/idle3")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("mob/vex/idle4")).attenuationDistance(10)
        );
        this.registerSound(OFSoundEvents.GHOST_HURT,
                sound(ResourceLocation.withDefaultNamespace("mob/vex/hurt1")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("mob/vex/hurt2")).attenuationDistance(10)
        );
        this.registerSound(OFSoundEvents.GHOST_DEATH,
                sound(ResourceLocation.withDefaultNamespace("mob/vex/death1")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("mob/vex/death2")).attenuationDistance(10)
        );
        this.registerSound(OFSoundEvents.GHOST_SWING,
                sound(ResourceLocation.withDefaultNamespace("entity/player/attack/sweep1")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("entity/player/attack/sweep2")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("entity/player/attack/sweep3")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("entity/player/attack/sweep4")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("entity/player/attack/sweep5")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("entity/player/attack/sweep6")).attenuationDistance(10),
                sound(ResourceLocation.withDefaultNamespace("entity/player/attack/sweep7")).attenuationDistance(10)
        );

        this.registerSound(OFSoundEvents.GNAT_BUZZING,
                sound(OpposingForce.location("mob/gnat/buzz"))
        );

        this.registerSound(OFSoundEvents.FURBALL_DEATH,
                sound(OpposingForce.location("mob/furball/death"))
        );
        this.registerSound(OFSoundEvents.FURBALL_HURT,
                sound(OpposingForce.location("mob/furball/hurt1")),
                sound(OpposingForce.location("mob/furball/hurt2"))
        );
        this.registerSound(OFSoundEvents.FURBALL_IDLE,
                sound(OpposingForce.location("mob/furball/idle1")),
                sound(OpposingForce.location("mob/furball/idle2")),
                sound(OpposingForce.location("mob/furball/idle3")),
                sound(OpposingForce.location("mob/furball/idle4")),
                sound(OpposingForce.location("mob/furball/idle5"))
        );
        this.registerSound(OFSoundEvents.FURBALL_ATTACK,
                sound(OpposingForce.location("mob/furball/attack"))
        );

        this.registerSound(OFSoundEvents.TERROR_DEATH,
                sound(OpposingForce.location("mob/terror/death"))
        );
        this.registerSound(OFSoundEvents.TERROR_HURT,
                sound(OpposingForce.location("mob/terror/hurt"))
        );
        this.registerSound(OFSoundEvents.TERROR_IDLE,
                sound(OpposingForce.location("mob/terror/idle1")),
                sound(OpposingForce.location("mob/terror/idle2"))
        );
        this.registerSound(OFSoundEvents.TERROR_SAW_START,
                sound(OpposingForce.location("mob/terror/saw_start"))
        );
        this.registerSound(OFSoundEvents.TERROR_SAW_LOOP,
                sound(OpposingForce.location("mob/terror/saw_loop"))
        );
        this.registerSound(OFSoundEvents.TERROR_SAW_END,
                sound(OpposingForce.location("mob/terror/saw_end"))
        );

        this.registerSound(OFSoundEvents.MUSHY_HURT,
                sound(OpposingForce.location("mob/mushy/hurt"))
        );
        this.registerSound(OFSoundEvents.MUSHY_DEATH,
                sound(OpposingForce.location("mob/mushy/hurt")).pitch(0.8F)
        );
        this.registerSound(OFSoundEvents.MUSHY_IDLE,
                sound(OpposingForce.location("mob/mushy/idle1")),
                sound(OpposingForce.location("mob/mushy/idle2"))
        );

        this.registerSound(OFSoundEvents.BRICK_HURT,
                sound(OpposingForce.location("mob/brick/hurt"))
        );
        this.registerSound(OFSoundEvents.BRICK_DEATH,
                sound(OpposingForce.location("mob/mushy/hurt")).pitch(0.6F)
        );
        this.registerSound(OFSoundEvents.BRICK_IDLE,
                sound(OpposingForce.location("mob/mushy/idle1")).pitch(0.8F),
                sound(OpposingForce.location("mob/mushy/idle2")).pitch(0.8F)
        );

        this.registerSound(OFSoundEvents.LASER_BOLT_IMPACT,
                sound(OpposingForce.location("entity/laser_bolt/impact"))
        );

        this.registerSound(OFSoundEvents.BLASTER_SHOOT,
                sound(OpposingForce.location("item/blaster/shoot"))
        );

        this.registerSound(OFSoundEvents.LASER_BLADE_SWING,
                sound(OpposingForce.location("item/laser_blade/swing1")),
                sound(OpposingForce.location("item/laser_blade/swing2")),
                sound(OpposingForce.location("item/laser_blade/swing3")),
                sound(OpposingForce.location("item/laser_blade/swing4"))
        );
        this.registerSound(OFSoundEvents.LASER_BLADE_IMPACT,
                sound(OpposingForce.location("item/laser_blade/impact1")),
                sound(OpposingForce.location("item/laser_blade/impact2")),
                sound(OpposingForce.location("item/laser_blade/impact3"))
        );
        this.registerSound(OFSoundEvents.LASER_BLADE_SPIN,
                sound(OpposingForce.location("item/laser_blade/spin"))
        );
        this.registerSound(OFSoundEvents.LASER_BLADE_CATCH,
                sound(OpposingForce.location("item/laser_blade/catch1")),
                sound(OpposingForce.location("item/laser_blade/catch2")),
                sound(OpposingForce.location("item/laser_blade/catch3"))
        );

        this.registerSound(OFSoundEvents.ACID_CHARGE_EXPLODE,
                sound(OpposingForce.location("entity/acid_charge/explode"))
        );
        this.registerSound(OFSoundEvents.ACID_BURNING,
                sound(OpposingForce.location("entity/acid_charge/burn1")),
                sound(OpposingForce.location("entity/acid_charge/burn2"))
        );

        this.registerSound(OFSoundEvents.ELECTRIC_CHARGE,
                sound(OpposingForce.location("entity/electric_charge/loop1")).attenuationDistance(20)
        );
        this.registerSound(OFSoundEvents.ELECTRIC_CHARGE_DISSIPATE,
                sound(OpposingForce.location("entity/electric_charge/dissipate1"))
        );
        this.registerSound(OFSoundEvents.ELECTRIC_CHARGE_ZAP,
                sound(OpposingForce.location("entity/electric_charge/zap1"))
        );

        this.registerSound(OFSoundEvents.SLAYSER_DISC,
                sound(OpposingForce.location("record/slayser")).stream()
        );

        this.registerSound(OFSoundEvents.ZOMBIE_REINFORCEMENT,
                sound("mob/zombie/infect").pitch(0.9F)
        );

        this.registerSound(OFSoundEvents.BULLET_IMPACT,
                sound(OpposingForce.location("entity/bullet/impact"))
        );

        this.registerSound(OFSoundEvents.GUN_SHOOT,
                sound(OpposingForce.location("item/gun/shoot"))
        );
        this.registerSound(OFSoundEvents.GUN_SHOOT_SHORT,
                sound(OpposingForce.location("item/gun/shoot_short"))
        );
        this.registerSound(OFSoundEvents.GUN_WIND_DOWN,
                sound(OpposingForce.location("item/gun/wind_down"))
        );
        this.registerSound(OFSoundEvents.GUN_WIND_UP,
                sound(OpposingForce.location("item/gun/wind_up"))
        );

        this.registerSound(OFSoundEvents.BUZZSAW_START,
                sound(OpposingForce.location("mob/terror/saw_start")).pitch(1.1F)
        );
        this.registerSound(OFSoundEvents.BUZZSAW_LOOP,
                sound(OpposingForce.location("mob/terror/saw_loop")).pitch(1.1F)
        );
        this.registerSound(OFSoundEvents.BUZZSAW_END,
                sound(OpposingForce.location("mob/terror/saw_end")).pitch(1.1F)
        );
        this.registerSound(OFSoundEvents.VOLT_IDLE,
                sound(OpposingForce.location("mob/volt/idle1"))
        );
        this.registerSound(OFSoundEvents.VOLT_HURT,
                sound(OpposingForce.location("mob/volt/hurt1"))
        );
        this.registerSound(OFSoundEvents.VOLT_DEATH,
                sound(OpposingForce.location("mob/volt/death1"))
        );
        this.registerSound(OFSoundEvents.VOLT_SHOOT,
                sound(OpposingForce.location("mob/volt/shoot1"))
        );
        this.registerSound(OFSoundEvents.VOLT_SQUISH,
                sound(ResourceLocation.withDefaultNamespace("mob/slime/small1")).pitch(0.8F),
                sound(ResourceLocation.withDefaultNamespace("mob/slime/small2")).pitch(0.8F),
                sound(ResourceLocation.withDefaultNamespace("mob/slime/small3")).pitch(0.8F),
                sound(ResourceLocation.withDefaultNamespace("mob/slime/small4")).pitch(0.8F),
                sound(ResourceLocation.withDefaultNamespace("mob/slime/small5")).pitch(0.8F)
        );
        this.registerSound(OFSoundEvents.TESLA_BOW_CHARGED,
                sound(OpposingForce.location("item/tesla_bow/charged1"))
        );
        this.registerSound(OFSoundEvents.TESLA_BOW_SHOOT,
                sound(OpposingForce.location("item/tesla_bow/shoot1"))
        );
        this.registerSound(OFSoundEvents.ZIP_IDLE,
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/idle1")).pitch(1.3F),
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/idle2")).pitch(1.3F),
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/idle3")).pitch(1.3F),
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/idle4")).pitch(1.3F)
        );
        this.registerSound(OFSoundEvents.ZIP_HURT,
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/hurt1")).pitch(1.3F),
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/hurt2")).pitch(1.3F),
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/hurt3")).pitch(1.3F),
                sound(ResourceLocation.withDefaultNamespace("mob/rabbit/hurt4")).pitch(1.3F)
        );
        this.registerSound(OFSoundEvents.ZIP_DEATH,
                sound(ResourceLocation.withDefaultNamespace("mob/fox/death1")).pitch(1.4F),
                sound(ResourceLocation.withDefaultNamespace("mob/fox/death2")).pitch(1.4F)
        );
    }
}
