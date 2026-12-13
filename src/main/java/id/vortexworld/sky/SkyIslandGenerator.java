package id.vortexworld.sky;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Random;

public final class SkyIslandGenerator {

    private final long seed;
    private final boolean enabled;
    private final int spacing;
    private final int minimumY;
    private final int maximumY;
    private final int minimumRadius;
    private final int maximumRadius;

    public SkyIslandGenerator(long seed, FileConfiguration config) {
        this.seed = seed;
        this.enabled = config.getBoolean("sky-islands.enabled", true);
        this.spacing = Math.max(160,
                config.getInt("sky-islands.spacing", 520));
        this.minimumY = config.getInt("sky-islands.minimum-y", 125);
        this.maximumY = config.getInt("sky-islands.maximum-y", 205);
        this.minimumRadius = Math.max(12,
                config.getInt("sky-islands.minimum-radius", 22));
        this.maximumRadius = Math.max(minimumRadius,
                config.getInt("sky-islands.maximum-radius", 42));
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (!enabled) return;

        int worldMinX = chunkX * 16;
        int worldMinZ = chunkZ * 16;

        int cellX = Math.floorDiv(worldMinX + 8, spacing);
        int cellZ = Math.floorDiv(worldMinZ + 8, spacing);

        for (int cx = cellX - 1; cx <= cellX + 1; cx++) {
            for (int cz = cellZ - 1; cz <= cellZ + 1; cz++) {
                generateIsland(
                        cx,
                        cz,
                        chunkX,
                        chunkZ,
                        minY,
                        maxY,
                        data
                );
            }
        }
    }

    private void generateIsland(
            int cellX,
            int cellZ,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        Random random = random(cellX, cellZ);

        int centerX = cellX * spacing + spacing / 2
                + random.nextInt(Math.max(1, spacing / 2))
                - spacing / 4;

        int centerZ = cellZ * spacing + spacing / 2
                + random.nextInt(Math.max(1, spacing / 2))
                - spacing / 4;

        int radiusX = randomBetween(
                random,
                minimumRadius,
                maximumRadius
        );

        int radiusZ = randomBetween(
                random,
                minimumRadius,
                maximumRadius
        );

        int thickness = 8 + random.nextInt(13);
        int islandY = randomBetween(
                random,
                minimumY,
                Math.max(minimumY, maximumY)
        );

        int style = random.nextInt(5);

        int minX = chunkX * 16;
        int minZ = chunkZ * 16;

        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {

                int x = minX + localX;
                int z = minZ + localZ;

                double nx = (x - centerX) / (double) radiusX;
                double nz = (z - centerZ) / (double) radiusZ;

                double distance = nx * nx + nz * nz;

                if (distance > 1.08) continue;

                double edgeNoise = noise(x, z, 71L) * 0.13;
                double shape = distance + edgeNoise;

                if (shape > 1.0) continue;

                double inside = Math.sqrt(
                        Math.max(0.0, 1.0 - shape)
                );

                int top = islandY
                        + 3
                        + (int) Math.round(inside * 3.0)
                        + (int) Math.round(noise(x, z, 93L) * 2.0);

                int bottom = islandY
                        - 3
                        - (int) Math.round(inside * thickness);

                top = Math.min(maxY - 2, top);
                bottom = Math.max(minY + 2, bottom);

                if (bottom >= top) continue;

                Material surface = surfaceMaterial(style);
                Material soil = soilMaterial(style);

                for (int y = bottom; y <= top; y++) {

                    Material material = Material.STONE;

                    if (y == top) {
                        material = surface;
                    } else if (y >= top - 2) {
                        material = soil;
                    } else if (style == 3
                            && y < bottom + 2) {
                        material = Material.TUFF;
                    }

                    data.setBlock(
                            localX,
                            y,
                            localZ,
                            material
                    );
                }

                placeSmallDecoration(
                        randomForColumn(x, z, cellX, cellZ),
                        localX,
                        top + 1,
                        localZ,
                        maxY,
                        data,
                        style
                );
            }
        }
    }

    private void placeSmallDecoration(
            Random random,
            int x,
            int y,
            int z,
            int maxY,
            ChunkData data,
            int style
    ) {
        if (y >= maxY - 1 || random.nextDouble() > 0.035) {
            return;
        }

        Material decoration;

        if (style == 1) {
            decoration = random.nextBoolean()
                    ? Material.FERN
                    : Material.SHORT_GRASS;
        } else if (style == 2) {
            decoration = random.nextBoolean()
                    ? Material.SNOW
                    : Material.SHORT_GRASS;
        } else if (style == 3) {
            decoration = random.nextBoolean()
                    ? Material.AMETHYST_CLUSTER
                    : Material.SHORT_GRASS;
        } else {
            decoration = random.nextInt(4) == 0
                    ? Material.DANDELION
                    : Material.SHORT_GRASS;
        }

        data.setBlock(x, y, z, decoration);
    }

    private Material surfaceMaterial(int style) {
        return switch (style) {
            case 1 -> Material.MOSS_BLOCK;
            case 2 -> Material.SNOW_BLOCK;
            case 3 -> Material.CALCITE;
            case 4 -> Material.PODZOL;
            default -> Material.GRASS_BLOCK;
        };
    }

    private Material soilMaterial(int style) {
        return switch (style) {
            case 1 -> Material.ROOTED_DIRT;
            case 2 -> Material.DIRT;
            case 3 -> Material.TUFF;
            case 4 -> Material.COARSE_DIRT;
            default -> Material.DIRT;
        };
    }

    private Random randomForColumn(
            int x,
            int z,
            int cellX,
            int cellZ
    ) {
        long value = seed;
        value ^= (long) x * 341873128712L;
        value ^= (long) z * 132897987541L;
        value ^= (long) cellX * 42317861L;
        value ^= (long) cellZ * 374761393L;
        return new Random(mix(value));
    }

    private Random random(int x, int z) {
        long value = seed;
        value ^= (long) x * 341873128712L;
        value ^= (long) z * 132897987541L;
        return new Random(mix(value));
    }

    private int randomBetween(Random random, int min, int max) {
        if (max <= min) return min;
        return min + random.nextInt(max - min + 1);
    }

    private double noise(int x, int z, long salt) {
        long value = seed ^ salt;
        value ^= (long) x * 341873128712L;
        value ^= (long) z * 132897987541L;
        value = mix(value);
        return ((value & 0xFFFFL) / 32767.5) - 1.0;
    }

    private long mix(long value) {
        value = (value ^ (value >>> 30))
                * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27))
                * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }
          }
