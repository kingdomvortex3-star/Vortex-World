package id.vortexworld.ocean;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.Random;

public final class OceanFeatureGenerator {

    private final long seed;
    private final TerrainEngine terrain;
    private final BiomeManager biomes;
    private final int seaLevel;
    private final boolean enabled;
    private final int coralAttempts;
    private final int vegetationAttempts;

    public OceanFeatureGenerator(
            long seed,
            TerrainEngine terrain,
            BiomeManager biomes,
            int seaLevel,
            boolean enabled,
            int coralAttempts,
            int vegetationAttempts
    ) {
        this.seed = seed;
        this.terrain = terrain;
        this.biomes = biomes;
        this.seaLevel = seaLevel;
        this.enabled = enabled;
        this.coralAttempts = Math.max(0, coralAttempts);
        this.vegetationAttempts = Math.max(0, vegetationAttempts);
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (!enabled) return;

        Random random = new Random(
                seed
                        ^ ((long) chunkX * 341873128712L)
                        ^ ((long) chunkZ * 132897987541L)
                        ^ 0x6A09E667F3BCC909L
        );

        for (int i = 0; i < coralAttempts; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);

            generateCoralPatch(
                    x,
                    z,
                    random,
                    minY,
                    maxY,
                    data
            );
        }

        for (int i = 0; i < vegetationAttempts; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);

            generateOceanVegetation(
                    x,
                    z,
                    random,
                    minY,
                    maxY,
                    data
            );
        }
    }

    private void generateCoralPatch(
            int x,
            int z,
            Random random,
            int minY,
            int maxY,
            ChunkData data
    ) {
        String profile = biomes.getProfileName(x, z);

        boolean warmOcean = profile.equals("warm_ocean")
                || profile.equals("lukewarm_ocean")
                || profile.equals("deep_lukewarm_ocean");

        if (!warmOcean) return;

        int floor = terrain.getHeight(x, z);
        int depth = seaLevel - floor;

        if (depth < 3 || depth > 19) return;

        int radius = 1 + random.nextInt(3);
        Material coral = coralBlock(random);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                if (dx * dx + dz * dz > radius * radius + 1) {
                    continue;
                }

                if (random.nextDouble() > 0.76) continue;

                int worldX = x + dx;
                int worldZ = z + dz;
                int ground = terrain.getHeight(worldX, worldZ);
                int y = ground + 1;

                if (y <= minY || y >= maxY - 2) continue;
                if (y >= seaLevel) continue;

                int localX = Math.floorMod(worldX, 16);
                int localZ = Math.floorMod(worldZ, 16);

                data.setBlock(localX, y, localZ, coral);

                if (random.nextDouble() < 0.48
                        && y + 1 < seaLevel
                        && y + 1 < maxY) {
                    data.setBlock(
                            localX,
                            y + 1,
                            localZ,
                            coralFan(random)
                    );
                }
            }
        }
    }

    private void generateOceanVegetation(
            int x,
            int z,
            Random random,
            int minY,
            int maxY,
            ChunkData data
    ) {
        String profile = biomes.getProfileName(x, z);

        if (!profile.contains("ocean")) return;

        int floor = terrain.getHeight(x, z);
        int depth = seaLevel - floor;

        if (depth < 2 || depth > 38) return;

        int localX = Math.floorMod(x, 16);
        int localZ = Math.floorMod(z, 16);
        int baseY = floor + 1;

        if (baseY <= minY || baseY >= seaLevel) return;

        boolean warm = profile.contains("warm")
                || profile.contains("lukewarm");

        if (warm && random.nextDouble() < 0.32) {
            data.setBlock(
                    localX,
                    baseY,
                    localZ,
                    Material.SEA_PICKLE
            );
            return;
        }

        if (depth >= 5 && random.nextDouble() < 0.43) {
            int height = 2 + random.nextInt(
                    Math.min(7, Math.max(2, depth - 1))
            );

            int top = Math.min(
                    seaLevel - 1,
                    Math.min(maxY - 1, baseY + height)
            );

            for (int y = baseY; y <= top; y++) {
                if (y == top) {
                    data.setBlock(
                            localX,
                            y,
                            localZ,
                            Material.KELP
                    );
                } else {
                    data.setBlock(
                            localX,
                            y,
                            localZ,
                            Material.KELP_PLANT
                    );
                }
            }

            return;
        }

        if (random.nextDouble() < 0.62) {
            data.setBlock(
                    localX,
                    baseY,
                    localZ,
                    random.nextBoolean()
                            ? Material.SEAGRASS
                            : Material.TALL_SEAGRASS
            );
        }
    }

    private Material coralBlock(Random random) {
        return switch (random.nextInt(5)) {
            case 0 -> Material.TUBE_CORAL_BLOCK;
            case 1 -> Material.BRAIN_CORAL_BLOCK;
            case 2 -> Material.BUBBLE_CORAL_BLOCK;
            case 3 -> Material.FIRE_CORAL_BLOCK;
            default -> Material.HORN_CORAL_BLOCK;
        };
    }

    private Material coralFan(Random random) {
        return switch (random.nextInt(5)) {
            case 0 -> Material.TUBE_CORAL;
            case 1 -> Material.BRAIN_CORAL;
            case 2 -> Material.BUBBLE_CORAL;
            case 3 -> Material.FIRE_CORAL;
            default -> Material.HORN_CORAL;
        };
    }
}
