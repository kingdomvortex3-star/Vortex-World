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

    public VortexChunkGenerator(
            long seed,
            org.bukkit.configuration.file.FileConfiguration config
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

        nature = new NatureGenerator(
                terrain,
                biomeManager,
                config.getBoolean("nature.enabled", true),
                config.getInt("nature.trees-per-chunk", 12),
                config.getBoolean("nature.vegetation", true),
                seaLevel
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

        generateBedrock = config.getBoolean(
                "generation.bedrock",
                true
        );

        decorations = config.getBoolean(
                "generation.vanilla-decorations",
                true
        );
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(WorldInfo worldInfo) {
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

                data.setBlock(x, height, z, surface);

                for (int depth = 1; depth <= 4; depth++) {
                    int y = height - depth;

                    if (y >= minY) {
                        data.setBlock(x, y, z, filler);
                    }
                }

                // Mengisi area laut sampai sea level.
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

        // Sungai.
        river.generate(
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );

        // Pohon dan vegetasi.
        nature.generate(
                worldInfo.getSeed(),
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );

        // Struktur custom VortexWorld.
        structures.generate(
                chunkX,
                chunkZ,
                minY,
                maxY,
                data
        );
    }

    private Material getSurfaceMaterial(Biome biome) {

        if (biome == Biome.OCEAN
                || biome == Biome.COLD_OCEAN
                || biome == Biome.LUKEWARM_OCEAN
                || biome == Biome.WARM_OCEAN) {
            return Material.SAND;
        }

        if (biome == Biome.DEEP_OCEAN
                || biome == Biome.FROZEN_OCEAN) {
            return Material.GRAVEL;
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

        if (biome == Biome.FROZEN_PEAKS
                || biome == Biome.SNOWY_SLOPES
                || biome == Biome.GROVE) {
            return Material.SNOW_BLOCK;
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
        // Vanilla structures dinonaktifkan.
        // Struktur custom tetap dibuat oleh StructureGenerator.
        return false;
    }
            }
