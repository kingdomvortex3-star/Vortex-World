
package id.vortexworld.structure;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

public final class StructureLocator {

    public record Result(
            String type,
            int x,
            int y,
            int z,
            double distance
    ) {}

    private final long seed;
    private final TerrainEngine terrain;
    private final StructureGenerator generator;

    private final int dungeonSpacing;
    private final int minimumDungeonDepth;
    private final int maximumDungeonDepth;

    public StructureLocator(
            long seed,
            FileConfiguration config
    ) {
        this.seed = seed;

        int seaLevel = config.getInt(
                "world.sea-level",
                62
        );

        terrain = new TerrainEngine(
                seed,
                config.getDouble("terrain.continental-scale", 0.004),
                config.getDouble("terrain.detail-scale", 0.025),
                config.getDouble("terrain.mountain-scale", 0.009),
                config.getDouble("terrain.mountain-strength", 28.0),
                config.getDouble("terrain.detail-strength", 7.0),
                config.getDouble("world.base-height", 76),
                config.getDouble("world.min-terrain-height", 48),
                config.getDouble("world.max-terrain-height", 145),
                config.getInt("rivers.width", 5),
                config.getInt("rivers.depth", 4)
        );

        BiomeManager biomes = new BiomeManager(
                seed,
                terrain,
                seaLevel
        );

        generator = new StructureGenerator(
                seed,
                terrain,
                biomes,
                config
        );

        dungeonSpacing = Math.max(
                1,
                config.getInt("caves.dungeons.spacing", 32)
        );

        minimumDungeonDepth = Math.max(
                20,
                config.getInt("caves.dungeons.minimum-depth", 30)
        );

        maximumDungeonDepth = Math.max(
                minimumDungeonDepth,
                config.getInt("caves.dungeons.maximum-depth", 65)
        );
    }

    public Result findNearest(
            World world,
            int playerX,
            int playerZ,
            String requestedType
    ) {
        if (requestedType == null) return null;

        if (requestedType.equalsIgnoreCase("dungeon")) {
            return findNearestDungeon(
                    world,
                    playerX,
                    playerZ
            );
        }

        return generator.findNearest(
                world,
                playerX,
                playerZ,
                requestedType
        );
    }

    private Result findNearestDungeon(
            World world,
            int playerX,
            int playerZ
    ) {
        int centerChunkX = Math.floorDiv(playerX, 16);
        int centerChunkZ = Math.floorDiv(playerZ, 16);

        Result best = null;
        double bestDistance = Double.MAX_VALUE;

        int radius = 64;

        for (int chunkX = centerChunkX - radius;
             chunkX <= centerChunkX + radius;
             chunkX++) {

            for (int chunkZ = centerChunkZ - radius;
                 chunkZ <= centerChunkZ + radius;
                 chunkZ++) {

                java.util.Random random = new java.util.Random(
                        seed
                                ^ ((long) chunkX * 341873128712L)
                                ^ ((long) chunkZ * 132897987541L)
                                ^ 0x6A09E667F3BCC909L
                );

                if (random.nextInt(dungeonSpacing) != 0) {
                    continue;
                }

                int x = chunkX * 16 + 8;
                int z = chunkZ * 16 + 8;

                int surface = terrain.getHeight(x, z);

                int depth = minimumDungeonDepth
                        + random.nextInt(
                                maximumDungeonDepth
                                        - minimumDungeonDepth
                                        + 1
                        );

                int floorY = surface - depth;

                if (floorY < world.getMinHeight() + 8
                        || floorY + 12 >= world.getMaxHeight()) {
                    continue;
                }

                double dx = x - playerX;
                double dz = z - playerZ;
                double distance = Math.sqrt(dx * dx + dz * dz);

                if (distance < bestDistance) {
                    bestDistance = distance;

                    best = new Result(
                            "dungeon",
                            x,
                            floorY + 1,
                            z,
                            distance
                    );
                }
            }
        }

        return best;
    }
}
