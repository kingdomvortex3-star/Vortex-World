
package id.vortexworld.terrain;

public final class TerrainEngine {

    private final long seed;

    private final double continentalScale;
    private final double detailScale;
    private final double mountainScale;

    private final double mountainStrength;
    private final double detailStrength;

    private final double baseHeight;
    private final double minHeight;
    private final double maxHeight;

    private final int riverWidth;
    private final int riverDepth;

    public TerrainEngine(
            long seed,
            double continentalScale,
            double detailScale,
            double mountainScale,
            double mountainStrength,
            double detailStrength,
            double baseHeight,
            double minHeight,
            double maxHeight,
            int riverWidth,
            int riverDepth
    ) {
        this.seed = seed;

        this.continentalScale = Math.max(0.0001, continentalScale);
        this.detailScale = Math.max(0.001, detailScale);
        this.mountainScale = Math.max(0.0005, mountainScale);

        this.mountainStrength = Math.max(0.0, mountainStrength);
        this.detailStrength = Math.max(0.0, detailStrength);

        this.baseHeight = baseHeight;
        this.minHeight = minHeight;
        this.maxHeight = Math.max(minHeight + 1.0, maxHeight);

        this.riverWidth = Math.max(1, riverWidth);
        this.riverDepth = Math.max(1, riverDepth);
    }

