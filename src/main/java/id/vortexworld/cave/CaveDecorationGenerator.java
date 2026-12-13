
package id.vortexworld.cave;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Random;

public final class CaveDecorationGenerator {

    private final long seed;
    private final TerrainEngine terrain;
    private final BiomeManager biomes;

    private final boolean enabled;
    private final int attempts;

    public CaveDecorationGenerator(
            long seed,
            TerrainEngine terrain,
            BiomeManager biomes,
            boolean enabled,
            int attempts
    ) {
        this.seed = seed;
        this.terrain = terrain;
        this.biomes = biomes;
        this.enabled = enabled;
        this.attempts = Math.max(0, attempts);
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (!enabled || attempts == 0) {
            return;
        }

        Random random = new Random(
                seed
                        ^ ((long) chunkX * 341873128712L)
                        ^ ((long) chunkZ * 132897987541L)
                        ^ 0x5F3759DFL
        );

        for (int i = 0; i < attempts; i++) {

            int x = random.nextInt(16);
            int z = random.nextInt(16);

            int worldX = chunkX * 16 + x;
            int worldZ = chunkZ * 16 + z;

            int surfaceY = terrain.getHeight(
                    worldX,
                    worldZ
            );

            int lowestY = Math.max(minY + 5, -48);
            int highestY = Math.min(
                    maxY - 6,
                    surfaceY - 10
            );

            if (highestY <= lowestY) {
                continue;
            }

            int y = lowestY + random.nextInt(
                    highestY - lowestY + 1
            );

            if (data.getType(x, y, z) != Material.AIR) {
                continue;
            }

            Biome biome = biomes.selectBiome(
                    worldX,
                    y,
                    worldZ
            );

            if (biome == Biome.LUSH_CAVES) {

                generateLush(
                        random, x, y, z, data
                );

            } else if (biome == Biome.DRIPSTONE_CAVES) {

                generateDripstone(
                        random, x, y, z,
                        data, minY, maxY
                );

            } else if (biome == Biome.DEEP_DARK) {

                generateDeepDark(
                        random, x, y, z, data
                );

            } else {

                generateGeneric(
                        random, x, y, z, data
                );
            }

            if (isDeep(worldX, y, worldZ)
                    && random.nextDouble() < 0.035) {

                generateCrystal(
                        random, x, y, z, data
                );
            }

            if (isVolcanic(worldX, worldZ)
                    && random.nextDouble() < 0.12) {

                generateVolcanic(
                        random, x, y, z, data
                );
            }

            if (random.nextDouble() < 0.08) {
                generateMushroom(
                        random, x, y, z, data
                );
            }
        }
    }

    private void generateLush(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        data.setBlock(
                x, y - 1, z,
                Material.MOSS_BLOCK
        );

        switch (random.nextInt(6)) {

            case 0 -> setIfAir(
                    data, x, y, z,
                    Material.SMALL_DRIPLEAF
            );

            case 1 -> setIfAir(
                    data, x, y, z,
                    Material.AZALEA
            );

            case 2 -> setIfAir(
                    data, x, y, z,
                    Material.FLOWERING_AZALEA
            );

            case 3 -> setIfAir(
                    data, x, y, z,
                    Material.FERN
            );

            case 4 -> setIfAir(
                    data, x, y, z,
                    Material.SHORT_GRASS
            );

            case 5 -> generateGlowBerries(
                    x, y, z, data
            );

            default -> {
            }
        }
    }

    private void generateGlowBerries(
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        for (int length = 1; length <= 4; length++) {

            int targetY = y + length;

            if (!inside(data, x, targetY, z)) {
                break;
            }

            if (data.getType(x, targetY, z)
                    != Material.AIR) {
                break;
            }

            data.setBlock(
                    x, targetY, z,
                    Material.CAVE_VINES
            );
        }
    }

