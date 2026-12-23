package io.github.boblercat.gamblenelite.item;

import com.google.common.collect.Multimap;
import io.github.boblercat.gamblenelite.Tags;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

import java.util.UUID;

/** Iron-level armor that makes its wearer faster. */
public class ItemGilverArmor extends ItemArmor {

    /** Protection is listed as boots, leggings, chestplate, helmet. */
    private static final ArmorMaterial GILVER = EnumHelper.addArmorMaterial(
            "GAMBLENELITE_GILVER", Tags.MOD_ID + ":gilver", 22, new int[]{2, 5, 6, 2}, 25,
            SoundEvents.ITEM_ARMOR_EQUIP_GOLD, 0.0F);

    /** One fixed ID per slot (boots, leggings, chestplate, helmet), so the pieces stack. Never change these. */
    private static final UUID[] SPEED_IDS = {
            UUID.fromString("5b0c6f0e-6a43-4d0b-9d1e-2f6b1c7a8e01"),
            UUID.fromString("c2f1d7a4-0e58-4b6f-8a37-91d4e5b3f702"),
            UUID.fromString("7e94a3b8-d215-4c9a-b6f0-38c7d2e1a503"),
            UUID.fromString("19d8e5c6-4b7f-4e32-a1c9-f05b6a8d3e04")
    };

    private static final double SPEED_PER_PIECE = 0.04D;
    /** Adds a share of the base speed. Pieces add up instead of multiplying each other. */
    private static final int OPERATION_ADD_PERCENT_OF_BASE = 1;

    public ItemGilverArmor(EntityEquipmentSlot slot) {
        super(GILVER, 0, slot);
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> modifiers = super.getItemAttributeModifiers(slot);
        if (slot == armorType) {
            modifiers.put(SharedMonsterAttributes.MOVEMENT_SPEED.getName(), new AttributeModifier(
                    SPEED_IDS[slot.getIndex()], "Gilver armor speed", SPEED_PER_PIECE, OPERATION_ADD_PERCENT_OF_BASE));
        }
        return modifiers;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return OreDictionary.containsMatch(false, OreDictionary.getOres("ingotGilver"), repair);
    }

}
