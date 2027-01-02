package com.example.elemental;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Elemental.ID);
    public static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Elemental.ID);

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Elemental.ID);
    public static final DeferredBlock<MagicObsidianBlock> MAGIC_OBSIDIAN = BLOCKS.register("magic_obsidian",
            () -> new MagicObsidianBlock(BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F)
                    .sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noLootTable()));

    public static final DeferredItem<SkillItem> LEAP_ORB = ITEMS.register("leap_orb",
            () -> new SkillItem(PlayerClass.WARRIOR, 160, WarriorSkills::leap));
    public static final DeferredItem<SkillItem> DASH_ORB = ITEMS.register("dash_orb",
            () -> new SkillItem(PlayerClass.WARRIOR, 100, WarriorSkills::dash));
    public static final DeferredItem<SkillItem> WALL_ORB = ITEMS.register("wall_orb",
            () -> new SkillItem(PlayerClass.WARRIOR, 300, WarriorSkills::wall));

    public static final DeferredItem<SkillItem> VOLLEY_ORB = ITEMS.register("volley_orb",
            () -> new SkillItem(PlayerClass.RANGER, 140, ClassSkills::volley));
    public static final DeferredItem<SkillItem> TUMBLE_ORB = ITEMS.register("tumble_orb",
            () -> new SkillItem(PlayerClass.RANGER, 100, ClassSkills::tumble));
    public static final DeferredItem<SkillItem> TRAP_ORB = ITEMS.register("trap_orb",
            () -> new SkillItem(PlayerClass.RANGER, 300, ClassSkills::trap));
    public static final DeferredItem<SkillItem> BURST_ORB = ITEMS.register("burst_orb",
            () -> new SkillItem(PlayerClass.MAGE, 160, ClassSkills::burst));
    public static final DeferredItem<SkillItem> BLINK_ORB = ITEMS.register("blink_orb",
            () -> new SkillItem(PlayerClass.MAGE, 120, ClassSkills::blink));
    public static final DeferredItem<SkillItem> BARRIER_ORB = ITEMS.register("barrier_orb",
            () -> new SkillItem(PlayerClass.MAGE, 360, ClassSkills::barrier));
    public static final DeferredItem<SkillItem> STRIKE_ORB = ITEMS.register("strike_orb",
            () -> new SkillItem(PlayerClass.ROGUE, 160, ClassSkills::shadowStrike));
    public static final DeferredItem<SkillItem> SHADOW_ORB = ITEMS.register("shadow_orb",
            () -> new SkillItem(PlayerClass.ROGUE, 80, ClassSkills::shadowDash));
    public static final DeferredItem<SkillItem> SMOKE_ORB = ITEMS.register("smoke_orb",
            () -> new SkillItem(PlayerClass.ROGUE, 360, ClassSkills::smoke));

    private static final Tier TIER = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            1800, 8.0F, 4.0F, 15, () -> Ingredient.of(Items.DIAMOND));

    public static final DeferredItem<SwordItem> CLAYMORE = ITEMS.register("claymore", () -> new SwordItem(TIER,
            new Item.Properties().attributes(SwordItem.createAttributes(TIER, 6, -3.0F))));
    public static final DeferredItem<AxeItem> BATTLE_AXE = ITEMS.register("battle_axe", () -> new AxeItem(TIER,
            new Item.Properties().attributes(AxeItem.createAttributes(TIER, 7.0F, -3.1F))));
    public static final DeferredItem<ClassBow> HUNTER_BOW = ITEMS.register("hunter_bow", ClassBow::new);
    public static final DeferredItem<ArcaneStaffItem> ARCANE_STAFF =
            ITEMS.register("arcane_staff", ArcaneStaffItem::new);
    public static final DeferredItem<DaggerItem> DAGGER = ITEMS.register("shadow_dagger", () -> new DaggerItem(TIER));

    private static final Map<PlayerClass, List<DeferredItem<RangedWeaponItem>>> RANGED =
            new EnumMap<>(PlayerClass.class);

    private static final Map<PlayerClass, List<DeferredItem<SkillItem>>> ELEMENT_SKILLS =
            new EnumMap<>(PlayerClass.class);

    private static void skill(PlayerClass playerClass, String name, int cooldown, SkillItem.Skill skill) {
        ELEMENT_SKILLS.computeIfAbsent(playerClass, k -> new ArrayList<>())
                .add(ITEMS.register(name, () -> new SkillItem(playerClass, cooldown, skill)));
    }

    private static void ranged(PlayerClass playerClass, String name, int cooldown, int charge, boolean bow,
            RangedWeaponItem.Shot shot) {
        RANGED.computeIfAbsent(playerClass, k -> new ArrayList<>())
                .add(ITEMS.register(name, () -> new RangedWeaponItem(cooldown, charge, bow, shot)));
    }

    private static Item item(String name) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(Elemental.ID, name));
    }

    public static List<Item> kit(PlayerClass playerClass) {
        List<Item> kit = new ArrayList<>();
        String set = playerClass.element.id();
        switch (playerClass) {
            case WARRIOR -> kit.addAll(List.of(CLAYMORE.get(), BATTLE_AXE.get(), LEAP_ORB.get(), DASH_ORB.get(),
                    WALL_ORB.get()));
            case RANGER -> kit.addAll(List.of(HUNTER_BOW.get(), VOLLEY_ORB.get(), TUMBLE_ORB.get(), TRAP_ORB.get(),
                    Items.ARROW));
            case MAGE -> kit.addAll(List.of(ARCANE_STAFF.get(), BURST_ORB.get(), BLINK_ORB.get(),
                    BARRIER_ORB.get()));
            case ROGUE -> kit.addAll(List.of(DAGGER.get(), STRIKE_ORB.get(), SHADOW_ORB.get(), SMOKE_ORB.get()));
            default -> {
                kit.add(item(set + "_sword"));
                kit.add(item(set + "_staff"));
                RANGED.get(playerClass).forEach(weapon -> kit.add(weapon.get()));
                ELEMENT_SKILLS.get(playerClass).forEach(orb -> kit.add(orb.get()));
            }
        }
        for (String part : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
            kit.add(item(set + "_" + part));
        }
        return kit;
    }

    static {
        ranged(PlayerClass.PYRO, "flame_pistol", 12, 0, false, RangedWeapons::flamePistol);
        ranged(PlayerClass.PYRO, "ember_bow", 15, 20, true, RangedWeapons::emberBow);
        ranged(PlayerClass.HYDRO, "water_blaster", 5, 0, false, RangedWeapons::waterBlaster);
        ranged(PlayerClass.HYDRO, "tide_crossbow", 25, 0, false, RangedWeapons::tideCrossbow);
        ranged(PlayerClass.CRYO, "frost_bow", 10, 20, true, RangedWeapons::frostBow);
        ranged(PlayerClass.CRYO, "shard_crossbow", 25, 0, false, RangedWeapons::shardCrossbow);
        ranged(PlayerClass.ELECTRO, "tesla_gun", 16, 0, false, RangedWeapons::teslaGun);
        ranged(PlayerClass.ELECTRO, "storm_bow", 15, 20, true, RangedWeapons::stormBow);
        ranged(PlayerClass.TERRA, "thorn_bow", 10, 20, true, RangedWeapons::thornBow);
        ranged(PlayerClass.TERRA, "stone_sling", 22, 0, false, RangedWeapons::stoneSling);
        ranged(PlayerClass.TECHNO, "blaster", 6, 0, false, RangedWeapons::blaster);
        ranged(PlayerClass.TECHNO, "rail_rifle", 50, 30, false, RangedWeapons::railRifle);
        ranged(PlayerClass.BOMBER, "grenade_launcher", 20, 0, false, RangedWeapons::grenadeLauncher);
        ranged(PlayerClass.BOMBER, "bazooka", 60, 30, false, RangedWeapons::bazooka);
        skill(PlayerClass.BOMBER, "drill_orb", 240, BomberSkills::drill);
        skill(PlayerClass.BOMBER, "blast_orb", 120, BomberSkills::blastJump);
        skill(PlayerClass.BOMBER, "mine_orb", 360, BomberSkills::mines);
        skill(PlayerClass.PYRO, "fireball_orb", 140, ElementSkills::fireball);
        skill(PlayerClass.PYRO, "fire_dash_orb", 100, ElementSkills::fireDash);
        skill(PlayerClass.PYRO, "fire_ring_orb", 360, ElementSkills::fireRing);
        skill(PlayerClass.HYDRO, "geyser_orb", 140, ElementSkills::geyser);
        skill(PlayerClass.HYDRO, "wave_orb", 100, ElementSkills::waveDash);
        skill(PlayerClass.HYDRO, "water_shield_orb", 360, ElementSkills::waterShield);
        skill(PlayerClass.CRYO, "lance_orb", 140, ElementSkills::iceLances);
        skill(PlayerClass.CRYO, "slide_orb", 100, ElementSkills::iceSlide);
        skill(PlayerClass.CRYO, "ice_shell_orb", 360, ElementSkills::iceShell);
        skill(PlayerClass.ELECTRO, "chain_orb", 140, ElementSkills::chainLightning);
        skill(PlayerClass.ELECTRO, "step_orb", 120, ElementSkills::lightningStep);
        skill(PlayerClass.ELECTRO, "static_orb", 360, ElementSkills::staticField);
        skill(PlayerClass.TERRA, "spike_orb", 140, ElementSkills::spikes);
        skill(PlayerClass.TERRA, "vine_orb", 120, ElementSkills::vineLeap);
        skill(PlayerClass.TERRA, "nature_orb", 400, ElementSkills::natureShield);
        skill(PlayerClass.TECHNO, "rocket_orb", 140, ElementSkills::rocket);
        skill(PlayerClass.TECHNO, "jetpack_orb", 160, ElementSkills::jetpack);
        skill(PlayerClass.TECHNO, "dome_orb", 400, ElementSkills::dome);
        for (PlayerClass playerClass : PlayerClass.values()) {
            ITEMS.register(playerClass.id() + "_book", () -> new ClassBookItem(playerClass));
        }
        for (Element element : Element.values()) {
            String name = element.id();
            Holder<ArmorMaterial> material = MATERIALS.register(name, () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8,
                            ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3),
                    15, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.of(Items.DIAMOND),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Elemental.ID, name))),
                    2.0F, 0.0F));
            if (element.elemental()) {
                ITEMS.register(name + "_sword", () -> new ElementSword(element, TIER));
                ITEMS.register(name + "_staff", () -> new StaffItem(element));
            }
            for (ArmorItem.Type type : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE,
                    ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) {
                ITEMS.register(name + "_" + type.getName(), () -> new ElementArmor(element, material, type));
            }
        }
    }
}
