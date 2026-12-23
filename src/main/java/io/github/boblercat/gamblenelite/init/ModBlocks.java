package io.github.boblercat.gamblenelite.init;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.block.BlockSilverOre;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ModBlocks {

    public static final Block SILVER_ORE = setup(new BlockSilverOre(), "silver_ore");

    private ModBlocks() {
    }

    private static Block setup(Block block, String name) {
        block.setRegistryName(new ResourceLocation(Tags.MOD_ID, name));
        block.setTranslationKey(Tags.MOD_ID + "." + name);
        block.setCreativeTab(ModCreativeTab.TAB);
        return block;
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(SILVER_ORE);
    }

}