    private void generateDripstone(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data,
            int minY,
            int maxY
    ) {
        boolean floor = isSolid(
                data.getType(x, y - 1, z)
        );

        boolean ceiling = isSolid(
                data.getType(x, y + 1, z)
        );

        if (floor && random.nextDouble() < 0.65) {

            int length = 1 + random.nextInt(5);

            for (int i = 0; i < length; i++) {

                int targetY = y + i;

                if (targetY >= maxY - 1
                        || data.getType(x, targetY, z)
                        != Material.AIR) {
                    break;
                }

                data.setBlock(
                        x,
                        targetY,
                        z,
                        Material.POINTED_DRIPSTONE
                );
            }
        }

        if (ceiling && random.nextDouble() < 0.65) {

            int length = 1 + random.nextInt(5);

            for (int i = 0; i < length; i++) {

                int targetY = y - i;

                if (targetY <= minY + 1
                        || data.getType(x, targetY, z)
                        != Material.AIR) {
                    break;
                }

                data.setBlock(
                        x,
                        targetY,
                        z,
                        Material.POINTED_DRIPSTONE
                );
            }
        }
    }

    private void generateCrystal(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isSolid(data.getType(x, y - 1, z))
                || !isAir(data, x, y, z)) {
            return;
        }

        data.setBlock(
                x, y - 1, z,
                Material.AMETHYST_BLOCK
        );

        Material crystal = random.nextInt(4) == 0
                ? Material.LARGE_AMETHYST_BUD
                : Material.AMETHYST_CLUSTER;

        data.setBlock(
                x, y, z,
                crystal
        );
    }

    private void generateDeepDark(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        data.setBlock(
                x, y - 1, z,
                Material.SCULK
        );

        if (random.nextDouble() < 0.25) {
            setIfAir(
                    data, x, y, z,
                    Material.SCULK_VEIN
            );
        }

        if (random.nextDouble() < 0.025) {
            setIfAir(
                    data, x, y, z,
                    Material.SCULK_CATALYST
            );
        }
    }

    private void generateVolcanic(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        data.setBlock(
                x, y - 1, z,
                random.nextBoolean()
                        ? Material.BASALT
                        : Material.BLACKSTONE
        );

        if (random.nextDouble() < 0.12) {
            setIfAir(
                    data, x, y, z,
                    Material.MAGMA_BLOCK
            );
        }

        if (random.nextDouble() < 0.025) {
            setIfAir(
                    data, x, y, z,
                    Material.LAVA
            );
        }
    }

    private void generateMushroom(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        setIfAir(
                data,
                x, y, z,
                random.nextBoolean()
                        ? Material.RED_MUSHROOM
                        : Material.BROWN_MUSHROOM
        );
    }

    private void generateGeneric(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        if (random.nextDouble() < 0.12) {
            data.setBlock(
                    x, y - 1, z,
                    Material.MOSSY_COBBLESTONE
            );
        }

        if (random.nextDouble() < 0.08) {
            setIfAir(
                    data, x, y, z,
                    Material.GLOW_LICHEN
            );
        }
    }

    private boolean isDeep(
            int x,
            int y,
            int z
    ) {
        return y < -10;
    }

    private boolean isVolcanic(
            int x,
            int z
    ) {
        long value = seed
                ^ ((long) x * 341873128712L)
                ^ ((long) z * 132897987541L);

        value ^= value >>> 30;
        value *= 0xbf58476d1ce4e5b9L;
        value ^= value >>> 27;

        return (value & 255L) < 22L;
    }

    private void setIfAir(
            ChunkData data,
            int x,
            int y,
            int z,
            Material material
    ) {
        if (isAir(data, x, y, z)) {
            data.setBlock(x, y, z, material);
        }
    }

    private boolean isAir(
            ChunkData data,
            int x,
            int y,
            int z
    ) {
        return inside(data, x, y, z)
                && data.getType(x, y, z) == Material.AIR;
    }

    private boolean inside(
            ChunkData data,
            int x,
            int y,
            int z
    ) {
        return x >= 0 && x < 16
                && z >= 0 && z < 16
                && y >= data.getMinHeight()
                && y < data.getMaxHeight();
    }

    private boolean isSolid(Material material) {
        return material.isSolid()
                && material != Material.BEDROCK
                && material != Material.WATER
                && material != Material.LAVA;
    }
}
