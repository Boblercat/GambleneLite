package io.github.boblercat.gamblenelite.item;

import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;

public class ItemMetalHoe extends ItemHoe implements IMetalTool {

    private final ToolMetal metal;

    public ItemMetalHoe(ToolMetal metal) {
        super(metal.material);
        this.metal = metal;
    }

    @Override
    public ToolMetal getMetal() {
        return metal;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return metal.isRepairItem(repair);
    }

    /** Vanilla hoes ignore their material here, which makes them impossible to enchant at a table. */
    @Override
    public int getItemEnchantability() {
        return metal.material.getEnchantability();
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> modifiers = super.getItemAttributeModifiers(slot);
        metal.addExtraAttackSpeed(modifiers);
        return modifiers;
    }

}
