package com.barl_inc.opposing_force.events;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.config.OFConfig;
import com.barl_inc.opposing_force.entity.ai.goal.LightDependentTargetGoal;
import com.barl_inc.opposing_force.entity.misc.GrellClone;
import com.barl_inc.opposing_force.entity.misc.MudSplatter;
import com.barl_inc.opposing_force.entity.misc.SuperLightningBolt;
import com.barl_inc.opposing_force.entity.post_end.Grell;
import com.barl_inc.opposing_force.entity.post_end.Kirin;
import com.barl_inc.opposing_force.entity.post_end.Shocker;
import com.barl_inc.opposing_force.entity.post_nether.*;
import com.barl_inc.opposing_force.entity.pre_nether.*;
import com.barl_inc.opposing_force.item.SpectralShieldItem;
import com.barl_inc.opposing_force.item.armor.StormLordArmorItem;
import com.barl_inc.opposing_force.item.curios.AbstractCurioItem;
import com.barl_inc.opposing_force.item.curios.MomentumGauntletItem;
import com.barl_inc.opposing_force.item.curios.SpectralGogglesItem;
import com.barl_inc.opposing_force.item.utils.SlimyShielding;
import com.barl_inc.opposing_force.mixins.LightningBoltAccessor;
import com.barl_inc.opposing_force.network.*;
import com.barl_inc.opposing_force.registry.OFAttributes;
import com.barl_inc.opposing_force.registry.OFDamageTypes;
import com.barl_inc.opposing_force.registry.OFEntities;
import com.barl_inc.opposing_force.registry.OFItems;
import com.barl_inc.opposing_force.registry.datapack.tags.OFItemTags;
import com.barl_inc.opposing_force.utils.OFLightning;
import com.platypushasnohat.sinew.entity.base.AnimatedMonster;
import com.platypushasnohat.sinew.entity.villager.MultipleInputsTrade;
import com.platypushasnohat.sinew.registry.SinewDamageTypes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = OpposingForce.MOD_ID)
public class CommonEvents {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ReconDashPayload.TYPE, ReconDashPayload.STREAM_CODEC, ReconDashPayload::handle);
        registrar.playToServer(HeroSwordSwingPayload.TYPE, HeroSwordSwingPayload.STREAM_CODEC, HeroSwordSwingPayload::handle);
        registrar.playToClient(ReconDashEffectPayload.TYPE, ReconDashEffectPayload.STREAM_CODEC, ReconDashEffectPayload::handle);
        registrar.playToServer(MidairJumpPayload.TYPE, MidairJumpPayload.STREAM_CODEC, MidairJumpPayload::handle);
        registrar.playToClient(MidairJumpEffectPayload.TYPE, MidairJumpEffectPayload.STREAM_CODEC, MidairJumpEffectPayload::handle);
        registrar.playToClient(ShockerHitPayload.TYPE, ShockerHitPayload.STREAM_CODEC, ShockerHitPayload::handle);
    }

    @SubscribeEvent
    public static void modifyEntityAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, OFAttributes.KIRIN_JUMPS);
        event.getTypes().forEach(type -> {
            if (!event.has(type, OFAttributes.ELECTRIFIED_TIME)) {
                event.add(type, OFAttributes.ELECTRIFIED_TIME);
            }
        });
    }

    @SubscribeEvent
    public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(OFEntities.DICER.get(), Dicer.registerAttributes().build());
        event.put(OFEntities.BEWILDER.get(), Bewilder.registerAttributes().build());
        event.put(OFEntities.GUSHER.get(), Gusher.registerAttributes().build());
        event.put(OFEntities.GNAT.get(), Gnat.registerAttributes().build());
        event.put(OFEntities.SCORCHER.get(), Scorcher.registerAttributes().build());
        event.put(OFEntities.FURBALL.get(), Furball.registerAttributes().build());
        event.put(OFEntities.TERROR.get(), Terror.registerAttributes().build());
        event.put(OFEntities.TARANTULA.get(), Tarantula.registerAttributes().build());
        event.put(OFEntities.MUSHY.get(), Mushy.registerAttributes().build());
        event.put(OFEntities.MOTIF.get(), Motif.registerAttributes().build());
        event.put(OFEntities.FILLET.get(), Fillet.registerAttributes().build());
        event.put(OFEntities.GHOST.get(), Ghost.registerAttributes().build());
        event.put(OFEntities.ROAMER.get(), Roamer.registerAttributes().build());
        event.put(OFEntities.HAUNT.get(), Haunt.registerAttributes().build());
        event.put(OFEntities.GRASPER.get(), Grasper.registerAttributes().build());
        event.put(OFEntities.PARASOUL.get(), Parasoul.registerAttributes().build());
        event.put(OFEntities.GRELL.get(), Grell.registerAttributes().build());
        event.put(OFEntities.GRELL_CLONE.get(), GrellClone.registerAttributes().build());
        event.put(OFEntities.PIPSQUEAK.get(), Pipsqueak.registerAttributes().build());
        event.put(OFEntities.BRICK.get(), Brick.registerAttributes().build());
        event.put(OFEntities.KIRIN.get(), Kirin.registerAttributes().build());
        event.put(OFEntities.SHOCKER.get(), Shocker.registerAttributes().build());
        event.put(OFEntities.VOLT.get(), Volt.registerAttributes().build());
        event.put(OFEntities.ZIP.get(), Zip.registerAttributes().build());
    }

    @SubscribeEvent
    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(OFEntities.DICER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.BEWILDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkSurfaceMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.GUSHER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Gusher::checkGusherSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.GNAT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkSurfaceMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.SCORCHER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.FURBALL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Furball::checkFurballSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.TERROR.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Terror::checkTerrorSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.TARANTULA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkSurfaceMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.MUSHY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mushy::checkMushySpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.MOTIF.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkSurfaceMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.FILLET.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Fillet::checkFilletSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.GHOST.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Ghost::checkGhostSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.ROAMER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Roamer::checkRoamerSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.HAUNT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Haunt::checkHauntSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.GRASPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Grasper::checkGrasperSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.PARASOUL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkSurfaceMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.GRELL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Grell::checkGrellSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.PIPSQUEAK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Pipsqueak::checkPipsqueakSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.BRICK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Brick::checkBrickSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.KIRIN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Kirin::checkKirinSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.SHOCKER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.VOLT.get(), Volt::isValidSpawnPosition, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Volt::checkVoltSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OFEntities.ZIP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnimatedMonster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
    }

    @SubscribeEvent
    public static void registerWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> rareTrades = event.getRareTrades();
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_SWORD, 1, 32, OFItems.EMERALD_SWORD.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_SHOVEL, 1, 32, OFItems.EMERALD_SHOVEL.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_PICKAXE, 1, 32, OFItems.EMERALD_PICKAXE.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_AXE, 1, 32, OFItems.EMERALD_AXE.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_HOE, 1, 32, OFItems.EMERALD_HOE.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_HELMET, 1, 32, OFItems.EMERALD_MASK.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_CHESTPLATE, 1, 32, OFItems.EMERALD_CHESTPLATE.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_LEGGINGS, 1, 32, OFItems.EMERALD_LEGGINGS.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DIAMOND_BOOTS, 1, 32, OFItems.EMERALD_BOOTS.get(), 1, 1, 20));
        rareTrades.add(new MultipleInputsTrade(Items.DECORATED_POT, 1, 64, OFItems.POT_OF_GREEN.get(), 1, 1, 20));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (entity.getType() == EntityType.LIGHTNING_BOLT && entity instanceof LightningBolt bolt && !((LightningBoltAccessor) bolt).opposingForce$isVisualOnly() && !event.getLevel().isClientSide() && OFLightning.isEnabled() && event.getLevel().getRandom().nextFloat() < OFLightning.getSuperChance(bolt)) {
            SuperLightningBolt superBolt = OFEntities.SUPER_LIGHTNING_BOLT.get().create(event.getLevel());
            if (superBolt != null) {
                event.setCanceled(true);
                superBolt.moveTo(bolt.position());
                superBolt.setCause(bolt.getCause());
                event.getLevel().addFreshEntity(superBolt);
            }
        }
        if (entity instanceof Mob mob) {
            if (mob instanceof Spider spider) {
                spider.goalSelector.addGoal(2, new AvoidEntityGoal<>(spider, Gusher.class, 8.0F, 1.0D, 1.2D));
                spider.targetSelector.addGoal(3, new LightDependentTargetGoal<>(spider, Gnat.class, true));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        DamageSource damageSource = event.getSource();
        if (entity instanceof Gnat && damageSource.getEntity() instanceof Spider) {
            event.setNewDamage(event.getOriginalDamage() * 4);
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity attacker
                && event.getEntity().getHealth() >= event.getEntity().getMaxHealth()
                && CuriosApi.getCuriosInventory(attacker).map(inventory -> inventory.isEquipped(OFItems.STALKER_GLOVES.get())).orElse(false)) {
            event.setAmount(event.getAmount() * 1.3F);
        }
        if (event.getSource().is(OFDamageTypes.ELECTRIFIED) && StormLordArmorItem.hasFullSet(event.getEntity())) {
            event.setCanceled(true);
        } else {
            SlimyShielding.absorbHit(event, OFItems.SLIMY_SHIELD.get(), 300);
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        SlimyShielding.resetOnDamage(event, OFItems.SLIMY_SHIELD.get(), 240);
    }

    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getDamageSource();
        boolean magic = source.is(Tags.DamageTypes.IS_MAGIC) || source.is(SinewDamageTypes.MAGIC_DAMAGE);
        if (entity.isBlocking()
                && entity.getUseItem().getItem() instanceof SpectralShieldItem
                && source.getSourcePosition() != null
                && (magic || !source.is(DamageTypeTags.BYPASSES_SHIELD))) {
            if (entity instanceof Player player) {
                SpectralShieldItem.onBlock(player, entity.getUseItem());
            }
            event.setBlocked(true);
        }
    }

    @SubscribeEvent
    public static void onEnderTeleport(EntityTeleportEvent.EnderEntity event) {
        if (event.getEntityLiving() instanceof EnderMan enderman && !enderman.level().getEntitiesOfClass(MudSplatter.class, enderman.getBoundingBox()).isEmpty()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide) {
            SpectralGogglesItem.updateSight(event.getEntity());
            StormLordArmorItem.tickFall(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (StormLordArmorItem.preventsFall(event.getEntity())) {
            event.setCanceled(true);
            event.getEntity().getPersistentData().remove("opposing_force:storm_lord_fall");
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        MomentumGauntletItem.addMomentum(event.getPlayer());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (stack.getItem() instanceof AbstractCurioItem curio && stack.is(OFItemTags.TRINKETS) && CuriosApi.getCuriosInventory(player).map(inventory -> equipTrinket(player, event.getHand(), inventory, stack, curio)).orElse(false)) {
            event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
            event.setCanceled(true);
        }
    }

    //i just wrote sum bullshiiiiiiit
    private static boolean equipTrinket(Player player, InteractionHand hand, ICuriosItemHandler inventory, ItemStack stack, AbstractCurioItem curio) {
        for (boolean swap : new boolean[]{false, true}) {
            for (Map.Entry<String, ICurioStacksHandler> entry : inventory.getCurios().entrySet()) {
                IDynamicStackHandler stacks = entry.getValue().getStacks();
                List<Boolean> renders = entry.getValue().getRenders();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack present = stacks.getStackInSlot(i);
                    SlotContext context = new SlotContext(entry.getKey(), player, i, false, renders.size() > i && renders.get(i));
                    if (present.isEmpty() != swap && (!swap || !stacks.extractItem(i, 1, true).isEmpty()) && inventory.isSlotActive(entry.getKey(), i) && stacks.isItemValid(i, stack) && curio.canEquipFromUse(context, stack)) {
                        stacks.setStackInSlot(i, stack.copyWithCount(1));
                        curio.onEquipFromUse(context, stack);
                        stack.consume(1, player);
                        if (stack.isEmpty()) {
                            player.setItemInHand(hand, present);
                        } else {
                            player.getInventory().placeItemBackInInventory(present);
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            event.addPackFinders(OpposingForce.location("datapacks/enchantment_tweaks"), PackType.SERVER_DATA, Component.translatable("pack.opposing_force.protection_tweaks"), PackSource.BUILT_IN, OFConfig.PROTECTION_TWEAKS.get(), Pack.Position.TOP);
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (event.getRayTraceResult() instanceof EntityHitResult hitResult && hitResult.getEntity() instanceof Brick brick && brick.canBounce(projectile)) {
            event.setCanceled(true);
            brick.bounce(projectile);
        }
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        if (!OFLightning.isEnabled() && event.getPlayer() != null) {
            Holder<Enchantment> channeling = event.getPlayer().level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.CHANNELING);
            int left = OFLightning.getChannelingLevel(event.getLeft(), channeling);
            int right = OFLightning.getChannelingLevel(event.getRight(), channeling);
            if (Math.max(left, right) >= 2 || (left == 1 && right == 1)) {
                event.setCanceled(true);
            }
        }
    }
}
