
package id.vortexworld.structure;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Random;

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
    private final int structureSpacing;
    private final int dungeonSpacing;
    private final int seaLevel;

    public StructureLocator(
            long seed,
            FileConfiguration config
    ) {
        this.seed = seed;

        this.structureSpacing = spacing(
                config.getString("structures.frequency", "frequent"),
                96
        );

        this.dungeonSpacing = spacing(
                config.getString("dungeons.frequency", "frequent"),
                112
        );

        this.seaLevel = config.getInt("world.sea-level", 62);

        this.terrain = new TerrainEngine(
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
    }

    public Result findNearest(
            World world,
            int playerX,
            int playerZ,
            String requestedType
    ) {
        String target = normalize(requestedType);

        if (target == null) {
            return null;
        }

        int centerX = Math.floorDiv(playerX, structureSpacing);
        int centerZ = Math.floorDiv(playerZ, structureSpacing);

        Result best = null;
        double bestDistance = Double.MAX_VALUE;

        int radius = 24;

        for (int cx = centerX - radius; cx <= centerX + radius; cx++) {
            for (int cz = centerZ - radius; cz <= centerZ + radius; cz++) {

                Random random = createRandom(cx, cz, 1000);

                int anchorX = cx * structureSpacing + 12
                        + random.nextInt(Math.max(1, structureSpacing - 24));

                int anchorZ = cz * structureSpacing + 12
                        + random.nextInt(Math.max(1, structureSpacing - 24));

                int type = random.nextInt(4);

                String generatedType = switch (type) {
                    case 0 -> "ruins";
                    case 1 -> "camp";
                    case 2 -> "tower";
                    default -> "temple";
                };

                if (!target.equals(generatedType)) {
                    continue;
                }

                int ground = terrain.getHeight(anchorX, anchorZ);

                if (ground <= seaLevel + 2
                        || ground + 15 >= world.getMaxHeight()
                        || ground < world.getMinHeight()) {
                    continue;
                }

                double distance = distance(
                        playerX,
                        playerZ,
                        anchorX,
                        anchorZ
                );

                if (distance < bestDistance) {
                    bestDistance = distance;

                    best = new Result(
                            generatedType,
                            anchorX,
                            ground + 2,
                            anchorZ,
                            distance
                    );
                }
            }
        }

        int dungeonCenterX = Math.floorDiv(playerX, dungeonSpacing);
        int dungeonCenterZ = Math.floorDiv(playerZ, dungeonSpacing);

        for (int cx = dungeonCenterX - radius;
             cx <= dungeonCenterX + radius;
             cx++) {

            for (int cz = dungeonCenterZ - radius;
                 cz <= dungeonCenterZ + radius;
                 cz++) {

                Random random = createRandom(cx, cz, 2000);

                int anchorX = cx * dungeonSpacing + 14
                        + random.nextInt(Math.max(1, dungeonSpacing - 28));

                int anchorZ = cz * dungeonSpacing + 14
                        + random.nextInt(Math.max(1, dungeonSpacing - 28));

                int surface = terrain.getHeight(anchorX, anchorZ);

                int roomY = surface - 20 - random.nextInt(12);

                if (roomY < world.getMinHeight() + 5
                        || roomY + 8 >= world.getMaxHeight()) {
                    continue;
                }

                if (!target.equals("dungeon")) {
                    continue;
                }

                double distance = distance(
                        playerX,
                        playerZ,
                        anchorX,
                        anchorZ
                );

                if (distance < bestDistance) {
                    bestDistance = distance;

                    best = new Result(
                            "dungeon",
                            anchorX,
                            roomY + 2,
                            anchorZ,
                            distance
                    );
                }
            }
        }

        if (best == null) {
            return null;
        }

        return new Result(
                best.type(),
                best.x(),
                best.y(),
                best.z(),
                bestDistance
        );
    }

    private String normalize(String type) {
        if (type == null) {
            return null;
        }

        return switch (type.toLowerCase()) {
            case "temple" -> "temple";
            case "ruins", "ruin" -> "ruins";
            case "tower", "watchtower" -> "tower";
            case "camp" -> "camp";
            case "dungeon" -> "dungeon";
            default -> null;
        };
    }

    private double distance(
            int x1,
            int z1,
            int x2,
            int z2
    ) {
        double dx = x2 - x1;
        double dz = z2 - z1;

        return Math.sqrt(dx * dx + dz * dz);
    }

    private Random createRandom(
            int x,
            int z,
            long salt
    ) {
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

    private int spacing(String frequency, int fallback) {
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
