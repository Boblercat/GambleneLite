package io.github.boblercat.gamblenelite.block;

import io.github.boblercat.gamblenelite.GambleneLite;
import io.github.boblercat.gamblenelite.gui.GuiHandler;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Explains the stakes on an item. It stores nothing, so it needs no tile entity. */
public class BlockAnteReader extends Block {

    public BlockAnteReader() {
        super(Material.IRON);
        setHardness(3.5F);
        setResistance(10.0F);
        setSoundType(SoundType.METAL);
        setHarvestLevel("pickaxe", 0);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                    EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(GambleneLite.instance, GuiHandler.ANTE_READER, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

}
