
package id.vortexworld.generator;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.cave.CaveGenerator;
import id.vortexworld.cave.CaveDecorationGenerator;
import id.vortexworld.cave.UndergroundStructureGenerator;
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
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Random;

public final class VortexChunkGenerator extends ChunkGenerator {

    private final TerrainEngine terrain;
    private final BiomeManager biomeManager;

    private final CaveGenerator caves;
    private final CaveDecorationGenerator caveDecorations;
    private final UndergroundStructureGenerator undergroundStructures;

    private final NatureGenerator nature;
    private final RiverGenerator river;
    private final StructureGenerator structures;

    private final int seaLevel;

    private final boolean generateBedrock;
    private final boolean cavesEnabled;
    private final boolean caveDecorationsEnabled;
    private final boolean undergroundStructuresEnabled;
    private final boolean riversEnabled;
    private final boolean natureEnabled;
    private final boolean structuresEnabled;

    public VortexChunkGenerator(
            long seed,
            FileConfiguration config
    ) {
        seaLevel = config.getInt("world.sea-level", 62);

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
                config.getInt("rivers.width", 5),
                riverDepth
        );

        biomeManager = new BiomeManager(
                seed,
                terrain,
                seaLevel
        );

        cavesEnabled = config.getBoolean(
                "caves.enabled",
                true
        );

        caveDecorationsEnabled = config.getBoolean(
                "caves.decorations",
                true
        );

        caves = new CaveGenerator(
                seed,
                terrain,
                config
        );

        caveDecorations = new CaveDecorationGenerator(
                seed,
                terrain,
                biomeManager,
                cavesEnabled && caveDecorationsEnabled,
                config.getInt("caves.decoration-attempts", 100)
        );

        undergroundStructuresEnabled = config.getBoolean(
                "caves.underground-structures.enabled",
                true
        );

        undergroundStructures = new UndergroundStructureGenerator(
                seed,
                terrain,
                undergroundStructuresEnabled,
                config.getBoolean(
                        "caves.underground-structures.secret-rooms",
                        true
                ),
                config.getBoolean(
                        "caves.underground-structures.ancient-ruins",
                        true
                ),
                config.getBoolean(
                        "caves.underground-structures.boss-chambers",
                        true
                ),
                config.getInt(
                        "caves.underground-structures.spacing",
                        18
                ),
                config.getInt(
                        "caves.underground-structures.minimum-depth",
                        24
                ),
                config.getInt(
                        "caves.underground-structures.maximum-depth",
                        55
                )
        );

        natureEnabled = config.getBoolean(
                "nature.enabled",
                true
        );

        nature = new NatureGenerator(
                terrain,
                biomeManager,
                natureEnabled,
                config.getInt("nature.trees-per-chunk", 12),
                config.getBoolean("nature.vegetation", true),
                seaLevel
        );

        riversEnabled = config.getBoolean(
                "rivers.enabled",
                true
        );

        river = new RiverGenerator(
                terrain,
                riversEnabled,
                config.getBoolean("rivers.generate-waterfalls", true),
                riverDepth,
                config.getInt("rivers.water-level-offset", 0),
                config.getInt("rivers.waterfall-min-height", 4)
        );

        structuresEnabled = config.getBoolean(
                "structures.enabled",
                true
        );

        structures = new StructureGenerator(
                seed,
                terrain,
                config
        );

