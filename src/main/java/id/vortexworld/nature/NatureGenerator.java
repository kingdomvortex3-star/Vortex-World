package id.vortexworld.nature;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Random;

public final class NatureGenerator {

    private final TerrainEngine terrain;
    private final BiomeManager biomes;

    private final boolean enabled;
    private final boolean vegetationEnabled;
    private final int treesPerChunk;
    private final int seaLevel;

    public NatureGenerator(
            TerrainEngine terrain,
            BiomeManager biomes
    ) {
        this(terrain, biomes, true, 12, true, 62);
    }

    public NatureGenerator(
            TerrainEngine terrain,
            BiomeManager biomes,
            boolean enabled,
            int treesPerChunk,
            boolean vegetationEnabled
    ) {
        this(
                terrain,
                biomes,
                enabled,
                treesPerChunk,
                vegetationEnabled,
                62
        );
    }

    public NatureGenerator(
            TerrainEngine terrain,
            BiomeManager biomes,
            boolean enabled,
            int treesPerChunk,
            boolean vegetationEnabled,
            int seaLevel
    ) {
        this.terrain = terrain;
        this.biomes = biomes;
        this.enabled = enabled;
        this.treesPerChunk = Math.max(0, Math.min(64, treesPerChunk));
        this.vegetationEnabled = vegetationEnabled;
        this.seaLevel = seaLevel;
    }

    public void generate(
            long seed,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (!enabled) {
            return;
        }

        Random random = new Random(
                seed
                ^ ((long) chunkX * 341873128712L)
                ^ ((long) chunkZ * 132897987541L)
        );

        int attempts = Math.max(
                treesPerChunk,
                vegetationEnabled ? 8 : 0
        );

        for (int attempt = 0; attempt < attempts; attempt++) {

            int x = 2 + random.nextInt(12);
            int z = 2 + random.nextInt(12);

            int worldX = chunkX * 16 + x;
            int worldZ = chunkZ * 16 + z;

            int y = terrain.getHeight(worldX, worldZ);

            if (y < minY || y + 13 >= maxY) {
                continue;
            }

            // Jangan menanam di bawah permukaan laut.
            if (y < seaLevel) {
                continue;
            }

            if (y + 1 >= maxY) {
                continue;
            }

            Material ground = data.getType(x, y, z);
            Material above = data.getType(x, y + 1, z);

            if (!canGrowOn(ground)) {
                continue;
            }

            // Posisi tumbuh harus benar-benar kosong.
            if (above != Material.AIR) {
                continue;
            }

            Biome biome = biomes.selectBiome(
                    worldX,
                    y,
                    worldZ
            );

            if (attempt < treesPerChunk) {
                double treeChance = getTreeChance(biome);

                if (treeChance > 0.0
                        && random.nextDouble() < treeChance) {
                    generateTree(
                            data,
                            random,
                            x,
                            y + 1,
                            z,
                            biome
                    );
                }
            }

            if (vegetationEnabled) {
                generateVegetation(
                        data,
                        random,
                        x,
                        y + 1,
                        z,
                        biome
                );
            }
        }
    }

    private boolean canGrowOn(Material material) {
        return material == Material.GRASS_BLOCK
                || material == Material.DIRT
                || material == Material.COARSE_DIRT
                || material == Material.PODZOL
                || material == Material.MYCELIUM
                || material == Material.MOSS_BLOCK
                || material == Material.ROOTED_DIRT
                || material == Material.MUD;
    }

    private double getTreeChance(Biome biome) {

        if (biome == Biome.DARK_FOREST) {
            return 0.78;
        }

        if (biome == Biome.JUNGLE) {
            return 0.82;
        }

        if (biome == Biome.OLD_GROWTH_PINE_TAIGA
                || biome == Biome.OLD_GROWTH_SPRUCE_TAIGA) {
            return 0.72;
        }

        if (biome == Biome.FOREST) {
            return 0.58;
        }

        if (biome == Biome.CHERRY_GROVE) {
            return 0.42;
        }

        if (biome == Biome.WINDSWEPT_FOREST) {
            return 0.32;
        }

        if (biome == Biome.GROVE) {
            return 0.28;
        }

        if (biome == Biome.MEADOW) {
            return 0.08;
        }

        if (biome == Biome.SAVANNA) {
            return 0.16;
        }

        if (biome == Biome.SWAMP
                || biome == Biome.MANGROVE_SWAMP) {
            return 0.32;
        }

        return 0.0;
    }

