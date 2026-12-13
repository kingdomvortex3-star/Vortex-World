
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
    private final int minimumY;

    private final double scale;
    private final double threshold;
    private final double tunnelThreshold;
    private final double cavernThreshold;

    private final double chamberScale;
    private final double crystalScale;
    private final double volcanicScale;
    private final double frozenScale;
    private final double waterScale;

    public CaveGenerator(
            long seed,
            TerrainEngine terrain,
            FileConfiguration config
    ) {
        this.seed = seed;
        this.terrain = terrain;

        enabled = config.getBoolean("caves.enabled", true);
        seaLevel = config.getInt("world.sea-level", 62);
        surfaceBuffer = Math.max(
                4,
                config.getInt("caves.surface-buffer", 8)
        );
        minimumY = config.getInt("caves.minimum-y", -48);

        scale = config.getDouble("caves.scale", 0.035);
        threshold = config.getDouble("caves.threshold", 0.43);
        tunnelThreshold = config.getDouble(
                "caves.tunnel-threshold",
                0.94
        );
        cavernThreshold = config.getDouble(
                "caves.cavern-threshold",
                0.68
        );

        chamberScale = config.getDouble(
                "caves.chamber-scale",
                0.009
        );
        crystalScale = config.getDouble(
                "caves.crystal-scale",
                0.018
        );
        volcanicScale = config.getDouble(
                "caves.volcanic-scale",
                0.012
        );
        frozenScale = config.getDouble(
                "caves.frozen-scale",
                0.015
        );
        waterScale = config.getDouble(
                "caves.water-scale",
                0.010
        );
    }

    public void generate(
            ChunkData data,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY
    ) {
        if (!enabled) {
            return;
        }

        int startX = chunkX * 16;
        int startZ = chunkZ * 16;

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                int worldX = startX + x;
                int worldZ = startZ + z;

                int surface = terrain.getHeight(worldX, worldZ)
                        - surfaceBuffer;

                int top = Math.min(maxY - 1, surface);

                if (top <= minY) {
                    continue;
                }

                for (int y = Math.max(minY, minimumY);
                     y <= top;
                     y++) {

                    Material current = data.getType(x, y, z);

                    if (!isCarvable(current)) {
                        continue;
                    }

                    double depth = top - y;

                    double cave = fbm3(
                            worldX * scale,
                            y * scale,
                            worldZ * scale,
                            3,
                            1
                    );

                    double tunnel = tunnelNoise(
                            worldX,
                            y,
                            worldZ
                    );

                    double chamber = fbm3(
                            worldX * chamberScale,
                            y * chamberScale * 0.72,
                            worldZ * chamberScale,
                            3,
                            2
                    );

                    double largeChamber = fbm3(
                            worldX * 0.006,
                            y * 0.006,
                            worldZ * 0.006,
                            2,
                            3
                    );

                    boolean normalCave = cave > threshold;
                    boolean tunnelCave = tunnel > tunnelThreshold;
                    boolean giantCavern =
                            chamber > cavernThreshold
                            && largeChamber > 0.48;

                    if (!normalCave && !tunnelCave && !giantCavern) {
                        continue;
                    }

                    double chamberShape = fbm2(
                            worldX * 0.014,
                            worldZ * 0.014,
                            4,
                            4
                    );

                    boolean hugeRoom =
                            giantCavern
                            && chamberShape > 0.34
                            && depth > 12;

                    if (hugeRoom && isPillarPosition(
                            worldX,
                            y,
                            worldZ
                    )) {
                        continue;
                    }

                    if (depth < 5 && !hugeRoom) {
                        continue;
                    }

                    Material replacement = getCaveMaterial(
                            worldX,
                            y,
                            worldZ,
                            minY,
                            hugeRoom
                    );

                    data.setBlock(x, y, z, replacement);
                }
            }
        }
    }

    private Material getCaveMaterial(
            int x,
            int y,
            int z,
            int minY,
            boolean hugeRoom
    ) {
        double volcanic = fbm3(
                x * volcanicScale,
                y * volcanicScale,
                z * volcanicScale,
                3,
                5
        );

        double crystal = fbm3(
                x * crystalScale,
                y * crystalScale,
                z * crystalScale,
                3,
                6
        );

        double frozen = fbm3(
                x * frozenScale,
                y * frozenScale,
                z * frozenScale,
                3,
                7
        );

        double water = fbm2(
                x * waterScale,
                z * waterScale,
                3,
                8
        );

        if (volcanic > 0.69 && y < seaLevel + 12) {
            if (volcanic > 0.79 && hash(x, y, z, 91) > 0.55) {
                return Material.LAVA;
            }

            if (hash(x, y, z, 92) > 0.55) {
                return Material.MAGMA_BLOCK;
            }

            return Material.AIR;
        }

        if (frozen > 0.70 && y < seaLevel - 5) {
            if (hash(x, y, z, 93) > 0.82) {
                return Material.PACKED_ICE;
            }

            return Material.AIR;
        }

        if (crystal > 0.73 && y < seaLevel - 10) {
            return Material.AIR;
        }

        if (hugeRoom && y < seaLevel - 12 && water > 0.58) {
            return Material.WATER;
        }

        if (water > 0.79 && y < seaLevel - 8) {
            return Material.WATER;
        }

        return Material.AIR;
    }

    private boolean isPillarPosition(int x, int y, int z) {
        double pillar = fbm2(
                x * 0.12,
                z * 0.12,
                2,
                17
        );

        return pillar > 0.72
                && Math.abs(y % 9) < 3;
    }

    private boolean isCarvable(Material material) {
        return material == Material.STONE
                || material == Material.DEEPSLATE
                || material == Material.TUFF
                || material == Material.GRANITE
                || material == Material.DIORITE
                || material == Material.ANDESITE
                || material == Material.CALCITE
                || material == Material.DRIPSTONE_BLOCK;
    }

    private double tunnelNoise(int x, int y, int z) {
        double a = Math.abs(fbm3(
                x * 0.021,
                y * 0.035,
                z * 0.021,
                3,
                11
        ));

        double b = Math.abs(fbm3(
                x * 0.021 + 83,
                y * 0.035 + 19,
                z * 0.021 - 47,
                3,
                12
        ));

        return 1.0 - (a + b) * 0.5;
    }

    private double fbm3(
            double x,
            double y,
            double z,
            int octaves,
            int salt
    ) {
        double total = 0;
        double amplitude = 1;
        double frequency = 1;
        double weight = 0;

        for (int i = 0; i < octaves; i++) {
            total += valueNoise3(
                    x * frequency,
                    y * frequency,
                    z * frequency,
                    salt + i * 101
            ) * amplitude;

            weight += amplitude;
            amplitude *= 0.5;
            frequency *= 2.0;
        }

        return total / weight;
    }

    private double fbm2(
            double x,
            double z,
            int octaves,
            int salt
    ) {
        double total = 0;
        double amplitude = 1;
        double frequency = 1;
        double weight = 0;

        for (int i = 0; i < octaves; i++) {
            total += valueNoise2(
                    x * frequency,
                    z * frequency,
                    salt + i * 73
            ) * amplitude;

            weight += amplitude;
            amplitude *= 0.5;
            frequency *= 2.0;
        }

        return total / weight;
    }

    private double valueNoise3(
            double x,
            double y,
            double z,
            int salt
    ) {
        int ix = floor(x);
        int iy = floor(y);
        int iz = floor(z);

        double fx = smooth(x - ix);
        double fy = smooth(y - iy);
        double fz = smooth(z - iz);

        double a = lerp(
                random(ix, iy, iz, salt),
                random(ix + 1, iy, iz, salt),
                fx
        );

        double b = lerp(
                random(ix, iy + 1, iz, salt),
                random(ix + 1, iy + 1, iz, salt),
                fx
        );

        double c = lerp(
                random(ix, iy, iz + 1, salt),
                random(ix + 1, iy, iz + 1, salt),
                fx
        );

        double d = lerp(
                random(ix, iy + 1, iz + 1, salt),
                random(ix + 1, iy + 1, iz + 1, salt),
                fx
        );

        return lerp(
                lerp(a, b, fy),
                lerp(c, d, fy),
                fz
        );
    }

    private double valueNoise2(
            double x,
            double z,
            int salt
    ) {
        int ix = floor(x);
        int iz = floor(z);

        double fx = smooth(x - ix);
        double fz = smooth(z - iz);

        double a = lerp(
                random(ix, 0, iz, salt),
                random(ix + 1, 0, iz, salt),
                fx
        );

        double b = lerp(
                random(ix, 0, iz + 1, salt),
                random(ix + 1, 0, iz + 1, salt),
                fx
        );

        return lerp(a, b, fz);
    }

    private double random(int x, int y, int z, int salt) {
        long n = seed
                ^ ((long) x * 341873128712L)
                ^ ((long) y * 132897987541L)
                ^ ((long) z * 42317861L)
                ^ ((long) salt * 374761393L);

        n = (n ^ (n >>> 30)) * 0xbf58476d1ce4e5b9L;
        n = (n ^ (n >>> 27)) * 0x94d049bb133111ebL;
        n ^= n >>> 31;

        return ((n & 0xFFFFFFL) / 8388607.5) - 1.0;
    }

    private double hash(int x, int y, int z, int salt) {
        return (random(x, y, z, salt) + 1.0) * 0.5;
    }

    private int floor(double value) {
        int i = (int) value;
        return value < i ? i - 1 : i;
    }

    private double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
