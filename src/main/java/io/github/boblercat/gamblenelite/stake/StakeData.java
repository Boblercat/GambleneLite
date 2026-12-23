package io.github.boblercat.gamblenelite.stake;

import io.github.boblercat.gamblenelite.Tags;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The only place that reads or writes stake NBT. Everything is under one tag:
 * <pre>
 * gamblenelite: {
 *   slots: 3,
 *   extenders: ["small_blind", "large_blind"],
 *   stakes: [{id: "gamblenelite:house_money", level: 2}]
 * }
 * </pre>
 * An item without the tag has 1 slot and no stakes.
 */
public final class StakeData {

    public static final int MIN_SLOTS = 1;
    public static final int MAX_SLOTS = 6;

    /** Item names of the extenders, in the order they must be applied. Each adds one slot. */
    private static final List<String> EXTENDERS = Collections.unmodifiableList(
            Arrays.asList("small_blind", "large_blind", "flop", "turn", "river"));

    private static final String ROOT = Tags.MOD_ID;
    private static final String SLOTS = "slots";
    private static final String APPLIED_EXTENDERS = "extenders";
    private static final String STAKES = "stakes";
    private static final String ID = "id";
    private static final String LEVEL = "level";

    private StakeData() {
    }

    /** True if the item has stakes or extra slots. */
    public static boolean hasData(ItemStack stack) {
        return stack.getSubCompound(ROOT) != null;
    }

    public static int getSlots(ItemStack stack) {
        NBTTagCompound root = stack.getSubCompound(ROOT);
        return root == null ? MIN_SLOTS : MathHelper.clamp(root.getInteger(SLOTS), MIN_SLOTS, MAX_SLOTS);
    }

    /** Sets the number of slots, and marks the extenders that lead to it as applied. */
    public static void setSlots(ItemStack stack, int slots) {
        write(stack, MathHelper.clamp(slots, MIN_SLOTS, MAX_SLOTS), getStakes(stack));
    }

    public static boolean isExtender(ItemStack stack) {
        return EXTENDERS.contains(getExtenderName(stack));
    }

    /**
     * Adds a slot and keeps the item's stakes.
     *
     * @return false if this extender is not the next one in the order, or the item has every slot already
     */
    public static boolean applyExtender(ItemStack stack, ItemStack extender) {
        int slots = getSlots(stack);
        if (slots >= MAX_SLOTS || !EXTENDERS.get(slots - MIN_SLOTS).equals(getExtenderName(extender))) {
            return false;
        }
        setSlots(stack, slots + 1);
        return true;
    }

    /** The item's name without the mod ID, or an empty string for items from other mods. */
    private static String getExtenderName(ItemStack stack) {
        ResourceLocation name = stack.getItem().getRegistryName();
        return name != null && Tags.MOD_ID.equals(name.getNamespace()) ? name.getPath() : "";
    }

    /** The item's stakes. Unknown IDs are left out. Changing the list does not change the item. */
    public static List<StakeInstance> getStakes(ItemStack stack) {
        List<StakeInstance> stakes = new ArrayList<>();
        NBTTagCompound root = stack.getSubCompound(ROOT);
        if (root == null) {
            return stakes;
        }
        NBTTagList list = root.getTagList(STAKES, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            Stake stake = StakeRegistry.get(new ResourceLocation(entry.getString(ID)));
            if (stake != null) {
                stakes.add(new StakeInstance(stake, MathHelper.clamp(entry.getInteger(LEVEL), 1, stake.getMaxLevel())));
            }
        }
        return stakes;
    }

    /** Replaces all of the item's stakes and keeps its slots. */
    public static void setStakes(ItemStack stack, List<StakeInstance> stakes) {
        write(stack, getSlots(stack), stakes);
    }

    private static void write(ItemStack stack, int slots, List<StakeInstance> stakes) {
        if (slots == MIN_SLOTS && stakes.isEmpty()) {
            remove(stack);
            return;
        }

        NBTTagList extenderList = new NBTTagList();
        for (String extender : EXTENDERS.subList(0, slots - MIN_SLOTS)) {
            extenderList.appendTag(new NBTTagString(extender));
        }
        NBTTagList stakeList = new NBTTagList();
        for (StakeInstance instance : stakes) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setString(ID, instance.stake.getId().toString());
            entry.setInteger(LEVEL, instance.level);
            stakeList.appendTag(entry);
        }

        NBTTagCompound root = stack.getOrCreateSubCompound(ROOT);
        root.setInteger(SLOTS, slots);
        root.setTag(APPLIED_EXTENDERS, extenderList);
        root.setTag(STAKES, stakeList);
    }

    /** Leaves no empty tag behind, so the item is identical to one that never had stakes. */
    private static void remove(ItemStack stack) {
        stack.removeSubCompound(ROOT);
        if (stack.getTagCompound() != null && stack.getTagCompound().isEmpty()) {
            stack.setTagCompound(null);
        }
    }

}
