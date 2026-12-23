package io.github.boblercat.gamblenelite.stake;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** Bad: each point of durability lost may cost one extra. */
public class StakeBadBeat extends Stake {

    private static final int PERCENT_PER_LEVEL = 15;

    public StakeBadBeat() {
        super("bad_beat", false, 3, 10);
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
                result++;
            }
        }
        return result;
    }

}
