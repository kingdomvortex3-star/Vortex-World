
package id.vortexworld.cave;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Random;

public final class UndergroundStructureGenerator {

    private final long seed;
    private final TerrainEngine terrain;

    private final boolean enabled;
    private final boolean secretRooms;
    private final boolean ancientRuins;
    private final boolean bossChambers;

    private final int spacing;
    private final int minimumDepth;
    private final int maximumDepth;

    public UndergroundStructureGenerator(
            long seed,
            TerrainEngine terrain,
            boolean enabled,
            boolean secretRooms,
            boolean ancientRuins,
            boolean bossChambers,
            int spacing,
            int minimumDepth,
            int maximumDepth
    ) {
        this.seed = seed;
        this.terrain = terrain;
        this.enabled = enabled;
        this.secretRooms = secretRooms;
        this.ancientRuins = ancientRuins;
        this.bossChambers = bossChambers;
        this.spacing = Math.max(1, spacing);
        this.minimumDepth = Math.max(12, minimumDepth);
        this.maximumDepth = Math.max(this.minimumDepth + 8, maximumDepth);
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (!enabled) {
            return;
        }

        long key = seed
                ^ ((long) chunkX * 341873128712L)
                ^ ((long) chunkZ * 132897987541L);

        Random random = new Random(key);

        if (random.nextInt(spacing) != 0) {
            return;
        }

        int centerX = 4 + random.nextInt(8);
        int centerZ = 4 + random.nextInt(8);

        int worldX = chunkX * 16 + centerX;
        int worldZ = chunkZ * 16 + centerZ;

        int surface = terrain.getHeight(worldX, worldZ);

        int depth = minimumDepth
                + random.nextInt(
                        Math.max(1, maximumDepth - minimumDepth + 1)
                );

        int centerY = surface - depth;

        if (centerY - 5 <= minY || centerY + 5 >= maxY) {
            return;
        }

        int type = random.nextInt(100);

        if (type < 48 && secretRooms) {
            generateSecretRoom(
                    data,
                    centerX,
                    centerY,
                    centerZ,
                    random
            );
        } else if (type < 83 && ancientRuins) {
            generateAncientRuins(
                    data,
                    centerX,
                    centerY,
                    centerZ,
                    random
            );
        } else if (bossChambers) {
            generateBossChamber(
                    data,
                    centerX,
                    centerY,
                    centerZ,
                    random
            );
        } else if (secretRooms) {
            generateSecretRoom(
                    data,
                    centerX,
                    centerY,
                    centerZ,
                    random
            );
        }
    }

    private void generateSecretRoom(
            ChunkData data,
            int cx,
            int cy,
            int cz,
            Random random
    ) {
        int radiusX = 3 + random.nextInt(2);
        int radiusZ = 3 + random.nextInt(2);

        buildRoom(
                data,
                cx,
                cy,
                cz,
                radiusX,
                radiusZ,
                Material.DEEPSLATE_BRICKS,
                Material.CRACKED_DEEPSLATE_BRICKS
        );

        int doorSide = random.nextInt(4);

        if (doorSide == 0) {
            clear(data, cx, cy + 1, cz - radiusZ, 2);
            clear(data, cx, cy + 2, cz - radiusZ, 2);
        } else if (doorSide == 1) {
            clear(data, cx, cy + 1, cz + radiusZ, 2);
            clear(data, cx, cy + 2, cz + radiusZ, 2);
        } else if (doorSide == 2) {
            clear(data, cx - radiusX, cy + 1, cz, 2);
            clear(data, cx - radiusX, cy + 2, cz, 2);
        } else {
            clear(data, cx + radiusX, cy + 1, cz, 2);
            clear(data, cx + radiusX, cy + 2, cz, 2);
        }

        set(data, cx, cy + 1, cz, Material.CRYING_OBSIDIAN);
        set(data, cx, cy + 2, cz, Material.SOUL_LANTERN);

        set(data, cx - 1, cy + 1, cz, Material.BARREL);
        set(data, cx + 1, cy + 1, cz, Material.BARREL);
    }

