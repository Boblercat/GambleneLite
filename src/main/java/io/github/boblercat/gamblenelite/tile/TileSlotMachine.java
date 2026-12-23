package io.github.boblercat.gamblenelite.tile;

import io.github.boblercat.gamblenelite.roll.SlotMachineLogic;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nonnull;

public class TileSlotMachine extends TileEntity {

    public static final int INPUT = 0;
    public static final int SECOND = 1;
    public static final int OUTPUT = 2;
    public static final int SIZE = 3;

    private static final String INVENTORY = "inventory";
    private static final double MAX_USE_DISTANCE_SQ = 64.0D;

    private final ItemStackHandler inventory = new ItemStackHandler(SIZE) {
        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            switch (slot) {
                case INPUT:
                    return SlotMachineLogic.canHoldStakes(stack);
                case SECOND:
                    return SlotMachineLogic.isSecondInput(stack);
                default:
                    return false;
            }
        }

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };

    public ItemStackHandler getInventory() {
        return inventory;
    }

    /** The button. Server only. Does nothing if the output is full or the inputs do not work together. */
    public void play() {
        if (!inventory.getStackInSlot(OUTPUT).isEmpty()) {
            return;
        }
        ItemStack result = SlotMachineLogic.play(
                inventory.getStackInSlot(INPUT), inventory.getStackInSlot(SECOND), world.rand);
        if (result.isEmpty()) {
            return;
        }
        inventory.extractItem(INPUT, 1, false);
        inventory.extractItem(SECOND, 1, false);
        inventory.setStackInSlot(OUTPUT, result);
    }

    public void dropContents() {
        for (int i = 0; i < SIZE; i++) {
            InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), inventory.getStackInSlot(i));
            inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    public boolean isUsableBy(EntityPlayer player) {
        return world.getTileEntity(pos) == this
                && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= MAX_USE_DISTANCE_SQ;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        inventory.deserializeNBT(compound.getCompoundTag(INVENTORY));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setTag(INVENTORY, inventory.serializeNBT());
        return compound;
    }

}