    public int getHeight(int x, int z) {

        double warpX = fbm(
                x * 0.00075,
                z * 0.00075,
                seed + 100
        ) * 90.0;

        double warpZ = fbm(
                x * 0.00075,
                z * 0.00075,
                seed + 200
        ) * 90.0;

        double wx = x + warpX;
        double wz = z + warpZ;

        /*
         * CONTINENTAL GENERATION
         */

        double continental = fbm(
                wx * continentalScale * 0.48,
                wz * continentalScale * 0.48,
                seed + 300
        );

        double landMass = fbm(
                wx * 0.00115,
                wz * 0.00115,
                seed + 310
        );

        double landDetail = fbm(
                wx * 0.0021,
                wz * 0.0021,
                seed + 320
        );

        double continentalShape =
                continental * 0.60
                + landMass * 0.30
                + landDetail * 0.10;

        double landMask = smoothStep(
                -0.30,
                0.28,
                continentalShape
        );

        /*
         * OCEAN FLOOR
         */

        double oceanNoise = fbm(
                wx * 0.0032,
                wz * 0.0032,
                seed + 400
        );

        double oceanDepthNoise = fbm(
                wx * 0.009,
                wz * 0.009,
                seed + 410
        );

        double oceanHeight =
                baseHeight - 35.0
                + continental * 5.0
                + oceanNoise * 5.0
                + oceanDepthNoise * 2.0;

        double trenchNoise = fbm(
                wx * 0.0018,
                wz * 0.0018,
                seed + 420
        );

        double trenchMask = 1.0 - smoothStep(
                0.015,
                0.065,
                Math.abs(trenchNoise)
        );

        oceanHeight -= trenchMask * 10.0;

        /*
         * PLAINS AND HILLS
         */

        double hills = fbm(
                wx * 0.0038,
                wz * 0.0038,
                seed + 500
        );

        double rolling = fbm(
                wx * 0.008,
                wz * 0.008,
                seed + 510
        );

        double smallRolling = fbm(
                wx * 0.017,
                wz * 0.017,
                seed + 520
        );

        double plainsHeight =
                hills * 10.0
                + rolling * 5.0
                + smallRolling * 2.0;

        /*
         * MOUNTAIN REGIONS
         */

        double mountainRegion = fbm(
                wx * 0.00135,
                wz * 0.00135,
                seed + 600
        );

        double mountainMask = smoothStep(
                -0.20,
                0.48,
                mountainRegion
        );

        double mountainNoise = fbm(
                wx * mountainScale,
                wz * mountainScale,
                seed + 610
        );

        double ridge = 1.0 - Math.abs(mountainNoise);

        ridge = Math.pow(
                Math.max(0.0, ridge),
                1.75
        );

        double sharpNoise = fbm(
                wx * mountainScale * 2.1,
                wz * mountainScale * 2.1,
                seed + 620
        );

        double sharpRidge = 1.0 - Math.abs(sharpNoise);

        sharpRidge = Math.pow(
                Math.max(0.0, sharpRidge),
                2.6
        );

        double mountainDetail = fbm(
                wx * mountainScale * 4.0,
                wz * mountainScale * 4.0,
                seed + 630
        );

        double mountainShape =
                ridge * 0.55
                + sharpRidge * 0.30
                + Math.max(0.0, mountainDetail) * 0.15;

        double mountainHeight =
                mountainShape
                * (mountainStrength * 1.8 + 20.0)
                * mountainMask;

        /*
         * FOOTHILLS
         */

        double foothillNoise = fbm(
                wx * 0.003,
                wz * 0.003,
                seed + 640
        );

        double foothillMask = smoothStep(
                -0.65,
                0.20,
                mountainRegion
        ) * (1.0 - mountainMask * 0.45);

        double foothills =
                foothillMask
                * foothillNoise
                * 13.0;

        /*
         * MOUNTAIN VALLEYS
         */

        double valleyNoise = fbm(
                wx * 0.0022,
                wz * 0.0022,
                seed + 700
        );

        double valleyMask = 1.0 - smoothStep(
                -0.08,
                0.20,
                Math.abs(valleyNoise)
        );

        double mountainValley =
                valleyMask
                * mountainMask
                * 13.0;

        /*
         * PLATEAUS
         */

        double plateauNoise = fbm(
                wx * 0.0017,
                wz * 0.0017,
                seed + 800
        );

        double plateauMask = smoothStep(
                0.22,
                0.62,
                plateauNoise
        );

        double plateauHeight =
                plateauMask
                * landMask
                * 8.0;

        /*
         * EROSION AND TERRAIN DETAIL
         */

        double erosionNoise = fbm(
                wx * 0.011,
                wz * 0.011,
                seed + 900
        );

        double erosion =
                erosionNoise
                * (2.5 + mountainMask * 4.0);

        double detail = fbm(
                wx * detailScale,
                wz * detailScale,
                seed + 1000
        );

        double microDetail = fbm(
                wx * 0.048,
                wz * 0.048,
                seed + 1100
        );

        /*
         * CLIFFS
         */

        double cliffNoise = fbm(
                wx * 0.006,
                wz * 0.006,
                seed + 1200
        );

        double cliffMask = smoothStep(
                0.48,
                0.78,
                Math.abs(cliffNoise)
        );

        double cliffs =
                cliffMask
                * mountainMask
                * 7.0;

        /*
         * CANYONS
         */

        double canyonNoise = fbm(
                wx * 0.00105,
                wz * 0.00105,
                seed + 1300
        );

        double canyonMask = 1.0 - smoothStep(
                0.008,
                0.025,
                Math.abs(canyonNoise)
        );

        double canyonDepth =
                canyonMask
                * landMask
                * 10.0;

        /*
         * LAND HEIGHT
         */

        double landHeight =
                baseHeight
                + continental * 15.0
                + plainsHeight
                + detail * detailStrength
                + microDetail * 1.2
                + foothills
                + mountainHeight
                + plateauHeight
                + erosion
                + cliffs
                - mountainValley
                - canyonDepth;

        /*
         * RIVER BASIN AND CHANNEL
         */

        double riverValley = getRiverValleyFactor(x, z);
        double riverChannel = getRiverFactor(x, z);

        double riverBasinCarve =
                riverValley
                * (3.0 + riverDepth * 0.55);

        double riverChannelCarve =
                riverChannel
                * (2.0 + riverDepth * 0.90);

        landHeight -= riverBasinCarve + riverChannelCarve;

        /*
         * COASTAL TRANSITION
         */

        double coastalMask = smoothStep(
                0.0,
                0.85,
                landMask
        );

        double coastalNoise = fbm(
                wx * 0.006,
                wz * 0.006,
                seed + 1400
        );

        double coastalHeight =
                baseHeight - 2.0
                + coastalNoise * 3.0;

        landHeight = lerp(
                coastalHeight,
                landHeight,
                coastalMask
        );

        /*
         * FINAL CONTINENTAL BLENDING
         */

        double result = lerp(
                oceanHeight,
                landHeight,
                landMask
        );

        /*
         * FINAL DETAIL
         */

        double surfaceDetail = fbm(
                wx * 0.035,
                wz * 0.035,
                seed + 1500
        );

        result += surfaceDetail * 0.8;

        result = clamp(
                result,
                minHeight,
                maxHeight
        );

        return (int) Math.round(result);
    }

    /*
     * Returns 0.0 - 1.0.
     * Higher value means the location is closer to a river.
     */

    public double getRiverFactor(int x, int z) {

        double distance = getRiverDistance(x, z);

        double inner = Math.max(
                0.00045,
                riverWidth * 0.00020
        );

        double outer = Math.max(
                inner + 0.001,
                riverWidth * 0.00095
        );

        return 1.0 - smoothStep(
                inner,
                outer,
                distance
        );
    }

    /*
     * Broad valley around the river channel.
     */

    public double getRiverValleyFactor(int x, int z) {

        double distance = getRiverDistance(x, z);

        double channelOuter = Math.max(
                0.0014,
                riverWidth * 0.00095
        );

        double valleyOuter = channelOuter
                + Math.max(
                        0.004,
                        riverWidth * 0.0028
                );

        return 1.0 - smoothStep(
                channelOuter,
                valleyOuter,
                distance
        );
    }

