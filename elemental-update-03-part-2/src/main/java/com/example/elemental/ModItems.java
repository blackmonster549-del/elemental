package com.example.elemental;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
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


    // Три базовые способности для каждого из шести элементальных классов.
    public static final DeferredItem<SkillItem> PYRO_BOLT = elementalSkill("pyro_bolt", PlayerClass.PYROMANCER, 1, 100);
    public static final DeferredItem<SkillItem> PYRO_DASH = elementalSkill("pyro_dash", PlayerClass.PYROMANCER, 2, 180);
    public static final DeferredItem<SkillItem> PYRO_NOVA = elementalSkill("pyro_nova", PlayerClass.PYROMANCER, 3, 300);
    public static final DeferredItem<SkillItem> HYDRO_JET = elementalSkill("hydro_jet", PlayerClass.HYDRO, 1, 100);
    public static final DeferredItem<SkillItem> HYDRO_CURRENT = elementalSkill("hydro_current", PlayerClass.HYDRO, 2, 180);
    public static final DeferredItem<SkillItem> HYDRO_TIDAL = elementalSkill("hydro_tidal", PlayerClass.HYDRO, 3, 300);
    public static final DeferredItem<SkillItem> CRYO_SHARD = elementalSkill("cryo_shard", PlayerClass.CRYO, 1, 100);
    public static final DeferredItem<SkillItem> CRYO_STEP = elementalSkill("cryo_step", PlayerClass.CRYO, 2, 180);
    public static final DeferredItem<SkillItem> CRYO_BLIZZARD = elementalSkill("cryo_blizzard", PlayerClass.CRYO, 3, 300);
    public static final DeferredItem<SkillItem> ELECTRO_BOLT = elementalSkill("electro_bolt", PlayerClass.ELECTRO, 1, 100);
    public static final DeferredItem<SkillItem> ELECTRO_SURGE = elementalSkill("electro_surge", PlayerClass.ELECTRO, 2, 180);
    public static final DeferredItem<SkillItem> ELECTRO_STORM = elementalSkill("electro_storm", PlayerClass.ELECTRO, 3, 300);
    public static final DeferredItem<SkillItem> TERRA_SPIKE = elementalSkill("terra_spike", PlayerClass.TERRA, 1, 100);
    public static final DeferredItem<SkillItem> TERRA_ROOTS = elementalSkill("terra_roots", PlayerClass.TERRA, 2, 180);
    public static final DeferredItem<SkillItem> TERRA_QUAKE = elementalSkill("terra_quake", PlayerClass.TERRA, 3, 300);
    public static final DeferredItem<SkillItem> TECHNO_PULSE = elementalSkill("techno_pulse", PlayerClass.TECHNO, 1, 100);
    public static final DeferredItem<SkillItem> TECHNO_DRONE = elementalSkill("techno_drone", PlayerClass.TECHNO, 2, 180);
    public static final DeferredItem<SkillItem> TECHNO_OVERDRIVE = elementalSkill("techno_overdrive", PlayerClass.TECHNO, 3, 300);

    private static DeferredItem<SkillItem> elementalSkill(String id, PlayerClass cls, int ability, int cooldown) {
        return ITEMS.register(id, () -> new SkillItem(cls, cooldown, player -> ClassSkills.elemental(player, cls.element(), ability)));
    }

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

    public static boolean isArmor(Item item) {
        return item instanceof ArmorItem;
    }

    public static boolean isWeapon(Item item) {
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof BowItem
                || item instanceof StaffItem || item instanceof ArcaneStaffItem;
    }

    public static boolean isMisc(Item item) {
        return !(item instanceof ArmorItem) && !isWeapon(item)
                && !(item instanceof SkillItem) && !(item instanceof ClassBookItem);
    }

    private static Item item(String id) {
        return ITEMS.getEntries().stream().filter(entry -> entry.getId().getPath().equals(id))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing item: " + id)).get();
    }

    public static List<Item> kit(PlayerClass playerClass) {
        return switch (playerClass) {
            case PYROMANCER -> List.of(item("fire_staff"), item("fire_sword"), PYRO_BOLT.get(), PYRO_DASH.get(), PYRO_NOVA.get(),
                    item("fire_helmet"), item("fire_chestplate"), item("fire_leggings"), item("fire_boots"));
            case HYDRO -> List.of(item("water_staff"), item("water_sword"), HYDRO_JET.get(), HYDRO_CURRENT.get(), HYDRO_TIDAL.get(),
                    item("water_helmet"), item("water_chestplate"), item("water_leggings"), item("water_boots"));
            case CRYO -> List.of(item("ice_staff"), item("ice_sword"), CRYO_SHARD.get(), CRYO_STEP.get(), CRYO_BLIZZARD.get(),
                    item("ice_helmet"), item("ice_chestplate"), item("ice_leggings"), item("ice_boots"));
            case ELECTRO -> List.of(item("lightning_staff"), item("lightning_sword"), ELECTRO_BOLT.get(), ELECTRO_SURGE.get(), ELECTRO_STORM.get(),
                    item("lightning_helmet"), item("lightning_chestplate"), item("lightning_leggings"), item("lightning_boots"));
            case TERRA -> List.of(item("earth_staff"), item("earth_sword"), TERRA_SPIKE.get(), TERRA_ROOTS.get(), TERRA_QUAKE.get(),
                    item("earth_helmet"), item("earth_chestplate"), item("earth_leggings"), item("earth_boots"));
            case TECHNO -> List.of(item("tech_staff"), item("tech_sword"), TECHNO_PULSE.get(), TECHNO_DRONE.get(), TECHNO_OVERDRIVE.get(),
                    item("tech_helmet"), item("tech_chestplate"), item("tech_leggings"), item("tech_boots"));
            case WARRIOR -> List.of(CLAYMORE.get(), BATTLE_AXE.get(), LEAP_ORB.get(), DASH_ORB.get(), WALL_ORB.get());
            case RANGER -> List.of(HUNTER_BOW.get(), VOLLEY_ORB.get(), TUMBLE_ORB.get(), TRAP_ORB.get(), Items.ARROW);
            case MAGE -> List.of(ARCANE_STAFF.get(), BURST_ORB.get(), BLINK_ORB.get(), BARRIER_ORB.get());
            case ROGUE -> List.of(DAGGER.get(), STRIKE_ORB.get(), SHADOW_ORB.get(), SMOKE_ORB.get());
        };
    }

    public static final DeferredItem<ClassBookItem> WARRIOR_BOOK =
            ITEMS.register("warrior_book", () -> new ClassBookItem(PlayerClass.WARRIOR));
    public static final DeferredItem<ClassBookItem> RANGER_BOOK =
            ITEMS.register("ranger_book", () -> new ClassBookItem(PlayerClass.RANGER));
    public static final DeferredItem<ClassBookItem> MAGE_BOOK =
            ITEMS.register("mage_book", () -> new ClassBookItem(PlayerClass.MAGE));
    public static final DeferredItem<ClassBookItem> ROGUE_BOOK =
            ITEMS.register("rogue_book", () -> new ClassBookItem(PlayerClass.ROGUE));


    public static final DeferredItem<ClassBookItem> PYROMANCER_BOOK = ITEMS.register("pyromancer_book", () -> new ClassBookItem(PlayerClass.PYROMANCER));
    public static final DeferredItem<ClassBookItem> HYDRO_BOOK = ITEMS.register("hydro_book", () -> new ClassBookItem(PlayerClass.HYDRO));
    public static final DeferredItem<ClassBookItem> CRYO_BOOK = ITEMS.register("cryo_book", () -> new ClassBookItem(PlayerClass.CRYO));
    public static final DeferredItem<ClassBookItem> ELECTRO_BOOK = ITEMS.register("electro_book", () -> new ClassBookItem(PlayerClass.ELECTRO));
    public static final DeferredItem<ClassBookItem> TERRA_BOOK = ITEMS.register("terra_book", () -> new ClassBookItem(PlayerClass.TERRA));
    public static final DeferredItem<ClassBookItem> TECHNO_BOOK = ITEMS.register("techno_book", () -> new ClassBookItem(PlayerClass.TECHNO));

    static {
        for (Element element : Element.values()) {
            String name = element.name().toLowerCase(Locale.ROOT);
            Holder<ArmorMaterial> material = MATERIALS.register(name, () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8,
                            ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3),
                    15, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.of(Items.DIAMOND),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Elemental.ID, name))),
                    2.0F, 0.0F));
            ITEMS.register(name + "_sword", () -> new ElementSword(element, TIER));
            ITEMS.register(name + "_staff", () -> new StaffItem(element));
            for (ArmorItem.Type type : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE,
                    ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) {
                ITEMS.register(name + "_" + type.getName(), () -> new ElementArmor(element, material, type));
            }
        }
    }
}
