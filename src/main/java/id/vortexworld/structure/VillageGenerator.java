
package id.vortexworld.structure;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Locale;
import java.util.Random;

public final class VillageGenerator {

    private final long seed;
    private final TerrainEngine terrain;
    private final BiomeManager biomes;
    private final int spacing;
    private final double chance;
    private final int seaLevel;

    public VillageGenerator(
            long seed,
            TerrainEngine terrain,
            BiomeManager biomes,
            int spacing,
            double chance,
            int seaLevel
    ) {
        this.seed = seed;
        this.terrain = terrain;
        this.biomes = biomes;
        this.spacing = Math.max(128, spacing);
        this.chance = Math.max(0.0, Math.min(1.0, chance));
        this.seaLevel = seaLevel;
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        int minBlockX = chunkX << 4;
        int minBlockZ = chunkZ << 4;

        int firstCellX = Math.floorDiv(minBlockX - spacing, spacing);
        int lastCellX = Math.floorDiv(minBlockX + 15 + spacing, spacing);
        int firstCellZ = Math.floorDiv(minBlockZ - spacing, spacing);
        int lastCellZ = Math.floorDiv(minBlockZ + 15 + spacing, spacing);

        for (int cellX = firstCellX; cellX <= lastCellX; cellX++) {
            for (int cellZ = firstCellZ; cellZ <= lastCellZ; cellZ++) {
                long villageSeed = mix(seed
                        ^ ((long) cellX * 341873128712L)
                        ^ ((long) cellZ * 132897987541L));

                Random random = new Random(villageSeed);

                if (random.nextDouble() > chance) {
                    continue;
                }

                int centerX = cellX * spacing + spacing / 2
                        + random.nextInt(Math.max(1, spacing / 3))
                        - spacing / 6;

                int centerZ = cellZ * spacing + spacing / 2
                        + random.nextInt(Math.max(1, spacing / 3))
                        - spacing / 6;

                int centerY = terrain.getHeight(centerX, centerZ);

                if (centerY < seaLevel + 2 || centerY > maxY - 20) {
                    continue;
                }

                String profile = biomes.getProfileName(
                        centerX, centerZ
                );

                if (!supportsVillage(profile)) {
                    continue;
                }

                VillageStyle style = VillageStyle.from(profile);

                buildVillage(
                        centerX,
                        centerY,
                        centerZ,
                        style,
                        villageSeed,
                        minBlockX,
                        minBlockZ,
                        minY,
                        maxY,
                        data
                );
            }
        }
    }

    private void buildVillage(
            int cx,
            int cy,
            int cz,
            VillageStyle style,
            long villageSeed,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        Random random = new Random(villageSeed ^ 0x5DEECE66DL);

        int roadLength = 27;

        for (int offset = -roadLength; offset <= roadLength; offset++) {
            road(cx + offset, cz, chunkMinX, chunkMinZ,
                    minY, maxY, data, style);
            road(cx, cz + offset, chunkMinX, chunkMinZ,
                    minY, maxY, data, style);
        }

        buildSquare(cx, cz, chunkMinX, chunkMinZ,
                minY, maxY, data, style);

        buildTownHall(cx, cz, chunkMinX, chunkMinZ,
                minY, maxY, data, style);

        buildHouse(cx - 13, cz - 10, 7, 7, chunkMinX,
                chunkMinZ, minY, maxY, data, style, random, 0);

        buildHouse(cx + 13, cz - 10, 7, 7, chunkMinX,
                chunkMinZ, minY, maxY, data, style, random, 1);

        buildHouse(cx - 13, cz + 10, 7, 7, chunkMinX,
                chunkMinZ, minY, maxY, data, style, random, 2);

        buildHouse(cx + 13, cz + 10, 7, 7, chunkMinX,
                chunkMinZ, minY, maxY, data, style, random, 3);

        buildMarket(cx - 2, cz - 19, chunkMinX, chunkMinZ,
                minY, maxY, data, style);

        buildWorkshop(cx + 19, cz, chunkMinX, chunkMinZ,
                minY, maxY, data, style);

        buildLibrary(cx - 19, cz, chunkMinX, chunkMinZ,
                minY, maxY, data, style);

        buildFarm(cx, cz + 20, chunkMinX, chunkMinZ,
                minY, maxY, data, style);

        buildTavern(cx + 19, cz + 17, chunkMinX,
                chunkMinZ, minY, maxY, data, style);

        buildWatchTower(cx - 23, cz - 22, chunkMinX,
                chunkMinZ, minY, maxY, data, style);

        buildWatchTower(cx + 23, cz + 22, chunkMinX,
                chunkMinZ, minY, maxY, data, style);

        buildGarden(cx, cz - 25, chunkMinX, chunkMinZ,
                minY, maxY, data, style);
    }

