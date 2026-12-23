package io.github.boblercat.gamblenelite.init;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.block.BlockAnteReader;
import io.github.boblercat.gamblenelite.block.BlockChipsMaker;
import io.github.boblercat.gamblenelite.block.BlockSilverOre;
import io.github.boblercat.gamblenelite.block.BlockSlotMachine;
import io.github.boblercat.gamblenelite.tile.TileSlotMachine;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ModBlocks {

    public static final Block SILVER_ORE = setup(new BlockSilverOre(), "silver_ore");
    public static final Block SLOT_MACHINE = setup(new BlockSlotMachine(), "slot_machine");
    public static final Block CHIPS_MAKER = setup(new BlockChipsMaker(), "chips_maker");
    public static final Block ANTE_READER = setup(new BlockAnteReader(), "ante_reader");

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
        event.getRegistry().register(SLOT_MACHINE);
        event.getRegistry().register(CHIPS_MAKER);
        event.getRegistry().register(ANTE_READER);

        GameRegistry.registerTileEntity(TileSlotMachine.class, new ResourceLocation(Tags.MOD_ID, "slot_machine"));
    }

}
