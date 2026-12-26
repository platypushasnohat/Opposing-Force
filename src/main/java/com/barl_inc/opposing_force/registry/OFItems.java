package com.barl_inc.opposing_force.registry;

import com.barl_inc.opposing_force.OpposingForce;
import com.barl_inc.opposing_force.item.*;
import com.barl_inc.opposing_force.item.armor.ReconKnightArmorItem;
import com.barl_inc.opposing_force.item.armor.StormLordArmorItem;
import com.barl_inc.opposing_force.item.base.SummonWeaponItem;
import com.barl_inc.opposing_force.item.curios.*;
import com.barl_inc.opposing_force.item.magic.CursedRinglineItem;
import com.barl_inc.opposing_force.item.magic.ManiaItem;
import com.barl_inc.opposing_force.item.melee.*;
import com.barl_inc.opposing_force.item.ranged.*;
import com.barl_inc.opposing_force.item.ranged.ammo.BulletComponent;
import com.barl_inc.opposing_force.item.ranged.ammo.PowerCellItem;
import com.barl_inc.opposing_force.item.summon.CloudWhistleItem;
import com.barl_inc.opposing_force.item.summon.ShroomStaffItem;
import com.barl_inc.opposing_force.registry.datapack.OFJukeboxSongs;
import com.barl_inc.opposing_force.registry.misc.OFEnumProxy;
import com.barl_inc.opposing_force.registry.properties.*;
import com.platypushasnohat.sinew.item.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class OFItems {

    public static final DeferredRegister.Items ITEM = DeferredRegister.createItems(OpposingForce.MOD_ID);

    public static List<DeferredItem<? extends Item>> ITEM_TRANSLATIONS = new ArrayList<>();

    public static final DeferredItem<Item> DICER_SPAWN_EGG = registerSpawnEggItem("dicer", OFEntities.DICER, 0x0a020a, 0x8943ff);
    public static final DeferredItem<Item> LASER_FOCUS = registerItem("laser_focus", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> POWER_CELL = registerItem("power_cell", () -> new PowerCellItem(new Item.Properties()));
    public static final DeferredItem<Item> BLASTER = registerItem("blaster", () -> new BlasterItem(new Item.Properties()));
    public static final DeferredItem<Item> TRI_BLASTER = registerItemNoLang("tri_blaster", () -> new TriBlasterItem(new Item.Properties()));
    public static final DeferredItem<Item> SCATTER_BLASTER = registerItem("scatter_blaster", () -> new ScatterBlasterItem(new Item.Properties()));
    public static final DeferredItem<Item> LASER_BLADE = registerItem("laser_blade", () -> new LaserBladeItem(OFItemTiers.LASER_BLADE, new Item.Properties().attributes(SwordItem.createAttributes(OFItemTiers.LASER_BLADE, 4.0F, -2.4F))));
    public static final DeferredItem<Item> DISABLED_LASER_BLADE = registerItemNoLang("disabled_laser_blade", () -> new DisabledItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> MUSIC_DISC_SLAYSER = registerItemNoLang("music_disc_slayser", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(OFJukeboxSongs.SLAYSER)));

    public static final DeferredItem<Item> BEWILDER_SPAWN_EGG = registerSpawnEggItem("bewilder", OFEntities.BEWILDER, 0x653847, 0x1e1014);
    public static final DeferredItem<Item> CHITIN = registerItem("chitin", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CHITIN_LANCE = registerItem("chitin_lance", () -> new ChitinLanceItem(new Item.Properties()));

    public static final DeferredItem<Item> FUR = registerItem("fur", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> GUSHER_SPAWN_EGG = registerSpawnEggItem("gusher", OFEntities.GUSHER, 0x1b1d16, 0x8eeb60);
    public static final DeferredItem<Item> ACID_CHARGE = registerItem("acid_charge", () -> new AcidChargeItem(new Item.Properties()));

    public static final DeferredItem<Item> VOLT_SPAWN_EGG = registerSpawnEggItem("volt", OFEntities.VOLT, 0x2c1538, 0x00bfff);
    public static final DeferredItem<Item> ZIP_SPAWN_EGG = registerSpawnEggItem("zip", OFEntities.ZIP, 0x2f4f5c, 0x7fe0e6);
    public static final DeferredItem<Item> ELECTRIC_CHARGE = registerItem("electric_charge", () -> new ElectricChargeItem(new Item.Properties()));
    public static final DeferredItem<Item> TESLA_INGOT = registerItem("tesla_ingot", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> TESLA_CANNON = registerItem("tesla_cannon", () -> new TeslaCannonItem(new Item.Properties().stacksTo(1).durability(930)));
    public static final DeferredItem<Item> KIRIN_SPAWN_EGG = registerSpawnEggItem("kirin", OFEntities.KIRIN, 0x10151b, 0xa8cad0);
    public static final DeferredItem<Item> ENERGIZED_TUFT = registerItem("energized_tuft", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> RECON_KNIGHT_HELMET = registerItem("recon_knight_helmet", () -> new ReconKnightArmorItem(Type.HELMET, new Item.Properties().durability(Type.HELMET.getDurability(33)), OFArmorDefinitions.RECON_KNIGHT_ARMOR));
    public static final DeferredItem<Item> RECON_KNIGHT_CHESTPLATE = registerItem("recon_knight_chestplate", () -> new ReconKnightArmorItem(Type.CHESTPLATE, new Item.Properties().durability(Type.CHESTPLATE.getDurability(33)), OFArmorDefinitions.RECON_KNIGHT_ARMOR));
    public static final DeferredItem<Item> RECON_KNIGHT_LEGGINGS = registerItem("recon_knight_leggings", () -> new ReconKnightArmorItem(Type.LEGGINGS, new Item.Properties().durability(Type.LEGGINGS.getDurability(33)), OFArmorDefinitions.RECON_KNIGHT_ARMOR));
    public static final DeferredItem<Item> RECON_KNIGHT_BOOTS = registerItem("recon_knight_boots", () -> new ReconKnightArmorItem(Type.BOOTS, new Item.Properties().durability(Type.BOOTS.getDurability(33)), OFArmorDefinitions.RECON_KNIGHT_ARMOR));
    public static final DeferredItem<Item> STORM_LORD_HELMET = registerItem("storm_lord_helmet", () -> new StormLordArmorItem(Type.HELMET, new Item.Properties().fireResistant().durability(Type.HELMET.getDurability(50)), OFArmorDefinitions.STORM_LORD_ARMOR));
    public static final DeferredItem<Item> STORM_LORD_CHESTPLATE = registerItem("storm_lord_chestplate", () -> new StormLordArmorItem(Type.CHESTPLATE, new Item.Properties().fireResistant().durability(Type.CHESTPLATE.getDurability(50)), OFArmorDefinitions.STORM_LORD_ARMOR));
    public static final DeferredItem<Item> STORM_LORD_LEGGINGS = registerItem("storm_lord_leggings", () -> new StormLordArmorItem(Type.LEGGINGS, new Item.Properties().fireResistant().durability(Type.LEGGINGS.getDurability(50)), OFArmorDefinitions.STORM_LORD_ARMOR));
    public static final DeferredItem<Item> STORM_LORD_BOOTS = registerItem("storm_lord_boots", () -> new StormLordArmorItem(Type.BOOTS, new Item.Properties().fireResistant().durability(Type.BOOTS.getDurability(50)), OFArmorDefinitions.STORM_LORD_ARMOR));
    public static final DeferredItem<Item> CLOUD_WHISTLE = registerItem("cloud_whistle", () -> new CloudWhistleItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> GNAT_SPAWN_EGG = registerSpawnEggItem("gnat", OFEntities.GNAT, 0x403229, 0xc6322c);
    public static final DeferredItem<Item> GNAT_STAFF = registerItem("gnat_staff", () -> new SummonWeaponItem(new Item.Properties().durability(200), OFEntities.GNAT, 2.0D, 20.0D, 6));

    //post nether beetlegem
    public static final DeferredItem<Item> SCORCHER_SPAWN_EGG = registerSpawnEggItem("scorcher", OFEntities.SCORCHER, 0x99193b, 0xeeb71c);
    public static final DeferredItem<Item> FIERY_CARAPACE = registerItem("fiery_carapace", () -> new CurioItem(new Item.Properties(), OFCurioDefinitions.FIERY_CARAPACE));
    public static final DeferredItem<Item> OBSIDIAN_HUSK = registerItem("obsidian_husk", () -> new CurioItem(new Item.Properties().rarity(Rarity.RARE), OFCurioDefinitions.BEETLE_HUSK));
    //post end beetlegem
    public static final DeferredItem<Item> SHOCKER_SPAWN_EGG = registerSpawnEggItem("shocker", OFEntities.SHOCKER, 0x20225a, 0x8ff4ff);
    public static final DeferredItem<Item> VOLTAIC_CARAPACE = registerItem("voltaic_carapace", () -> new CurioItem(new Item.Properties(), OFCurioDefinitions.VOLTAIC_CARAPACE));

    public static final DeferredItem<Item> FURBALL_SPAWN_EGG = registerSpawnEggItem("furball", OFEntities.FURBALL, 0x5e564c, 0x1c1714);

    public static final DeferredItem<Item> TERROR_SPAWN_EGG = registerSpawnEggItem("terror", OFEntities.TERROR, 0x0d3625, 0xff0000);
    public static final DeferredItem<Item> TERROR_LEG = registerItem("terror_leg", () -> new Item(new Item.Properties().food(OFFoodProperties.TERROR_LEG)));
    public static final DeferredItem<Item> FRIED_TERROR_LEG = registerItem("fried_terror_leg", () -> new Item(new Item.Properties().food(OFFoodProperties.FRIED_TERROR_LEG)));
    public static final DeferredItem<Item> SAWBLADE = registerItem("sawblade", () -> new SawbladeItem(new Item.Properties()));
    public static final DeferredItem<Item> BUZZSAW = registerItem("buzzsaw", () -> new BuzzsawItem(new Item.Properties()));

    public static final DeferredItem<Item> TARANTULA_SPAWN_EGG = registerSpawnEggItem("tarantula", OFEntities.TARANTULA, 0x4f4235, 0xedb24c);

    public static final DeferredItem<Item> MUSHY_SPAWN_EGG = registerSpawnEggItem("mushy", OFEntities.MUSHY, 0xe3552b, 0x110701);
    public static final DeferredItem<Item> KNOCKBACK_SPORES = registerItem("knockback_spores", () -> new SporeItem(new Item.Properties(), SporeItem.Type.KNOCKBACK));
    public static final DeferredItem<Item> BRICK_SPAWN_EGG = registerSpawnEggItem("brick", OFEntities.BRICK, 0x51a4ae, 0x040806);
    public static final DeferredItem<Item> OXIDIZED_SPORES = registerItem("oxidized_spores", () -> new SporeItem(new Item.Properties(), SporeItem.Type.OXIDIZED));
    public static final DeferredItem<Item> SHROOM_STAFF = registerItem("shroom_staff", () -> new ShroomStaffItem(new Item.Properties().durability(400)));

    public static final DeferredItem<Item> MOTIF_SPAWN_EGG = registerSpawnEggItem("motif", OFEntities.MOTIF, 0xddd6b1, 0xc15e3e);
    public static final DeferredItem<Item> MYSTIC_POT = registerItemNoLang("mystic_pot", () -> new MysticPotItem(OFBlocks.MYSTIC_POT.get(), new Item.Properties()));
    public static final DeferredItem<Item> LEITMOTIF = registerItem("leitmotif", () -> new LeitmotifItem(new Item.Properties()));

    public static final DeferredItem<Item> FILLET_SPAWN_EGG = registerSpawnEggItem("fillet", OFEntities.FILLET, 0x470e2f, 0xff6e1f);
    public static final DeferredItem<Item> FILLET_BUCKET = registerItemNoLang("fillet_bucket", () -> new FilletBucketItem(new Item.Properties()));

    public static final DeferredItem<Item> PIPSQUEAK_SPAWN_EGG = registerSpawnEggItem("pipsqueak", OFEntities.PIPSQUEAK, 0x5d3d32, 0x9a2222);
    public static final DeferredItem<Item> TUNING_FORK = registerItem("tuning_fork", () -> new TuningForkItem(new Item.Properties().durability(1024).rarity(Rarity.UNCOMMON).attributes(TuningForkItem.createAttributes())));
    public static final DeferredItem<Item> TACHI = registerItem("tachi", () -> new TachiItem(OFItemTiers.TACHI, new Item.Properties().attributes(SwordItem.createAttributes(OFItemTiers.TACHI, 4.0F, -2.4F)).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> SACRIFICIAL_SICKLE = registerItem("sacrificial_sickle", () -> new SacrificialSickleItem(new Item.Properties().attributes(SacrificialSickleItem.createAttributes()).rarity(Rarity.UNCOMMON)));

    //mageslop
    public static final DeferredItem<Item> GRASPER_SPAWN_EGG = registerSpawnEggItem("grasper", OFEntities.GRASPER, 0x293c3b, 0xac8e16);
    public static final DeferredItem<Item> CURSED_RING = registerItem("cursed_ring", () -> new CurioItem(new Item.Properties(), OFCurioDefinitions.CURSED_RING));
    public static final DeferredItem<Item> CURSED_RINGLINE = registerItem("cursed_ringline", () -> new CursedRinglineItem(new Item.Properties().stacksTo(1).rarity(OFEnumProxy.RARITY_SPECTRAL.getValue())));
    public static final DeferredItem<Item> DISABLED_CURSED_RINGLINE = registerItemNoLang("disabled_cursed_ringline", () -> new DisabledItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> GRELL_SPAWN_EGG = registerSpawnEggItem("grell", OFEntities.GRELL, 0xe0aac4, 0x6a2d6b);
    public static final DeferredItem<Item> MANIA = registerItem("mania", () -> new ManiaItem(new Item.Properties().durability(1024).rarity(OFEnumProxy.RARITY_SPECTRAL.getValue())));

    //cherry grove enemy section
    public static final DeferredItem<Item> PARASOUL_SPAWN_EGG = registerSpawnEggItem("parasoul", OFEntities.PARASOUL, 0xf08a3e, 0xde3ca5);
    public static final DeferredItem<Item> SAKE = registerItem("sake", () -> new SakeItem(new Item.Properties()));

    //materials
    public static final DeferredItem<Item> FIRING_MECHANISM = registerItem("firing_mechanism", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> BUG_BITS = registerItem("bug_bits", () -> new Item(new Item.Properties().food(OFFoodProperties.BUG_BITS)));

    //misc items
    public static final DeferredItem<Item> CRACKSHOT = registerItem("crackshot", () -> new CrackshotItem(new Item.Properties()));
    public static final DeferredItem<Item> JAEGER = registerItem("jaeger", () -> new JaegerItem(new Item.Properties()));
    public static final DeferredItem<Item> BOOMSTICK = registerItem("boomstick", () -> new BoomstickItem(new Item.Properties()));
    public static final DeferredItem<Item> GORLOFF = registerItem("gorloff", () -> new GorloffItem(new Item.Properties()));

    public static final DeferredItem<Item> EMERALD_SWORD = registerItem("emerald_sword", () -> new SinewSwordItem(OFToolDefinitions.EMERALD, 3.0F, -2.4F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> EMERALD_PICKAXE = registerItem("emerald_pickaxe", () -> new SinewPickaxeItem(OFToolDefinitions.EMERALD, 1.0F, -2.8F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> EMERALD_AXE = registerItem("emerald_axe", () -> new SinewAxeItem(OFToolDefinitions.EMERALD, 5.0F, -3.0F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> EMERALD_SHOVEL = registerItem("emerald_shovel", () -> new SinewShovelItem(OFToolDefinitions.EMERALD, 1.5F, -3.0F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> EMERALD_HOE = registerItem("emerald_hoe", () -> new SinewHoeItem(OFToolDefinitions.EMERALD, -3.0F, 0.0F, new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> EMERALD_MASK = registerItem("emerald_mask", () -> new SkinLayerHidingArmorItem(Type.HELMET, new Item.Properties().rarity(Rarity.UNCOMMON).durability(Type.HELMET.getDurability(33)), OFArmorDefinitions.EMERALD_ARMOR));
    public static final DeferredItem<Item> EMERALD_CHESTPLATE = registerItem("emerald_chestplate", () -> new SkinLayerHidingArmorItem(Type.CHESTPLATE, new Item.Properties().rarity(Rarity.UNCOMMON).durability(Type.CHESTPLATE.getDurability(33)), OFArmorDefinitions.EMERALD_ARMOR));
    public static final DeferredItem<Item> EMERALD_LEGGINGS = registerItem("emerald_leggings", () -> new SkinLayerHidingArmorItem(Type.LEGGINGS, new Item.Properties().rarity(Rarity.UNCOMMON).durability(Type.LEGGINGS.getDurability(33)), OFArmorDefinitions.EMERALD_ARMOR));
    public static final DeferredItem<Item> EMERALD_BOOTS = registerItem("emerald_boots", () -> new SkinLayerHidingArmorItem(Type.BOOTS, new Item.Properties().rarity(Rarity.UNCOMMON).durability(Type.BOOTS.getDurability(33)), OFArmorDefinitions.EMERALD_ARMOR));

    public static final DeferredItem<Item> LAPIS_LAZULI_SWORD = registerItem("lapis_lazuli_sword", () -> new SinewSwordItem(OFToolDefinitions.LAPIS_LAZULI, 3.0F, -2.4F, new Item.Properties()));
    public static final DeferredItem<Item> LAPIS_LAZULI_PICKAXE = registerItem("lapis_lazuli_pickaxe", () -> new SinewPickaxeItem(OFToolDefinitions.LAPIS_LAZULI, 1.0F, -2.8F, new Item.Properties()));
    public static final DeferredItem<Item> LAPIS_LAZULI_AXE = registerItem("lapis_lazuli_axe", () -> new SinewAxeItem(OFToolDefinitions.LAPIS_LAZULI, 6.0F, -3.1F, new Item.Properties()));
    public static final DeferredItem<Item> LAPIS_LAZULI_SHOVEL = registerItem("lapis_lazuli_shovel", () -> new SinewShovelItem(OFToolDefinitions.LAPIS_LAZULI, 1.5F, -3.0F, new Item.Properties()));
    public static final DeferredItem<Item> LAPIS_LAZULI_HOE = registerItem("lapis_lazuli_hoe", () -> new SinewHoeItem(OFToolDefinitions.LAPIS_LAZULI, 0.0F, -1.0F, new Item.Properties()));

    public static final DeferredItem<Item> REPAIR_KIT = registerItem("repair_kit", () -> new RepairKitItem(new Item.Properties().stacksTo(16)));

    //misc ammo
    public static final DeferredItem<Item> SHOT_STONE_BULLET = registerItem("shot_stone_bullet", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOT_IRON_BULLET = registerItem("shot_iron_bullet", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOT_PRECISION_BULLET = registerItem("shot_precision_bullet", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> STONE_BULLET = registerItem("stone_bullet", () -> new Item(new Item.Properties().component(OFDataComponents.BULLET.get(), new BulletComponent(SHOT_STONE_BULLET.toStack(), 0.8F, 1.2F, 0.8F))));
    public static final DeferredItem<Item> IRON_BULLET = registerItem("iron_bullet", () -> new Item(new Item.Properties().component(OFDataComponents.BULLET.get(), new BulletComponent(SHOT_IRON_BULLET.toStack(), 1.0F, 1.0F, 1.0F))));
    public static final DeferredItem<Item> PRECISION_BULLET = registerItem("precision_bullet", () -> new Item(new Item.Properties().component(OFDataComponents.BULLET.get(), new BulletComponent(SHOT_PRECISION_BULLET.toStack(), 1.2F, 0.8F, 1.2F))));

    //trinket
    public static final DeferredItem<Item> RELIC_FEATHER = registerItem("relic_feather", () -> new RelicFeatherItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.RELIC_FEATHER));
    public static final DeferredItem<Item> ENCHANTED_CHISEL = registerItem("enchanted_chisel", () -> new CurioItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.ENCHANTED_CHISEL));
    public static final DeferredItem<Item> POT_OF_GREEN = registerItem("pot_of_green", () -> new CurioItem(new Item.Properties().rarity(Rarity.RARE), OFCurioDefinitions.POT_OF_GREEN));
    public static final DeferredItem<Item> THORNY_BRACELET = registerItem("thorny_bracelet", () -> new CurioItem(new Item.Properties(), OFCurioDefinitions.THORNY_BRACELET));
    public static final DeferredItem<Item> RANGER_MANUAL = registerItem("ranger_manual", () -> new CurioItem(new Item.Properties(), OFCurioDefinitions.RANGER_MANUAL));
    public static final DeferredItem<Item> SHARPSHOOTER_COIN = registerItem("sharpshooter_coin", () -> new CurioItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.SHARPSHOOTER_COIN));
    public static final DeferredItem<Item> TEAR_OF_AQUARIUS = registerItem("tear_of_aquarius", () -> new CurioItem(new Item.Properties().rarity(Rarity.RARE), OFCurioDefinitions.TEAR_OF_AQUARIUS));
    public static final DeferredItem<Item> BLACK_BELT = registerItem("black_belt", () -> new CurioItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.BLACK_BELT));
    public static final DeferredItem<Item> BLOOD_AMULET = registerItem("blood_amulet", () -> new CurioItem(new Item.Properties().rarity(Rarity.RARE), OFCurioDefinitions.BLOOD_AMULET));
    public static final DeferredItem<Item> URANIUM_KNUCKLES = registerItem("uranium_knuckles", () -> new CurioItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.URANIUM_KNUCKLES));
    public static final DeferredItem<Item> MOMENTUM_GAUNTLET = registerItem("momentum_gauntlet", () -> new MomentumGauntletItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.MOMENTUM_GAUNTLET));
    public static final DeferredItem<Item> LUCKY_TACKLEBOX = registerItem("lucky_tacklebox", () -> new CurioItem(new Item.Properties(), OFCurioDefinitions.LUCKY_TACKLEBOX));
    public static final DeferredItem<Item> SLIMY_SHIELD = registerItem("slimy_shield", () -> new CurioItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.SLIMY_SHIELD));
    public static final DeferredItem<Item> STALKER_GLOVES = registerItem("stalker_gloves", () -> new CurioItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.STALKER_GLOVES));
    public static final DeferredItem<Item> MUNITIONS_BOX = registerItem("munitions_box", () -> new CurioItem(new Item.Properties(), OFCurioDefinitions.MUNITIONS_BOX));
    public static final DeferredItem<Item> MOON_SHOES = registerItem("moon_shoes", () -> new MoonShoesItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredItem<Item> WATER_WALKERS = registerItem("water_walkers", () -> new FluidWalkerItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.WATER_WALKERS, FluidTags.WATER));
    public static final DeferredItem<Item> FIREPROOF_SHOES = registerItem("fireproof_shoes", () -> new FluidWalkerItem(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant(), OFCurioDefinitions.FIREPROOF_SHOES, FluidTags.LAVA));
    public static final DeferredItem<Item> COMBO_BOOTS = registerItem("combo_boots", () -> new ComboBootsItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    //Permanent Upgrades
    public static final DeferredItem<Item> CRYSTALLIZED_HEART = registerItem("crystallized_heart", () -> new CrystallizedHeartItem(new Item.Properties().stacksTo(64).rarity(Rarity.EPIC).food(OFFoodProperties.CRYSTALLIZED_HEART)));

    //Spectral stuff (not including cherry grove)
    public static final DeferredItem<Item> SPECTRAL_GOGGLES = registerItem("spectral_goggles", () -> new SpectralGogglesItem(new Item.Properties().rarity(Rarity.UNCOMMON), OFCurioDefinitions.SPECTRAL_GOGGLES));
    public static final DeferredItem<Item> GHOST_SPAWN_EGG = registerSpawnEggItem("ghost", OFEntities.GHOST, 0x1f2433, 0x9ee0cf);
    public static final DeferredItem<Item> ROAMER_SPAWN_EGG = registerSpawnEggItem("roamer", OFEntities.ROAMER, 0x0d0e04, 0xe44928);
    public static final DeferredItem<Item> HAUNT_SPAWN_EGG = registerSpawnEggItem("haunt", OFEntities.HAUNT, 0x90a9a1, 0x2d2e49);
    public static final DeferredItem<Item> ECTOPLASM = registerItem("ectoplasm", () -> new EctoplasmItem(new Item.Properties().rarity(OFEnumProxy.RARITY_SPECTRAL.getValue())));
    public static final DeferredItem<Item> SPECTRAL_CLEAVER = registerItem("spectral_cleaver", () -> new SpectralCleaverItem(OFItemTiers.SPECTRAL_CLEAVER, new Item.Properties().attributes(SwordItem.createAttributes(OFItemTiers.SPECTRAL_CLEAVER, 3.5F, -2.4F)).rarity(OFEnumProxy.RARITY_SPECTRAL.getValue())));
    public static final DeferredItem<Item> HERO_SWORD = registerItem("hero_sword", () -> new HeroSwordItem(OFItemTiers.HERO_SWORD, new Item.Properties().attributes(SwordItem.createAttributes(OFItemTiers.HERO_SWORD, 3.0F, -2.4F)).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> SPECTRAL_SHIELD = registerItem("spectral_shield", () -> new SpectralShieldItem(new Item.Properties().durability(672).rarity(OFEnumProxy.RARITY_SPECTRAL.getValue())));

    public static final DeferredItem<Item> IRIDESCENT_ESSENCE = registerItem("iridescent_essence", () -> new Item(new Item.Properties().rarity(OFEnumProxy.RARITY_IRIDESCENT.getValue())));
    public static final DeferredItem<Item> BOTTOMLESS_WATER_BUCKET = registerItem("bottomless_water_bucket", () -> new BottomlessBucketItem(Fluids.WATER, new Item.Properties().rarity(OFEnumProxy.RARITY_IRIDESCENT.getValue())));
    public static final DeferredItem<Item> BOTTOMLESS_LAVA_BUCKET = registerItem("bottomless_lava_bucket", () -> new BottomlessBucketItem(Fluids.LAVA, new Item.Properties().rarity(OFEnumProxy.RARITY_IRIDESCENT.getValue())));

    private static <I extends Item> DeferredItem<I> registerItem(String name, Supplier<? extends I> supplier) {
        DeferredItem<I> item = ITEM.register(name, supplier);
        ITEM_TRANSLATIONS.add(item);
        return item;
    }

    private static <I extends Item> DeferredItem<I> registerItemNoLang(String name, Supplier<? extends I> supplier) {
        return ITEM.register(name, supplier);
    }

    private static DeferredItem<Item> registerSpawnEggItem(String name, Supplier<? extends EntityType<? extends Mob>> type, int baseColor, int spotColor) {
        return registerItem(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, baseColor, spotColor, new Item.Properties()));
    }
}