    /*
     * Regional river elevation.
     * This is intentionally slow-changing.
     */

    public int getRiverWaterLevel(int x, int z) {

        double regionalLevel = fbm(
                x * 0.00025,
                z * 0.00025,
                seed + 1900
        );

        return (int) Math.round(
                baseHeight - 4.0
                + regionalLevel * 1.5
        );
    }

    /*
     * Land mask for biome and environment systems.
     */

    public double getLandFactor(int x, int z) {

        double warpX = fbm(
                x * 0.00075,
                z * 0.00075,
                seed + 100
        ) * 90.0;

        double warpZ = fbm(
                x * 0.00075,
                z * 0.00075,
                seed + 200
        ) * 90.0;

        double wx = x + warpX;
        double wz = z + warpZ;

        double continental = fbm(
                wx * continentalScale * 0.48,
                wz * continentalScale * 0.48,
                seed + 300
        );

        double landMass = fbm(
                wx * 0.00115,
                wz * 0.00115,
                seed + 310
        );

        double landDetail = fbm(
                wx * 0.0021,
                wz * 0.0021,
                seed + 320
        );

        double shape =
                continental * 0.60
                + landMass * 0.30
                + landDetail * 0.10;

        return smoothStep(
                -0.30,
                0.28,
                shape
        );
    }

    /*
     * Coast proximity.
     */

    public double getCoastFactor(int x, int z) {

        double land = getLandFactor(x, z);

        return 1.0 - smoothStep(
                0.45,
                0.90,
                land
        );
    }

    /*
     * Mountain intensity.
     */

    public double getMountainFactor(int x, int z) {

        double warpX = fbm(
                x * 0.00075,
                z * 0.00075,
                seed + 100
        ) * 90.0;

        double warpZ = fbm(
                x * 0.00075,
                z * 0.00075,
                seed + 200
        ) * 90.0;

        double region = fbm(
                (x + warpX) * 0.00135,
                (z + warpZ) * 0.00135,
                seed + 600
        );

        return smoothStep(
                -0.20,
                0.48,
                region
        );
    }

    /*
     * Ocean depth relative to sea level.
     */

    public int getOceanDepth(int x, int z, int seaLevel) {

        int surface = getHeight(x, z);

        return Math.max(
                0,
                seaLevel - surface
        );
    }

    /*
     * Warped river network.
     */

    private double getRiverDistance(int x, int z) {

        double broadWarpX = fbm(
                x * 0.00055,
                z * 0.00055,
                seed + 1600
        ) * 115.0;

        double broadWarpZ = fbm(
                x * 0.00055,
                z * 0.00055,
                seed + 1700
        ) * 115.0;

        double detailWarpX = fbm(
                x * 0.002,
                z * 0.002,
                seed + 1800
        ) * 28.0;

        double detailWarpZ = fbm(
                x * 0.002,
                z * 0.002,
                seed + 1850
        ) * 28.0;

        double wx = x + broadWarpX + detailWarpX;
        double wz = z + broadWarpZ + detailWarpZ;

        double mainRiver = fbm(
                wx * 0.00105,
                wz * 0.00105,
                seed + 1400
        );

        double secondaryRiver = fbm(
                wx * 0.00185,
                wz * 0.00185,
                seed + 1450
        );

        double tertiaryRiver = fbm(
                wx * 0.003,
                wz * 0.003,
                seed + 1460
        );

        double network =
                mainRiver * 0.72
                + secondaryRiver * 0.20
                + tertiaryRiver * 0.08;

        return Math.abs(network);
    }

    private double fbm(
            double x,
            double z,
            long offset
    ) {
        double total = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double maxAmplitude = 0.0;

        for (int octave = 0; octave < 5; octave++) {

            total += noise(
                    x * frequency,
                    z * frequency,
                    offset + octave * 1000L
            ) * amplitude;

            maxAmplitude += amplitude;

            amplitude *= 0.5;
            frequency *= 2.0;
        }

        return total / maxAmplitude;
    }

    private double noise(
            double x,
            double z,
            long offset
    ) {
        int x0 = fastFloor(x);
        int z0 = fastFloor(z);

        int x1 = x0 + 1;
        int z1 = z0 + 1;

        double fx = fade(x - x0);
        double fz = fade(z - z0);

        double a = value(x0, z0, offset);
        double b = value(x1, z0, offset);
        double c = value(x0, z1, offset);
        double d = value(x1, z1, offset);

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

    private double smoothStep(
            double edge0,
            double edge1,
            double value
    ) {
        double t = clamp(
                (value - edge0) / (edge1 - edge0),
                0.0,
                1.0
        );

        return t * t * (3.0 - 2.0 * t);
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

    private int fastFloor(double value) {
        int integer = (int) value;

        return value < integer
                ? integer - 1
                : integer;
    }
}
