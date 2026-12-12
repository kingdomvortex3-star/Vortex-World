
package id.vortexworld.structure;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Random;

public final class StructureGenerator {

    private final long seed;
    private final TerrainEngine terrain;

    private final boolean structuresEnabled;
    private final boolean dungeonsEnabled;

    private final int structureSpacing;
    private final int dungeonSpacing;

    private final int seaLevel;

    public StructureGenerator(
            long seed,
            TerrainEngine terrain,
            org.bukkit.configuration.file.FileConfiguration config
    ) {
        this.seed = seed;
        this.terrain = terrain;

        this.structuresEnabled = config.getBoolean(
                "structures.enabled",
                true
        );

        this.dungeonsEnabled = config.getBoolean(
                "dungeons.enabled",
                true
        );

        this.structureSpacing = getSpacing(
                config.getString("structures.frequency", "moderate"),
                96
        );

        this.dungeonSpacing = getSpacing(
                config.getString("dungeons.frequency", "frequent"),
                112
        );

        this.seaLevel = config.getInt(
                "world.sea-level",
                62
        );
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (structuresEnabled) {
            generateStructures(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }

        if (dungeonsEnabled) {
            generateDungeons(
                    chunkX,
                    chunkZ,
                    minY,
                    maxY,
                    data
            );
        }
    }

    private void generateStructures(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;

        int firstCellX = Math.floorDiv(
                minX - 12,
                structureSpacing
        );

        int lastCellX = Math.floorDiv(
                minX + 27,
                structureSpacing
        );

        int firstCellZ = Math.floorDiv(
                minZ - 12,
                structureSpacing
        );

        int lastCellZ = Math.floorDiv(
                minZ + 27,
                structureSpacing
        );

        for (int cellX = firstCellX; cellX <= lastCellX; cellX++) {
            for (int cellZ = firstCellZ; cellZ <= lastCellZ; cellZ++) {

                Random random = createRandom(
                        cellX,
                        cellZ,
                        1000
                );

                int anchorX = cellX * structureSpacing
                        + 12
                        + random.nextInt(
                                Math.max(1, structureSpacing - 24)
                        );

                int anchorZ = cellZ * structureSpacing
                        + 12
                        + random.nextInt(
                                Math.max(1, structureSpacing - 24)
                        );

                int groundY = terrain.getHeight(
                        anchorX,
                        anchorZ
                );

                if (groundY <= seaLevel + 2
                        || groundY + 15 >= maxY
                        || groundY < minY) {
                    continue;
                }

                int type = random.nextInt(4);

                switch (type) {
                    case 0 -> generateRuins(
                            anchorX,
                            anchorZ,
                            groundY,
                            chunkX,
                            chunkZ,
                            minY,
                            maxY,
                            data
                    );

                    case 1 -> generateCamp(
                            anchorX,
                            anchorZ,
                            groundY,
                            chunkX,
                            chunkZ,
                            minY,
                            maxY,
                            data
                    );

                    case 2 -> generateWatchtower(
                            anchorX,
                            anchorZ,
                            groundY,
                            chunkX,
                            chunkZ,
                            minY,
                            maxY,
                            data
                    );

                    case 3 -> generateTemple(
                            anchorX,
                            anchorZ,
                            groundY,
                            chunkX,
                            chunkZ,
                            minY,
                            maxY,
                            data
                    );
                }
            }
        }
    }

    private void generateRuins(
            int ax,
            int az,
            int ground,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {

                boolean edge = Math.abs(x) == 4
                        || Math.abs(z) == 4;

                if (!edge) {
                    continue;
                }

                int wx = ax + x;
                int wz = az + z;
                int y = terrain.getHeight(wx, wz);

                int height = 2 + (int) (
                        Math.abs(hash(wx, wz)) % 3
                );

                for (int h = 1; h <= height; h++) {
                    setWorldBlock(
                            data,
                            chunkX,
                            chunkZ,
                            wx,
                            y + h,
                            wz,
                            chooseStone(wx, wz),
                            minY,
                            maxY
                    );
                }
            }
        }

        setWorldBlock(
                data, chunkX, chunkZ,
                ax, ground + 1, az,
                Material.MOSSY_COBBLESTONE,
                minY, maxY
        );

        setWorldBlock(
                data, chunkX, chunkZ,
                ax + 1, ground + 1, az,
                Material.COBBLESTONE,
                minY, maxY
        );
    }

