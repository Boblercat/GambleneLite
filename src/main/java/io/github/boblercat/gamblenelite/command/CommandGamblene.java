package io.github.boblercat.gamblenelite.command;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.stake.Stake;
import io.github.boblercat.gamblenelite.stake.StakeData;
import io.github.boblercat.gamblenelite.stake.StakeInstance;
import io.github.boblercat.gamblenelite.stake.StakeRegistry;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** Operator command that edits the stakes on the held item, for testing. */
public class CommandGamblene extends CommandBase {

    private static final String LANG = "commands." + Tags.MOD_ID + ".";

    @Override
    public String getName() {
        return "gamblene";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return LANG + "usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 3 && "add".equals(args[0])) {
            add(sender, args[1], args[2]);
        } else if (args.length == 2 && "slots".equals(args[0])) {
            slots(sender, args[1]);
        } else if (args.length == 1 && "clear".equals(args[0])) {
            StakeData.setStakes(getHeldGear(sender), Collections.emptyList());
            notifyCommandListener(sender, this, LANG + "clear");
        } else {
            throw new WrongUsageException(getUsage(sender));
        }
    }

    private void add(ICommandSender sender, String stakeName, String levelText) throws CommandException {
        ItemStack stack = getHeldGear(sender);
        // "house_money" is short for "gamblenelite:house_money".
        Stake stake = StakeRegistry.get(stakeName.indexOf(':') >= 0
                ? new ResourceLocation(stakeName) : new ResourceLocation(Tags.MOD_ID, stakeName));
        if (stake == null) {
            throw new CommandException(LANG + "unknown_stake", stakeName);
        }
        int level = parseInt(levelText, 1, stake.getMaxLevel());
        if (!stake.canApplyTo(stack)) {
            throw new CommandException(LANG + "cannot_apply", stake.getDisplayName(level));
        }
        List<StakeInstance> stakes = StakeData.getStakes(stack);
        if (stakes.size() >= StakeData.getSlots(stack)) {
            throw new CommandException(LANG + "no_free_slot", StakeData.getSlots(stack));
        }
        stakes.add(new StakeInstance(stake, level));
        StakeData.setStakes(stack, stakes);
        notifyCommandListener(sender, this, LANG + "add", stake.getDisplayName(level));
    }

    private void slots(ICommandSender sender, String slotsText) throws CommandException {
        ItemStack stack = getHeldGear(sender);
        int slots = parseInt(slotsText, StakeData.MIN_SLOTS, StakeData.MAX_SLOTS);
        int used = StakeData.getStakes(stack).size();
        if (slots < used) {
            throw new CommandException(LANG + "slots_in_use", used);
        }
        StakeData.setSlots(stack, slots);
        notifyCommandListener(sender, this, LANG + "slots", slots);
    }

    /** The main hand item, which must have durability. */
    private static ItemStack getHeldGear(ICommandSender sender) throws CommandException {
        ItemStack stack = getCommandSenderAsPlayer(sender).getHeldItemMainhand();
        if (stack.isEmpty() || !stack.getItem().isDamageable()) {
            throw new CommandException(LANG + "invalid_item");
        }
        return stack;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "add", "slots", "clear");
        }
        if (args.length == 2 && "add".equals(args[0])) {
            return getListOfStringsMatchingLastWord(args,
                    StakeRegistry.all().stream().map(Stake::getId).collect(Collectors.toList()));
        }
        return Collections.emptyList();
    }

}
