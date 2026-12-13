
package id.vortexworld.structure;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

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
        this.spacing = Math.max(160, spacing);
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
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;

        int firstCellX = Math.floorDiv(minX - 48, spacing);
        int lastCellX = Math.floorDiv(minX + 63, spacing);
        int firstCellZ = Math.floorDiv(minZ - 48, spacing);
        int lastCellZ = Math.floorDiv(minZ + 63, spacing);

        for (int cellX = firstCellX; cellX <= lastCellX; cellX++) {
            for (int cellZ = firstCellZ; cellZ <= lastCellZ; cellZ++) {
                generateVillage(
                        cellX,
                        cellZ,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data
                );
            }
        }
    }

    private void generateVillage(
            int cellX,
            int cellZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        Random random = new Random(
                seed
                        ^ ((long) cellX * 341873128712L)
                        ^ ((long) cellZ * 132897987541L)
                        ^ 0x6A09E667F3BCC909L
        );

        if (random.nextDouble() > chance) return;

        int centerX = cellX * spacing + spacing / 2
                + random.nextInt(41) - 20;
        int centerZ = cellZ * spacing + spacing / 2
                + random.nextInt(41) - 20;

        String profile = biomes.getProfileName(centerX, centerZ);
        VillageStyle style = getStyle(profile);

        if (style == null) return;

        int centerY = terrain.getHeight(centerX, centerZ);

        if (centerY < seaLevel + 2 || centerY > maxY - 18) return;

        if (!validTerrain(centerX, centerZ, centerY)) return;

        buildRoadNetwork(
                centerX,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style
        );

        buildTownSquare(
                centerX,
                centerY,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style
        );

        buildHouses(
                centerX,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style,
                random
        );

        buildPublicBuildings(
                centerX,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style
        );

        buildDecorations(
                centerX,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style
        );
    }

    private boolean validTerrain(int x, int z, int centerY) {
        int[][] samples = {
                {-32, -32}, {-32, 0}, {-32, 32},
                {0, -32}, {0, 32},
                {32, -32}, {32, 0}, {32, 32}
        };

        int lowest = centerY;
        int highest = centerY;

        for (int[] sample : samples) {
            int height = terrain.getHeight(
                    x + sample[0],
                    z + sample[1]
            );

            lowest = Math.min(lowest, height);
            highest = Math.max(highest, height);
        }

        return highest - lowest <= 13;
    }

    private void buildRoadNetwork(
            int centerX,
            int centerZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        for (int distance = -42; distance <= 42; distance++) {
            for (int width = -2; width <= 2; width++) {
                placeRoad(
                        centerX + distance,
                        centerZ + width,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style
                );

                placeRoad(
                        centerX + width,
                        centerZ + distance,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style
                );
            }
        }

        for (int distance = -28; distance <= 28; distance++) {
            if (Math.abs(distance) < 10) continue;

            for (int width = -1; width <= 1; width++) {
                placeRoad(
                        centerX + distance,
                        centerZ + 18 + width,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style
                );

                placeRoad(
                        centerX + distance,
                        centerZ - 18 + width,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style
                );
            }
        }
    }

    private void placeRoad(
            int worldX,
            int worldZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        int ground = terrain.getHeight(worldX, worldZ);
        if (ground < minY || ground >= maxY) return;

        int x = worldX - chunkX * 16;
        int z = worldZ - chunkZ * 16;

        if (!inside(x, z)) return;

        data.setBlock(x, ground, z, style.road);
    }

    private void buildTownSquare(
            int centerX,
            int centerY,
            int centerZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 11) continue;

                putGround(
                        centerX + dx,
                        centerZ + dz,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style.floor
                );
            }
        }

        put(
                centerX,
                centerY + 1,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                Material.BELL
        );

        put(
                centerX,
                centerY + 2,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                Material.OAK_FENCE
        );

        put(
                centerX + 1,
                centerY + 1,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                Material.LANTERN
        );
    }

    private void buildHouses(
            int centerX,
            int centerZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style,
            Random random
    ) {
        int[][] positions = {
                {-24, -24}, {0, -30}, {24, -24},
                {-30, 0}, {30, 0},
                {-24, 24}, {0, 30}, {24, 24},
                {-42, -12}, {42, 12}
        };

        int count = 7 + random.nextInt(4);

        for (int i = 0; i < count; i++) {
            int x = centerX + positions[i][0];
            int z = centerZ + positions[i][1];

            buildHouse(
                    x,
                    z,
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data,
                    style,
                    random.nextInt(3)
            );
        }
    }

    private void buildHouse(
            int centerX,
            int centerZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style,
            int variation
    ) {
        int ground = terrain.getHeight(centerX, centerZ);
        if (ground < minY + 3 || ground > maxY - 12) return;

        int half = variation == 1 ? 5 : 4;
        int wallHeight = variation == 2 ? 5 : 4;

        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                int worldX = centerX + dx;
                int worldZ = centerZ + dz;
                int floorY = terrain.getHeight(worldX, worldZ);

                if (Math.abs(floorY - ground) > 3) continue;

                put(
                        worldX,
                        floorY,
                        worldZ,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style.floor
                );

                boolean wall = Math.abs(dx) == half || Math.abs(dz) == half;

                if (!wall) continue;

                for (int dy = 1; dy <= wallHeight; dy++) {
                    boolean doorway = dz == half && dx == 0 && dy <= 2;

                    boolean window = dy == 2
                            && ((Math.abs(dx) == half && dz == 0)
                            || (Math.abs(dz) == half && Math.abs(dx) == half - 1));

                    if (doorway || window) continue;

                    put(
                            worldX,
                            floorY + dy,
                            worldZ,
                            chunkX,
                            chunkZ,
                            minY,
                            maxY,
                            data,
                            style.wall
                    );
                }
            }
        }

        for (int dx = -half - 1; dx <= half + 1; dx++) {
            for (int dz = -half - 1; dz <= half + 1; dz++) {
                if (Math.abs(dx) <= half - 1
                        && Math.abs(dz) <= half - 1) continue;

                int roofY = terrain.getHeight(
                        centerX + dx,
                        centerZ + dz
                ) + wallHeight + 1;

                put(
                        centerX + dx,
                        roofY,
                        centerZ + dz,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style.roof
                );
            }
        }

        put(
                centerX,
                ground + 1,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style.workstation
        );

        put(
                centerX + 1,
                ground + 2,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                Material.LANTERN
        );
    }

    private void buildPublicBuildings(
            int centerX,
            int centerZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        buildLargeBuilding(
                centerX - 12,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style,
                7,
                6
        );

        buildLargeBuilding(
                centerX + 12,
                centerZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style,
                6,
                5
        );

        buildLargeBuilding(
                centerX,
                centerZ + 12,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                style,
                5,
                5
        );
    }

    private void buildLargeBuilding(
            int centerX,
            int centerZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style,
            int radius,
            int height
    ) {
        int ground = terrain.getHeight(centerX, centerZ);
        if (ground < minY + 2 || ground > maxY - height - 3) return;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int worldX = centerX + dx;
                int worldZ = centerZ + dz;
                int floor = terrain.getHeight(worldX, worldZ);

                if (Math.abs(floor - ground) > 3) continue;

                put(
                        worldX,
                        floor,
                        worldZ,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style.floor
                );

                if (Math.abs(dx) != radius && Math.abs(dz) != radius) continue;

                for (int dy = 1; dy <= height; dy++) {
                    put(
                            worldX,
                            floor + dy,
                            worldZ,
                            chunkX,
                            chunkZ,
                            minY,
                            maxY,
                            data,
                            style.wall
                    );
                }
            }
        }

        for (int dx = -radius - 1; dx <= radius + 1; dx++) {
            for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                if (Math.abs(dx) <= radius - 1
                        && Math.abs(dz) <= radius - 1) continue;

                put(
                        centerX + dx,
                        ground + height + 1,
                        centerZ + dz,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data,
                        style.roof
                );
            }
        }
    }

    private void buildDecorations(
            int centerX,
            int centerZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            VillageStyle style
    ) {
        int[][] positions = {
                {-10, -10}, {10, -10},
                {-10, 10}, {10, 10},
                {-36, 0}, {36, 0}
        };

        for (int[] position : positions) {
            int x = centerX + position[0];
            int z = centerZ + position[1];
            int y = terrain.getHeight(x, z);

            put(
                    x,
                    y + 1,
                    z,
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data,
                    Material.LANTERN
            );

            put(
                    x,
                    y,
                    z,
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data,
                    style.floor
            );
        }
    }

    private void putGround(
            int worldX,
            int worldZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            Material material
    ) {
        int y = terrain.getHeight(worldX, worldZ);

        put(
                worldX,
                y,
                worldZ,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                material
        );
    }

    private void put(
            int worldX,
            int y,
            int worldZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data,
            Material material
    ) {
        int localX = worldX - chunkX * 16;
        int localZ = worldZ - chunkZ * 16;

        if (!inside(localX, localZ)
                || y < minY
                || y >= maxY) return;

        data.setBlock(localX, y, localZ, material);
    }

    private boolean inside(int x, int z) {
        return x >= 0 && x < 16 && z >= 0 && z < 16;
    }

    private VillageStyle getStyle(String profile) {
        if (profile == null) return null;

        String name = profile.toLowerCase();

        if (name.contains("ocean")
                || name.contains("cave")
                || name.contains("deep_dark")
                || name.contains("frozen_peaks")
                || name.contains("jagged_mountains")) {
            return null;
        }

        if (name.contains("desert")
                || name.contains("badlands")) {
            return VillageStyle.DESERT;
        }

        if (name.contains("snow")
                || name.contains("ice")
                || name.contains("frozen")
                || name.contains("cold")
                || name.contains("tundra")) {
            return VillageStyle.SNOW;
        }

        if (name.contains("jungle")
                || name.contains("bamboo")
                || name.contains("tropical")) {
            return VillageStyle.JUNGLE;
        }

        if (name.contains("swamp")
                || name.contains("mangrove")) {
            return VillageStyle.SWAMP;
        }

        if (name.contains("savanna")) {
            return VillageStyle.SAVANNA;
        }

        if (name.contains("mountain")
                || name.contains("alpine")
                || name.contains("highland")
                || name.contains("grove")) {
            return VillageStyle.MOUNTAIN;
        }

        if (name.contains("mushroom")) {
            return VillageStyle.MUSHROOM;
        }

        if (name.contains("coast")
                || name.contains("beach")) {
            return VillageStyle.COAST;
        }

        return VillageStyle.FOREST;
    }

    private enum VillageStyle {
        FOREST(
                Material.OAK_PLANKS,
                Material.OAK_LOG,
                Material.OAK_STAIRS,
                Material.COBBLESTONE,
                Material.COMPOSTER
        ),
        DESERT(
                Material.SANDSTONE,
                Material.CUT_SANDSTONE,
                Material.SANDSTONE_STAIRS,
                Material.SMOOTH_SANDSTONE,
                Material.BARREL
        ),
        SNOW(
                Material.SPRUCE_PLANKS,
                Material.SPRUCE_LOG,
                Material.SPRUCE_STAIRS,
                Material.STONE_BRICKS,
                Material.BLAST_FURNACE
        ),
        JUNGLE(
                Material.BAMBOO_PLANKS,
                Material.BAMBOO_BLOCK,
                Material.BAMBOO_STAIRS,
                Material.MOSSY_COBBLESTONE,
                Material.FLETCHING_TABLE
        ),
        SWAMP(
                Material.MANGROVE_PLANKS,
                Material.MANGROVE_LOG,
                Material.MANGROVE_STAIRS,
                Material.MUD_BRICKS,
                Material.BARREL
        ),
        SAVANNA(
                Material.ACACIA_PLANKS,
                Material.ACACIA_LOG,
                Material.ACACIA_STAIRS,
                Material.TERRACOTTA,
                Material.SMOKER
        ),
        MOUNTAIN(
                Material.SPRUCE_PLANKS,
                Material.STONE_BRICKS,
                Material.STONE_BRICK_STAIRS,
                Material.COBBLED_DEEPSLATE,
                Material.SMITHING_TABLE
        ),
        MUSHROOM(
                Material.MUSHROOM_STEM,
                Material.MUSHROOM_STEM,
                Material.DARK_OAK_STAIRS,
                Material.MYCELIUM,
                Material.BARREL
        ),
        COAST(
                Material.STRIPPED_OAK_LOG,
                Material.OAK_PLANKS,
                Material.OAK_STAIRS,
                Material.COBBLESTONE,
                Material.BARREL
        );

        final Material floor;
        final Material wall;
        final Material roof;
        final Material road;
        final Material workstation;

        VillageStyle(
                Material floor,
                Material wall,
                Material roof,
                Material road,
                Material workstation
        ) {
            this.floor = floor;
            this.wall = wall;
            this.roof = roof;
            this.road = road;
            this.workstation = workstation;
        }
    }
}
