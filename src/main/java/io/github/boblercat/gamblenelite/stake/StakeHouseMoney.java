package io.github.boblercat.gamblenelite.stake;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;

/** Good: each point of durability lost may be ignored. */
public class StakeHouseMoney extends Stake {

    private static final int PERCENT_PER_LEVEL = 10;

    public StakeHouseMoney() {
        super("house_money", true, 3, 10);
    }

    @Override
    public TextFormatting getColor() {
        return TextFormatting.GREEN;
    }

    @Override
    protected Object[] getDescriptionArgs(int level) {
        return new Object[]{PERCENT_PER_LEVEL * level};
    }

    @Override
    public int modifyDurabilityLoss(ItemStack stack, EntityPlayer player, int level, int amount) {
        int result = amount;
        for (int i = 0; i < amount; i++) {
            if (player.getRNG().nextInt(100) < PERCENT_PER_LEVEL * level) {
                result--;
            }
        }
        return result;
    }

}
