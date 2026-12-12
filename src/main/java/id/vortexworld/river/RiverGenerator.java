
package id.vortexworld.river;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

public final class RiverGenerator {

    private final TerrainEngine terrain;

    private final boolean enabled;
    private final boolean waterfallsEnabled;

    private final int riverDepth;
    private final int waterLevelOffset;
    private final int waterfallMinHeight;

    public RiverGenerator(
            TerrainEngine terrain,
            boolean enabled,
            boolean waterfallsEnabled,
            int riverDepth,
            int waterLevelOffset,
            int waterfallMinHeight
    ) {
        this.terrain = terrain;
        this.enabled = enabled;
        this.waterfallsEnabled = waterfallsEnabled;
        this.riverDepth = Math.max(1, riverDepth);
        this.waterLevelOffset = waterLevelOffset;
        this.waterfallMinHeight = Math.max(1, waterfallMinHeight);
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

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;

                double riverFactor = terrain.getRiverFactor(
                        worldX,
                        worldZ
                );

                if (riverFactor < 0.08) {
                    continue;
                }

                int bedY = terrain.getHeight(
                        worldX,
                        worldZ
                );

                if (bedY < minY || bedY >= maxY) {
                    continue;
                }

                boolean waterfallEdge = waterfallsEnabled
                        && hasSteepDrop(
                                worldX,
                                worldZ,
                                bedY
                        );

                Material riverbed = getRiverbed(
                        worldX,
                        worldZ
                );

                data.setBlock(
                        x,
                        bedY,
                        z,
                        riverbed
                );

                int waterDepth = Math.max(
                        1,
                        (int) Math.round(
                                riverFactor * Math.min(riverDepth, 4)
                        )
                );

                if (waterfallEdge) {
                    waterDepth = Math.max(waterDepth, 2);
                }

                int waterTop = bedY
                        + waterDepth
                        + waterLevelOffset;

                waterTop = Math.min(
                        waterTop,
                        maxY - 1
                );

                for (int y = bedY + 1; y <= waterTop; y++) {
                    if (y >= minY && y < maxY) {
                        data.setBlock(
                                x,
                                y,
                                z,
                                Material.WATER
                        );
                    }
                }
            }
        }
    }

    private boolean hasSteepDrop(
            int worldX,
            int worldZ,
            int currentHeight
    ) {
        int north = terrain.getHeight(worldX, worldZ - 1);
        int south = terrain.getHeight(worldX, worldZ + 1);
        int east = terrain.getHeight(worldX + 1, worldZ);
        int west = terrain.getHeight(worldX - 1, worldZ);

        return currentHeight - north >= waterfallMinHeight
                || currentHeight - south >= waterfallMinHeight
                || currentHeight - east >= waterfallMinHeight
                || currentHeight - west >= waterfallMinHeight;
    }

    private Material getRiverbed(
            int worldX,
            int worldZ
    ) {
        long hash = (long) worldX * 341873128712L
                ^ (long) worldZ * 132897987541L;

        hash ^= hash >>> 30;
        hash *= 0xbf58476d1ce4e5b9L;
        hash ^= hash >>> 27;

        int choice = (int) Math.floorMod(hash, 100);

        if (choice < 55) {
            return Material.GRAVEL;
        }

        if (choice < 85) {
            return Material.SAND;
        }

        return Material.CLAY;
    }
}
