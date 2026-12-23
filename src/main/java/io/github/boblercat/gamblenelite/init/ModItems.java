package io.github.boblercat.gamblenelite.init;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.item.ItemGilverArmor;
import io.github.boblercat.gamblenelite.item.ItemMetalAxe;
import io.github.boblercat.gamblenelite.item.ItemMetalHoe;
import io.github.boblercat.gamblenelite.item.ItemMetalPickaxe;
import io.github.boblercat.gamblenelite.item.ItemMetalShovel;
import io.github.boblercat.gamblenelite.item.ItemMetalSword;
import io.github.boblercat.gamblenelite.item.ItemSilverArmor;
import io.github.boblercat.gamblenelite.item.ToolMetal;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ModItems {

    /** Filled by {@link #setup}, so it must stay above the item fields. */
    private static final List<Item> ITEMS = new ArrayList<>();

    // Materials
    public static final Item SILVER_ORE = setup(new ItemBlock(ModBlocks.SILVER_ORE), "silver_ore");
    public static final Item SILVER_INGOT = setup(new Item(), "silver_ingot");
    public static final Item GILVER_INGOT = setup(new Item(), "gilver_ingot");

    // Silver gear
    public static final Item SILVER_SWORD = setup(new ItemMetalSword(ToolMetal.SILVER), "silver_sword");
    public static final Item SILVER_PICKAXE = setup(new ItemMetalPickaxe(ToolMetal.SILVER), "silver_pickaxe");
    public static final Item SILVER_AXE = setup(new ItemMetalAxe(ToolMetal.SILVER), "silver_axe");
    public static final Item SILVER_SHOVEL = setup(new ItemMetalShovel(ToolMetal.SILVER), "silver_shovel");
    public static final Item SILVER_HOE = setup(new ItemMetalHoe(ToolMetal.SILVER), "silver_hoe");
    public static final Item SILVER_HELMET = setup(new ItemSilverArmor(EntityEquipmentSlot.HEAD), "silver_helmet");
    public static final Item SILVER_CHESTPLATE = setup(new ItemSilverArmor(EntityEquipmentSlot.CHEST), "silver_chestplate");
    public static final Item SILVER_LEGGINGS = setup(new ItemSilverArmor(EntityEquipmentSlot.LEGS), "silver_leggings");
    public static final Item SILVER_BOOTS = setup(new ItemSilverArmor(EntityEquipmentSlot.FEET), "silver_boots");

    // Gilver gear
    public static final Item GILVER_SWORD = setup(new ItemMetalSword(ToolMetal.GILVER), "gilver_sword");
    public static final Item GILVER_PICKAXE = setup(new ItemMetalPickaxe(ToolMetal.GILVER), "gilver_pickaxe");
    public static final Item GILVER_AXE = setup(new ItemMetalAxe(ToolMetal.GILVER), "gilver_axe");
    public static final Item GILVER_SHOVEL = setup(new ItemMetalShovel(ToolMetal.GILVER), "gilver_shovel");
    public static final Item GILVER_HOE = setup(new ItemMetalHoe(ToolMetal.GILVER), "gilver_hoe");
    public static final Item GILVER_HELMET = setup(new ItemGilverArmor(EntityEquipmentSlot.HEAD), "gilver_helmet");
    public static final Item GILVER_CHESTPLATE = setup(new ItemGilverArmor(EntityEquipmentSlot.CHEST), "gilver_chestplate");
    public static final Item GILVER_LEGGINGS = setup(new ItemGilverArmor(EntityEquipmentSlot.LEGS), "gilver_leggings");
    public static final Item GILVER_BOOTS = setup(new ItemGilverArmor(EntityEquipmentSlot.FEET), "gilver_boots");

    // Chips, worst to best
    public static final Item WHITE_CHIP = setup(new Item(), "white_chip");
    public static final Item RED_CHIP = setup(new Item(), "red_chip");
    public static final Item BLUE_CHIP = setup(new Item(), "blue_chip");
    public static final Item GREEN_CHIP = setup(new Item(), "green_chip");
    public static final Item BLACK_CHIP = setup(new Item(), "black_chip");

    // Slot extenders, in the order they must be applied
    public static final Item SMALL_BLIND = setup(new Item(), "small_blind");
    public static final Item LARGE_BLIND = setup(new Item(), "large_blind");
    public static final Item FLOP = setup(new Item(), "flop");
    public static final Item TURN = setup(new Item(), "turn");
    public static final Item RIVER = setup(new Item(), "river");

    // Slot Machine
    public static final Item SLOT_MACHINE = setup(new ItemBlock(ModBlocks.SLOT_MACHINE), "slot_machine");
    public static final Item STAKED_BOOK = setup(new Item().setMaxStackSize(1), "staked_book");

    // Chips Maker
    public static final Item CHIPS_MAKER = setup(new ItemBlock(ModBlocks.CHIPS_MAKER), "chips_maker");

    // Ante Reader
    public static final Item ANTE_READER = setup(new ItemBlock(ModBlocks.ANTE_READER), "ante_reader");

    private ModItems() {
    }

    private static Item setup(Item item, String name) {
        item.setRegistryName(new ResourceLocation(Tags.MOD_ID, name));
        item.setTranslationKey(Tags.MOD_ID + "." + name);
        item.setCreativeTab(ModCreativeTab.TAB);
        ITEMS.add(item);
        return item;
    }

    /** Every item in the mod, in creative tab order. */
    public static List<Item> all() {
        return Collections.unmodifiableList(ITEMS);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        for (Item item : ITEMS) {
            event.getRegistry().register(item);
        }

        OreDictionary.registerOre("oreSilver", SILVER_ORE);
        OreDictionary.registerOre("ingotSilver", SILVER_INGOT);
        OreDictionary.registerOre("ingotGilver", GILVER_INGOT);
    }

}
