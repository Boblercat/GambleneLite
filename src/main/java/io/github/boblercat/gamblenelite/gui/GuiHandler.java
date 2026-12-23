package io.github.boblercat.gamblenelite.gui;

import io.github.boblercat.gamblenelite.client.GuiAnteReader;
import io.github.boblercat.gamblenelite.client.GuiChipsMaker;
import io.github.boblercat.gamblenelite.client.GuiSlotMachine;
import io.github.boblercat.gamblenelite.init.ModBlocks;
import io.github.boblercat.gamblenelite.tile.TileSlotMachine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;

public class GuiHandler implements IGuiHandler {

    public static final int SLOT_MACHINE = 0;
    public static final int CHIPS_MAKER = 1;
    public static final int ANTE_READER = 2;

    @Nullable
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntity tile = world.getTileEntity(pos);
        if (id == SLOT_MACHINE && tile instanceof TileSlotMachine) {
            return new ContainerSlotMachine(player.inventory, (TileSlotMachine) tile);
        }
        if (id == CHIPS_MAKER && world.getBlockState(pos).getBlock() == ModBlocks.CHIPS_MAKER) {
            return new ContainerChipsMaker(player.inventory, world, pos);
        }
        if (id == ANTE_READER && world.getBlockState(pos).getBlock() == ModBlocks.ANTE_READER) {
            return new ContainerAnteReader(player.inventory, world, pos);
        }
        return null;
    }

    /** Only ever called on the client, so a dedicated server never loads the GUI classes used here. */
    @Nullable
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntity tile = world.getTileEntity(pos);
        if (id == SLOT_MACHINE && tile instanceof TileSlotMachine) {
            return new GuiSlotMachine(new ContainerSlotMachine(player.inventory, (TileSlotMachine) tile));
        }
        if (id == CHIPS_MAKER && world.getBlockState(pos).getBlock() == ModBlocks.CHIPS_MAKER) {
            return new GuiChipsMaker(new ContainerChipsMaker(player.inventory, world, pos));
        }
        if (id == ANTE_READER && world.getBlockState(pos).getBlock() == ModBlocks.ANTE_READER) {
            return new GuiAnteReader(new ContainerAnteReader(player.inventory, world, pos));
        }
        return null;
    }

}
