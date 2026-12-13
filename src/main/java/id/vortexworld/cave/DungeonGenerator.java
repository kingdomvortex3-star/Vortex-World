
package id.vortexworld.cave;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Random;

public final class DungeonGenerator {

    private final long seed;
    private final TerrainEngine terrain;

    private final boolean enabled;
    private final int spacing;
    private final int minimumDepth;
    private final int maximumDepth;

    public DungeonGenerator(
            long seed,
            TerrainEngine terrain,
            boolean enabled,
            int spacing,
            int minimumDepth,
            int maximumDepth
    ) {
        this.seed = seed;
        this.terrain = terrain;
        this.enabled = enabled;
        this.spacing = Math.max(1, spacing);
        this.minimumDepth = Math.max(20, minimumDepth);
        this.maximumDepth = Math.max(
                this.minimumDepth,
                maximumDepth
        );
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

        Random random = new Random(
                seed
                ^ ((long) chunkX * 341873128712L)
                ^ ((long) chunkZ * 132897987541L)
                ^ 0x6A09E667F3BCC909L
        );

        if (random.nextInt(spacing) != 0) {
            return;
        }

        int centerX = 8;
        int centerZ = 8;

        int surface = terrain.getHeight(
                chunkX * 16 + centerX,
                chunkZ * 16 + centerZ
        );

        int depthRange = maximumDepth - minimumDepth + 1;
        int depth = minimumDepth + random.nextInt(depthRange);
        int floorY = surface - depth;

        if (floorY < minY + 8 || floorY + 12 >= maxY) {
            return;
        }

        Theme theme = Theme.values()[
                random.nextInt(Theme.values().length)
        ];

        buildDungeon(
                data,
                centerX,
                floorY,
                centerZ,
                theme,
                random
        );
    }

    private void buildDungeon(
            ChunkData data,
            int cx,
            int y,
            int cz,
            Theme theme,
            Random random
    ) {
        Material floor = theme.floor;
        Material wall = theme.wall;
        Material accent = theme.accent;
        Material damaged = theme.damaged;

        // Central chamber
        buildRoom(
                data,
                cx,
                y,
                cz,
                4,
                4,
                6,
                floor,
                wall,
                damaged
        );

        // North room
        buildRoom(
                data,
                cx,
                y,
                cz - 6,
                2,
                2,
                5,
                floor,
                wall,
                damaged
        );

        // South room
        buildRoom(
                data,
                cx,
                y,
                cz + 6,
                2,
                2,
                5,
                floor,
                wall,
                damaged
        );

        // East room
        buildRoom(
                data,
                cx + 6,
                y,
                cz,
                2,
                2,
                5,
                floor,
                wall,
                damaged
        );

        // West room
        buildRoom(
                data,
                cx - 6,
                y,
                cz,
                2,
                2,
                5,
                floor,
                wall,
                damaged
        );

        // Connecting corridors
        buildCorridor(
                data,
                cx,
                y,
                cz - 4,
                cx,
                y,
                cz - 4
        );

        buildCorridor(
                data,
                cx,
                y,
                cz + 4,
                cx,
                y,
                cz + 4
        );

        buildCorridor(
                data,
                cx - 4,
                y,
                cz,
                cx - 4,
                y,
                cz
        );

        buildCorridor(
                data,
                cx + 4,
                y,
                cz,
                cx + 4,
                y,
                cz
        );

        // Main chamber decoration
        set(data, cx, y + 1, cz, accent);
        set(data, cx, y + 2, cz, Material.LANTERN);

        // Four pillars
        for (int dx : new int[]{-3, 3}) {
            for (int dz : new int[]{-3, 3}) {
                for (int dy = 1; dy <= 4; dy++) {
                    set(
                            data,
                            cx + dx,
                            y + dy,
                            cz + dz,
                            dy == 4 ? accent : wall
                    );
                }
            }
        }

        // Guardian chamber
        set(data, cx, y + 1, cz - 6, Material.SPAWNER);

        // Treasure room
        set(data, cx, y + 1, cz + 6, Material.CHEST);
        set(data, cx - 1, y + 1, cz + 6, Material.BARREL);

        // Side rooms
        set(data, cx + 6, y + 1, cz, Material.CHEST);
        set(data, cx - 6, y + 1, cz, Material.BARREL);

        // Boss arena marker
        set(data, cx, y + 1, cz, Material.CHISELED_STONE_BRICKS);
        set(data, cx, y + 2, cz, Material.MAGMA_BLOCK);

        // Theme-specific details
        decorateTheme(
                data,
                cx,
                y,
                cz,
                theme,
                random
        );

        // Random broken floor details
        for (int i = 0; i < 10; i++) {
            int x = cx - 3 + random.nextInt(7);
            int z = cz - 3 + random.nextInt(7);

            if (random.nextBoolean()) {
                set(
                        data,
                        x,
                        y,
                        z,
                        damaged
                );
            }
        }
    }

