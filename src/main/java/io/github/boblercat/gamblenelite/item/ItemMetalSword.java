package io.github.boblercat.gamblenelite.item;

import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemStack;

public class ItemMetalSword extends ItemSword implements IMetalTool {

    private final ToolMetal metal;

    public ItemMetalSword(ToolMetal metal) {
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

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> modifiers = super.getItemAttributeModifiers(slot);
        metal.addExtraAttackSpeed(modifiers);
        return modifiers;
    }

}
