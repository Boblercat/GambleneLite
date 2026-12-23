package io.github.boblercat.gamblenelite.roll;

import io.github.boblercat.gamblenelite.stake.Stake;
import io.github.boblercat.gamblenelite.stake.StakeInstance;
import io.github.boblercat.gamblenelite.stake.StakeRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

/** Picks the stakes for a roll, using the numbers from {@link RollMath}. */
public final class StakeRoller {

    private StakeRoller() {
    }

    /** Rolls a stake for every slot, good ones first. Only stakes that pass the filter can come up. */
    public static List<StakeInstance> roll(Chip chip, int slots, Predicate<Stake> filter, Random random) {
        int good = RollMath.rollGoodCount(chip, slots, random);
        List<StakeInstance> result = new ArrayList<>();
        addStakes(result, chip, true, good, filter, random);
        addStakes(result, chip, false, slots - good, filter, random);
        return result;
    }

    private static void addStakes(List<StakeInstance> result, Chip chip, boolean good, int count,
                                  Predicate<Stake> filter, Random random) {
        List<Stake> candidates = new ArrayList<>();
        for (Stake stake : StakeRegistry.all()) {
            if (stake.isGood() == good && stake.getWeight() > 0 && filter.test(stake)) {
                candidates.add(stake);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }

        List<Stake> pool = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            // Duplicates only start once every candidate has been used.
            if (pool.isEmpty()) {
                pool.addAll(candidates);
            }
            int[] weights = pool.stream().mapToInt(Stake::getWeight).toArray();
            Stake stake = pool.remove(RollMath.pickWeighted(weights, random));
            int level = Math.min(RollMath.rollLevel(chip, good, random), stake.getMaxLevel());
            result.add(new StakeInstance(stake, level));
        }
    }

}
