package io.github.boblercat.gamblenelite.stake;

/** A stake on an item, with its level. */
public final class StakeInstance {

    public final Stake stake;
    public final int level;

    public StakeInstance(Stake stake, int level) {
        this.stake = stake;
        this.level = level;
    }

}
