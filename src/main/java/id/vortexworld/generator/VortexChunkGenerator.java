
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
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Random;

public final class VortexChunkGenerator extends ChunkGenerator {

    private final TerrainEngine terrain;
    private final BiomeManager biomeManager;

    private final NatureGenerator nature;
    private final RiverGenerator river;
    private final StructureGenerator structures;

    private final int seaLevel;

    private final boolean generateBedrock;
    private final boolean riversEnabled;
    private final boolean natureEnabled;
    private final boolean structuresEnabled;

    public VortexChunkGenerator(
            long seed,
            FileConfiguration config
    ) {

        seaLevel = config.getInt(
                "world.sea-level",
                62
        );

        int riverDepth = config.getInt(
                "rivers.depth",
                4
        );

        /*
         * TERRAIN ENGINE
         */

        terrain = new TerrainEngine(
                seed,
                config.getDouble(
                        "terrain.continental-scale",
                        0.004
                ),
                config.getDouble(
                        "terrain.detail-scale",
                        0.025
                ),
                config.getDouble(
                        "terrain.mountain-scale",
                        0.009
                ),
                config.getDouble(
                        "terrain.mountain-strength",
                        28.0
                ),
                config.getDouble(
                        "terrain.detail-strength",
                        7.0
                ),
                config.getDouble(
                        "world.base-height",
                        76
                ),
                config.getDouble(
                        "world.min-terrain-height",
                        48
                ),
                config.getDouble(
                        "world.max-terrain-height",
                        145
                ),
                config.getInt(
                        "rivers.width",
                        5
                ),
                riverDepth
        );

        /*
         * BIOME SYSTEM
         */

        biomeManager = new BiomeManager(
                seed,
                terrain,
                seaLevel
        );

        /*
         * NATURE SYSTEM
         */

        natureEnabled = config.getBoolean(
                "nature.enabled",
                true
        );

        nature = new NatureGenerator(
                terrain,
                biomeManager,
                natureEnabled,
                config.getInt(
                        "nature.trees-per-chunk",
                        12
                ),
                config.getBoolean(
                        "nature.vegetation",
                        true
                ),
                seaLevel
        );

        /*
         * RIVER SYSTEM
         */

        riversEnabled = config.getBoolean(
                "rivers.enabled",
                true
        );

        river = new RiverGenerator(
                terrain,
                riversEnabled,
                config.getBoolean(
                        "rivers.generate-waterfalls",
                        true
                ),
                riverDepth,
                config.getInt(
                        "rivers.water-level-offset",
                        0
                ),
                config.getInt(
                        "rivers.waterfall-min-height",
                        4
                )
        );

        /*
         * STRUCTURE SYSTEM
         */

        structuresEnabled = config.getBoolean(
                "structures.enabled",
                true
        );

        structures = new StructureGenerator(
                seed,
                terrain,
                config
        );

        /*
         * GENERATION SETTINGS
         */

        generateBedrock = config.getBoolean(
                "generation.bedrock",
                true
        );
    }

    /*
     * BIOME PROVIDER
     */

    @Override
    public BiomeProvider getDefaultBiomeProvider(
            WorldInfo worldInfo
    ) {
        return biomeManager;
    }

    /*
     * TERRAIN GENERATION
     *
     * Every column is generated from VortexWorld terrain.
     * Vanilla terrain is not used.
     */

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

                int terrainHeight = terrain.getHeight(
                        worldX,
                        worldZ
                );

                int height = Math.min(
                        terrainHeight,
                        maxY - 1
                );

                height = Math.max(
                        minY,
                        height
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

    /*
     * SURFACE GENERATION
     */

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

                height = Math.min(
                        height,
                        maxY - 1
                );

                height = Math.max(
                        height,
                        minY
                );

                /*
                 * Select surface biome.
                 */

                Biome biome = biomeManager.selectBiome(
                        worldX,
                        height,
                        worldZ
                );

                Material surface = getSurfaceMaterial(
                        biome,
                        height
                );

                Material filler = getFillerMaterial(
                        biome
                );

                /*
                 * Surface layer.
                 */

                data.setBlock(
                        x,
                        height,
                        z,
                        surface
                );

                /*
                 * Natural underground filler.
                 */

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

                /*
                 * Ocean water.
                 */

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

        /*
         * RIVER GENERATION
         */

        if (riversEnabled) {

            river.generate(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }

        /*
         * NATURE GENERATION
         */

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

        /*
         * CUSTOM STRUCTURES
         */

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

    /*
     * SURFACE MATERIALS
     */

    private Material getSurfaceMaterial(
            Biome biome,
            int height
    ) {

        /*
         * Snowy mountain peaks.
         */

        if (biome == Biome.FROZEN_PEAKS
                || biome == Biome.SNOWY_SLOPES) {

            return Material.SNOW_BLOCK;
        }

        if (biome == Biome.GROVE) {
            return Material.SNOW_BLOCK;
        }

        /*
         * Ocean floor.
         */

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

        /*
         * Desert and beaches.
         */

        if (biome == Biome.DESERT
                || biome == Biome.BEACH) {

            return Material.SAND;
        }

        /*
         * Badlands.
         */

        if (biome == Biome.BADLANDS) {
            return Material.RED_SAND;
        }

        if (biome == Biome.ERODED_BADLANDS) {
            return Material.TERRACOTTA;
        }

        /*
         * Wetlands.
         */

        if (biome == Biome.SWAMP
                || biome == Biome.MANGROVE_SWAMP) {

            return Material.MUD;
        }

        /*
         * Mushroom biome.
         */

        if (biome == Biome.MUSHROOM_FIELDS) {
            return Material.MYCELIUM;
        }

        /*
         * Taiga.
         */

        if (biome == Biome.OLD_GROWTH_PINE_TAIGA
                || biome == Biome.OLD_GROWTH_SPRUCE_TAIGA) {

            return Material.PODZOL;
        }

        /*
         * Default land.
         */

        return Material.GRASS_BLOCK;
    }

    /*
     * FILLER MATERIALS
     */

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

    /*
     * BEDROCK GENERATION
     */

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

    /*
     * HEIGHT MAP
     */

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

    /*
     * FULL CUSTOM GENERATION
     *
     * Vanilla decorations and structures are disabled.
     */

    @Override
    public boolean shouldGenerateDecorations() {
        return false;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return false;
    }
}
