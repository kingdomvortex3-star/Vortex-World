
package id.vortexworld.generator;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.HeightMap;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

public final class VortexChunkGenerator extends ChunkGenerator {

    private final TerrainEngine terrain;
    private final int seaLevel;
    private final boolean generateBedrock;
    private final boolean decorations;
    private final boolean structures;

    public VortexChunkGenerator(
            long seed,
            org.bukkit.configuration.file.FileConfiguration config
    ) {
        this.terrain = new TerrainEngine(
                seed,
                config.getDouble("terrain.continental-scale", 0.004),
                config.getDouble("terrain.detail-scale", 0.025),
                config.getDouble("terrain.mountain-scale", 0.009),
                config.getDouble("terrain.mountain-strength", 28.0),
                config.getDouble("terrain.detail-strength", 7.0),
                config.getDouble("world.base-height", 76),
                config.getDouble("world.min-terrain-height", 48),
                config.getDouble("world.max-terrain-height", 145)
        );

        this.seaLevel = config.getInt("world.sea-level", 62);
        this.generateBedrock = config.getBoolean("generation.bedrock", true);
        this.decorations = config.getBoolean("generation.vanilla-decorations", true);
        this.structures = config.getBoolean("generation.vanilla-structures", true);
    }

    @Override
    public void generateNoise(
            WorldInfo worldInfo,
            Random random,
            int chunkX,
            int chunkZ,
            ChunkData data
    ) {
        int minY = data.getMinHeight();
        int maxY = data.getMaxHeight();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;

                int height = terrain.getHeight(worldX, worldZ);

                for (int y = minY; y <= height && y < maxY; y++) {
                    data.setBlock(x, y, z, Material.STONE);
                }
            }
        }
    }

    @Override
    public void generateSurface(
            WorldInfo worldInfo,
            Random random,
            int chunkX,
            int chunkZ,
            ChunkData data
    ) {
        int minY = data.getMinHeight();
        int maxY = data.getMaxHeight();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;

                int height = terrain.getHeight(worldX, worldZ);

                if (height >= maxY || height < minY) {
                    continue;
                }

                data.setBlock(x, height, z, Material.GRASS_BLOCK);

                for (int depth = 1; depth <= 4; depth++) {
                    int y = height - depth;

                    if (y >= minY) {
                        data.setBlock(x, y, z, Material.DIRT);
                    }
                }

                if (height < seaLevel) {
                    for (int y = height + 1; y <= seaLevel && y < maxY; y++) {
                        data.setBlock(x, y, z, Material.WATER);
                    }
                }
            }
        }
    }

    @Override
    public void generateBedrock(
            WorldInfo worldInfo,
            Random random,
            int chunkX,
            int chunkZ,
            ChunkData data
    ) {
        if (!generateBedrock) {
            return;
        }

        int minY = data.getMinHeight();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                data.setBlock(x, minY, z, Material.BEDROCK);

                if (minY + 1 < data.getMaxHeight()) {
                    data.setBlock(x, minY + 1, z, Material.BEDROCK);
                }
            }
        }
    }

    @Override
    public int getBaseHeight(
            WorldInfo worldInfo,
            Random random,
            int x,
            int z,
            HeightMap heightMap
    ) {
        return terrain.getHeight(x, z) + 1;
    }

    @Override
    public boolean shouldGenerateDecorations() {
        return decorations;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return structures;
    }
}
