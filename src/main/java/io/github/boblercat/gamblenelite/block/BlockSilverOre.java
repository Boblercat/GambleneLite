package io.github.boblercat.gamblenelite.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class BlockSilverOre extends Block {

    private static final int IRON_PICKAXE_LEVEL = 2;

    public BlockSilverOre() {
        super(Material.ROCK);
        setHardness(3.0F);
        setResistance(5.0F);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", IRON_PICKAXE_LEVEL);
    }

}
