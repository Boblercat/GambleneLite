package io.github.boblercat.gamblenelite.stake;

import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Every stake in the mod. To add one:
 * <ol>
 *   <li>Make a class that extends {@link Stake} and override the hooks it needs. Copy {@link StakeHouseMoney} to start.
 *   <li>Add one {@code register} line below.
 *   <li>Add two lines to en_us.lang: {@code stake.gamblenelite.<name>.name} and {@code stake.gamblenelite.<name>.desc}.
 * </ol>
 * Optional: override {@code getColor}, {@code getRarityBoost} or {@code canApplyTo} in the stake's class.
 * Never rename a stake that is in use: items are saved with its ID, and unknown IDs are ignored.
 */
public final class StakeRegistry {

    /** Filled by {@link #register}, so it must stay above the stakes. */
    private static final Map<ResourceLocation, Stake> STAKES = new LinkedHashMap<>();

    // Good
    public static final Stake HOUSE_MONEY = register(new StakeHouseMoney());

    // Bad
    public static final Stake BAD_BEAT = register(new StakeBadBeat());

    private StakeRegistry() {
    }

    private static Stake register(Stake stake) {
        if (STAKES.put(stake.getId(), stake) != null) {
            throw new IllegalArgumentException("Two stakes use the ID " + stake.getId());
        }
        return stake;
    }

    @Nullable
    public static Stake get(ResourceLocation id) {
        return STAKES.get(id);
    }

    public static Collection<Stake> all() {
        return Collections.unmodifiableCollection(STAKES.values());
    }

}
