
package id.vortexworld.cave;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.type.PointedDripstone;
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
                ^ 0x5DEECE66DL
        );

        for (int i = 0; i < attempts; i++) {

            int x = random.nextInt(16);
            int z = random.nextInt(16);

            int worldX = chunkX * 16 + x;
            int worldZ = chunkZ * 16 + z;

            int surface = terrain.getHeight(worldX, worldZ);

            int low = Math.max(minY + 5, -55);
            int high = Math.min(
                    maxY - 5,
                    surface - 10
            );

            if (high <= low) {
                continue;
            }

            int y = low + random.nextInt(high - low + 1);

            if (data.getType(x, y, z) != Material.AIR) {
                continue;
            }

            Biome biome = biomes.selectBiome(
                    worldX,
                    y,
                    worldZ
            );

            boolean floor = isSolid(
                    data.getType(x, y - 1, z)
            );

            boolean ceiling = isSolid(
                    data.getType(x, y + 1, z)
            );

            boolean wall = isSolid(
                    data.getType(x + 1 < 16 ? x + 1 : x, y, z)
            ) || isSolid(
                    data.getType(x - 1 >= 0 ? x - 1 : x, y, z)
            );

            if (biome == Biome.LUSH_CAVES) {
                decorateLush(
                        random,
                        data,
                        x,
                        y,
                        z,
                        floor,
                        ceiling
                );
            } else if (biome == Biome.DRIPSTONE_CAVES) {
                decorateDripstone(
                        random,
                        data,
                        x,
                        y,
                        z,
                        floor,
                        ceiling
                );
            } else if (biome == Biome.DEEP_DARK) {
                decorateDeepDark(
                        random,
                        data,
                        x,
                        y,
                        z,
                        floor,
                        wall
                );
            } else {
                decorateGeneral(
                        random,
                        data,
                        x,
                        y,
                        z,
                        floor,
                        ceiling,
                        wall
                );
            }

            if (floor && random.nextInt(12) == 0) {
                decorateMushroom(
                        random,
                        data,
                        x,
                        y,
                        z
                );
            }

            if (floor && random.nextInt(18) == 0) {
                decorateCrystal(
                        random,
                        data,
                        x,
                        y,
                        z
                );
            }

            if (floor && random.nextInt(22) == 0) {
                decorateVolcanic(
                        random,
                        data,
                        x,
                        y,
                        z
                );
            }

            if (floor && random.nextInt(28) == 0) {
                decorateFrozen(
                        random,
                        data,
                        x,
                        y,
                        z
                );
            }
        }
    }

    private void decorateLush(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z,
            boolean floor,
            boolean ceiling
    ) {
        if (floor) {
            int choice = random.nextInt(6);

            if (choice == 0) {
                data.setBlock(x, y, z, Material.MOSS_BLOCK);
            } else if (choice == 1) {
                data.setBlock(x, y, z, Material.MOSS_CARPET);
            } else if (choice == 2) {
                data.setBlock(x, y, z, Material.AZALEA);
            } else if (choice == 3) {
                data.setBlock(x, y, z, Material.FLOWERING_AZALEA);
            } else if (choice == 4) {
                data.setBlock(x, y, z, Material.FERN);
            } else {
                data.setBlock(x, y, z, Material.SHORT_GRASS);
            }
        }

        if (ceiling && random.nextInt(4) == 0) {
            data.setBlock(
                    x,
                    y + 1,
                    z,
                    Material.MOSS_BLOCK
            );
        }

        if (floor && random.nextInt(10) == 0) {
            data.setBlock(
                    x,
                    y + 1,
                    z,
                    Material.GLOW_BERRIES
            );
        }
    }

    private void decorateDripstone(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z,
            boolean floor,
            boolean ceiling
    ) {
        if (floor && random.nextInt(3) == 0) {
            data.setBlock(
                    x,
                    y,
                    z,
                    Material.DRIPSTONE_BLOCK
            );

            int length = 1 + random.nextInt(4);

            for (int i = 1; i <= length; i++) {
                int targetY = y + i;

                if (data.getType(x, targetY, z) != Material.AIR) {
                    break;
                }

                if (i == length) {
                    data.setBlock(
                            x,
                            targetY,
                            z,
                            Material.POINTED_DRIPSTONE
                    );
                }
            }
        }

        if (ceiling && random.nextInt(3) == 0) {
            data.setBlock(
                    x,
                    y + 1,
                    z,
                    Material.DRIPSTONE_BLOCK
            );

            int length = 1 + random.nextInt(4);

            for (int i = 1; i <= length; i++) {
                int targetY = y - i;

                if (data.getType(x, targetY, z) != Material.AIR) {
                    break;
                }

                if (i == length) {
                    data.setBlock(
                            x,
                            targetY,
                            z,
                            Material.POINTED_DRIPSTONE
                    );
                }
            }
        }
    }

    private void decorateDeepDark(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z,
            boolean floor,
            boolean wall
    ) {
        if (floor && random.nextInt(3) == 0) {
            data.setBlock(
                    x,
                    y,
                    z,
                    Material.SCULK
            );
        }

        if (floor && random.nextInt(45) == 0) {
            data.setBlock(
                    x,
                    y,
                    z,
                    Material.SCULK_CATALYST
            );
        }

        if (wall && random.nextInt(5) == 0) {
            data.setBlock(
                    x,
                    y,
                    z,
                    Material.SCULK
            );
        }
    }

    private void decorateGeneral(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z,
            boolean floor,
            boolean ceiling,
            boolean wall
    ) {
        if (floor && random.nextInt(5) == 0) {
            data.setBlock(
                    x,
                    y,
                    z,
                    Material.MOSSY_COBBLESTONE
            );
        }

        if (ceiling && random.nextInt(8) == 0) {
            data.setBlock(
                    x,
                    y + 1,
                    z,
                    Material.TUFF
            );
        }

        if (wall && random.nextInt(8) == 0) {
            data.setBlock(
                    x,
                    y,
                    z,
                    Material.GLOW_LICHEN
            );
        }
    }

    private void decorateCrystal(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        int length = 1 + random.nextInt(3);

        data.setBlock(
                x,
                y,
                z,
                Material.CALCITE
        );

        for (int i = 1; i <= length; i++) {
            int targetY = y + i;

            if (targetY >= data.getMaxHeight()
                    || data.getType(x, targetY, z) != Material.AIR) {
                break;
            }

            data.setBlock(
                    x,
                    targetY,
                    z,
                    i == length
                            ? Material.AMETHYST_CLUSTER
                            : Material.AMETHYST_BLOCK
            );
        }

        if (random.nextInt(3) == 0
                && x + 1 < 16
                && data.getType(x + 1, y, z) == Material.AIR) {

            data.setBlock(
                    x + 1,
                    y,
                    z,
                    Material.AMETHYST_BLOCK
            );
        }
    }

    private void decorateVolcanic(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        data.setBlock(
                x,
                y,
                z,
                random.nextInt(4) == 0
                        ? Material.MAGMA_BLOCK
                        : Material.BLACKSTONE
        );

        if (random.nextInt(5) == 0
                && data.getType(x, y + 1, z) == Material.AIR) {
            data.setBlock(
                    x,
                    y + 1,
                    z,
                    Material.BASALT
            );
        }
    }

    private void decorateFrozen(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        data.setBlock(
                x,
                y,
                z,
                random.nextBoolean()
                        ? Material.PACKED_ICE
                        : Material.SNOW_BLOCK
        );

        if (random.nextInt(4) == 0
                && data.getType(x, y + 1, z) == Material.AIR) {
            data.setBlock(
                    x,
                    y + 1,
                    z,
                    Material.BLUE_ICE
            );
        }
    }

    private void decorateMushroom(
            Random random,
            ChunkData data,
            int x,
            int y,
            int z
    ) {
        if (!isSolid(data.getType(x, y - 1, z))) {
            return;
        }

        Material mushroom = random.nextBoolean()
                ? Material.BROWN_MUSHROOM
                : Material.RED_MUSHROOM;

        data.setBlock(x, y, z, mushroom);

        if (random.nextBoolean()
                && x + 1 < 16
                && data.getType(x + 1, y, z) == Material.AIR) {
            data.setBlock(x + 1, y, z, mushroom);
        }

        if (random.nextBoolean()
                && z + 1 < 16
                && data.getType(x, y, z + 1) == Material.AIR) {
            data.setBlock(x, y, z + 1, mushroom);
        }
    }

    private boolean isSolid(Material material) {
        return material.isSolid()
                && material != Material.MAGMA_BLOCK;
    }
}
