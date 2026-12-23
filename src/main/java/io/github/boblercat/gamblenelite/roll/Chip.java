package io.github.boblercat.gamblenelite.roll;

/** The chip tiers, worst to best. No Minecraft code here, so the odds can be unit tested. */
public enum Chip {

    //    max good, percent chance of level I, II, III on a good stake
    WHITE(1, 90, 10, 0),
    RED(2, 75, 22, 3),
    BLUE(3, 55, 35, 10),
    GREEN(4, 35, 45, 20),
    BLACK(5, 20, 45, 35);

    private final int maxGood;
    private final int[] levelOdds;

    Chip(int maxGood, int... levelOdds) {
        this.maxGood = maxGood;
        this.levelOdds = levelOdds;
    }

    public int getMaxGood() {
        return maxGood;
    }

    /** Percent chance of each level, starting at level I. Bad stakes use the table upside down: White gets Black's row. */
    public int[] getLevelOdds(boolean good) {
        Chip row = good ? this : values()[values().length - 1 - ordinal()];
        return row.levelOdds.clone();
    }

}
