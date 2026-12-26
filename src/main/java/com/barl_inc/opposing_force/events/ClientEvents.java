package com.barl_inc.opposing_force.events;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.client.model.armor.EmeraldArmorModel;
import com.barl_inc.opposing_force.client.model.armor.ReconKnightArmorModel;
import com.barl_inc.opposing_force.client.model.armor.StormLordArmorModel;
import com.barl_inc.opposing_force.client.model.entity.*;
import com.barl_inc.opposing_force.client.model.entity.post_end.GrellModel;
import com.barl_inc.opposing_force.client.model.entity.post_end.KirinModel;
import com.barl_inc.opposing_force.client.model.entity.post_end.ShockerModel;
import com.barl_inc.opposing_force.client.model.entity.post_nether.*;
import com.barl_inc.opposing_force.client.model.entity.pre_nether.*;
import com.barl_inc.opposing_force.client.model.item.*;
import com.barl_inc.opposing_force.client.particle.*;
import com.barl_inc.opposing_force.client.render.ElectricArcRendering;
import com.barl_inc.opposing_force.client.render.entity.*;
import com.barl_inc.opposing_force.client.render.entity.layer.SpectralShieldLayer;
import com.barl_inc.opposing_force.client.render.entity.post_end.GrellRenderer;
import com.barl_inc.opposing_force.client.render.entity.post_end.KirinRenderer;
import com.barl_inc.opposing_force.client.render.entity.post_end.ShockerRenderer;
import com.barl_inc.opposing_force.client.render.entity.post_nether.*;
import com.barl_inc.opposing_force.client.render.entity.pre_nether.*;
import com.barl_inc.opposing_force.client.render.item.OFItemExtensions;
import com.barl_inc.opposing_force.client.render.item.SpearAnimations;
import com.barl_inc.opposing_force.client.render.item.TachiAnimations;
import com.barl_inc.opposing_force.client.render.item.TeslaCannonAnimations;
import com.barl_inc.opposing_force.client.render.shader.ManiaTrip;
import com.barl_inc.opposing_force.client.render.shader.SpectralLensOverlay;
import com.barl_inc.opposing_force.client.utils.MidairJumpHandler;
import com.barl_inc.opposing_force.client.utils.ReconDashFov;
import com.barl_inc.opposing_force.client.utils.ReconDashHandler;
import com.barl_inc.opposing_force.client.utils.ShockerHitFov;
import com.barl_inc.opposing_force.item.SpectralShieldItem;
import com.barl_inc.opposing_force.item.base.GunItem;
import com.barl_inc.opposing_force.item.melee.HeroSwordItem;
import com.barl_inc.opposing_force.item.ranged.ammo.BulletComponent;
import com.barl_inc.opposing_force.item.utils.OFTooltips;
import com.barl_inc.opposing_force.network.HeroSwordSwingPayload;
import com.barl_inc.opposing_force.registry.*;
import com.barl_inc.opposing_force.registry.datapack.tags.OFItemTags;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.platypushasnohat.sinew.events.custom.PlayerPoseEvent;
import com.platypushasnohat.sinew.events.custom.PoseHandEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = OpposingForce.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OFEntities.DICER.get(), DicerRenderer::new);
        event.registerEntityRenderer(OFEntities.BEWILDER.get(), BewilderRenderer::new);
        event.registerEntityRenderer(OFEntities.GUSHER.get(), GusherRenderer::new);
        event.registerEntityRenderer(OFEntities.GNAT.get(), GnatRenderer::new);
        event.registerEntityRenderer(OFEntities.SCORCHER.get(), ScorcherRenderer::new);
        event.registerEntityRenderer(OFEntities.FURBALL.get(), FurballRenderer::new);
        event.registerEntityRenderer(OFEntities.TERROR.get(), TerrorRenderer::new);
        event.registerEntityRenderer(OFEntities.TARANTULA.get(), TarantulaRenderer::new);
        event.registerEntityRenderer(OFEntities.MUSHY.get(), MushyRenderer::new);
        event.registerEntityRenderer(OFEntities.MOTIF.get(), MotifRenderer::new);
        event.registerEntityRenderer(OFEntities.FILLET.get(), FilletRenderer::new);
        event.registerEntityRenderer(OFEntities.GHOST.get(), GhostRenderer::new);
        event.registerEntityRenderer(OFEntities.ROAMER.get(), RoamerRenderer::new);
        event.registerEntityRenderer(OFEntities.HAUNT.get(), context -> new PhasingMonsterRenderer<>(context, new HauntModel(context.bakeLayer(OFModelLayers.HAUNT)), "haunt", 1.1F));
        event.registerEntityRenderer(OFEntities.GRASPER.get(), GrasperRenderer::new);
        event.registerEntityRenderer(OFEntities.PARASOUL.get(), ParasoulRenderer::new);
        event.registerEntityRenderer(OFEntities.GRELL.get(), GrellRenderer::new);
        event.registerEntityRenderer(OFEntities.PIPSQUEAK.get(), PipsqueakRenderer::new);
        event.registerEntityRenderer(OFEntities.BRICK.get(), BrickRenderer::new);
        event.registerEntityRenderer(OFEntities.KIRIN.get(), KirinRenderer::new);
        event.registerEntityRenderer(OFEntities.SHOCKER.get(), ShockerRenderer::new);
        event.registerEntityRenderer(OFEntities.VOLT.get(), VoltRenderer::new);
        event.registerEntityRenderer(OFEntities.ZIP.get(), ZipRenderer::new);

        event.registerEntityRenderer(OFEntities.DICER_LASER.get(), DicerLaserRenderer::new);
        event.registerEntityRenderer(OFEntities.LASER_BOLT.get(), LaserBoltRenderer::new);
        event.registerEntityRenderer(OFEntities.LASER_BLADE.get(), LaserBladeRenderer::new);
        event.registerEntityRenderer(OFEntities.ACID_CHARGE.get(), AcidChargeRenderer::new);
        event.registerEntityRenderer(OFEntities.ELECTRIC_CHARGE.get(), ElectricChargeRenderer::new);
        event.registerEntityRenderer(OFEntities.ACID_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(OFEntities.MUDBALL.get(), MudballRenderer::new);
        event.registerEntityRenderer(OFEntities.MUD_SPLATTER.get(), MudSplatterRenderer::new);
        event.registerEntityRenderer(OFEntities.BULLET.get(), BulletRenderer::new);
        event.registerEntityRenderer(OFEntities.SAWBLADE.get(), SawbladeRenderer::new);
        event.registerEntityRenderer(OFEntities.RING_PROJECTILE.get(), RingProjectileRenderer::new);
        event.registerEntityRenderer(OFEntities.SOUL.get(), SoulRenderer::new);
        event.registerEntityRenderer(OFEntities.SHOCKWAVE.get(), NoopRenderer::new);
        event.registerEntityRenderer(OFEntities.GRELL_CLONE.get(), GrellRenderer::new);
        event.registerEntityRenderer(OFEntities.SOUNDWAVE.get(), SoundwaveRenderer::new);
        event.registerEntityRenderer(OFEntities.TACHI_SLASH.get(), TachiSlashRenderer::new);
        event.registerEntityRenderer(OFEntities.HERO_SWORD_BEAM.get(), HeroSwordBeamRenderer::new);
        event.registerEntityRenderer(OFEntities.MANIA_BRAIN.get(), ManiaBrainRenderer::new);
        event.registerEntityRenderer(EntityType.LIGHTNING_BOLT, OFLightningBoltRenderer::new);
        event.registerEntityRenderer(OFEntities.SUPER_LIGHTNING_BOLT.get(), OFLightningBoltRenderer::new);
        event.registerEntityRenderer(OFEntities.TESLA_BOLT.get(), TeslaBoltRenderer::new);
    }

    @SubscribeEvent
    public static void registerEntityLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(OFModelLayers.DICER, DicerModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.BEWILDER, BewilderModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.GUSHER, GusherModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.GNAT, GnatModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.SCORCHER, ScorcherModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.FURBALL, FurballModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.TERROR, TerrorModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.TARANTULA, TarantulaModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.MUSHY, MushyModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.MOTIF, MotifModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.FILLET, FilletModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.GHOST, GhostModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.ROAMER, RoamerModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.HAUNT, HauntModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.GRASPER, GrasperModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.PARASOUL, ParasoulModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.GRELL, GrellModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.PIPSQUEAK, PipsqueakModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.BRICK, BrickModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.KIRIN, KirinModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.SHOCKER, ShockerModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.VOLT, () -> VoltModel.createBodyLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(OFModelLayers.VOLT_CHARGED, () -> VoltModel.createBodyLayer(new CubeDeformation(1.0F)));
        event.registerLayerDefinition(OFModelLayers.ZIP, ZipModel::createBodyLayer);

        event.registerLayerDefinition(OFModelLayers.LASER_BOLT, LaserBoltModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.ACID_CHARGE, AcidChargeModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.MUDBALL, MudballModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.SOUL, SoulModel::createBodyLayer);

        event.registerLayerDefinition(OFModelLayers.BLASTER, BlasterModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.TRI_BLASTER, TriBlasterModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.SCATTER_BLASTER, ScatterBlasterModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.LEITMOTIF, LeitmotifModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.CRACKSHOT, CrackshotModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.JAEGER, JaegerModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.BOOMSTICK, BoomstickModel::createBodyLayer);
        event.registerLayerDefinition(OFModelLayers.GORLOFF, GorloffModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new SpectralShieldLayer<>(renderer));
            }
        }
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(OFParticleTypes.LASER_DUST.get(), LaserDustParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.LASER_IMPACT.get(), ImpactParticle.LaserFactory::new);
        event.registerSpriteSet(OFParticleTypes.LASER_SWEEP.get(), LaserSweepParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.ACID.get(), AcidParticle.Factory::new);
        event.registerSpecial(OFParticleTypes.ELECTRIC_ARC.get(), new ElectricArcParticle.Factory(1.0F, 3, 3));
        event.registerSpecial(OFParticleTypes.PINK_ELECTRIC_ARC.get(), new ElectricArcParticle.Factory(1.0F, 3, 3, ElectricChargeRenderer.PINK_LAYERS));
        event.registerSpecial(OFParticleTypes.ELECTRIC_BOLT.get(), new ElectricArcParticle.Factory(3.0F, 4, 4));
        event.registerSpriteSet(OFParticleTypes.FIRE_BREATH.get(), FireBreathParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.SPORE_CLOUD.get(), SporeCloudParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.BULLET_TRAIL.get(), BulletTrailParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.BULLET_IMPACT.get(), ImpactParticle.BulletFactory::new);
        event.registerSpriteSet(OFParticleTypes.SPECTRAL_SWEEP.get(), LaserSweepParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.HERO_SWEEP.get(), LaserSweepParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.SMALL_SOUL_FIRE_FLAME.get(), FlameParticle.SmallFlameProvider::new);
        event.registerSpriteSet(OFParticleTypes.SHOCKWAVE.get(), ShockwaveParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.SMALL_SHOCKWAVE.get(), ShockwaveParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.BRICK_SPORE_CLOUD.get(), SporeCloudParticle.BrickFactory::new);
        event.registerSpriteSet(OFParticleTypes.GUN_FLASH.get(), GunFlashParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.LASER_FLASH.get(), GunFlashParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.BULLET_SMOKE.get(), BulletSmokeParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.MANIA_SPARKLE.get(), ManiaSparkleParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.ELITE_MANIA_SPARKLE.get(), ManiaSparkleParticle.EliteFactory::new);
        event.registerSpriteSet(OFParticleTypes.HERO_SPARKLE.get(), ManiaSparkleParticle.HeroFactory::new);
        event.registerSpriteSet(OFParticleTypes.KIRIN_STEP.get(), KirinStepParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.KIRIN_SMOKE.get(), KirinSmokeParticle.Factory::new);
        event.registerSpriteSet(OFParticleTypes.KIRIN_RING.get(), KirinRingParticle.Factory::new);
        event.registerSpecial(OFParticleTypes.LIGHTNING_CALL.get(), new LightningCallParticle.Factory());
        event.registerSpecial(OFParticleTypes.SHOCKER_BOLT.get(), new ShockerBoltParticle.Factory());
        event.registerSpecial(OFParticleTypes.VOLT_DISCHARGE.get(), new VoltDischargeParticle.Factory());
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.BLASTER.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.TRI_BLASTER.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.SCATTER_BLASTER.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.LEITMOTIF.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.CRACKSHOT.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.JAEGER.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.BOOMSTICK.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.GORLOFF.get());
        event.registerItem(OFItemExtensions.itemExtensions, OFItems.MANIA.get());
        event.registerItem(TeslaCannonAnimations.EXTENSIONS, OFItems.TESLA_CANNON.get());
        event.registerItem(SpearAnimations.EXTENSIONS, OFItems.TUNING_FORK.get(), OFItems.CHITIN_LANCE.get());
        event.registerItem(TachiAnimations.EXTENSIONS, OFItems.TACHI.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> properties) {
                return EmeraldArmorModel.INSTANCE;
            }
        }, OFItems.EMERALD_MASK, OFItems.EMERALD_CHESTPLATE, OFItems.EMERALD_LEGGINGS, OFItems.EMERALD_BOOTS);
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> properties) {
                ReconKnightArmorModel.INSTANCE.setupCape(entity, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
                return ReconKnightArmorModel.INSTANCE;
            }
        }, OFItems.RECON_KNIGHT_HELMET, OFItems.RECON_KNIGHT_CHESTPLATE, OFItems.RECON_KNIGHT_LEGGINGS, OFItems.RECON_KNIGHT_BOOTS);
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> properties) {
                StormLordArmorModel.INSTANCE.setupCape(entity, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
                return StormLordArmorModel.INSTANCE;
            }
        }, OFItems.STORM_LORD_HELMET, OFItems.STORM_LORD_CHESTPLATE, OFItems.STORM_LORD_LEGGINGS, OFItems.STORM_LORD_BOOTS);
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean swingingHeroSword = event.isAttack() && event.getHand() == InteractionHand.MAIN_HAND && player != null && !player.isSpectator() && player.getMainHandItem().getItem() instanceof HeroSwordItem;
        if (swingingHeroSword && player.getAttackStrengthScale(0.5F) >= HeroSwordItem.FULL_CHARGE && (minecraft.hitResult == null || minecraft.hitResult.getType() != HitResult.Type.BLOCK)) {
            PacketDistributor.sendToServer(HeroSwordSwingPayload.INSTANCE);
        }
    }

    @SubscribeEvent
    public static void onPoseHand(PoseHandEvent event) {
        LivingEntity player = (LivingEntity) event.getEntity();
        HumanoidModel<?> humanoidModel = event.getHumanoidModel();
        boolean left = event.isLeftHanded();
        InteractionHand hand = left == (player.getMainArm() == HumanoidArm.LEFT) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        if (poseGunArm(humanoidModel, left, player.getItemInHand(hand), player.getItemInHand(otherHand))) {
            event.setResult(TriState.TRUE);
        }
        if (player.isUsingItem() && !poseGunArm(humanoidModel, !left, player.getItemInHand(otherHand), player.getItemInHand(hand)) && player.getUseItem().getItem() instanceof GunItem && !player.getItemInHand(otherHand).isEmpty()) {
            ModelPart arm = left ? humanoidModel.rightArm : humanoidModel.leftArm;
            arm.xRot = arm.xRot * 0.5F - (float) Math.PI / 10.0F;
            arm.yRot = 0.0F;
        }
        if (SpearAnimations.poseArm(player, humanoidModel, left)) {
            event.setResult(TriState.TRUE);
        }
    }

    private static boolean poseGunArm(HumanoidModel<?> humanoidModel, boolean left, ItemStack stack, ItemStack other) {
        ModelPart arm = left ? humanoidModel.leftArm : humanoidModel.rightArm;
        ModelPart head = humanoidModel.head;
        boolean posed = true;
        if (stack.is(OFItems.GORLOFF)) {
            arm.xRot = head.xRot - (float) Math.toRadians(70.0F);
            arm.yRot = head.yRot;
        } else if (other.is(OFItems.GORLOFF)) {
            arm.xRot = head.xRot - (float) Math.toRadians(40.0F);
            arm.yRot = head.yRot + (float) Math.toRadians(left ? 40.0F : -40.0F);
        } else if (isAimedGun(stack)) {
            arm.xRot = head.xRot - (float) Math.toRadians(80.0F);
            arm.yRot = head.yRot;
        } else {
            posed = false;
        }
        if (posed) {
            arm.zRot = 0.0F;
        }
        return posed;
    }

    private static boolean isAimedGun(ItemStack stack) {
        return stack.getItem() instanceof GunItem && !stack.is(OFItems.GORLOFF);
    }

    private static final ResourceLocation MYSTIC_POT_OVERLAY = OpposingForce.location("textures/misc/mystic_pot_overlay.png");

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, OpposingForce.location("mystic_pot_overlay"), (guiGraphics, deltaTracker) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || !minecraft.options.getCameraType().isFirstPerson()) return;
            if (!minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(OFItems.MYSTIC_POT.get())) return;
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            guiGraphics.blit(MYSTIC_POT_OVERLAY, 0, 0, -90, 0.0F, 0.0F, guiGraphics.guiWidth(), guiGraphics.guiHeight(), guiGraphics.guiWidth(), guiGraphics.guiHeight());
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        });
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, OpposingForce.location("spectral_lens"), SpectralLensOverlay::render);
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), OpposingForce.location("spectral_lens"), DefaultVertexFormat.POSITION), shader -> SpectralLensOverlay.shader = shader);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        SpectralLensOverlay.tick();
        ReconDashHandler.tick();
        TachiAnimations.tick();
        ManiaTrip.tick();
    }

    //Spectral Shield BS below!!!

    @SubscribeEvent
    public static void onPlayerPose(PlayerPoseEvent event) {
        LivingEntity entity = event.getEntity();
        Minecraft minecraft = Minecraft.getInstance();
        if (SpectralShieldLayer.isShielding(entity) && !(entity == minecraft.player && minecraft.options.getCameraType().isFirstPerson())) {
            HumanoidModel<?> model = event.getHumanoidModel();
            float swing = Mth.cos((entity.tickCount + minecraft.getTimer().getGameTimeDeltaPartialTick(true)) * 0.6662F) * 0.25F;
            model.rightArm.xRot = swing;
            model.leftArm.xRot = swing;
            model.rightArm.yRot = 0.0F;
            model.leftArm.yRot = 0.0F;
            model.rightArm.zRot = 2.3561945F;
            model.leftArm.zRot = -2.3561945F;
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        ElectricArcRendering.onRenderLevelStage(event);
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES && player != null && minecraft.options.getCameraType().isFirstPerson() && SpectralShieldLayer.hasShields(player)) {
            float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            Vec3 camera = event.getCamera().getPosition();
            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
            poseStack.pushPose();
            poseStack.translate(Mth.lerp(partialTicks, player.xo, player.getX()) - camera.x, Mth.lerp(partialTicks, player.yo, player.getY()) - camera.y, Mth.lerp(partialTicks, player.zo, player.getZ()) - camera.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot)));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            SpectralShieldLayer.renderAnimatedShields(poseStack, buffer, LightTexture.FULL_BRIGHT, player, player.tickCount + partialTicks, partialTicks);
            poseStack.popPose();
            buffer.endBatch();
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getItemStack().getItem() instanceof SpectralShieldItem && SpectralShieldLayer.hasShields(Minecraft.getInstance().player)) {
            event.setCanceled(true);
        }
        if (TeslaCannonAnimations.hidesItem(Minecraft.getInstance().player, event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        BulletComponent bullet = stack.get(OFDataComponents.BULLET);
        List<Component> lines = new ArrayList<>();
        if (stack.is(OFItemTags.BASIC_MANA)) {
            lines.add(OFTooltips.description("item.opposing_force.tooltip.basic_mana"));
        }
        if (bullet != null) {
            lines.add(OFTooltips.description("item.opposing_force.tooltip.when_used_as_ammo"));
            lines.add(OFTooltips.stat("item.opposing_force.bullet.damage", bullet.damageMultiplier()));
            lines.add(OFTooltips.stat("item.opposing_force.bullet.spread", bullet.inaccuracyMultiplier()));
            lines.add(OFTooltips.stat("item.opposing_force.bullet.velocity", bullet.velocityMultiplier()));
        }
        event.getToolTip().addAll(Math.min(1, event.getToolTip().size()), lines);
    }

    //mania
    @SubscribeEvent
    public static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        ManiaTrip.render(event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        if (event.getSound() != null && ManiaTrip.shouldDistort(event.getSound())) {
            event.setSound(ManiaTrip.distort(event.getSound()));
        }
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> ManiaTrip.reset());
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        float partialTicks = (float) event.getPartialTick();
        double fov = ManiaTrip.modifyFov(event.getFOV(), partialTicks);
        fov = ReconDashFov.modifyFov(fov, partialTicks);
        fov = ShockerHitFov.modifyFov(fov, partialTicks);
        event.setFOV(fov);
    }

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        if (event.getEntity() instanceof LocalPlayer player) {
            MidairJumpHandler.tick(player);
        }
    }
}