package io.github.boblercat.gamblenelite.stake;

import io.github.boblercat.gamblenelite.Tags;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

/**
 * A modifier that a roll can put on an item. See {@link StakeRegistry} for how to add one.
 *
 * <p>Override only the hooks a stake needs. They run on the server only, once for each copy of the stake.
 */
public abstract class Stake {

    /** How many rarity tiers a stake raises its item, unless the stake overrides {@link #getRarityBoost}. */
    private static final int DEFAULT_RARITY_BOOST = 1;

    private final ResourceLocation id;
    private final boolean good;
    private final int maxLevel;
    private final int weight;

    /**
     * @param name     the part of the ID after "gamblenelite:"
     * @param maxLevel highest level, or 1 for a stake without levels
     * @param weight   how common the stake is compared to the others
     */
    protected Stake(String name, boolean good, int maxLevel, int weight) {
        this.id = new ResourceLocation(Tags.MOD_ID, name);
        this.good = good;
        this.maxLevel = maxLevel;
        this.weight = weight;
    }

    public final ResourceLocation getId() {
        return id;
    }

    public final boolean isGood() {
        return good;
    }

    public final int getMaxLevel() {
        return maxLevel;
    }

    public final int getWeight() {
        return weight;
    }

    /** Whether the stake can go on this gear. Not asked for books, which can hold any stake. */
    public boolean canApplyTo(ItemStack stack) {
        return true;
    }

    /** The color of the stake's name. Override it to give the stake its own color. */
    public TextFormatting getColor() {
        return good ? TextFormatting.GREEN : TextFormatting.RED;
    }

    /**
     * How many tiers the stake raises its item's rarity, which colors the item's name: white, yellow, aqua, purple.
     * Boosts do not add up: an item uses the highest one among its stakes. 0 means no boost.
     */
    public int getRarityBoost() {
        return DEFAULT_RARITY_BOOST;
    }

    /** The colored name, with the level in Roman numerals if the stake has levels. */
    public final ITextComponent getDisplayName(int level) {
        ITextComponent name = new TextComponentTranslation(langKey("name"));
        if (maxLevel > 1) {
            // Vanilla already has lang entries for the numerals.
            name.appendText(" ").appendSibling(new TextComponentTranslation("enchantment.level." + level));
        }
        name.getStyle().setColor(getColor());
        return name;
    }

    public final ITextComponent getDescription(int level) {
        return new TextComponentTranslation(langKey("desc"), getDescriptionArgs(level));
    }

    /** Values for the %s placeholders in the description. The lang file must use %s, and %% for a percent sign. */
    protected Object[] getDescriptionArgs(int level) {
        return new Object[0];
    }

    private String langKey(String suffix) {
        return "stake." + id.getNamespace() + "." + id.getPath() + "." + suffix;
    }

    // Hooks

    /**
     * Called when a held or worn item has lost durability.
     *
     * @param amount the points lost, after Unbreaking
     * @return the points that should be lost instead
     */
    public int modifyDurabilityLoss(ItemStack stack, EntityPlayer player, int level, int amount) {
        return amount;
    }

    /**
     * Called for the main hand item when a player hits something in melee or with a projectile.
     *
     * @param amount the damage before the target's armor
     * @return the damage to deal instead
     */
    public float modifyDamageDealt(ItemStack stack, EntityPlayer attacker, EntityLivingBase target, int level, float amount) {
        return amount;
    }

    /**
     * Called for each worn armor piece when a player is hurt.
     *
     * @param amount the health about to be lost, after armor, enchantments and absorption
     * @return the health to lose instead
     */
    public float modifyDamageTaken(ItemStack stack, EntityPlayer wearer, DamageSource source, int level, float amount) {
        return amount;
    }

}
