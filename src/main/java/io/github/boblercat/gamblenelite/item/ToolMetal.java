package io.github.boblercat.gamblenelite.item;

import com.google.common.collect.Multimap;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Collection;

/** The stats of our two tool sets. Every tool class takes one of these. */
public enum ToolMetal {

    // Harvest level, durability, mining speed, attack damage, enchantability
    SILVER(EnumHelper.addToolMaterial("GAMBLENELITE_SILVER", 2, 250, 8.0F, 2.0F, 14), "ingotSilver", 0.0F),
    GILVER(EnumHelper.addToolMaterial("GAMBLENELITE_GILVER", 2, 500, 12.0F, 2.0F, 25), "ingotGilver", 0.4F);

    public final Item.ToolMaterial material;
    /** Attacks per second on top of the iron version of the same tool. */
    public final float extraAttackSpeed;
    private final String repairOre;

    ToolMetal(Item.ToolMaterial material, String repairOre, float extraAttackSpeed) {
        this.material = material;
        this.repairOre = repairOre;
        this.extraAttackSpeed = extraAttackSpeed;
    }

    /** Accepts this metal's ingot from any mod. */
    boolean isRepairItem(ItemStack repair) {
        return OreDictionary.containsMatch(false, OreDictionary.getOres(repairOre), repair);
    }

    /** Swords and hoes hardcode their attack speed, so the bonus is added to their finished modifiers. */
    void addExtraAttackSpeed(Multimap<String, AttributeModifier> modifiers) {
        if (extraAttackSpeed == 0.0F) {
            return;
        }
        String key = SharedMonsterAttributes.ATTACK_SPEED.getName();
        Collection<AttributeModifier> faster = new ArrayList<>();
        for (AttributeModifier old : modifiers.get(key)) {
            faster.add(new AttributeModifier(old.getID(), old.getName(), old.getAmount() + extraAttackSpeed, old.getOperation()));
        }
        modifiers.replaceValues(key, faster);
    }

}
