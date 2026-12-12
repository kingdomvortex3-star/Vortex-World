
package id.vortexworld.generator;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.nature.NatureGenerator;
import id.vortexworld.river.RiverGenerator;
import id.vortexworld.structure.StructureGenerator;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.HeightMap;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

public final class VortexChunkGenerator extends ChunkGenerator {

    private final TerrainEngine terrain;
    private final BiomeManager biomeManager;
    private final NatureGenerator nature;
    private final RiverGenerator river;
    private final StructureGenerator structures;

    private final int seaLevel;

    private final boolean generateBedrock;
    private final boolean decorations;
    private final boolean vanillaStructures;

    public VortexChunkGenerator(
            long seed,
            org.bukkit.configuration.file.FileConfiguration config
    ) {
        int riverWidth = config.getInt("rivers.width", 5);
        int riverDepth = config.getInt("rivers.depth", 4);

        terrain = new TerrainEngine(
                seed,
                config.getDouble("terrain.continental-scale", 0.004),
                config.getDouble("terrain.detail-scale", 0.025),
                config.getDouble("terrain.mountain-scale", 0.009),
                config.getDouble("terrain.mountain-strength", 28.0),
                config.getDouble("terrain.detail-strength", 7.0),
                config.getDouble("world.base-height", 76),
                config.getDouble("world.min-terrain-height", 48),
                config.getDouble("world.max-terrain-height", 145),
                riverWidth,
                riverDepth
        );

        biomeManager = new BiomeManager(seed);

        nature = new NatureGenerator(
                terrain,
                biomeManager
        );

        river = new RiverGenerator(
                terrain,
                config.getBoolean("rivers.enabled", true),
                config.getBoolean("rivers.generate-waterfalls", true),
                riverDepth,
                config.getInt("rivers.water-level-offset", 0),
                config.getInt("rivers.waterfall-min-height", 4)
        );

        structures = new StructureGenerator(
                seed,
                terrain,
                config
        );

        seaLevel = config.getInt("world.sea-level", 62);

        generateBedrock = config.getBoolean(
                "generation.bedrock",
                true
        );

        decorations = config.getBoolean(
                "generation.vanilla-decorations",
                true
        );

        vanillaStructures = config.getBoolean(
                "generation.vanilla-structures",
                true
        );
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(
            WorldInfo worldInfo
    ) {
        return biomeManager;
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

                int height = Math.min(
                        terrain.getHeight(worldX, worldZ),
                        maxY - 1
                );

                for (int y = minY; y <= height; y++) {
                    data.setBlock(
                            x,
                            y,
                            z,
                            Material.STONE
                    );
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

                int height = Math.min(
                        terrain.getHeight(worldX, worldZ),
                        maxY - 1
                );

                if (height < minY) {
                    continue;
                }

                Biome biome = biomeManager.selectBiome(
                        worldX,
                        height,
                        worldZ
                );

                Material surface = getSurfaceMaterial(biome);
                Material filler = getFillerMaterial(biome);

                data.setBlock(
                        x,
                        height,
                        z,
                        surface
                );

                for (int depth = 1; depth <= 4; depth++) {
                    int y = height - depth;

                    if (y >= minY) {
                        data.setBlock(
                                x,
                                y,
                                z,
                                filler
                        );
                    }
                }

                if (height < seaLevel) {
                    for (int y = height + 1;
                         y <= seaLevel && y < maxY;
                         y++) {

                        data.setBlock(
                                x,
                                y,
                                z,
                                Material.WATER
                        );
                    }
                }
            }
        }

        river.generate(
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );

        nature.generate(
                worldInfo.getSeed(),
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );

        structures.generate(
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );
    }

    private Material getSurfaceMaterial(Biome biome) {

        if (biome.equals(Biome.DESERT)
                || biome.equals(Biome.BADLANDS)
                || biome.equals(Biome.ERODED_BADLANDS)
                || biome.equals(Biome.BEACH)) {
            return Material.SAND;
        }

        if (biome.equals(Biome.FROZEN_PEAKS)
                || biome.equals(Biome.SNOWY_SLOPES)
                || biome.equals(Biome.GROVE)) {
            return Material.SNOW_BLOCK;
        }

        if (biome.equals(Biome.SWAMP)
                || biome.equals(Biome.MANGROVE_SWAMP)) {
            return Material.MUD;
        }

        if (biome.equals(Biome.MUSHROOM_FIELDS)) {
            return Material.MYCELIUM;
        }

        return Material.GRASS_BLOCK;
    }

    private Material getFillerMaterial(Biome biome) {

        if (biome.equals(Biome.DESERT)
                || biome.equals(Biome.BEACH)) {
            return Material.SAND;
        }

        if (biome.equals(Biome.BADLANDS)
                || biome.equals(Biome.ERODED_BADLANDS)) {
            return Material.RED_SANDSTONE;
        }

        if (biome.equals(Biome.SWAMP)
                || biome.equals(Biome.MANGROVE_SWAMP)) {
            return Material.MUD;
        }

        if (biome.equals(Biome.MUSHROOM_FIELDS)) {
            return Material.DIRT;
        }

        return Material.DIRT;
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

                data.setBlock(
                        x,
                        minY,
                        z,
                        Material.BEDROCK
                );

                if (minY + 1 < data.getMaxHeight()) {
                    data.setBlock(
                            x,
                            minY + 1,
                            z,
                            Material.BEDROCK
                    );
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
        return vanillaStructures;
    }
}
