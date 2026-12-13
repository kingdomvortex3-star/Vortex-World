package id.vortexworld.biome;

import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;

import java.util.List;

public final class BiomeManager extends BiomeProvider {

    private final long seed;
    private final TerrainEngine terrain;
    private final int seaLevel;

    private static final List<Biome> BIOMES = List.of(
            Biome.OCEAN,
            Biome.DEEP_OCEAN,
            Biome.COLD_OCEAN,
            Biome.LUKEWARM_OCEAN,
            Biome.WARM_OCEAN,
            Biome.FROZEN_OCEAN,
            Biome.BEACH,

            Biome.PLAINS,
            Biome.FOREST,
            Biome.DARK_FOREST,
            Biome.CHERRY_GROVE,
            Biome.OLD_GROWTH_PINE_TAIGA,
            Biome.OLD_GROWTH_SPRUCE_TAIGA,
            Biome.JUNGLE,
            Biome.MEADOW,
            Biome.GROVE,
            Biome.JAGGED_PEAKS,
            Biome.FROZEN_PEAKS,
            Biome.SNOWY_SLOPES,
            Biome.BADLANDS,
            Biome.ERODED_BADLANDS,
            Biome.WINDSWEPT_FOREST,
            Biome.SWAMP,
            Biome.MANGROVE_SWAMP,
            Biome.MUSHROOM_FIELDS,
            Biome.SAVANNA,
            Biome.DESERT
    );

    public BiomeManager(long seed) {
        this(seed, null, 62);
    }

    public BiomeManager(
            long seed,
            TerrainEngine terrain,
            int seaLevel
    ) {
        this.seed = seed;
        this.terrain = terrain;
        this.seaLevel = seaLevel;
    }

    @Override
    public Biome getBiome(
            WorldInfo worldInfo,
            int x,
            int y,
            int z
    ) {
        return selectBiome(x, y, z);
    }

    @Override
    public List<Biome> getBiomes(WorldInfo worldInfo) {
        return BIOMES;
    }

