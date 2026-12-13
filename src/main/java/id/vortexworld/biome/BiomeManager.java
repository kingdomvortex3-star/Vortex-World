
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

    /*
     * Biome profiles.
     *
     * Multiple profiles may use the same Bukkit biome ID.
     * Their climate, distribution and future decoration
     * behavior can still be different.
     */

    public enum Profile {

        TEMPERATE_PLAINS(Biome.PLAINS),
        SUNFLOWER_FIELDS(Biome.SUNFLOWER_PLAINS),
        GOLDEN_MEADOW(Biome.MEADOW),
        FLOWER_MEADOW(Biome.FLOWER_FOREST),

        OAK_FOREST(Biome.FOREST),
        DENSE_DARK_FOREST(Biome.DARK_FOREST),
        ANCIENT_BIRCH_FOREST(Biome.OLD_GROWTH_BIRCH_FOREST),
        BIRCH_FOREST(Biome.BIRCH_FOREST),
        WINDSWEPT_FOREST(Biome.WINDSWEPT_FOREST),

        CHERRY_HIGHLANDS(Biome.CHERRY_GROVE),
        SAKURA_VALLEY(Biome.CHERRY_GROVE),

        PINE_TAIGA(Biome.OLD_GROWTH_PINE_TAIGA),
        SPRUCE_TAIGA(Biome.OLD_GROWTH_SPRUCE_TAIGA),
        SNOWY_TAIGA(Biome.SNOWY_TAIGA),
        COLD_TAIGA(Biome.TAIGA),

        JUNGLE(Biome.JUNGLE),
        BAMBOO_JUNGLE(Biome.BAMBOO_JUNGLE),
        SPARSE_JUNGLE(Biome.SPARSE_JUNGLE),
        TROPICAL_FOREST(Biome.JUNGLE),

        SAVANNA(Biome.SAVANNA),
        WINDSWEPT_SAVANNA(Biome.WINDSWEPT_SAVANNA),

        DESERT(Biome.DESERT),
        RED_DESERT(Biome.BADLANDS),
        ERODED_BADLANDS(Biome.ERODED_BADLANDS),
        WOODED_BADLANDS(Biome.WOODED_BADLANDS),

        SWAMP(Biome.SWAMP),
        MANGROVE_WETLAND(Biome.MANGROVE_SWAMP),
        MUSHROOM_FOREST(Biome.MUSHROOM_FIELDS),

        MOUNTAIN_MEADOW(Biome.MEADOW),
        ALPINE_GROVE(Biome.GROVE),
        SNOWY_MOUNTAINS(Biome.SNOWY_SLOPES),
        FROZEN_PEAKS(Biome.FROZEN_PEAKS),
        JAGGED_MOUNTAINS(Biome.JAGGED_PEAKS),
        STONY_MOUNTAINS(Biome.STONY_PEAKS),
        WINDSWEPT_HIGHLANDS(Biome.WINDSWEPT_HILLS),
        GRAVEL_MOUNTAINS(Biome.WINDSWEPT_GRAVELLY_HILLS),

        SNOWY_PLAINS(Biome.SNOWY_PLAINS),
        ICE_SPIKES(Biome.ICE_SPIKES),

        COASTAL_BEACH(Biome.BEACH),
        ROCKY_COAST(Biome.STONY_SHORE),

        WARM_OCEAN(Biome.WARM_OCEAN),
        LUKEWARM_OCEAN(Biome.LUKEWARM_OCEAN),
        TEMPERATE_OCEAN(Biome.OCEAN),
        COLD_OCEAN(Biome.COLD_OCEAN),
        FROZEN_OCEAN(Biome.FROZEN_OCEAN),
        DEEP_OCEAN(Biome.DEEP_OCEAN),
        DEEP_COLD_OCEAN(Biome.DEEP_COLD_OCEAN),
        DEEP_LUKEWARM_OCEAN(Biome.DEEP_LUKEWARM_OCEAN),

        LUSH_CAVE(Biome.LUSH_CAVES),
        DRIPSTONE_CAVE(Biome.DRIPSTONE_CAVES),
        DEEP_DARK_CAVE(Biome.DEEP_DARK);

        private final Biome biome;

        Profile(Biome biome) {
            this.biome = biome;
        }

        public Biome getBiome() {
            return biome;
        }

        public String getName() {
            return name().toLowerCase();
        }
    }

    /*
     * Every biome returned by this provider must be
     * included in this list.
     */

    private static final List<Biome> BIOMES = List.of(
            Biome.OCEAN,
            Biome.DEEP_OCEAN,
            Biome.COLD_OCEAN,
            Biome.DEEP_COLD_OCEAN,
            Biome.LUKEWARM_OCEAN,
            Biome.DEEP_LUKEWARM_OCEAN,
            Biome.WARM_OCEAN,
            Biome.FROZEN_OCEAN,

            Biome.BEACH,
            Biome.STONY_SHORE,

            Biome.PLAINS,
            Biome.SUNFLOWER_PLAINS,
            Biome.MEADOW,
            Biome.FLOWER_FOREST,
            Biome.FOREST,
            Biome.DARK_FOREST,
            Biome.BIRCH_FOREST,
            Biome.OLD_GROWTH_BIRCH_FOREST,
            Biome.WINDSWEPT_FOREST,
            Biome.CHERRY_GROVE,

            Biome.OLD_GROWTH_PINE_TAIGA,
            Biome.OLD_GROWTH_SPRUCE_TAIGA,
            Biome.TAIGA,
            Biome.SNOWY_TAIGA,

            Biome.JUNGLE,
            Biome.BAMBOO_JUNGLE,
            Biome.SPARSE_JUNGLE,

            Biome.SAVANNA,
            Biome.WINDSWEPT_SAVANNA,

            Biome.DESERT,
            Biome.BADLANDS,
            Biome.ERODED_BADLANDS,
            Biome.WOODED_BADLANDS,

            Biome.SWAMP,
            Biome.MANGROVE_SWAMP,
            Biome.MUSHROOM_FIELDS,

            Biome.GROVE,
            Biome.SNOWY_SLOPES,
            Biome.FROZEN_PEAKS,
            Biome.JAGGED_PEAKS,
            Biome.STONY_PEAKS,
            Biome.WINDSWEPT_HILLS,
            Biome.WINDSWEPT_GRAVELLY_HILLS,

            Biome.SNOWY_PLAINS,
            Biome.ICE_SPIKES,

            Biome.LUSH_CAVES,
            Biome.DRIPSTONE_CAVES,
            Biome.DEEP_DARK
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

    /*
     * Main biome selector.
     *
     * Surface, underwater and underground biomes
     * are selected independently.
     */

    public Biome selectBiome(
            int x,
            int y,
            int z
    ) {

        int surfaceHeight = getSurfaceHeight(x, z);

        /*
         * UNDERGROUND BIOMES
         */

        if (y < surfaceHeight - 8) {
            return selectCaveBiome(
                    x,
                    y,
                    z,
                    surfaceHeight
            );
        }

        /*
         * SURFACE AND OCEAN BIOMES
         */

        return selectSurfaceBiome(
                x,
                z,
                surfaceHeight
        ).getBiome();
    }

    /*
     * Returns the selected surface profile name.
     */

    public String getProfileName(int x, int z) {

        int surfaceHeight = getSurfaceHeight(x, z);

        return selectSurfaceBiome(
                x,
                z,
                surfaceHeight
        ).getName();
    }

    /*
     * Returns the selected cave profile name.
     */

    public String getCaveProfileName(
            int x,
            int y,
            int z
    ) {

        int surfaceHeight = getSurfaceHeight(x, z);

        if (y >= surfaceHeight - 8) {
            return "surface";
        }

        return selectCaveProfile(
                x,
                y,
                z,
                surfaceHeight
        ).getName();
    }

    private int getSurfaceHeight(int x, int z) {

        if (terrain == null) {
            return seaLevel;
        }

        return terrain.getHeight(x, z);
    }

    /*
     * SURFACE BIOME DISTRIBUTION
     */

    private Profile selectSurfaceBiome(
            int x,
            int z,
            int surfaceHeight
    ) {

        Climate climate = getClimate(x, z);

        double temperature = climate.temperature();
        double humidity = climate.humidity();
        double region = climate.region();
        double detail = climate.detail();
        double ancient = climate.ancient();

        /*
         * OCEAN DEPTH
         */

        if (surfaceHeight < seaLevel - 30) {

            if (temperature < -0.38) {
                return Profile.FROZEN_OCEAN;
            }

            if (temperature > 0.30) {
                return Profile.DEEP_LUKEWARM_OCEAN;
            }

            if (temperature > 0.05) {
                return Profile.DEEP_OCEAN;
            }

            return Profile.DEEP_COLD_OCEAN;
        }

        if (surfaceHeight < seaLevel - 12) {

            if (temperature < -0.35) {
                return Profile.FROZEN_OCEAN;
            }

            if (temperature > 0.35) {
                return Profile.DEEP_LUKEWARM_OCEAN;
            }

            return Profile.DEEP_OCEAN;
        }

        /*
         * SHALLOW OCEAN
         */

        if (surfaceHeight < seaLevel) {

            if (temperature < -0.35) {
                return Profile.FROZEN_OCEAN;
            }

            if (temperature > 0.38 && humidity < 0.0) {
                return Profile.WARM_OCEAN;
            }

            if (temperature > 0.15) {
                return Profile.LUKEWARM_OCEAN;
            }

            if (temperature < -0.12) {
                return Profile.COLD_OCEAN;
            }

            return Profile.TEMPERATE_OCEAN;
        }

        /*
         * COASTS
         */

        if (surfaceHeight <= seaLevel + 2) {

            if (detail > 0.35 && region < 0.0) {
                return Profile.ROCKY_COAST;
            }

            return Profile.COASTAL_BEACH;
        }

        /*
         * ELEVATION TEMPERATURE
         */

        double elevationTemperature =
                temperature
                - Math.max(0, surfaceHeight - 90) * 0.0065;

        /*
         * EXTREME MOUNTAINS
         */

        if (surfaceHeight >= 132) {

            if (elevationTemperature < -0.14) {
                return Profile.FROZEN_PEAKS;
            }

            if (detail > 0.15) {
                return Profile.STONY_MOUNTAINS;
            }

            return Profile.JAGGED_MOUNTAINS;
        }

        /*
         * HIGH MOUNTAINS
         */

        if (surfaceHeight >= 112) {

            if (elevationTemperature < -0.20) {
                return Profile.SNOWY_MOUNTAINS;
            }

            if (humidity > 0.18) {
                return Profile.ALPINE_GROVE;
            }

            if (region > 0.25) {
                return Profile.GOLDEN_MEADOW;
            }

            return Profile.WINDSWEPT_HIGHLANDS;
        }

        /*
         * MOUNTAIN FOOTHILLS
         */

        if (surfaceHeight >= 96 && region > 0.25) {

            if (elevationTemperature < -0.20) {
                return Profile.ALPINE_GROVE;
            }

            if (humidity > 0.12) {
                return Profile.MOUNTAIN_MEADOW;
            }

            return Profile.GRAVEL_MOUNTAINS;
        }

        /*
         * COLD REGIONS
         */

        if (elevationTemperature < -0.40) {

            if (humidity < -0.15) {
                return Profile.ICE_SPIKES;
            }

            if (ancient > 0.20) {
                return Profile.SNOWY_TAIGA;
            }

            return Profile.SNOWY_PLAINS;
        }

        if (elevationTemperature < -0.25) {

            if (humidity > 0.20) {
                return Profile.SNOWY_TAIGA;
            }

            if (ancient > 0.25) {
                return Profile.SPRUCE_TAIGA;
            }

            return Profile.COLD_TAIGA;
        }

        /*
         * DESERT AND BADLANDS
         */

        if (elevationTemperature > 0.25 && humidity < -0.18) {

            if (detail > 0.25) {
                return Profile.ERODED_BADLANDS;
            }

            if (region > 0.15) {
                return Profile.WOODED_BADLANDS;
            }

            if (ancient > 0.0) {
                return Profile.RED_DESERT;
            }

            return Profile.DESERT;
        }

        /*
         * SAVANNA
         */

        if (elevationTemperature > 0.15 && humidity < 0.10) {

            if (detail > 0.25) {
                return Profile.WINDSWEPT_SAVANNA;
            }

            return Profile.SAVANNA;
        }

        /*
         * TROPICAL BIOMES
         */

        if (elevationTemperature > 0.08 && humidity > 0.32) {

            if (detail > 0.35) {
                return Profile.BAMBOO_JUNGLE;
            }

            if (region < -0.20) {
                return Profile.SPARSE_JUNGLE;
            }

            if (ancient > 0.25) {
                return Profile.TROPICAL_FOREST;
            }

            return Profile.JUNGLE;
        }

        /*
         * WETLANDS
         */

        if (humidity > 0.43 && elevationTemperature > -0.10) {

            if (region > 0.15) {
                return Profile.MANGROVE_WETLAND;
            }

            return Profile.SWAMP;
        }

        /*
         * MUSHROOM REGIONS
         */

        if (region < -0.70 && humidity > -0.05) {
            return Profile.MUSHROOM_FOREST;
        }

        /*
         * CHERRY REGIONS
         */

        if (region > 0.48
                && elevationTemperature > -0.12
                && humidity > -0.10) {

            if (detail > 0.20) {
                return Profile.SAKURA_VALLEY;
            }

            return Profile.CHERRY_HIGHLANDS;
        }

        /*
         * ANCIENT FORESTS
         */

        if (ancient > 0.35 && humidity > -0.05) {

            if (temperature < -0.12) {
                return Profile.SPRUCE_TAIGA;
            }

            if (detail > 0.30) {
                return Profile.ANCIENT_BIRCH_FOREST;
            }

            return Profile.PINE_TAIGA;
        }

        /*
         * TEMPERATE FORESTS
         */

        if (humidity > 0.20) {

            if (region > 0.40) {
                return Profile.DENSE_DARK_FOREST;
            }

            if (detail > 0.35) {
                return Profile.BIRCH_FOREST;
            }

            return Profile.OAK_FOREST;
        }

        if (region > 0.32 && humidity > -0.15) {
            return Profile.WINDSWEPT_FOREST;
        }

        if (humidity > -0.08) {

            if (detail > 0.30) {
                return Profile.FLOWER_MEADOW;
            }

            return Profile.BIRCH_FOREST;
        }

        /*
         * OPEN PLAINS
         */

        if (detail > 0.42) {
            return Profile.SUNFLOWER_FIELDS;
        }

        return Profile.TEMPERATE_PLAINS;
    }

    /*
     * UNDERGROUND BIOME DISTRIBUTION
     */

    private Biome selectCaveBiome(
            int x,
            int y,
            int z,
            int surfaceHeight
    ) {

        return selectCaveProfile(
                x,
                y,
                z,
                surfaceHeight
        ).getBiome();
    }

    private Profile selectCaveProfile(
            int x,
            int y,
            int z,
            int surfaceHeight
    ) {

        int depth = surfaceHeight - y;

        double humidity = fbm(
                x * 0.0012,
                z * 0.0012,
                seed + 8100
        );

        double caveRegion = fbm(
                x * 0.0025,
                z * 0.0025,
                seed + 8200
        );

        double caveDetail = fbm(
                x * 0.008,
                z * 0.008,
                seed + 8300
        );

        double verticalFactor = clamp(
                (depth - 15.0) / 100.0,
                0.0,
                1.0
        );

        /*
         * DEEP DARK
         */

        if (y <= -20 || (depth > 85 && caveRegion < -0.25)) {
            return Profile.DEEP_DARK_CAVE;
        }

        if (depth > 55
                && caveDetail < -0.48
                && caveRegion < 0.0) {

            return Profile.DEEP_DARK_CAVE;
        }

        /*
         * LUSH CAVES
         */

        double lushFactor =
                humidity * 0.75
                + caveRegion * 0.25;

        if (lushFactor > 0.12
                && caveDetail > -0.40
                && verticalFactor < 0.95) {

            return Profile.LUSH_CAVE;
        }

        /*
         * DRIPSTONE CAVES
         */

        if (caveRegion > -0.20 || caveDetail > 0.15) {
            return Profile.DRIPSTONE_CAVE;
        }

        /*
         * DEFAULT CAVE
         */

        return Profile.DRIPSTONE_CAVE;
    }

    /*
     * CLIMATE
     */

    private Climate getClimate(int x, int z) {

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

        return new Climate(
                temperature,
                humidity,
                region,
                detail,
                ancient
        );
    }

    private record Climate(
            double temperature,
            double humidity,
            double region,
            double detail,
            double ancient
    ) {}

    /*
     * NOISE
     */

    private double fbm(
            double x,
            double z,
            long offset
    ) {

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

    private double noise(
            double x,
            double z,
            long offset
    ) {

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

    private double value(
            int x,
            int z,
            long offset
    ) {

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

        return t * t * t
                * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private double lerp(
            double a,
            double b,
            double t
    ) {

        return a + (b - a) * t;
    }

    private double clamp(
            double value,
            double min,
            double max
    ) {

        return Math.max(
                min,
                Math.min(max, value)
        );
    }

    private int floor(double value) {

        int integer = (int) value;

        return value < integer
                ? integer - 1
                : integer;
    }
}
