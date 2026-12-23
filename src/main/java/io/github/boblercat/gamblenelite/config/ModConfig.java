package io.github.boblercat.gamblenelite.config;

import io.github.boblercat.gamblenelite.Tags;
import net.minecraftforge.common.config.Config;

@Config(modid = Tags.MOD_ID)
public final class ModConfig {

    @Config.Name("Generate silver ore")
    @Config.Comment("Generate this mod's silver ore in new Overworld chunks. Turn off if another mod already adds silver.")
    public static boolean generateSilverOre = true;

    private ModConfig() {
    }

}
