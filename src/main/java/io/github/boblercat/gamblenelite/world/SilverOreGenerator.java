package io.github.boblercat.gamblenelite.world;

import io.github.boblercat.gamblenelite.config.ModConfig;
import io.github.boblercat.gamblenelite.init.ModBlocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/** Generates silver in the Overworld: a little more common than gold, much rarer than iron. */
public class SilverOreGenerator implements IWorldGenerator {

    private static final int VEINS_PER_CHUNK = 4;
    private static final int VEIN_SIZE = 8;
    private static final int MIN_Y = 4;
    private static final int MAX_Y = 36;

    private final WorldGenerator vein = new WorldGenMinable(ModBlocks.SILVER_ORE.getDefaultState(), VEIN_SIZE);

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (!ModConfig.generateSilverOre || world.provider.getDimensionType() != DimensionType.OVERWORLD) {
            return;
        }

        for (int i = 0; i < VEINS_PER_CHUNK; i++) {
            // WorldGenMinable adds the usual +8 offset itself.
            int x = chunkX * 16 + random.nextInt(16);
            int y = MIN_Y + random.nextInt(MAX_Y - MIN_Y);
            int z = chunkZ * 16 + random.nextInt(16);
            vein.generate(world, random, new BlockPos(x, y, z));
        }
    }

}
