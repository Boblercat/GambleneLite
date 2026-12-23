package io.github.boblercat.gamblenelite.gui;

import io.github.boblercat.gamblenelite.init.ModBlocks;
import io.github.boblercat.gamblenelite.recipe.ChipRecipes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Works like a crafting table: the output shows the chip, and taking it uses up the inputs.
 * Slot positions must match the squares in textures/gui/chips_maker.png.
 */
public class ContainerChipsMaker extends Container {

    private static final int INPUTS = ChipRecipes.MAX_INGREDIENTS;
    private static final int OUTPUT = INPUTS;
    private static final int PLAYER_START = OUTPUT + 1;
    private static final int PLAYER_END = PLAYER_START + 36;
    private static final double MAX_USE_DISTANCE_SQ = 64.0D;

    private final World world;
    private final BlockPos pos;
    private final InventoryCraftResult output = new InventoryCraftResult();
    private final IInventory input = new InventoryBasic("", false, INPUTS) {
        @Override
        public void markDirty() {
            super.markDirty();
            onCraftMatrixChanged(this);
        }
    };

    public ContainerChipsMaker(InventoryPlayer playerInventory, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;

        for (int i = 0; i < INPUTS; i++) {
            addSlotToContainer(new InputSlot(i, 27 + i % 2 * 18, 26 + i / 2 * 18));
        }
        addSlotToContainer(new OutputSlot(134, 35));

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlotToContainer(new Slot(playerInventory, 9 + row * 9 + column, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventory) {
        output.setInventorySlotContents(0, ChipRecipes.getResult(getInputsExcept(-1)));
        super.onCraftMatrixChanged(inventory);
    }

    /** The filled input slots, leaving out the slot with this index. */
    private List<ItemStack> getInputsExcept(int skipped) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < INPUTS; i++) {
            if (i != skipped && !input.getStackInSlot(i).isEmpty()) {
                stacks.add(input.getStackInSlot(i));
            }
        }
        return stacks;
    }

    /** Gives the leftover ingredients back, or drops them if the player died or disconnected. */
    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!world.isRemote) {
            clearContainer(player, world, input);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return world.getBlockState(pos).getBlock() == ModBlocks.CHIPS_MAKER
                && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= MAX_USE_DISTANCE_SQ;
    }

    /** Double-clicking a chip must not collect the one in the output, because that would skip paying for it. */
    @Override
    public boolean canMergeSlot(ItemStack stack, Slot slot) {
        return slot.inventory != output && super.canMergeSlot(stack, slot);
    }

    /** Shift-click. On the output, vanilla keeps calling this until the ingredients or the space run out. */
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
            moved = spreadOverInputs(stack);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (index == OUTPUT) {
            slot.onTake(player, original);
            // Only for recipes that make several chips: whatever did not fit was paid for, so drop it.
            player.dropItem(stack, false);
        } else if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        return original;
    }

    /**
     * Shares a stack evenly between every input slot that can use it, so one shift-click is enough to compress chips.
     * Shrinks the stack by what was moved.
     */
    private boolean spreadOverInputs(ItemStack stack) {
        int limit = Math.min(input.getInventoryStackLimit(), stack.getMaxStackSize());
        List<Slot> targets = new ArrayList<>();
        for (int i = 0; i < INPUTS && !stack.isEmpty(); i++) {
            Slot slot = inventorySlots.get(i);
            ItemStack present = slot.getStack();
            if (present.isEmpty() && slot.isItemValid(stack)) {
                // Placed right away, because it decides what the next slots accept.
                slot.putStack(stack.splitStack(1));
                targets.add(slot);
            } else if (present.getCount() < limit && ItemHandlerHelper.canItemStacksStack(present, stack)) {
                targets.add(slot);
            }
        }

        for (int i = 0; i < targets.size() && !stack.isEmpty(); i++) {
            Slot slot = targets.get(i);
            int slotsLeft = targets.size() - i;
            int share = (stack.getCount() + slotsLeft - 1) / slotsLeft;
            int amount = Math.min(share, limit - slot.getStack().getCount());
            slot.getStack().grow(amount);
            stack.shrink(amount);
            slot.onSlotChanged();
        }
        return !targets.isEmpty();
    }

    private final class InputSlot extends Slot {

        private InputSlot(int index, int x, int y) {
            super(input, index, x, y);
        }

        /** Only accepts what can still become a chip, so a wrong item never blocks a recipe. */
        @Override
        public boolean isItemValid(ItemStack stack) {
            List<ItemStack> inputs = getInputsExcept(getSlotIndex());
            inputs.add(stack);
            return ChipRecipes.isStartOfRecipe(inputs);
        }

    }

    private final class OutputSlot extends Slot {

        private OutputSlot(int x, int y) {
            super(output, 0, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }

        @Override
        public ItemStack onTake(EntityPlayer player, ItemStack stack) {
            for (int i = 0; i < INPUTS; i++) {
                input.decrStackSize(i, 1);
            }
            return super.onTake(player, stack);
        }

    }

}