    public Biome selectBiome(int x, int y, int z) {

        double warpX = fbm(
                x * 0.00035,
                z * 0.00035,
                seed + 5100
        ) * 180.0;

        double warpZ = fbm(
                x * 0.00035,
                z * 0.00035,
                seed + 5200
        ) * 180.0;

        double px = x + warpX;
        double pz = z + warpZ;

        double temperature = fbm(
                px * 0.00045,
                pz * 0.00045,
                seed + 100
        );

        double humidity = fbm(
                px * 0.00055,
                pz * 0.00055,
                seed + 200
        );

        double region = fbm(
                px * 0.00085,
                pz * 0.00085,
                seed + 300
        );

        double detail = fbm(
                px * 0.0022,
                pz * 0.0022,
                seed + 400
        );

        double ancient = fbm(
                px * 0.0007,
                pz * 0.0007,
                seed + 500
        );

        int surfaceHeight = terrain == null
                ? y
                : terrain.getHeight(x, z);

        // LAUT DALAM.
        if (surfaceHeight < seaLevel - 18) {
            return temperature < -0.35
                    ? Biome.FROZEN_OCEAN
                    : Biome.DEEP_OCEAN;
        }

        // LAUT NORMAL.
        if (surfaceHeight < seaLevel) {
            if (temperature < -0.35) {
                return Biome.COLD_OCEAN;
            }

            if (temperature > 0.35 && humidity < 0.0) {
                return Biome.WARM_OCEAN;
            }

            if (temperature > 0.15) {
                return Biome.LUKEWARM_OCEAN;
            }

            return Biome.OCEAN;
        }

        // PANTAI.
        if (surfaceHeight <= seaLevel + 3) {
            return Biome.BEACH;
        }

        double elevationTemperature = temperature
                - Math.max(0, surfaceHeight - 90) * 0.006;

        // PEGUNUNGAN TINGGI.
        if (surfaceHeight >= 132) {
            if (elevationTemperature < -0.12) {
                return Biome.FROZEN_PEAKS;
            }

            return Biome.JAGGED_PEAKS;
        }

        // LERENG DAN DATARAN TINGGI.
        if (surfaceHeight >= 112 && region > -0.25) {
            if (elevationTemperature < -0.18) {
                return Biome.SNOWY_SLOPES;
            }

            if (humidity > 0.05) {
                return Biome.GROVE;
            }

            return Biome.MEADOW;
        }

        // DATARAN TINGGI BERHUTAN.
        if (surfaceHeight >= 96 && region > 0.38) {
            return elevationTemperature < -0.2
                    ? Biome.GROVE
                    : Biome.MEADOW;
        }

        // GURUN DAN BADLANDS.
        if (elevationTemperature > 0.24 && humidity < -0.2) {
            if (detail > 0.2 || region < -0.35) {
                return Biome.ERODED_BADLANDS;
            }

            return ancient > 0.0
                    ? Biome.BADLANDS
                    : Biome.DESERT;
        }

        // SABANA.
        if (elevationTemperature > 0.16 && humidity < 0.08) {
            return Biome.SAVANNA;
        }

        // HUTAN TROPIS.
        if (elevationTemperature > 0.08 && humidity > 0.28) {
            return Biome.JUNGLE;
        }

        // RAWA.
        if (humidity > 0.42 && elevationTemperature > -0.08) {
            return region > 0.2
                    ? Biome.MANGROVE_SWAMP
                    : Biome.SWAMP;
        }

        // WILAYAH JAMUR LANGKA.
        if (region < -0.68 && humidity > -0.05) {
            return Biome.MUSHROOM_FIELDS;
        }

        // HUTAN SAKURA.
        if (region > 0.48
                && elevationTemperature > -0.12
                && humidity > -0.1) {
            return Biome.CHERRY_GROVE;
        }

        // HUTAN PURBA.
        if (ancient > 0.32 && humidity > -0.05) {
            return temperature < -0.15
                    ? Biome.OLD_GROWTH_SPRUCE_TAIGA
                    : Biome.OLD_GROWTH_PINE_TAIGA;
        }

        // HUTAN DINGIN.
        if (elevationTemperature < -0.32) {
            return region > 0.0
                    ? Biome.GROVE
                    : Biome.OLD_GROWTH_SPRUCE_TAIGA;
        }

        // HUTAN LEBAT.
        if (humidity > 0.12) {
            if (region > 0.3) {
                return Biome.WINDSWEPT_FOREST;
            }

            return Biome.DARK_FOREST;
        }

        if (region > 0.32 && humidity > -0.15) {
            return Biome.WINDSWEPT_FOREST;
        }

        if (humidity > -0.08) {
            return Biome.FOREST;
        }

        return Biome.PLAINS;
    }

    private double fbm(double x, double z, long offset) {
        double result = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double maxAmplitude = 0.0;

        for (int octave = 0; octave < 5; octave++) {
            result += noise(
                    x * frequency,
                    z * frequency,
                    offset + octave * 1000L
            ) * amplitude;

            maxAmplitude += amplitude;
            amplitude *= 0.5;
            frequency *= 2.0;
        }

        return result / maxAmplitude;
    }

    private double noise(double x, double z, long offset) {
        int x0 = floor(x);
        int z0 = floor(z);

        double fx = fade(x - x0);
        double fz = fade(z - z0);

        double a = value(x0, z0, offset);
        double b = value(x0 + 1, z0, offset);
        double c = value(x0, z0 + 1, offset);
        double d = value(x0 + 1, z0 + 1, offset);

        return lerp(
                lerp(a, b, fx),
                lerp(c, d, fx),
                fz
        );
    }

    private double value(int x, int z, long offset) {
        long hash = seed ^ offset;

        hash ^= (long) x * 341873128712L;
        hash ^= (long) z * 132897987541L;

        hash = (hash ^ (hash >>> 30))
                * 0xbf58476d1ce4e5b9L;

        hash = (hash ^ (hash >>> 27))
                * 0x94d049bb133111ebL;

        hash ^= hash >>> 31;

        return ((hash & 0xFFFFFFL) / 8388607.5) - 1.0;
    }

    private double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private int floor(double value) {
        int integer = (int) value;
        return value < integer ? integer - 1 : integer;
    }
    }
