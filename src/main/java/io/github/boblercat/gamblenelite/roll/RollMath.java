package io.github.boblercat.gamblenelite.roll;

import java.util.Random;

/** The math behind a roll. No Minecraft code here, so it can be unit tested. */
public final class RollMath {

    private RollMath() {
    }

    /** How many of the slots get a good stake. The rest get a bad one. */
    public static int rollGoodCount(Chip chip, int slots, Random random) {
        if (slots == 1) {
            return random.nextInt(2);
        }
        return Math.min(chip.getMaxGood(), slots - 1);
    }

    /** The level before a stake's own max level is applied. */
    public static int rollLevel(Chip chip, boolean good, Random random) {
        return pickWeighted(chip.getLevelOdds(good), random) + 1;
    }

    /** Picks an index. An index with twice the weight is picked twice as often. */
    public static int pickWeighted(int[] weights, Random random) {
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        int roll = random.nextInt(total);
        int index = 0;
        while (roll >= weights[index]) {
            roll -= weights[index];
            index++;
        }
        return index;
    }

}
