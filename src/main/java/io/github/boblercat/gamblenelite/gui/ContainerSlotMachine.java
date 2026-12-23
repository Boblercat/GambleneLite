package io.github.boblercat.gamblenelite.gui;

import io.github.boblercat.gamblenelite.tile.TileSlotMachine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/** Slot positions must match the squares in textures/gui/slot_machine.png. */
public class ContainerSlotMachine extends Container {

    public static final int PLAY_BUTTON = 0;

    private static final int PLAYER_START = TileSlotMachine.SIZE;
    private static final int PLAYER_END = PLAYER_START + 36;

    private final TileSlotMachine tile;

    public ContainerSlotMachine(InventoryPlayer playerInventory, TileSlotMachine tile) {
        this.tile = tile;

        addSlotToContainer(new MachineSlot(TileSlotMachine.INPUT, 27, 47));
        addSlotToContainer(new MachineSlot(TileSlotMachine.SECOND, 76, 47));
        addSlotToContainer(new MachineSlot(TileSlotMachine.OUTPUT, 134, 47));

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlotToContainer(new Slot(playerInventory, 9 + row * 9 + column, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }

    /** Vanilla's enchanting table packet, which calls this on the server when the GUI's button is pressed. */
    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        if (button != PLAY_BUTTON || player.world.isRemote || !canInteractWith(player)) {
            return false;
        }
        tile.play();
        return true;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.isUsableBy(player);
    }

    /** Shift-click. The second input is tried first, so a Staked Book is applied rather than rolled. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (!slot.getHasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        boolean moved;
        if (index < PLAYER_START) {
            moved = mergeItemStack(stack, PLAYER_START, PLAYER_END, true);
        } else {
            moved = mergeItemStack(stack, TileSlotMachine.SECOND, TileSlotMachine.SECOND + 1, false)
                    || mergeItemStack(stack, TileSlotMachine.INPUT, TileSlotMachine.INPUT + 1, false);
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

    private final class MachineSlot extends SlotItemHandler {

        private MachineSlot(int index, int x, int y) {
            super(tile.getInventory(), index, x, y);
        }

        /** Shift-clicking changes stack sizes without telling the inventory, so the machine must be saved here. */
        @Override
        public void onSlotChanged() {
            tile.markDirty();
        }

    }

}
