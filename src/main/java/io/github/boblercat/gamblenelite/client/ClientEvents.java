package io.github.boblercat.gamblenelite.client;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.init.ModItems;
import io.github.boblercat.gamblenelite.stake.StakeData;
import io.github.boblercat.gamblenelite.stake.StakeInstance;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;

/** Client only: never reference this class from common code. */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class ClientEvents {

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Item item : ModItems.all()) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }

    /** Colors the item's name by its raised rarity, and lists the stakes right below it. */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!StakeData.hasData(stack)) {
            return;
        }

        List<StakeInstance> stakes = StakeData.getStakes(stack);
        List<String> lines = new ArrayList<>();
        lines.add(TextFormatting.GRAY + new TextComponentTranslation(
                "tooltip.gamblenelite.slots", stakes.size(), StakeData.getSlots(stack)).getUnformattedText());
        for (StakeInstance instance : stakes) {
            lines.add(instance.stake.getDisplayName(instance.level).getFormattedText());
        }
        List<String> toolTip = event.getToolTip();
        if (!toolTip.isEmpty()) {
            toolTip.set(0, getRarityColor(stack, stakes) + toolTip.get(0));
        }
        toolTip.addAll(Math.min(1, toolTip.size()), lines);
    }

    /** The item's normal rarity, enchantments included, raised by the highest boost among its stakes. */
    private static TextFormatting getRarityColor(ItemStack stack, List<StakeInstance> stakes) {
        IRarity rarity = stack.getItem().getForgeRarity(stack);
        if (!(rarity instanceof EnumRarity)) {
            // A custom rarity from another mod has no next tier.
            return rarity.getColor();
        }
        int boost = 0;
        for (StakeInstance instance : stakes) {
            boost = Math.max(boost, instance.stake.getRarityBoost());
        }
        EnumRarity[] tiers = EnumRarity.values();
        // Mods can add tiers after Epic, so Epic is the limit, and anything past it stays as it is.
        int tier = ((EnumRarity) rarity).ordinal();
        int raised = Math.max(tier, Math.min(tier + boost, EnumRarity.EPIC.ordinal()));
        return tiers[raised].getColor();
    }

    /** Saves changes made in the in-game config screen (Mods > GambleneLite > Config). */
    @SubscribeEvent
    public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (Tags.MOD_ID.equals(event.getModID())) {
            ConfigManager.sync(Tags.MOD_ID, Config.Type.INSTANCE);
        }
    }

}
