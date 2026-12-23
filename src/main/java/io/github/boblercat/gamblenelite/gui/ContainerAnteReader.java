package io.github.boblercat.gamblenelite.gui;

import io.github.boblercat.gamblenelite.init.ModBlocks;
import io.github.boblercat.gamblenelite.init.ModItems;
import io.github.boblercat.gamblenelite.stake.StakeData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * One slot for the item to read. Never changes the item.
 * Slot positions must match the squares in textures/gui/ante_reader.png.
 */
public class ContainerAnteReader extends Container {

    private static final int INPUT = 0;
    private static final int PLAYER_START = INPUT + 1;
    private static final int PLAYER_END = PLAYER_START + 36;
    private static final double MAX_USE_DISTANCE_SQ = 64.0D;

    private final World world;
    private final BlockPos pos;
    private final IInventory input = new InventoryBasic("", false, 1);

    public ContainerAnteReader(InventoryPlayer playerInventory, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;

        addSlotToContainer(new Slot(input, 0, 8, 35) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return StakeData.hasData(stack) || stack.getItem() == ModItems.STAKED_BOOK;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlotToContainer(new Slot(playerInventory, 9 + row * 9 + column, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }

    /** The item being read, or an empty stack. */
    public ItemStack getItem() {
        return input.getStackInSlot(0);
    }

    /** Gives the item back, or drops it if the player died or disconnected. */
    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!world.isRemote) {
            clearContainer(player, world, input);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return world.getBlockState(pos).getBlock() == ModBlocks.ANTE_READER
                && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= MAX_USE_DISTANCE_SQ;
    }

    /** Shift-click. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (!slot.getHasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        boolean moved;
        if (index == INPUT) {
            moved = mergeItemStack(stack, PLAYER_START, PLAYER_END, true);
        } else {
            moved = mergeItemStack(stack, INPUT, PLAYER_START, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        return original;
    }

}
