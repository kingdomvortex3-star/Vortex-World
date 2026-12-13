
package id.vortexworld.cave;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.generator.ChunkGenerator.ChunkData;

public final class CaveGenerator {

    private final long seed;
    private final TerrainEngine terrain;

    private final boolean enabled;
    private final int seaLevel;
    private final int surfaceBuffer;
    private final int minimumCaveY;

    private final double caveScale;
    private final double caveThreshold;
    private final double tunnelThreshold;
    private final double cavernThreshold;

    public CaveGenerator(
            long seed,
            TerrainEngine terrain,
            FileConfiguration config
    ) {
        this.seed = seed;
        this.terrain = terrain;

        this.enabled = config.getBoolean("caves.enabled", true);
        this.seaLevel = config.getInt("world.sea-level", 62);

        this.surfaceBuffer = Math.max(
                5,
                config.getInt("caves.surface-buffer", 8)
        );

        this.minimumCaveY = config.getInt(
                "caves.minimum-y",
                -48
        );

        this.caveScale = config.getDouble(
                "caves.scale",
                0.035
        );

        this.caveThreshold = config.getDouble(
                "caves.threshold",
                0.43
        );

        this.tunnelThreshold = config.getDouble(
                "caves.tunnel-threshold",
                0.94
        );

        this.cavernThreshold = config.getDouble(
                "caves.cavern-threshold",
                0.68
        );
    }

    public void generate(
            ChunkData chunkData,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY
    ) {
        if (!enabled) {
            return;
        }

        int startX = chunkX << 4;
        int startZ = chunkZ << 4;

        int bottomY = Math.max(
                minY + 5,
                minimumCaveY
        );

        for (int x = 0; x < 16; x++) {
            int worldX = startX + x;

            for (int z = 0; z < 16; z++) {
                int worldZ = startZ + z;

                int surfaceY = terrain.getHeight(
                        worldX,
                        worldZ
                );

                int topY = Math.min(
                        maxY - 2,
                        surfaceY - surfaceBuffer
                );

                if (topY <= bottomY) {
                    continue;
                }

                double waterPocket = noise2D(
                        worldX * 0.018,
                        worldZ * 0.018,
                        9173L
                );

                double waterLevel = seaLevel - 22
                        + waterPocket * 5.0;

                for (int y = bottomY; y <= topY; y++) {

                    Material current = chunkData.getType(
                            x,
                            y,
                            z
                    );

                    if (!isCarvable(current)) {
                        continue;
                    }

                    double caveNoise = fbm3D(
                            worldX * caveScale,
                            y * caveScale,
                            worldZ * caveScale,
                            3,
                            2.0,
                            0.5,
                            1103L
                    );

                    double tunnelNoise = Math.abs(
                            noise3D(
                                    worldX * 0.055,
                                    y * 0.055,
                                    worldZ * 0.055,
                                    2207L
                            )
                    );

                    double cavernNoise = fbm3D(
                            worldX * 0.018,
                            y * 0.018,
                            worldZ * 0.018,
                            2,
                            2.0,
                            0.5,
                            3301L
                    );

                    boolean normalCave =
                            caveNoise > caveThreshold;

                    boolean windingTunnel =
                            tunnelNoise > tunnelThreshold;

                    boolean largeCavern =
                            cavernNoise > cavernThreshold
                            && y < seaLevel + 15;

                    if (!normalCave
                            && !windingTunnel
                            && !largeCavern) {
                        continue;
                    }

                    boolean undergroundLake =
                            waterPocket > 0.68
                            && y <= waterLevel
                            && y > minimumCaveY + 4
                            && largeCavern;

                    if (undergroundLake) {
                        chunkData.setBlock(
                                x,
                                y,
                                z,
                                Material.WATER
                        );
                    } else {
                        chunkData.setBlock(
                                x,
                                y,
                                z,
                                Material.AIR
                        );
                    }
                }
            }
        }
    }

