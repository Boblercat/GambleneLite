package io.github.boblercat.gamblenelite.item;

import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

public class ItemMetalPickaxe extends ItemPickaxe implements IMetalTool {

    private final ToolMetal metal;

    public ItemMetalPickaxe(ToolMetal metal) {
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
