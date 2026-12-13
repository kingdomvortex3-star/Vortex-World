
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
import org.bukkit.block.data.type.CaveVines;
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
        if (!enabled || attempts <= 0) {
            return;
        }

        Random random = new Random(
                seed
                        ^ ((long) chunkX * 341873128712L)
                        ^ ((long) chunkZ * 132897987541L)
                        ^ 0x5F3759DFL
        );

        int lowestY = Math.max(minY + 5, -60);

        for (int i = 0; i < attempts; i++) {

            int x = 2 + random.nextInt(12);
            int z = 2 + random.nextInt(12);

            int worldX = chunkX * 16 + x;
            int worldZ = chunkZ * 16 + z;

            int surfaceY = terrain.getHeight(
                    worldX,
                    worldZ
            );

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

            if (!isAir(data, x, y, z)) {
                continue;
            }

            Biome biome = biomes.selectBiome(
                    worldX,
                    y,
                    worldZ
            );

            if (biome == Biome.LUSH_CAVES) {

                if (random.nextDouble() < 0.32) {
                    generateLushPatch(
                            random, x, y, z, data
                    );
                }

                if (random.nextDouble() < 0.055) {
                    generateGlowBerries(
                            random, x, y, z, data
                    );
                }

            } else if (biome == Biome.DRIPSTONE_CAVES) {

                if (random.nextDouble() < 0.42) {
                    generateDripstone(
                            random, x, y, z,
                            data, minY, maxY
                    );
                }

            } else if (biome == Biome.DEEP_DARK) {

                if (random.nextDouble() < 0.30) {
                    generateDeepDarkPatch(
                            random, x, y, z, data
                    );
                }

            } else {

                if (random.nextDouble() < 0.075) {
                    generateGenericPatch(
                            random, x, y, z, data
                    );
                }

                if (random.nextDouble() < 0.025) {
                    generateWallLichen(
                            random, x, y, z, data
                    );
                }
            }

            // Rare crystal formations.
            if (y < 0 && random.nextDouble() < 0.012) {
                generateCrystalFormation(
                        random, x, y, z, data
                );
            }

            // Volcanic regions are uncommon.
            if (isVolcanic(worldX, worldZ)
                    && random.nextDouble() < 0.035) {

                generateVolcanicPatch(
                        random, x, y, z, data
                );
            }

            // Small mushroom groups.
            if (random.nextDouble() < 0.018) {
                generateMushroomPatch(
                        random, x, y, z, data
                );
            }
        }
    }

    /*
     * LUSH CAVE
     */

    private void generateLushPatch(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        int radius = 1 + random.nextInt(2);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                if (dx * dx + dz * dz
                        > radius * radius + 1) {
                    continue;
                }

                int px = x + dx;
                int pz = z + dz;

                if (!inside(data, px, y - 1, pz)
                        || !inside(data, px, y, pz)) {
                    continue;
                }

                Material floor = data.getType(
                        px, y - 1, pz
                );

                if (!isNaturalStone(floor)) {
                    continue;
                }

                if (random.nextDouble() < 0.72) {
                    data.setBlock(
                            px, y - 1, pz,
                            Material.MOSS_BLOCK
                    );
                }

                if (data.getType(px, y, pz)
                        != Material.AIR) {
                    continue;
                }

                if (random.nextDouble() < 0.30) {
                    data.setBlock(
                            px, y, pz,
                            Material.MOSS_CARPET
                    );
                } else if (random.nextDouble() < 0.08) {
                    data.setBlock(
                            px, y, pz,
                            Material.FERN
                    );
                } else if (random.nextDouble() < 0.035) {
                    data.setBlock(
                            px, y, pz,
                            Material.AZALEA
                    );
                }
            }
        }
    }

    /*
     * GLOW BERRIES
     */

    private void generateGlowBerries(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        int ceilingY = y;

        while (ceilingY < y + 8
                && inside(data, x, ceilingY + 1, z)
                && data.getType(
                        x, ceilingY + 1, z
                ) == Material.AIR) {

            ceilingY++;
        }

        int anchorY = ceilingY + 1;

        if (!inside(data, x, anchorY, z)
                || !isNaturalStone(
                        data.getType(x, anchorY, z)
                )) {
            return;
        }

        int length = 1 + random.nextInt(4);

        for (int i = 1; i <= length; i++) {

            int targetY = anchorY - i;

            if (!isAir(data, x, targetY, z)) {
                break;
            }

            BlockData vineData = Material.CAVE_VINES
                    .createBlockData();

            if (vineData instanceof CaveVines vines) {
                vines.setBerries(
                        i == length && random.nextDouble() < 0.65
                );

                data.setBlock(
                        x, targetY, z, vines
                );
            } else {
                data.setBlock(
                        x, targetY, z,
                        Material.CAVE_VINES
                );
            }
        }
    }

    /*
     * DRIPSTONE CAVE
     */

    private void generateDripstone(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data,
            int minY,
            int maxY
    ) {
        boolean floor = isNaturalStone(
                data.getType(x, y - 1, z)
        );

        boolean ceiling = isNaturalStone(
                data.getType(x, y + 1, z)
        );

        if (floor && random.nextDouble() < 0.55) {

            int length = 1 + random.nextInt(5);

            for (int i = 0; i < length; i++) {

                int targetY = y + i;

                if (targetY >= maxY - 2
                        || !isAir(data, x, targetY, z)) {
                    break;
                }

                PointedDripstone.Thickness thickness;

                if (i == 0) {
                    thickness = PointedDripstone.Thickness.BASE;
                } else if (i == length - 1) {
                    thickness = PointedDripstone.Thickness.TIP;
                } else if (i == 1) {
                    thickness = PointedDripstone.Thickness.MIDDLE;
                } else {
                    thickness = PointedDripstone.Thickness.FRUSTUM;
                }

                setDripstone(
                        data,
                        x,
                        targetY,
                        z,
                        BlockFace.UP,
                        thickness
                );
            }
        }

        if (ceiling && random.nextDouble() < 0.55) {

            int length = 1 + random.nextInt(5);

            for (int i = 0; i < length; i++) {

                int targetY = y - i;

                if (targetY <= minY + 2
                        || !isAir(data, x, targetY, z)) {
                    break;
                }

                PointedDripstone.Thickness thickness;

                if (i == 0) {
                    thickness = PointedDripstone.Thickness.BASE;
                } else if (i == length - 1) {
                    thickness = PointedDripstone.Thickness.TIP;
                } else if (i == 1) {
                    thickness = PointedDripstone.Thickness.MIDDLE;
                } else {
                    thickness = PointedDripstone.Thickness.FRUSTUM;
                }

                setDripstone(
                        data,
                        x,
                        targetY,
                        z,
                        BlockFace.DOWN,
                        thickness
                );
            }
        }
    }

    private void setDripstone(
            ChunkData data,
            int x,
            int y,
            int z,
            BlockFace direction,
            PointedDripstone.Thickness thickness
    ) {
        BlockData blockData = Material.POINTED_DRIPSTONE
                .createBlockData();

        if (blockData instanceof PointedDripstone dripstone) {

            dripstone.setVerticalDirection(direction);
            dripstone.setThickness(thickness);

            data.setBlock(
                    x, y, z, dripstone
            );
        }
    }

    /*
     * DEEP DARK
     */

    private void generateDeepDarkPatch(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isNaturalStone(data.getType(x, y - 1, z))) {
            return;
        }

        int radius = 1 + random.nextInt(2);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                int px = x + dx;
                int pz = z + dz;

                if (!inside(data, px, y - 1, pz)) {
                    continue;
                }

                if (random.nextDouble() < 0.52
                        && isNaturalStone(
                                data.getType(px, y - 1, pz)
                        )) {

                    data.setBlock(
                            px, y - 1, pz,
                            Material.SCULK
                    );
                }
            }
        }

        if (random.nextDouble() < 0.18) {
            setWallVein(
                    random, x, y, z, data,
                    Material.SCULK_VEIN
            );
        }

        if (random.nextDouble() < 0.012
                && isNaturalStone(
                        data.getType(x, y - 1, z)
                )) {

            data.setBlock(
                    x, y - 1, z,
                    Material.SCULK_CATALYST
            );
        }
    }

    /*
     * GENERIC CAVE DECORATION
     */

    private void generateGenericPatch(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isNaturalStone(data.getType(x, y - 1, z))) {
            return;
        }

        int radius = random.nextInt(2) + 1;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                int px = x + dx;
                int pz = z + dz;

                if (!inside(data, px, y - 1, pz)) {
                    continue;
                }

                if (random.nextDouble() < 0.22
                        && isNaturalStone(
                                data.getType(px, y - 1, pz)
                        )) {

                    data.setBlock(
                            px, y - 1, pz,
                            Material.MOSSY_COBBLESTONE
                    );
                }
            }
        }
    }

    /*
     * WALL LICHEN
     */

    private void generateWallLichen(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        BlockFace[] faces = {
                BlockFace.NORTH,
                BlockFace.SOUTH,
                BlockFace.EAST,
                BlockFace.WEST,
                BlockFace.UP,
                BlockFace.DOWN
        };

        BlockFace face = faces[random.nextInt(faces.length)];

        int supportX = x + face.getModX();
        int supportY = y + face.getModY();
        int supportZ = z + face.getModZ();

        if (!inside(data, supportX, supportY, supportZ)
                || !isNaturalStone(
                        data.getType(
                                supportX,
                                supportY,
                                supportZ
                        )
                )) {
            return;
        }

        BlockData blockData = Material.GLOW_LICHEN
                .createBlockData();

        if (blockData instanceof MultipleFacing facing) {

            facing.setFace(face, true);

            data.setBlock(
                    x, y, z, facing
            );
        }
    }

    /*
     * CRYSTAL FORMATION
     */

    private void generateCrystalFormation(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isNaturalStone(data.getType(x, y - 1, z))
                || !isAir(data, x, y, z)) {
            return;
        }

        int radius = random.nextInt(2) + 1;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                int px = x + dx;
                int pz = z + dz;

                if (!inside(data, px, y - 1, pz)
                        || !inside(data, px, y, pz)) {
                    continue;
                }

                if (!isNaturalStone(
                        data.getType(px, y - 1, pz)
                )) {
                    continue;
                }

                if (random.nextDouble() < 0.65) {
                    data.setBlock(
                            px, y - 1, pz,
                            Material.AMETHYST_BLOCK
                    );
                }

                if (data.getType(px, y, pz) != Material.AIR
                        || random.nextDouble() > 0.35) {
                    continue;
                }

                Material crystal;

                int choice = random.nextInt(4);

                if (choice == 0) {
                    crystal = Material.LARGE_AMETHYST_BUD;
                } else if (choice == 1) {
                    crystal = Material.MEDIUM_AMETHYST_BUD;
                } else {
                    crystal = Material.SMALL_AMETHYST_BUD;
                }

                BlockData crystalData = crystal.createBlockData();

                if (crystalData instanceof Directional directional) {
                    directional.setFacing(BlockFace.UP);

                    data.setBlock(
                            px, y, pz, directional
                    );
                }
            }
        }
    }

    /*
     * VOLCANIC CAVE
     */

    private void generateVolcanicPatch(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        if (!isNaturalStone(data.getType(x, y - 1, z))) {
            return;
        }

        int radius = 1 + random.nextInt(2);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                int px = x + dx;
                int pz = z + dz;

                if (!inside(data, px, y - 1, pz)) {
                    continue;
                }

                if (random.nextDouble() < 0.48
                        && isNaturalStone(
                                data.getType(px, y - 1, pz)
                        )) {

                    data.setBlock(
                            px,
                            y - 1,
                            pz,
                            random.nextBoolean()
                                    ? Material.BASALT
                                    : Material.BLACKSTONE
                    );
                }

                if (random.nextDouble() < 0.035
                        && isAir(data, px, y, pz)) {

                    data.setBlock(
                            px, y, pz,
                            Material.MAGMA_BLOCK
                    );
                }
            }
        }

        if (random.nextDouble() < 0.008
                && isAir(data, x, y, z)) {

            data.setBlock(
                    x, y, z,
                    Material.LAVA
            );
        }
    }

    /*
     * MUSHROOM GROUPS
     */

    private void generateMushroomPatch(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data
    ) {
        int radius = random.nextInt(2) + 1;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                int px = x + dx;
                int pz = z + dz;

                if (!inside(data, px, y - 1, pz)
                        || !inside(data, px, y, pz)) {
                    continue;
                }

                if (!isNaturalStone(
                        data.getType(px, y - 1, pz)
                ) || !isAir(data, px, y, pz)) {
                    continue;
                }

                if (random.nextDouble() < 0.16) {
                    data.setBlock(
                            px,
                            y,
                            pz,
                            random.nextBoolean()
                                    ? Material.RED_MUSHROOM
                                    : Material.BROWN_MUSHROOM
                    );
                }
            }
        }
    }

    /*
     * SCULK VEIN
     */

    private void setWallVein(
            Random random,
            int x,
            int y,
            int z,
            ChunkData data,
            Material material
    ) {
        BlockFace[] faces = {
                BlockFace.NORTH,
                BlockFace.SOUTH,
                BlockFace.EAST,
                BlockFace.WEST,
                BlockFace.UP,
                BlockFace.DOWN
        };

        BlockFace face = faces[random.nextInt(faces.length)];

        int sx = x + face.getModX();
        int sy = y + face.getModY();
        int sz = z + face.getModZ();

        if (!inside(data, sx, sy, sz)
                || !isNaturalStone(data.getType(sx, sy, sz))) {
            return;
        }

        BlockData blockData = material.createBlockData();

        if (blockData instanceof MultipleFacing facing) {

            facing.setFace(face, true);

            data.setBlock(
                    x, y, z, facing
            );
        }
    }

    /*
     * VOLCANIC REGION DETECTION
     */

    private boolean isVolcanic(
            int x,
            int z
    ) {
        int cellX = Math.floorDiv(x, 96);
        int cellZ = Math.floorDiv(z, 96);

        long value = seed
                ^ ((long) cellX * 341873128712L)
                ^ ((long) cellZ * 132897987541L)
                ^ 0x7A4D93B1L;

        value ^= value >>> 30;
        value *= 0xbf58476d1ce4e5b9L;
        value ^= value >>> 27;
        value *= 0x94d049bb133111ebL;
        value ^= value >>> 31;

        return (value & 1023L) < 28L;
    }

    /*
     * BLOCK HELPERS
     */

    private boolean isNaturalStone(Material material) {
        return material == Material.STONE
                || material == Material.DEEPSLATE
                || material == Material.TUFF
                || material == Material.ANDESITE
                || material == Material.DIORITE
                || material == Material.GRANITE
                || material == Material.CALCITE
                || material == Material.DRIPSTONE_BLOCK
                || material == Material.MOSS_BLOCK
                || material == Material.MOSSY_COBBLESTONE
                || material == Material.BASALT
                || material == Material.BLACKSTONE;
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
}