    private void generateAncientRuins(
            ChunkData data,
            int cx,
            int cy,
            int cz,
            Random random
    ) {
        buildRoom(
                data,
                cx,
                cy,
                cz,
                4,
                4,
                Material.POLISHED_DEEPSLATE,
                Material.CRACKED_DEEPSLATE_BRICKS
        );

        for (int dx = -3; dx <= 3; dx += 6) {
            for (int dz = -3; dz <= 3; dz += 6) {
                for (int y = 1; y <= 4; y++) {
                    set(
                            data,
                            cx + dx,
                            cy + y,
                            cz + dz,
                            y == 4
                                    ? Material.CHISELED_DEEPSLATE
                                    : Material.DEEPSLATE_BRICKS
                    );
                }
            }
        }

        set(data, cx, cy + 1, cz, Material.CHISELED_DEEPSLATE);
        set(data, cx, cy + 2, cz, Material.SOUL_LANTERN);

        if (random.nextBoolean()) {
            set(
                    data,
                    cx - 1,
                    cy + 1,
                    cz,
                    Material.CRACKED_DEEPSLATE_BRICKS
            );
        }

        if (random.nextBoolean()) {
            set(
                    data,
                    cx + 1,
                    cy + 1,
                    cz,
                    Material.MOSSY_COBBLESTONE
            );
        }
    }

    private void generateBossChamber(
            ChunkData data,
            int cx,
            int cy,
            int cz,
            Random random
    ) {
        buildRoom(
                data,
                cx,
                cy,
                cz,
                5,
                5,
                Material.POLISHED_BLACKSTONE_BRICKS,
                Material.CRACKED_DEEPSLATE_BRICKS
        );

        for (int dx = -4; dx <= 4; dx += 8) {
            for (int dz = -4; dz <= 4; dz += 8) {

                for (int y = 1; y <= 5; y++) {
                    set(
                            data,
                            cx + dx,
                            cy + y,
                            cz + dz,
                            y == 5
                                    ? Material.CHISELED_POLISHED_BLACKSTONE
                                    : Material.POLISHED_BLACKSTONE_BRICKS
                    );
                }

                set(
                        data,
                        cx + dx,
                        cy + 6,
                        cz + dz,
                        Material.SOUL_LANTERN
                );
            }
        }

        set(data, cx, cy + 1, cz, Material.CHISELED_POLISHED_BLACKSTONE);
        set(data, cx, cy + 2, cz, Material.MAGMA_BLOCK);
        set(data, cx, cy + 3, cz, Material.SOUL_LANTERN);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    set(
                            data,
                            cx + dx,
                            cy + 1,
                            cz + dz,
                            Material.BLACKSTONE
                    );
                }
            }
        }
    }

    private void buildRoom(
            ChunkData data,
            int cx,
            int cy,
            int cz,
            int radiusX,
            int radiusZ,
            Material wall,
            Material damaged
    ) {
        for (int dx = -radiusX; dx <= radiusX; dx++) {
            for (int dz = -radiusZ; dz <= radiusZ; dz++) {

                boolean edge = Math.abs(dx) == radiusX
                        || Math.abs(dz) == radiusZ;

                set(
                        data,
                        cx + dx,
                        cy,
                        cz + dz,
                        wall
                );

                set(
                        data,
                        cx + dx,
                        cy + 5,
                        cz + dz,
                        wall
                );

                for (int dy = 1; dy <= 4; dy++) {
                    if (edge) {
                        Material block = dy == 3
                                && (dx + dz) % 3 == 0
                                ? damaged
                                : wall;

                        set(
                                data,
                                cx + dx,
                                cy + dy,
                                cz + dz,
                                block
                        );
                    } else {
                        set(
                                data,
                                cx + dx,
                                cy + dy,
                                cz + dz,
                                Material.AIR
                        );
                    }
                }
            }
        }
    }

    private void clear(
            ChunkData data,
            int x,
            int y,
            int z,
            int radius
    ) {
        for (int dy = 0; dy <= 1; dy++) {
            for (int offset = -radius; offset <= radius; offset++) {
                set(data, x + offset, y + dy, z, Material.AIR);
            }
        }
    }

    private void set(
            ChunkData data,
            int x,
            int y,
            int z,
            Material material
    ) {
        if (x < 0 || x >= 16 || z < 0 || z >= 16) {
            return;
        }

        if (y < data.getMinHeight() || y >= data.getMaxHeight()) {
            return;
        }

        data.setBlock(x, y, z, material);
    }
}
