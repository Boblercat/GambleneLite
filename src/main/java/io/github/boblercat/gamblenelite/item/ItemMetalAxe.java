package io.github.boblercat.gamblenelite.item;

import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;

public class ItemMetalAxe extends ItemAxe implements IMetalTool {

    private final ToolMetal metal;

    public ItemMetalAxe(ToolMetal metal) {
        // The one-argument constructor crashes with custom materials. 8 damage and -3.1 speed match iron.
        super(metal.material, 8.0F, -3.1F + metal.extraAttackSpeed);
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

}
