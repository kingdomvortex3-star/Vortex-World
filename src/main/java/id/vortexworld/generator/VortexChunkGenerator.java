package id.vortexworld.generator;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.cave.CaveDecorationGenerator;
import id.vortexworld.cave.CaveGenerator;
import id.vortexworld.cave.DungeonGenerator;
import id.vortexworld.cave.UndergroundStructureGenerator;
import id.vortexworld.nature.NatureGenerator;
import id.vortexworld.ocean.OceanFeatureGenerator;
import id.vortexworld.river.RiverGenerator;
import id.vortexworld.sky.SkyIslandGenerator;
import id.vortexworld.structure.StructureGenerator;
import id.vortexworld.structure.VillageGenerator;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

public final class VortexChunkGenerator extends ChunkGenerator {

    private final TerrainEngine terrain;
    private final BiomeManager biomeManager;

    private final CaveGenerator caves;
    private final CaveDecorationGenerator caveDecorations;
    private final UndergroundStructureGenerator undergroundStructures;
    private final DungeonGenerator dungeons;

    private final NatureGenerator nature;
    private final RiverGenerator river;
    private final StructureGenerator structures;
    private final VillageGenerator villages;

    private final SkyIslandGenerator skyIslands;
    private final OceanFeatureGenerator oceanFeatures;

    private final int seaLevel;

    private final boolean generateBedrock;
    private final boolean cavesEnabled;
    private final boolean caveDecorationsEnabled;
    private final boolean undergroundStructuresEnabled;
    private final boolean dungeonsEnabled;
    private final boolean riversEnabled;
    private final boolean natureEnabled;
    private final boolean structuresEnabled;
    private final boolean villagesEnabled;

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
                config.getInt(
                        "caves.decoration-attempts",
                        100
                )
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

        dungeonsEnabled = config.getBoolean(
                "caves.dungeons.enabled",
                true
        );

        dungeons = new DungeonGenerator(
                seed,
                terrain,
                dungeonsEnabled,
                config.getInt("caves.dungeons.spacing", 32),
                config.getInt(
                        "caves.dungeons.minimum-depth",
                        30
                ),
                config.getInt(
                        "caves.dungeons.maximum-depth",
                        65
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

        structuresEnabled = config.getBoolean(
                "structures.enabled",
                true
        );

        structures = new StructureGenerator(
                seed,
                terrain,
                biomeManager,
                config
        );

        villagesEnabled = config.getBoolean(
                "villages.enabled",
                true
        );

        villages = new VillageGenerator(
                seed,
                terrain,
                biomeManager,
                config.getInt(
                        "villages.spacing",
                        512
                ),
                config.getDouble(
                        "villages.spawn-chance",
                        0.18
                ),
                seaLevel
        );

        skyIslands = new SkyIslandGenerator(
                seed,
                config
        );

        oceanFeatures = new OceanFeatureGenerator(
                seed,
                terrain,
                biomeManager,
                seaLevel,
                config.getBoolean(
                        "ocean-features.enabled",
                        true
                ),
                config.getInt(
                        "ocean-features.coral-attempts",
                        9
                ),
                config.getInt(
                        "ocean-features.vegetation-attempts",
                        14
                )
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

        skyIslands.generate(
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );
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

        int waterLevel = Math.max(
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

                String profile = biomeManager.getProfileName(
                        worldX,
                        worldZ
                );

                Material surface = getSurfaceMaterial(
                        profile,
                        biome
                );

                Material filler = getFillerMaterial(
                        profile,
                        biome
                );

                data.setBlock(
                        x,
                        height,
                        z,
                        surface
                );

                for (int depth = 1; depth <= 4; depth++) {
                    int y = height - depth;

                    if (y < minY) break;

                    data.setBlock(
                            x,
                            y,
                            z,
                            filler
                    );
                }

                if (height < waterLevel) {
                    for (int y = height + 1; y <= waterLevel; y++) {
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

        if (riversEnabled) {
            river.generate(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }

        oceanFeatures.generate(
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );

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

        if (cavesEnabled && dungeonsEnabled) {
            dungeons.generate(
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

        if (villagesEnabled) {
            villages.generate(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }
    }

    private Material getSurfaceMaterial(
            String profile,
            Biome biome
    ) {
        if (profile.contains("red_desert")
                || profile.contains("badlands")
                || profile.contains("eroded")) {
            return Material.RED_SAND;
        }

        if (profile.contains("desert")
                || profile.contains("beach")
                || profile.contains("coast")
                || profile.contains("ocean")) {
            if (profile.contains("rocky")) {
                return Material.STONE;
            }
            return Material.SAND;
        }

        if (profile.contains("swamp")
                || profile.contains("wetland")
                || profile.contains("mangrove")) {
            return Material.MUD;
        }

        if (profile.contains("mushroom")) {
            return Material.MYCELIUM;
        }

        if (profile.contains("pine")
                || profile.contains("taiga")
                || profile.contains("ancient_birch")) {
            return Material.PODZOL;
        }

        if (profile.contains("snow")
                || profile.contains("frozen")
                || profile.contains("ice_spikes")
                || profile.contains("alpine")) {
            return Material.SNOW_BLOCK;
        }

        if (profile.contains("lush")) {
            return Material.MOSS_BLOCK;
        }

        if (profile.contains("savanna")) {
            return Material.COARSE_DIRT;
        }

        if (profile.contains("volcanic")) {
            return Material.BLACKSTONE;
        }

        if (profile.contains("crystal")) {
            return Material.CALCITE;
        }

        if (biome == Biome.BADLANDS) {
            return Material.RED_SAND;
        }

        if (biome == Biome.MUSHROOM_FIELDS) {
            return Material.MYCELIUM;
        }

        if (biome == Biome.SNOWY_PLAINS
                || biome == Biome.FROZEN_PEAKS
                || biome == Biome.SNOWY_SLOPES) {
            return Material.SNOW_BLOCK;
        }

        return Material.GRASS_BLOCK;
    }

    private Material getFillerMaterial(
            String profile,
            Biome biome
    ) {
        if (profile.contains("red_desert")
                || profile.contains("badlands")
                || profile.contains("eroded")) {
            return Material.RED_SANDSTONE;
        }

        if (profile.contains("desert")
                || profile.contains("beach")
                || profile.contains("coast")
                || profile.contains("ocean")) {
            return Material.SANDSTONE;
        }

        if (profile.contains("swamp")
                || profile.contains("wetland")
                || profile.contains("mangrove")) {
            return Material.MUD;
        }

        if (profile.contains("mushroom")) {
            return Material.DIRT;
        }

        if (profile.contains("pine")
                || profile.contains("taiga")) {
            return Material.COARSE_DIRT;
        }

        if (profile.contains("volcanic")) {
            return Material.TUFF;
        }

        if (profile.contains("crystal")) {
            return Material.CALCITE;
        }

        if (biome == Biome.BADLANDS
                || biome == Biome.ERODED_BADLANDS) {
            return Material.RED_SANDSTONE;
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
        if (!generateBedrock) return;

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
