
package id.vortexworld.biome;

import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;

import java.util.List;

public final class BiomeManager extends BiomeProvider {

    private final long seed;

    private static final List<Biome> BIOMES = List.of(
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
        this.seed = seed;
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

        double temperature = fbm(
                x * 0.0008,
                z * 0.0008,
                seed + 100
        );

        double humidity = fbm(
                x * 0.001,
                z * 0.001,
                seed + 200
        );

        double region = fbm(
                x * 0.002,
                z * 0.002,
                seed + 300
        );

        double variation = fbm(
                x * 0.0004,
                z * 0.0004,
                seed + 400
        );

        // Wilayah pegunungan tinggi.
        if (y >= 125) {
            if (temperature < -0.25) {
                return Biome.FROZEN_PEAKS;
            }

            return Biome.JAGGED_PEAKS;
        }

        // Lereng pegunungan.
        if (y >= 105 && region > 0.05) {
            if (temperature < -0.15) {
                return Biome.SNOWY_SLOPES;
            }

            return Biome.MEADOW;
        }

        // Gurun dan wilayah kering.
        if (temperature > 0.25 && humidity < -0.25) {
            return variation > 0.1
                    ? Biome.BADLANDS
                    : Biome.DESERT;
        }

        // Wilayah sabana.
        if (temperature > 0.2 && humidity < 0.0) {
            return Biome.SAVANNA;
        }

        // Hutan tropis.
        if (humidity > 0.35 && temperature > 0.1) {
            return Biome.JUNGLE;
        }

        // Rawa.
        if (humidity > 0.4 && temperature < 0.1) {
            return Biome.SWAMP;
        }

        // Hutan jamur.
        if (region < -0.65 && humidity > 0.0) {
            return Biome.MUSHROOM_FIELDS;
        }

        // Hutan sakura.
        if (region > 0.45 && temperature > -0.1) {
            return Biome.CHERRY_GROVE;
        }

        // Hutan kuno.
        if (variation > 0.35) {
            return Biome.OLD_GROWTH_PINE_TAIGA;
        }

        // Hutan lebat.
        if (humidity > 0.1) {
            return Biome.DARK_FOREST;
        }

        // Wilayah dingin.
        if (temperature < -0.35) {
            return Biome.OLD_GROWTH_SPRUCE_TAIGA;
        }

        // Perbukitan terbuka.
        if (region > 0.2) {
            return Biome.WINDSWEPT_FOREST;
        }

        return humidity > -0.1
                ? Biome.FOREST
                : Biome.PLAINS;
    }

    private double fbm(double x, double z, long offset) {

        double result = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double maxAmplitude = 0.0;

        for (int octave = 0; octave < 4; octave++) {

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
