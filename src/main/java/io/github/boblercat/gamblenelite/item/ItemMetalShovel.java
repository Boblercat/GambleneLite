package io.github.boblercat.gamblenelite.item;

import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;

public class ItemMetalShovel extends ItemSpade implements IMetalTool {

    private final ToolMetal metal;

    public ItemMetalShovel(ToolMetal metal) {
        super(metal.material);
        this.attackSpeed += metal.extraAttackSpeed;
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