        generateBedrock = config.getBoolean(
                "generation.bedrock",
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

                int height = terrain.getHeight(
                        worldX,
                        worldZ
                );

                height = Math.max(
                        minY,
                        Math.min(height, maxY - 1)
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

        if (cavesEnabled) {
            caves.generate(
                    data,
                    chunkX,
                    chunkZ,
                    minY,
                    maxY
            );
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

        int actualSeaLevel = Math.max(
                minY,
                Math.min(seaLevel, maxY - 1)
        );

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;

                int height = terrain.getHeight(
                        worldX,
                        worldZ
                );

                height = Math.max(
                        minY,
                        Math.min(height, maxY - 1)
                );

                Biome biome = biomeManager.selectBiome(
                        worldX,
                        height,
                        worldZ
                );

                Material surface = getSurfaceMaterial(
                        biome,
                        height
                );

                Material filler = getFillerMaterial(biome);

                data.setBlock(
                        x,
                        height,
                        z,
                        surface
                );

                for (int depth = 1; depth <= 4; depth++) {
                    int y = height - depth;

                    if (y < minY) {
                        break;
                    }

                    data.setBlock(
                            x,
                            y,
                            z,
                            filler
                    );
                }

                if (height < actualSeaLevel) {
                    for (int y = height + 1;
                         y <= actualSeaLevel;
                         y++) {

                        if (y >= minY && y < maxY) {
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
        }

        if (riversEnabled) {
            river.generate(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }

        if (cavesEnabled && caveDecorationsEnabled) {
            caveDecorations.generate(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }

        if (cavesEnabled && undergroundStructuresEnabled) {
            undergroundStructures.generate(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }

        if (natureEnabled) {
            nature.generate(
                    worldInfo.getSeed(),
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }

        if (structuresEnabled) {
            structures.generate(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }
    }

    private Material getSurfaceMaterial(
            Biome biome,
            int height
    ) {
        if (biome == Biome.FROZEN_PEAKS
                || biome == Biome.SNOWY_SLOPES
                || biome == Biome.GROVE) {
            return Material.SNOW_BLOCK;
        }

        if (biome == Biome.DEEP_OCEAN
                || biome == Biome.FROZEN_OCEAN) {
            return Material.GRAVEL;
        }

        if (biome == Biome.OCEAN
                || biome == Biome.COLD_OCEAN
                || biome == Biome.LUKEWARM_OCEAN
                || biome == Biome.WARM_OCEAN) {
            return Material.SAND;
        }

        if (biome == Biome.DESERT
                || biome == Biome.BEACH) {
            return Material.SAND;
        }

        if (biome == Biome.BADLANDS) {
            return Material.RED_SAND;
        }

        if (biome == Biome.ERODED_BADLANDS) {
            return Material.TERRACOTTA;
        }

        if (biome == Biome.SWAMP
                || biome == Biome.MANGROVE_SWAMP) {
            return Material.MUD;
        }

        if (biome == Biome.MUSHROOM_FIELDS) {
            return Material.MYCELIUM;
        }

        if (biome == Biome.OLD_GROWTH_PINE_TAIGA
                || biome == Biome.OLD_GROWTH_SPRUCE_TAIGA) {
            return Material.PODZOL;
        }

        return Material.GRASS_BLOCK;
    }

    private Material getFillerMaterial(Biome biome) {
        if (biome == Biome.OCEAN
                || biome == Biome.COLD_OCEAN
                || biome == Biome.LUKEWARM_OCEAN
                || biome == Biome.WARM_OCEAN
                || biome == Biome.DESERT
                || biome == Biome.BEACH) {
            return Material.SANDSTONE;
        }

        if (biome == Biome.DEEP_OCEAN
                || biome == Biome.FROZEN_OCEAN) {
            return Material.STONE;
        }

        if (biome == Biome.BADLANDS
                || biome == Biome.ERODED_BADLANDS) {
            return Material.RED_SANDSTONE;
        }

        if (biome == Biome.SWAMP
                || biome == Biome.MANGROVE_SWAMP) {
            return Material.MUD;
        }

        if (biome == Biome.MUSHROOM_FIELDS) {
            return Material.DIRT;
        }

        if (biome == Biome.OLD_GROWTH_PINE_TAIGA
                || biome == Biome.OLD_GROWTH_SPRUCE_TAIGA) {
            return Material.COARSE_DIRT;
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
        int maxY = data.getMaxHeight();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                data.setBlock(
                        x,
                        minY,
                        z,
                        Material.BEDROCK
                );

                if (minY + 1 < maxY) {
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
        return false;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return false;
    }
}
