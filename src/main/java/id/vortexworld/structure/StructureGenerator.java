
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

        structuresEnabled = config.getBoolean("structures.enabled", true);
        dungeonsEnabled = config.getBoolean("dungeons.enabled", true);

        structureSpacing = getSpacing(
                config.getString("structures.frequency", "moderate"),
                96
        );

        dungeonSpacing = getSpacing(
                config.getString("dungeons.frequency", "frequent"),
                112
        );

        seaLevel = config.getInt("world.sea-level", 62);
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (structuresEnabled) {
            generateStructures(chunkX, chunkZ, minY, maxY, data);
        }

        if (dungeonsEnabled) {
            generateDungeons(chunkX, chunkZ, minY, maxY, data);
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

        int firstX = Math.floorDiv(minX - 12, structureSpacing);
        int lastX = Math.floorDiv(minX + 27, structureSpacing);
        int firstZ = Math.floorDiv(minZ - 12, structureSpacing);
        int lastZ = Math.floorDiv(minZ + 27, structureSpacing);

        for (int cx = firstX; cx <= lastX; cx++) {
            for (int cz = firstZ; cz <= lastZ; cz++) {

                Random random = createRandom(cx, cz, 1000);

                int ax = cx * structureSpacing + 12
                        + random.nextInt(Math.max(1, structureSpacing - 24));

                int az = cz * structureSpacing + 12
                        + random.nextInt(Math.max(1, structureSpacing - 24));

                int ground = terrain.getHeight(ax, az);

                if (ground <= seaLevel + 2
                        || ground + 15 >= maxY
                        || ground < minY) {
                    continue;
                }

                switch (random.nextInt(4)) {
                    case 0 -> ruins(ax, az, chunkX, chunkZ, minY, maxY, data);
                    case 1 -> camp(ax, az, chunkX, chunkZ, minY, maxY, data);
                    case 2 -> tower(ax, az, chunkX, chunkZ, minY, maxY, data);
                    case 3 -> temple(ax, az, chunkX, chunkZ, minY, maxY, data);
                }
            }
        }
    }

    private void ruins(
            int ax, int az,
            int chunkX, int chunkZ,
            int minY, int maxY,
            ChunkData data
    ) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {

                if (Math.abs(x) != 4 && Math.abs(z) != 4) {
                    continue;
                }

                int wx = ax + x;
                int wz = az + z;
                int ground = terrain.getHeight(wx, wz);

                int height = 2 + (int) Math.floorMod(hash(wx, wz), 3);

                for (int h = 1; h <= height; h++) {
                    set(data, chunkX, chunkZ, wx, ground + h, wz,
                            chooseStone(wx, wz), minY, maxY);
                }
            }
        }

        int ground = terrain.getHeight(ax, az);

        set(data, chunkX, chunkZ, ax, ground + 1, az,
                Material.MOSSY_COBBLESTONE, minY, maxY);
    }

    private void camp(
            int ax, int az,
            int chunkX, int chunkZ,
            int minY, int maxY,
            ChunkData data
    ) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {

                int wx = ax + x;
                int wz = az + z;
                int ground = terrain.getHeight(wx, wz);

                if ((Math.abs(x) == 3 || Math.abs(z) == 3)
                        && (x + z) % 2 == 0) {
                    set(data, chunkX, chunkZ, wx, ground + 1, wz,
                            Material.OAK_LOG, minY, maxY);
                }

                if (Math.abs(x) <= 2 && Math.abs(z) <= 2
                        && Math.abs(x) + Math.abs(z) <= 2) {
                    set(data, chunkX, chunkZ, wx, ground + 3, wz,
                            Material.WHITE_WOOL, minY, maxY);
                }
            }
        }

        int ground = terrain.getHeight(ax, az);

        set(data, chunkX, chunkZ, ax, ground + 1, az,
                Material.CAMPFIRE, minY, maxY);

        set(data, chunkX, chunkZ, ax + 2, ground + 1, az,
                Material.BARREL, minY, maxY);
    }

    private void tower(
            int ax, int az,
            int chunkX, int chunkZ,
            int minY, int maxY,
            ChunkData data
    ) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {

                if (Math.abs(x) != 2 || Math.abs(z) != 2) {
                    continue;
                }

                int wx = ax + x;
                int wz = az + z;
                int ground = terrain.getHeight(wx, wz);

                for (int h = 1; h <= 9; h++) {
                    set(data, chunkX, chunkZ, wx, ground + h, wz,
                            Material.SPRUCE_LOG, minY, maxY);
                }
            }
        }

        int ground = terrain.getHeight(ax, az);

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                    set(data, chunkX, chunkZ, ax + x, ground + 9, az + z,
                            Material.SPRUCE_PLANKS, minY, maxY);
                }
            }
        }

        set(data, chunkX, chunkZ, ax, ground + 10, az,
                Material.LANTERN, minY, maxY);
    }

    private void temple(
            int ax, int az,
            int chunkX, int chunkZ,
            int minY, int maxY,
            ChunkData data
    ) {
        int ground = terrain.getHeight(ax, az);

        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {

                boolean edge = Math.abs(x) == 4 || Math.abs(z) == 4;
                boolean pillar = Math.abs(x) == 3 && Math.abs(z) == 3;

                if (edge) {
                    set(data, chunkX, chunkZ, ax + x, ground + 1, az + z,
                            Material.STONE_BRICKS, minY, maxY);
                }

                if (pillar) {
                    for (int h = 1; h <= 5; h++) {
                        set(data, chunkX, chunkZ, ax + x, ground + h, az + z,
                                Material.CHISELED_STONE_BRICKS, minY, maxY);
                    }
                }
            }
        }

        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                set(data, chunkX, chunkZ, ax + x, ground + 6, az + z,
                        Material.STONE_BRICKS, minY, maxY);
            }
        }

        set(data, chunkX, chunkZ, ax, ground + 1, az,
                Material.GOLD_BLOCK, minY, maxY);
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

        int firstX = Math.floorDiv(minX - 14, dungeonSpacing);
        int lastX = Math.floorDiv(minX + 29, dungeonSpacing);
        int firstZ = Math.floorDiv(minZ - 14, dungeonSpacing);
        int lastZ = Math.floorDiv(minZ + 29, dungeonSpacing);

        for (int cx = firstX; cx <= lastX; cx++) {
            for (int cz = firstZ; cz <= lastZ; cz++) {

                Random random = createRandom(cx, cz, 2000);

                int ax = cx * dungeonSpacing + 14
                        + random.nextInt(Math.max(1, dungeonSpacing - 28));

                int az = cz * dungeonSpacing + 14
                        + random.nextInt(Math.max(1, dungeonSpacing - 28));

                int surface = terrain.getHeight(ax, az);
                int roomY = surface - 20 - random.nextInt(12);

                if (roomY < minY + 5 || roomY + 8 >= maxY) {
                    continue;
                }

                dungeonRoom(
                        ax, az, roomY,
                        chunkX, chunkZ,
                        minY, maxY, data
                );
            }
        }
    }

    private void dungeonRoom(
            int ax, int az, int roomY,
            int chunkX, int chunkZ,
            int minY, int maxY,
            ChunkData data
    ) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {

                boolean edge = Math.abs(x) == 5 || Math.abs(z) == 5;

                for (int y = 0; y <= 5; y++) {

                    Material block;

                    if (y == 0 || y == 5 || edge) {
                        block = Material.DEEPSLATE_BRICKS;
                    } else {
                        block = Material.AIR;
                    }

                    set(data, chunkX, chunkZ,
                            ax + x, roomY + y, az + z,
                            block, minY, maxY);
                }
            }
        }

        set(data, chunkX, chunkZ, ax, roomY + 1, az,
                Material.SPAWNER, minY, maxY);

        set(data, chunkX, chunkZ, ax + 2, roomY + 1, az,
                Material.CHEST, minY, maxY);

        for (int x = -3; x <= 3; x++) {
            for (int y = 1; y <= 3; y++) {
                set(data, chunkX, chunkZ,
                        ax + x, roomY + y, az - 8,
                        Material.AIR, minY, maxY);
            }
        }

        for (int x = -3; x <= 3; x++) {
            set(data, chunkX, chunkZ,
                    ax + x, roomY, az - 8,
                    Material.DEEPSLATE_BRICKS, minY, maxY);
        }
    }

    private void set(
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

        data.setBlock(localX, y, localZ, material);
    }

    private Material chooseStone(int x, int z) {
        return switch ((int) Math.floorMod(hash(x, z), 3)) {
            case 0 -> Material.MOSSY_COBBLESTONE;
            case 1 -> Material.CRACKED_STONE_BRICKS;
            default -> Material.COBBLESTONE;
        };
    }

    private Random createRandom(int x, int z, long salt) {
        return new Random(hash(x, z) ^ seed ^ salt);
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

    private int getSpacing(String frequency, int fallback) {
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
