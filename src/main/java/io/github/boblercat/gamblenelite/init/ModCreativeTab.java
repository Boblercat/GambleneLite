package io.github.boblercat.gamblenelite.init;

import io.github.boblercat.gamblenelite.Tags;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class ModCreativeTab {

    public static final CreativeTabs TAB = new CreativeTabs(Tags.MOD_ID) {
        @Override
        @SideOnly(Side.CLIENT)
        public ItemStack createIcon() {
            return new ItemStack(ModItems.BLACK_CHIP);
        }
    };

    private ModCreativeTab() {
    }

}
