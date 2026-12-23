package io.github.boblercat.gamblenelite.item;

import io.github.boblercat.gamblenelite.Tags;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

/** Iron-level armor. Its bonus against undead is in SilverArmorHandler. */
public class ItemSilverArmor extends ItemArmor {

    /** Same stats as iron. Protection is listed as boots, leggings, chestplate, helmet. */
    private static final ArmorMaterial SILVER = EnumHelper.addArmorMaterial(
            "GAMBLENELITE_SILVER", Tags.MOD_ID + ":silver", 15, new int[]{2, 5, 6, 2}, 9,
            SoundEvents.ITEM_ARMOR_EQUIP_IRON, 0.0F);

    public ItemSilverArmor(EntityEquipmentSlot slot) {
        super(SILVER, 0, slot);
    }

    /** Accepts silver ingots from any mod in an anvil. */
    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return OreDictionary.containsMatch(false, OreDictionary.getOres("ingotSilver"), repair);
    }

}
