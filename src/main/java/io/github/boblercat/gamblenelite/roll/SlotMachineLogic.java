package io.github.boblercat.gamblenelite.roll;

import io.github.boblercat.gamblenelite.init.ModItems;
import io.github.boblercat.gamblenelite.stake.StakeData;
import io.github.boblercat.gamblenelite.stake.StakeInstance;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/** What the Slot Machine accepts, and what comes out when the button is pressed. */
public final class SlotMachineLogic {

    private SlotMachineLogic() {
    }

    /** True for the first input: anything with durability, plus books. */
    public static boolean canHoldStakes(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem().isDamageable() || isBook(stack));
    }

    /** True for the second input: chips, extenders and Staked Books. */
    public static boolean isSecondInput(ItemStack stack) {
        return getChip(stack) != null || StakeData.isExtender(stack) || stack.getItem() == ModItems.STAKED_BOOK;
    }

    /**
     * Uses one of the second input on one of the first. Does not change the inputs.
     *
     * @return the finished item, or an empty stack if these inputs do nothing together
     */
    public static ItemStack play(ItemStack input, ItemStack second, Random random) {
        if (!canHoldStakes(input)) {
            return ItemStack.EMPTY;
        }

        ItemStack result = createResult(input);
        Chip chip = getChip(second);
        if (chip != null) {
            // A book can hold any stake. Whether they fit is checked when the book is applied.
            StakeData.setStakes(result, StakeRoller.roll(chip, StakeData.getSlots(result),
                    stake -> isBook(result) || stake.canApplyTo(result), random));
            return result;
        }
        if (StakeData.isExtender(second)) {
            return StakeData.applyExtender(result, second) ? result : ItemStack.EMPTY;
        }
        if (second.getItem() == ModItems.STAKED_BOOK) {
            return applyBook(result, second) ? result : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

    /** One copy of the input. A vanilla book becomes a Staked Book. */
    private static ItemStack createResult(ItemStack input) {
        ItemStack result;
        if (input.getItem() == Items.BOOK) {
            result = new ItemStack(ModItems.STAKED_BOOK);
            if (input.hasTagCompound()) {
                result.setTagCompound(input.getTagCompound().copy());
            }
        } else {
            result = input.copy();
            result.setCount(1);
        }
        return result;
    }

    /** All or nothing: fails if the stakes do not all fit. A book without stakes does nothing. */
    private static boolean applyBook(ItemStack result, ItemStack book) {
        List<StakeInstance> stakes = StakeData.getStakes(book);
        if (stakes.isEmpty() || stakes.size() > StakeData.getSlots(result)) {
            return false;
        }
        for (StakeInstance instance : stakes) {
            if (!isBook(result) && !instance.stake.canApplyTo(result)) {
                return false;
            }
        }
        StakeData.setStakes(result, stakes);
        return true;
    }

    private static boolean isBook(ItemStack stack) {
        return stack.getItem() == Items.BOOK || stack.getItem() == ModItems.STAKED_BOOK;
    }

    @Nullable
    private static Chip getChip(ItemStack stack) {
        Item item = stack.getItem();
        if (item == ModItems.WHITE_CHIP) {
            return Chip.WHITE;
        } else if (item == ModItems.RED_CHIP) {
            return Chip.RED;
        } else if (item == ModItems.BLUE_CHIP) {
            return Chip.BLUE;
        } else if (item == ModItems.GREEN_CHIP) {
            return Chip.GREEN;
        } else if (item == ModItems.BLACK_CHIP) {
            return Chip.BLACK;
        }
        return null;
    }

}