    private boolean isCarvable(Material material) {
        return material == Material.STONE
                || material == Material.DEEPSLATE
                || material == Material.TUFF
                || material == Material.ANDESITE
                || material == Material.DIORITE
                || material == Material.GRANITE
                || material == Material.CALCITE
                || material == Material.DRIPSTONE_BLOCK;
    }

    private double fbm3D(
            double x,
            double y,
            double z,
            int octaves,
            double lacunarity,
            double persistence,
            long salt
    ) {
        double value = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double totalAmplitude = 0.0;

        for (int i = 0; i < octaves; i++) {
            value += noise3D(
                    x * frequency,
                    y * frequency,
                    z * frequency,
                    salt + i * 7919L
            ) * amplitude;

            totalAmplitude += amplitude;
            amplitude *= persistence;
            frequency *= lacunarity;
        }

        return totalAmplitude == 0.0
                ? 0.0
                : value / totalAmplitude;
    }

    private double noise3D(
            double x,
            double y,
            double z,
            long salt
    ) {
        int x0 = fastFloor(x);
        int y0 = fastFloor(y);
        int z0 = fastFloor(z);

        int x1 = x0 + 1;
        int y1 = y0 + 1;
        int z1 = z0 + 1;

        double fx = smooth(x - x0);
        double fy = smooth(y - y0);
        double fz = smooth(z - z0);

        double c000 = hash3D(x0, y0, z0, salt);
        double c100 = hash3D(x1, y0, z0, salt);
        double c010 = hash3D(x0, y1, z0, salt);
        double c110 = hash3D(x1, y1, z0, salt);

        double c001 = hash3D(x0, y0, z1, salt);
        double c101 = hash3D(x1, y0, z1, salt);
        double c011 = hash3D(x0, y1, z1, salt);
        double c111 = hash3D(x1, y1, z1, salt);

        double x00 = lerp(c000, c100, fx);
        double x10 = lerp(c010, c110, fx);

        double x01 = lerp(c001, c101, fx);
        double x11 = lerp(c011, c111, fx);

        double y0Value = lerp(x00, x10, fy);
        double y1Value = lerp(x01, x11, fy);

        return lerp(y0Value, y1Value, fz);
    }

    private double noise2D(
            double x,
            double z,
            long salt
    ) {
        int x0 = fastFloor(x);
        int z0 = fastFloor(z);

        int x1 = x0 + 1;
        int z1 = z0 + 1;

        double fx = smooth(x - x0);
        double fz = smooth(z - z0);

        double a = hash2D(x0, z0, salt);
        double b = hash2D(x1, z0, salt);
        double c = hash2D(x0, z1, salt);
        double d = hash2D(x1, z1, salt);

        return lerp(
                lerp(a, b, fx),
                lerp(c, d, fx),
                fz
        );
    }

    private double hash3D(
            int x,
            int y,
            int z,
            long salt
    ) {
        long value = seed ^ salt;

        value ^= (long) x * 341873128712L;
        value ^= (long) y * 132897987541L;
        value ^= (long) z * 42317861L;

        return hashValue(value);
    }

    private double hash2D(
            int x,
            int z,
            long salt
    ) {
        long value = seed ^ salt;

        value ^= (long) x * 341873128712L;
        value ^= (long) z * 42317861L;

        return hashValue(value);
    }

    private double hashValue(long value) {
        value ^= value >>> 30;
        value *= 0xbf58476d1ce4e5b9L;

        value ^= value >>> 27;
        value *= 0x94d049bb133111ebL;

        value ^= value >>> 31;

        return ((value & 0xFFFFFFFFL) / 2147483647.5) - 1.0;
    }

    private int fastFloor(double value) {
        int integer = (int) value;

        return value < integer
                ? integer - 1
                : integer;
    }

    private double smooth(double value) {
        return value * value * (3.0 - 2.0 * value);
    }

    private double lerp(
            double a,
            double b,
            double t
    ) {
        return a + (b - a) * t;
    }
}