    private void road(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        int ground = terrain.getHeight(x, z);

        if (ground < minY + 2 || ground >= maxY - 2) {
            return;
        }

        Material path = style.path;
        set(x, ground, z, path, chunkMinX, chunkMinZ,
                minY, maxY, data);

        if (Math.abs(x) % 5 == 0 && Math.abs(z) % 5 == 0) {
            set(x, ground + 1, z, Material.AIR,
                    chunkMinX, chunkMinZ, minY, maxY, data);
        }
    }

    private void buildSquare(
            int cx,
            int cz,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int wx = cx + x;
                int wz = cz + z;
                int ground = terrain.getHeight(wx, wz);

                set(wx, ground, wz, style.square,
                        chunkMinX, chunkMinZ, minY, maxY, data);
            }
        }

        buildLamp(cx - 4, cz - 4, chunkMinX, chunkMinZ,
                minY, maxY, data);
        buildLamp(cx + 4, cz - 4, chunkMinX, chunkMinZ,
                minY, maxY, data);
        buildLamp(cx - 4, cz + 4, chunkMinX, chunkMinZ,
                minY, maxY, data);
        buildLamp(cx + 4, cz + 4, chunkMinX, chunkMinZ,
                minY, maxY, data);
    }

    private void buildTownHall(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        buildBuilding(x, z, 11, 9, 6,
                chunkMinX, chunkMinZ, minY, maxY,
                data, style, Material.LECTERN);
    }

    private void buildHouse(
            int x,
            int z,
            int width,
            int depth,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style,
            Random random,
            int variant
    ) {
        Material workstation = switch (variant) {
            case 0 -> Material.COMPOSTER;
            case 1 -> Material.BARREL;
            case 2 -> Material.CARTOGRAPHY_TABLE;
            default -> Material.FLETCHING_TABLE;
        };

        buildBuilding(x, z, width, depth, 4,
                chunkMinX, chunkMinZ, minY, maxY,
                data, style, workstation);

        if (variant == 0) {
            buildFarmPlot(x + 5, z, chunkMinX, chunkMinZ,
                    minY, maxY, data, style);
        }
    }

    private void buildMarket(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        int ground = terrain.getHeight(x, z);

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(x + dx, ground, z + dz, style.floor,
                        chunkMinX, chunkMinZ, minY, maxY, data);
            }
        }

        for (int dx : new int[]{-4, 0, 4}) {
            for (int dz : new int[]{-2, 2}) {
                for (int y = 1; y <= 3; y++) {
                    set(x + dx, ground + y, z + dz,
                            style.log, chunkMinX, chunkMinZ,
                            minY, maxY, data);
                }
            }

            for (int dx2 = -1; dx2 <= 1; dx2++) {
                for (int dz2 = -1; dz2 <= 1; dz2++) {
                    set(x + dx + dx2, ground + 4, z + dz2,
                            style.roof, chunkMinX, chunkMinZ,
                            minY, maxY, data);
                }
            }
        }

        set(x - 2, ground + 1, z, Material.BARREL,
                chunkMinX, chunkMinZ, minY, maxY, data);
        set(x + 2, ground + 1, z, Material.BARREL,
                chunkMinX, chunkMinZ, minY, maxY, data);
    }

    private void buildWorkshop(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        buildBuilding(x, z, 9, 7, 5,
                chunkMinX, chunkMinZ, minY, maxY,
                data, style, Material.SMITHING_TABLE);

        int ground = terrain.getHeight(x, z);
        set(x + 2, ground + 1, z, Material.BLAST_FURNACE,
                chunkMinX, chunkMinZ, minY, maxY, data);
        set(x - 2, ground + 1, z, Material.ANVIL,
                chunkMinX, chunkMinZ, minY, maxY, data);
    }

    private void buildLibrary(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        buildBuilding(x, z, 9, 7, 5,
                chunkMinX, chunkMinZ, minY, maxY,
                data, style, Material.LECTERN);
    }

    private void buildFarm(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int wx = x + dx;
                int wz = z + dz;
                int ground = terrain.getHeight(wx, wz);

                if (Math.abs(dx) == 7 || Math.abs(dz) == 5) {
                    set(wx, ground + 1, wz, style.fence,
                            chunkMinX, chunkMinZ, minY, maxY, data);
                    continue;
                }

                if (dx % 3 == 0) {
                    set(wx, ground, wz, Material.WATER,
                            chunkMinX, chunkMinZ, minY, maxY, data);
                } else {
                    set(wx, ground, wz, Material.FARMLAND,
                            chunkMinX, chunkMinZ, minY, maxY, data);
                    set(wx, ground + 1, wz,
                            (dx + dz) % 2 == 0
                                    ? Material.WHEAT
                                    : Material.CARROTS,
                            chunkMinX, chunkMinZ, minY, maxY, data);
                }
            }
        }

        int ground = terrain.getHeight(x, z);
        set(x + 9, ground + 1, z, Material.COMPOSTER,
                chunkMinX, chunkMinZ, minY, maxY, data);
    }

    private void buildTavern(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        buildBuilding(x, z, 9, 9, 5,
                chunkMinX, chunkMinZ, minY, maxY,
                data, style, Material.BARREL);
    }

    private void buildWatchTower(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        int ground = terrain.getHeight(x, z);

        for (int y = 1; y <= 9; y++) {
            for (int dx : new int[]{-2, 2}) {
                for (int dz : new int[]{-2, 2}) {
                    set(x + dx, ground + y, z + dz,
                            style.log, chunkMinX, chunkMinZ,
                            minY, maxY, data);
                }
            }
        }

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) == 3 || Math.abs(dz) == 3) {
                    set(x + dx, ground + 9, z + dz,
                            style.roof, chunkMinX, chunkMinZ,
                            minY, maxY, data);
                }
            }
        }

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(x + dx, ground + 10, z + dz,
                        style.roof, chunkMinX, chunkMinZ,
                        minY, maxY, data);
            }
        }

        set(x, ground + 5, z, Material.LADDER,
                chunkMinX, chunkMinZ, minY, maxY, data);
    }

    private void buildGarden(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) == 4 || Math.abs(dz) == 3) {
                    int ground = terrain.getHeight(x + dx, z + dz);
                    set(x + dx, ground + 1, z + dz,
                            style.leaves, chunkMinX, chunkMinZ,
                            minY, maxY, data);
                }
            }
        }

        buildLamp(x, z, chunkMinX, chunkMinZ,
                minY, maxY, data);
    }

    private void buildFarmPlot(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        int ground = terrain.getHeight(x, z);
        set(x, ground, z, Material.FARMLAND,
                chunkMinX, chunkMinZ, minY, maxY, data);
        set(x, ground + 1, z, Material.WHEAT,
                chunkMinX, chunkMinZ, minY, maxY, data);
        set(x + 1, ground, z, Material.WATER,
                chunkMinX, chunkMinZ, minY, maxY, data);
    }

    private void buildBuilding(
            int x,
            int z,
            int width,
            int depth,
            int wallHeight,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style,
            Material workstation
    ) {
        int halfW = width / 2;
        int halfD = depth / 2;
        int ground = terrain.getHeight(x, z);

        for (int dx = -halfW; dx <= halfW; dx++) {
            for (int dz = -halfD; dz <= halfD; dz++) {
                set(x + dx, ground, z + dz, style.floor,
                        chunkMinX, chunkMinZ, minY, maxY, data);

                for (int y = 1; y <= wallHeight; y++) {
                    boolean wall = Math.abs(dx) == halfW
                            || Math.abs(dz) == halfD;

                    if (wall) {
                        Material material = style.wall;

                        if (y == 2 && (dx == 0 || dz == 0)
                                && !(dx == 0 && dz == 0)) {
                            material = style.window;
                        }

                        if (dx == 0 && dz == halfD && y <= 2) {
                            material = Material.AIR;
                        }

                        set(x + dx, ground + y, z + dz,
                                material, chunkMinX, chunkMinZ,
                                minY, maxY, data);
                    } else {
                        set(x + dx, ground + y, z + dz,
                                Material.AIR, chunkMinX, chunkMinZ,
                                minY, maxY, data);
                    }
                }
            }
        }

        for (int layer = 0; layer < 3; layer++) {
            int roofW = halfW + 1 - layer;
            int roofD = halfD + 1 - layer;
            int roofY = ground + wallHeight + 1 + layer;

            if (roofW < 1 || roofD < 1) {
                break;
            }

            for (int dx = -roofW; dx <= roofW; dx++) {
                for (int dz = -roofD; dz <= roofD; dz++) {
                    if (Math.abs(dx) == roofW
                            || Math.abs(dz) == roofD) {
                        set(x + dx, roofY, z + dz,
                                style.roof, chunkMinX, chunkMinZ,
                                minY, maxY, data);
                    }
                }
            }
        }

        set(x, ground + 1, z, workstation,
                chunkMinX, chunkMinZ, minY, maxY, data);

        set(x, ground + wallHeight + 1, z,
                style.roof, chunkMinX, chunkMinZ,
                minY, maxY, data);
    }

    private void buildLamp(
            int x,
            int z,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        int ground = terrain.getHeight(x, z);

        for (int y = 1; y <= 3; y++) {
            set(x, ground + y, z, Material.OAK_FENCE,
                    chunkMinX, chunkMinZ, minY, maxY, data);
        }

        set(x, ground + 4, z, Material.LANTERN,
                chunkMinX, chunkMinZ, minY, maxY, data);
    }

    private void set(
            int worldX,
            int y,
            int worldZ,
            Material material,
            int chunkMinX,
            int chunkMinZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (worldX < chunkMinX || worldX >= chunkMinX + 16
                || worldZ < chunkMinZ || worldZ >= chunkMinZ + 16
                || y < minY || y >= maxY) {
            return;
        }

        data.setBlock(
                worldX - chunkMinX,
                y,
                worldZ - chunkMinZ,
                material
        );
    }

    private boolean supportsVillage(String profile) {
        if (profile == null || profile.isBlank()) {
            return true;
        }

        String name = profile.toLowerCase(Locale.ROOT);

        return !name.contains("ocean")
                && !name.contains("deep_ocean")
                && !name.contains("river")
                && !name.contains("lake")
                && !name.contains("cave")
                && !name.contains("underground")
                && !name.contains("deep_dark")
                && !name.contains("void")
                && !name.contains("sky");
    }

    private static long mix(long value) {
        value ^= value >>> 30;
        value *= 0xbf58476d1ce4e5b9L;
        value ^= value >>> 27;
        value *= 0x94d049bb133111ebL;
        value ^= value >>> 31;
        return value;
    }

    private enum VillageStyle {
        PLAINS(
                Material.OAK_PLANKS, Material.OAK_LOG,
                Material.OAK_STAIRS, Material.OAK_FENCE,
                Material.OAK_LEAVES, Material.COBBLESTONE,
                Material.DIRT_PATH, Material.STONE_BRICKS,
                Material.GLASS_PANE
        ),
        FOREST(
                Material.SPRUCE_PLANKS, Material.SPRUCE_LOG,
                Material.SPRUCE_STAIRS, Material.SPRUCE_FENCE,
                Material.SPRUCE_LEAVES, Material.MOSS_BLOCK,
                Material.DIRT_PATH, Material.MOSSY_COBBLESTONE,
                Material.GLASS_PANE
        ),
        TAIGA(
                Material.SPRUCE_PLANKS, Material.SPRUCE_LOG,
                Material.SPRUCE_STAIRS, Material.SPRUCE_FENCE,
                Material.SPRUCE_LEAVES, Material.COBBLESTONE,
                Material.DIRT_PATH, Material.STONE_BRICKS,
                Material.GLASS_PANE
        ),
        DESERT(
                Material.SMOOTH_SANDSTONE, Material.SANDSTONE,
                Material.SANDSTONE_STAIRS, Material.SANDSTONE_WALL,
                Material.DEAD_BUSH, Material.SANDSTONE,
                Material.SAND, Material.CUT_SANDSTONE,
                Material.GLASS_PANE
        ),
        SAVANNA(
                Material.ACACIA_PLANKS, Material.ACACIA_LOG,
                Material.ACACIA_STAIRS, Material.ACACIA_FENCE,
                Material.ACACIA_LEAVES, Material.COARSE_DIRT,
                Material.COARSE_DIRT, Material.TERRACOTTA,
                Material.GLASS_PANE
        ),
        JUNGLE(
                Material.JUNGLE_PLANKS, Material.JUNGLE_LOG,
                Material.JUNGLE_STAIRS, Material.JUNGLE_FENCE,
                Material.JUNGLE_LEAVES, Material.MOSS_BLOCK,
                Material.MUD, Material.MOSSY_COBBLESTONE,
                Material.GLASS_PANE
        ),
        SNOW(
                Material.SPRUCE_PLANKS, Material.SPRUCE_LOG,
                Material.SPRUCE_STAIRS, Material.SPRUCE_FENCE,
                Material.SNOW_BLOCK, Material.PACKED_ICE,
                Material.SNOW_BLOCK, Material.STONE_BRICKS,
                Material.GLASS_PANE
        ),
        MUSHROOM(
                Material.MUSHROOM_STEM, Material.MUSHROOM_STEM,
                Material.MUSHROOM_STEM, Material.MUSHROOM_STEM,
                Material.MUSHROOM_STEM, Material.MYCELIUM,
                Material.MYCELIUM, Material.MUSHROOM_STEM,
                Material.GLASS_PANE
        ),
        BADLANDS(
                Material.RED_SANDSTONE, Material.STRIPPED_ACACIA_LOG,
                Material.RED_SANDSTONE_STAIRS, Material.RED_SANDSTONE_WALL,
                Material.DEAD_BUSH, Material.TERRACOTTA,
                Material.RED_SAND, Material.CUT_RED_SANDSTONE,
                Material.GLASS_PANE
        );

        final Material wall;
        final Material log;
        final Material roof;
        final Material fence;
        final Material leaves;
        final Material floor;
        final Material path;
        final Material square;
        final Material window;

        VillageStyle(
                Material wall,
                Material log,
                Material roof,
                Material fence,
                Material leaves,
                Material floor,
                Material path,
                Material square,
                Material window
        ) {
            this.wall = wall;
            this.log = log;
            this.roof = roof;
            this.fence = fence;
            this.leaves = leaves;
            this.floor = floor;
            this.path = path;
            this.square = square;
            this.window = window;
        }

        static VillageStyle from(String profile) {
            String name = profile == null
                    ? ""
                    : profile.toLowerCase(Locale.ROOT);

            if (name.contains("desert") || name.contains("badlands")) {
                return name.contains("badlands") ? BADLANDS : DESERT;
            }
            if (name.contains("savanna")) return SAVANNA;
            if (name.contains("jungle") || name.contains("bamboo")) {
                return JUNGLE;
            }
            if (name.contains("mushroom")) return MUSHROOM;
            if (name.contains("snow") || name.contains("ice")
                    || name.contains("frozen") || name.contains("tundra")) {
                return SNOW;
            }
            if (name.contains("taiga") || name.contains("pine")) {
                return TAIGA;
            }
            if (name.contains("forest") || name.contains("wood")) {
                return FOREST;
            }
            return PLAINS;
        }
    }
}
