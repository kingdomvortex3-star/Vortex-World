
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

    public NatureGenerator(
            TerrainEngine terrain,
            BiomeManager biomes
    ) {
        this.terrain = terrain;
        this.biomes = biomes;
    }

    public void generate(
            long seed,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        Random random = new Random(
                seed ^ ((long) chunkX * 341873128712L)
                ^ ((long) chunkZ * 132897987541L)
        );

        for (int attempt = 0; attempt < 9; attempt++) {

            int x = 3 + random.nextInt(10);
            int z = 3 + random.nextInt(10);

            int worldX = chunkX * 16 + x;
            int worldZ = chunkZ * 16 + z;

            int y = terrain.getHeight(worldX, worldZ);

            if (y < minY || y + 10 >= maxY) {
                continue;
            }

            Biome biome = biomes.selectBiome(
                    worldX,
                    y,
                    worldZ
            );

            if (data.getType(x, y, z) != Material.GRASS_BLOCK) {
                continue;
            }

            if (isForest(biome)) {
                if (random.nextDouble() < 0.65) {
                    generateTree(data, random, x, y + 1, z, biome);
                }
            }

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

    private boolean isForest(Biome biome) {
        return biome.equals(Biome.FOREST)
                || biome.equals(Biome.DARK_FOREST)
                || biome.equals(Biome.JUNGLE)
                || biome.equals(Biome.CHERRY_GROVE)
                || biome.equals(Biome.OLD_GROWTH_PINE_TAIGA)
                || biome.equals(Biome.OLD_GROWTH_SPRUCE_TAIGA)
                || biome.equals(Biome.WINDSWEPT_FOREST)
                || biome.equals(Biome.GROVE);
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

        if (biome.equals(Biome.CHERRY_GROVE)) {
            log = Material.CHERRY_LOG;
            leaves = Material.CHERRY_LEAVES;
        } else if (biome.equals(Biome.JUNGLE)) {
            log = Material.JUNGLE_LOG;
            leaves = Material.JUNGLE_LEAVES;
        } else if (biome.equals(Biome.OLD_GROWTH_PINE_TAIGA)
                || biome.equals(Biome.OLD_GROWTH_SPRUCE_TAIGA)
                || biome.equals(Biome.GROVE)) {
            log = Material.SPRUCE_LOG;
            leaves = Material.SPRUCE_LEAVES;
        } else if (biome.equals(Biome.DARK_FOREST)) {
            log = Material.DARK_OAK_LOG;
            leaves = Material.DARK_OAK_LEAVES;
        } else {
            log = Material.OAK_LOG;
            leaves = Material.OAK_LEAVES;
        }

        int height = 4 + random.nextInt(3);

        for (int i = 0; i < height; i++) {
            setBlock(data, x, y + i, z, log);
        }

        int crownY = y + height - 1;

        for (int layer = 0; layer < 3; layer++) {
            int radius = layer == 2 ? 1 : 2;
            int leafY = crownY + layer - 1;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {

                    if (Math.abs(dx) == radius
                            && Math.abs(dz) == radius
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

    private void generateVegetation(
            ChunkData data,
            Random random,
            int x,
            int y,
            int z,
            Biome biome
    ) {
        if (random.nextDouble() > 0.45) {
            return;
        }

        Material plant;

        if (biome.equals(Biome.CHERRY_GROVE)) {
            plant = random.nextBoolean()
                    ? Material.PINK_PETALS
                    : Material.SHORT_GRASS;
        } else if (biome.equals(Biome.SWAMP)
                || biome.equals(Biome.MANGROVE_SWAMP)) {
            plant = Material.FERN;
        } else if (biome.equals(Biome.MEADOW)) {
            plant = random.nextBoolean()
                    ? Material.POPPY
                    : Material.DANDELION;
        } else {
            plant = random.nextBoolean()
                    ? Material.SHORT_GRASS
                    : Material.TALL_GRASS;
        }

        if (y < data.getMaxHeight()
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
        if (x < 0 || x >= 16 || z < 0 || z >= 16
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
        if (x < 0 || x >= 16 || z < 0 || z >= 16
                || y < data.getMinHeight()
                || y >= data.getMaxHeight()) {
            return;
        }

        Material current = data.getType(x, y, z);

        if (current == Material.AIR) {
            data.setBlock(x, y, z, leaves);
        }
    }
}