    private void buildRoom(
            ChunkData data,
            int cx,
            int y,
            int cz,
            int radiusX,
            int radiusZ,
            int height,
            Material floor,
            Material wall,
            Material damaged
    ) {
        for (int dx = -radiusX; dx <= radiusX; dx++) {
            for (int dz = -radiusZ; dz <= radiusZ; dz++) {

                boolean edgeX = Math.abs(dx) == radiusX;
                boolean edgeZ = Math.abs(dz) == radiusZ;
                boolean edge = edgeX || edgeZ;

                set(
                        data,
                        cx + dx,
                        y,
                        cz + dz,
                        floor
                );

                set(
                        data,
                        cx + dx,
                        y + height,
                        cz + dz,
                        wall
                );

                for (int dy = 1; dy < height; dy++) {
                    if (edge) {
                        Material block =
                                dy == height - 1
                                && (dx + dz) % 3 == 0
                                ? damaged
                                : wall;

                        set(
                                data,
                                cx + dx,
                                y + dy,
                                cz + dz,
                                block
                        );
                    } else {
                        set(
                                data,
                                cx + dx,
                                y + dy,
                                cz + dz,
                                Material.AIR
                        );
                    }
                }
            }
        }
    }

    private void buildCorridor(
            ChunkData data,
            int x1,
            int y,
            int z1,
            int x2,
            int ignoredY,
            int z2
    ) {
        int dx = Integer.compare(x2, x1);
        int dz = Integer.compare(z2, z1);

        int x = x1;
        int z = z1;

        int length = Math.abs(x2 - x1) + Math.abs(z2 - z1);

        for (int i = 0; i <= length; i++) {
            for (int width = -1; width <= 1; width++) {

                int wx = x + (dx == 0 ? width : 0);
                int wz = z + (dz == 0 ? width : 0);

                set(data, wx, y, wz, Material.DEEPSLATE_BRICKS);
                set(data, wx, y + 1, wz, Material.AIR);
                set(data, wx, y + 2, wz, Material.AIR);
                set(data, wx, y + 3, wz, Material.AIR);
                set(data, wx, y + 4, wz, Material.DEEPSLATE_BRICKS);
            }

            x += dx;
            z += dz;
        }
    }

    private void decorateTheme(
            ChunkData data,
            int cx,
            int y,
            int cz,
            Theme theme,
            Random random
    ) {
        switch (theme) {
            case ANCIENT:
                for (int i = -2; i <= 2; i += 4) {
                    set(data, cx + i, y + 1, cz, Material.CHAIN);
                    set(data, cx + i, y + 2, cz, Material.SOUL_LANTERN);
                }
                break;

            case CRYSTAL:
                set(data, cx + 2, y + 1, cz + 2, Material.AMETHYST_BLOCK);
                set(data, cx - 2, y + 1, cz - 2, Material.AMETHYST_BLOCK);
                set(data, cx + 2, y + 2, cz + 2, Material.AMETHYST_CLUSTER);
                set(data, cx - 2, y + 2, cz - 2, Material.AMETHYST_CLUSTER);
                break;

            case VOLCANIC:
                set(data, cx + 2, y, cz, Material.MAGMA_BLOCK);
                set(data, cx - 2, y, cz, Material.MAGMA_BLOCK);
                set(data, cx, y, cz + 2, Material.BLACKSTONE);
                set(data, cx, y, cz - 2, Material.BLACKSTONE);
                break;

            case FROZEN:
                set(data, cx + 2, y + 1, cz + 2, Material.PACKED_ICE);
                set(data, cx - 2, y + 1, cz - 2, Material.BLUE_ICE);
                break;

            case DEEP_DARK:
                set(data, cx + 2, y + 1, cz + 2, Material.SCULK);
                set(data, cx - 2, y + 1, cz - 2, Material.SCULK);
                set(data, cx, y + 1, cz + 2, Material.SCULK_CATALYST);
                break;
        }

        if (random.nextBoolean()) {
            set(data, cx + 1, y + 1, cz + 1, Material.BARREL);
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

    private enum Theme {
        ANCIENT(
                Material.POLISHED_DEEPSLATE,
                Material.DEEPSLATE_BRICKS,
                Material.CHISELED_DEEPSLATE,
                Material.CRACKED_DEEPSLATE_BRICKS
        ),
        CRYSTAL(
                Material.CALCITE,
                Material.POLISHED_DEEPSLATE,
                Material.AMETHYST_BLOCK,
                Material.TUFF
        ),
        VOLCANIC(
                Material.BLACKSTONE,
                Material.POLISHED_BLACKSTONE_BRICKS,
                Material.BASALT,
                Material.CRACKED_DEEPSLATE_BRICKS
        ),
        FROZEN(
                Material.PACKED_ICE,
                Material.BLUE_ICE,
                Material.ICE,
                Material.SNOW_BLOCK
        ),
        DEEP_DARK(
                Material.DEEPSLATE,
                Material.DEEPSLATE_BRICKS,
                Material.SCULK,
                Material.CRACKED_DEEPSLATE_BRICKS
        );

        private final Material floor;
        private final Material wall;
        private final Material accent;
        private final Material damaged;

        Theme(
                Material floor,
                Material wall,
                Material accent,
                Material damaged
        ) {
            this.floor = floor;
            this.wall = wall;
            this.accent = accent;
            this.damaged = damaged;
        }
    }
}