    private void generateCamp(
            int ax,
            int az,
            int ground,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {

                int wx = ax + x;
                int wz = az + z;
                int y = terrain.getHeight(wx, wz);

                if (Math.abs(x) == 3 || Math.abs(z) == 3) {
                    if ((x + z) % 2 == 0) {
                        setWorldBlock(
                                data, chunkX, chunkZ,
                                wx, y + 1, wz,
                                Material.OAK_LOG,
                                minY, maxY
                        );
                    }
                }
            }
        }

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {

                int wx = ax + x;
                int wz = az + z;
                int y = terrain.getHeight(wx, wz);

                if (Math.abs(x) + Math.abs(z) <= 2) {
                    setWorldBlock(
                            data, chunkX, chunkZ,
                            wx, y + 3, wz,
                            Material.WHITE_WOOL,
                            minY, maxY
                    );
                }
            }
        }

        setWorldBlock(
                data, chunkX, chunkZ,
                ax, ground + 1, az,
                Material.CAMPFIRE,
                minY, maxY
        );

        setWorldBlock(
                data, chunkX, chunkZ,
                ax + 2, ground + 1, az,
                Material.BARREL,
                minY, maxY
        );
    }

    private void generateWatchtower(
            int ax,
            int az,
            int ground,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {

                boolean corner = Math.abs(x) == 2
                        && Math.abs(z) == 2;

                if (!corner) {
                    continue;
                }

                int wx = ax + x;
                int wz = az + z;
                int y = terrain.getHeight(wx, wz);

                for (int h = 1; h <= 9; h++) {
                    setWorldBlock(
                            data, chunkX, chunkZ,
                            wx, y + h, wz,
                            Material.SPRUCE_LOG,
                            minY, maxY
                    );
                }
            }
        }

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {

                if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                    setWorldBlock(
                            data, chunkX, chunkZ,
                            ax + x, ground + 9, az + z,
                            Material.SPRUCE_PLANKS,
                            minY, maxY
                    );
                }
            }
        }

        setWorldBlock(
                data, chunkX, chunkZ,
                ax, ground + 10, az,
                Material.LANTERN,
                minY, maxY
        );
    }

    private void generateTemple(
            int ax,
            int az,
            int ground,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {

                int wx = ax + x;
                int wz = az + z;
                int y = terrain.getHeight(wx, wz);

                boolean edge = Math.abs(x) == 4
                        || Math.abs(z) == 4;

                if (edge) {
                    setWorldBlock(
                            data, chunkX, chunkZ,
                            wx, y + 1, wz,
                            Material.STONE_BRICKS,
                            minY, maxY
                    );
                }

                if (Math.abs(x) == 3 && Math.abs(z) == 3) {
                    for (int h = 1; h <= 5; h++) {
                        setWorldBlock(
                                data, chunkX, chunkZ,
                                wx, y + h, wz,
                                Material.CHISELED_STONE_BRICKS,
                                minY, maxY
                        );
                    }
                }
            }
        }

        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                setWorldBlock(
                        data, chunkX, chunkZ,
                        ax + x, ground + 6, az + z,
                        Material.STONE_BRICKS,
                        minY, maxY
                );
            }
        }

        setWorldBlock(
                data, chunkX, chunkZ,
                ax, ground + 1, az,
                Material.GOLD_BLOCK,
                minY, maxY
        );
    }

    private void generateDungeons(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;

        int firstCellX = Math.floorDiv(
                minX - 14,
                dungeonSpacing
        );

        int lastCellX = Math.floorDiv(
                minX + 29,
                dungeonSpacing
        );

        int firstCellZ = Math.floorDiv(
                minZ - 14,
                dungeonSpacing
        );

        int lastCellZ = Math.floorDiv(
                minZ + 29,
                dungeonSpacing
        );

        for (int cellX = firstCellX; cellX <= lastCellX; cellX++) {
            for (int cellZ = firstCellZ; cellZ <= lastCellZ; cellZ++) {

                Random random = createRandom(
                        cellX,
                        cellZ,
                        2000
                );

                int anchorX = cellX * dungeonSpacing
                        + 14
                        + random.nextInt(
                                Math.max(1, dungeonSpacing - 28)
                        );

                int anchorZ = cellZ * dungeonSpacing
                        + 14
                        + random.nextInt(
                                Math.max(1, dungeonSpacing - 28)
                        );

                int surfaceY = terrain.getHeight(
                        anchorX,
                        anchorZ
                );

                int roomY = surfaceY - 20 - random.nextInt(12);

                if (roomY < minY + 5 || roomY + 8 >= maxY) {
                    continue;
                }

                generateDungeonRoom(
                        anchorX,
                        anchorZ,
                        roomY,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY
                );
            }
        }
    }

    private void generateDungeonRoom(
            int ax,
            int az,
            int roomY,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY
    ) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {

                boolean edge = Math.abs(x) == 5
                        || Math.abs(z) == 5;

                for (int y = 0; y <= 5; y++) {

                    Material material = Material.AIR;

                    if (y == 0) {
                        material = Material.DEEPSLATE_BRICKS;
                    } else if (y == 5) {
                        material = Material.DEEPSLATE_BRICKS;
                    } else if (edge) {
                        material = Material.DEEPSLATE_BRICKS;
                    }

                    if (material != Material.AIR || !edge) {
                        setWorldBlock(
                                dataFor(chunkX, chunkZ),
                                chunkX,
                                chunkZ,
                                ax + x,
                                roomY + y,
                                az + z,
                                material,
                                minY,
                                maxY
                        );
                    }
                }
            }
        }

        setWorldBlock(
                dataFor(chunkX, chunkZ),
                chunkX,
                chunkZ,
                ax,
                roomY + 1,
                az,
                Material.SPAWNER,
                minY,
                maxY
        );

        setWorldBlock(
                dataFor(chunkX, chunkZ),
                chunkX,
                chunkZ,
                ax + 2,
                roomY + 1,
                az,
                Material.CHEST,
                minY,
                maxY
        );

        for (int x = -3; x <= 3; x++) {
            for (int y = 1; y <= 3; y++) {
                setWorldBlock(
                        dataFor(chunkX, chunkZ),
                        chunkX,
                        chunkZ,
                        ax + x,
                        roomY + y,
                        az - 8,
                        Material.AIR,
                        minY,
                        maxY
                );
            }
        }

        for (int x = -3; x <= 3; x++) {
            setWorldBlock(
                    dataFor(chunkX, chunkZ),
                    chunkX,
                    chunkZ,
                    ax + x,
                    roomY,
                    az - 8,
                    Material.DEEPSLATE_BRICKS,
                    minY,
                    maxY
            );
        }
    }

    private ChunkData dataFor(int chunkX, int chunkZ) {
        return null;
    }

    private void setWorldBlock(
            ChunkData data,
            int chunkX,
            int chunkZ,
            int worldX,
            int y,
            int worldZ,
            Material material,
            int minY,
            int maxY
    ) {
        int localX = worldX - chunkX * 16;
        int localZ = worldZ - chunkZ * 16;

        if (localX < 0 || localX >= 16
                || localZ < 0 || localZ >= 16
                || y < minY || y >= maxY) {
            return;
        }

        data.setBlock(
                localX,
                y,
                localZ,
                material
        );
    }

    private Material chooseStone(int x, int z) {
        int value = (int) Math.floorMod(
                hash(x, z),
                3
        );

        return switch (value) {
            case 0 -> Material.MOSSY_COBBLESTONE;
            case 1 -> Material.CRACKED_STONE_BRICKS;
            default -> Material.COBBLESTONE;
        };
    }

    private Random createRandom(
            int cellX,
            int cellZ,
            long salt
    ) {
        return new Random(
                hash(cellX, cellZ) ^ seed ^ salt
        );
    }

    private long hash(int x, int z) {
        long value = seed;

        value ^= (long) x * 341873128712L;
        value ^= (long) z * 132897987541L;

        value = (value ^ (value >>> 30))
                * 0xbf58476d1ce4e5b9L;

        value = (value ^ (value >>> 27))
                * 0x94d049bb133111ebL;

        return value ^ (value >>> 31);
    }

    private int getSpacing(
            String frequency,
            int fallback
    ) {
        if (frequency == null) {
            return fallback;
        }

        return switch (frequency.toLowerCase()) {
            case "frequent" -> 64;
            case "moderate" -> 96;
            case "rare" -> 160;
            default -> fallback;
        };
    }
}
