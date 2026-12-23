package io.github.boblercat.gamblenelite.roll;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RollMathTest {

    /** Good stakes for 2, 3, 4, 5 and 6 slots, copied from the table in SPEC.md. The other slots are bad. */
    private static final int[][] EXPECTED_GOOD = {
            {1, 1, 1, 1, 1}, // White
            {1, 2, 2, 2, 2}, // Red
            {1, 2, 3, 3, 3}, // Blue
            {1, 2, 3, 4, 4}, // Green
            {1, 2, 3, 4, 5}, // Black
    };

    @Test
    void goodCountMatchesTheSpecTable() {
        Random random = new Random(1);
        for (Chip chip : Chip.values()) {
            for (int slots = 2; slots <= 6; slots++) {
                assertEquals(EXPECTED_GOOD[chip.ordinal()][slots - 2], RollMath.rollGoodCount(chip, slots, random),
                        chip + " chip with " + slots + " slots");
            }
        }
    }

    @Test
    void oneSlotIsAnEvenChanceForEveryChip() {
        for (Chip chip : Chip.values()) {
            Random random = new Random(1);
            int good = 0;
            for (int i = 0; i < 10000; i++) {
                int count = RollMath.rollGoodCount(chip, 1, random);
                assertTrue(count == 0 || count == 1);
                good += count;
            }
            assertEquals(5000, good, 300, chip + " chip");
        }
    }

    @Test
    void levelOddsMatchTheSpecTable() {
        assertArrayEquals(new int[]{90, 10, 0}, Chip.WHITE.getLevelOdds(true));
        assertArrayEquals(new int[]{75, 22, 3}, Chip.RED.getLevelOdds(true));
        assertArrayEquals(new int[]{55, 35, 10}, Chip.BLUE.getLevelOdds(true));
        assertArrayEquals(new int[]{35, 45, 20}, Chip.GREEN.getLevelOdds(true));
        assertArrayEquals(new int[]{20, 45, 35}, Chip.BLACK.getLevelOdds(true));
        for (Chip chip : Chip.values()) {
            assertEquals(100, Arrays.stream(chip.getLevelOdds(true)).sum(), chip + " chip");
        }
    }

    @Test
    void badLevelOddsAreFlipped() {
        assertArrayEquals(Chip.BLACK.getLevelOdds(true), Chip.WHITE.getLevelOdds(false));
        assertArrayEquals(Chip.GREEN.getLevelOdds(true), Chip.RED.getLevelOdds(false));
        assertArrayEquals(Chip.BLUE.getLevelOdds(true), Chip.BLUE.getLevelOdds(false));
        assertArrayEquals(Chip.RED.getLevelOdds(true), Chip.GREEN.getLevelOdds(false));
        assertArrayEquals(Chip.WHITE.getLevelOdds(true), Chip.BLACK.getLevelOdds(false));
    }

    @Test
    void rolledLevelsFollowTheOdds() {
        for (Chip chip : Chip.values()) {
            for (boolean good : new boolean[]{true, false}) {
                Random random = new Random(1);
                int[] counts = new int[3];
                for (int i = 0; i < 100000; i++) {
                    counts[RollMath.rollLevel(chip, good, random) - 1]++;
                }
                int[] odds = chip.getLevelOdds(good);
                for (int i = 0; i < odds.length; i++) {
                    assertEquals(odds[i], counts[i] / 1000.0, 1.0, chip + " chip, level " + (i + 1));
                }
            }
        }
    }

    @Test
    void zeroWeightIsNeverPicked() {
        Random random = new Random(1);
        for (int i = 0; i < 1000; i++) {
            assertEquals(1, RollMath.pickWeighted(new int[]{0, 5, 0}, random));
        }
    }

}