    private void generateTree(
            ChunkData data,
            Random random,
            int x,
            int y,
            int z,
            Biome biome
    ) {
        Material log;
        Material leaves;

        if (biome == Biome.CHERRY_GROVE) {
            log = Material.CHERRY_LOG;
            leaves = Material.CHERRY_LEAVES;

        } else if (biome == Biome.JUNGLE) {
            log = Material.JUNGLE_LOG;
            leaves = Material.JUNGLE_LEAVES;

        } else if (biome == Biome.OLD_GROWTH_PINE_TAIGA
                || biome == Biome.OLD_GROWTH_SPRUCE_TAIGA
                || biome == Biome.GROVE) {
            log = Material.SPRUCE_LOG;
            leaves = Material.SPRUCE_LEAVES;

        } else if (biome == Biome.DARK_FOREST) {
            log = Material.DARK_OAK_LOG;
            leaves = Material.DARK_OAK_LEAVES;

        } else if (biome == Biome.SAVANNA) {
            log = Material.ACACIA_LOG;
            leaves = Material.ACACIA_LEAVES;

        } else if (biome == Biome.SWAMP
                || biome == Biome.MANGROVE_SWAMP) {
            log = Material.MANGROVE_LOG;
            leaves = Material.MANGROVE_LEAVES;

        } else {
            log = Material.OAK_LOG;
            leaves = Material.OAK_LEAVES;
        }

        int height = getTreeHeight(random, biome);

        for (int i = 0; i < height; i++) {
            setBlock(data, x, y + i, z, log);
        }

        int crownY = y + height - 1;

        if (biome == Biome.OLD_GROWTH_PINE_TAIGA
                || biome == Biome.OLD_GROWTH_SPRUCE_TAIGA
                || biome == Biome.GROVE
                || biome == Biome.SAVANNA) {
            generateConicalLeaves(
                    data,
                    x,
                    crownY,
                    z,
                    leaves
            );
            return;
        }

        int radius = biome == Biome.JUNGLE ? 3 : 2;

        for (int layer = 0; layer < 3; layer++) {
            int layerRadius = layer == 2 ? 1 : radius;
            int leafY = crownY + layer - 1;

            for (int dx = -layerRadius; dx <= layerRadius; dx++) {
                for (int dz = -layerRadius; dz <= layerRadius; dz++) {

                    if (Math.abs(dx) == layerRadius
                            && Math.abs(dz) == layerRadius
                            && random.nextBoolean()) {
                        continue;
                    }

                    setLeaf(
                            data,
                            x + dx,
                            leafY,
                            z + dz,
                            leaves
                    );
                }
            }
        }

        setLeaf(data, x, crownY + 2, z, leaves);
    }

    private int getTreeHeight(Random random, Biome biome) {
        if (biome == Biome.JUNGLE) {
            return 7 + random.nextInt(5);
        }

        if (biome == Biome.OLD_GROWTH_PINE_TAIGA
                || biome == Biome.OLD_GROWTH_SPRUCE_TAIGA) {
            return 7 + random.nextInt(4);
        }

        if (biome == Biome.CHERRY_GROVE) {
            return 4 + random.nextInt(3);
        }

        if (biome == Biome.SAVANNA) {
            return 4 + random.nextInt(2);
        }

        return 4 + random.nextInt(3);
    }

    private void generateConicalLeaves(
            ChunkData data,
            int x,
            int crownY,
            int z,
            Material leaves
    ) {
        for (int layer = 0; layer < 5; layer++) {
            int radius = Math.max(1, 3 - layer / 2);
            int leafY = crownY - 2 + layer;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {

                    if (Math.abs(dx) + Math.abs(dz) > radius * 2) {
                        continue;
                    }

                    setLeaf(
                            data,
                            x + dx,
                            leafY,
                            z + dz,
                            leaves
                    );
                }
            }
        }

        setLeaf(data, x, crownY + 1, z, leaves);
    }

    private void generateVegetation(
            ChunkData data,
            Random random,
            int x,
            int y,
            int z,
            Biome biome
    ) {
        if (random.nextDouble() > 0.52) {
            return;
        }

        Material plant;

        if (biome == Biome.CHERRY_GROVE) {
            plant = random.nextInt(3) == 0
                    ? Material.PINK_PETALS
                    : Material.SHORT_GRASS;

        } else if (biome == Biome.SWAMP
                || biome == Biome.MANGROVE_SWAMP) {
            plant = random.nextBoolean()
                    ? Material.FERN
                    : Material.SHORT_GRASS;

        } else if (biome == Biome.MEADOW) {
            int choice = random.nextInt(5);

            plant = switch (choice) {
                case 0 -> Material.POPPY;
                case 1 -> Material.DANDELION;
                case 2 -> Material.AZURE_BLUET;
                case 3 -> Material.OXEYE_DAISY;
                default -> Material.SHORT_GRASS;
            };

        } else if (biome == Biome.BADLANDS
                || biome == Biome.ERODED_BADLANDS
                || biome == Biome.DESERT) {
            plant = Material.DEAD_BUSH;

        } else if (biome == Biome.JUNGLE) {
            plant = random.nextBoolean()
                    ? Material.FERN
                    : Material.SHORT_GRASS;

        } else {
            int choice = random.nextInt(4);

            plant = switch (choice) {
                case 0 -> Material.FERN;
                case 1 -> Material.SHORT_GRASS;
                case 2 -> Material.TALL_GRASS;
                default -> Material.DANDELION;
            };
        }

        if (y >= seaLevel
                && y >= data.getMinHeight()
                && y < data.getMaxHeight()
                && data.getType(x, y, z) == Material.AIR) {
            data.setBlock(x, y, z, plant);
        }
    }

    private void setBlock(
            ChunkData data,
            int x,
            int y,
            int z,
            Material material
    ) {
        if (x < 0 || x >= 16
                || z < 0 || z >= 16
                || y < data.getMinHeight()
                || y >= data.getMaxHeight()) {
            return;
        }

        data.setBlock(x, y, z, material);
    }

    private void setLeaf(
            ChunkData data,
            int x,
            int y,
            int z,
            Material leaves
    ) {
        if (x < 0 || x >= 16
                || z < 0 || z >= 16
                || y < data.getMinHeight()
                || y >= data.getMaxHeight()) {
            return;
        }

        if (data.getType(x, y, z) == Material.AIR) {
            data.setBlock(x, y, z, leaves);
        }
    }
                }
