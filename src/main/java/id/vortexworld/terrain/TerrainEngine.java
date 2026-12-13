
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
        this.continentalScale = continentalScale;
        this.detailScale = detailScale;
        this.mountainScale = mountainScale;
        this.mountainStrength = mountainStrength;
        this.detailStrength = detailStrength;
        this.baseHeight = baseHeight;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.riverWidth = Math.max(1, riverWidth);
        this.riverDepth = Math.max(1, riverDepth);
    }

    public int getHeight(int x, int z) {

        double warpX = fbm(
                x * 0.0011,
                z * 0.0011,
                seed + 100
        ) * 55.0;

        double warpZ = fbm(
                x * 0.0011,
                z * 0.0011,
                seed + 200
        ) * 55.0;

        double wx = x + warpX;
        double wz = z + warpZ;

        double continental = fbm(
                wx * continentalScale * 0.55,
                wz * continentalScale * 0.55,
                seed + 300
        );

        double landNoise = fbm(
                wx * 0.0018,
                wz * 0.0018,
                seed + 310
        );

        double landMask = smoothStep(
                -0.48,
                0.30,
                continental * 0.65 + landNoise * 0.35
        );

        double hills = fbm(
                wx * 0.0045,
                wz * 0.0045,
                seed + 400
        );

        double rolling = fbm(
                wx * 0.009,
                wz * 0.009,
                seed + 410
        );

        double plains = hills * 12.0
                + rolling * 4.0;

        double mountainRegion = fbm(
                wx * 0.0016,
                wz * 0.0016,
                seed + 500
        );

        double mountainMask = smoothStep(
                -0.22,
                0.48,
                mountainRegion
        );

        double mountainNoise = fbm(
                wx * mountainScale,
                wz * mountainScale,
                seed + 600
        );

        double ridge = 1.0 - Math.abs(mountainNoise);

        ridge = Math.pow(
                Math.max(0.0, ridge),
                1.65
        );

        double sharpNoise = fbm(
                wx * mountainScale * 2.2,
                wz * mountainScale * 2.2,
                seed + 610
        );

        double sharpRidge = 1.0 - Math.abs(sharpNoise);

        sharpRidge = Math.pow(
                Math.max(0.0, sharpRidge),
                2.4
        );

        double alpine = fbm(
                wx * mountainScale * 4.0,
                wz * mountainScale * 4.0,
                seed + 620
        );

        double mountainShape =
                ridge * 0.65
                + sharpRidge * 0.25
                + Math.max(0.0, alpine) * 0.10;

        double mountainHeight =
                mountainShape
                * (mountainStrength * 1.8 + 18.0)
                * mountainMask;

        double foothills =
                mountainMask
                * hills
                * 15.0;

        double valleyNoise = fbm(
                wx * 0.0024,
                wz * 0.0024,
                seed + 700
        );

        double valleyMask = smoothStep(
                -0.35,
                0.38,
                valleyNoise
        );

        double valleyDepth =
                (1.0 - valleyMask)
                * mountainMask
                * 13.0;

        double plateauNoise = fbm(
                wx * 0.0019,
                wz * 0.0019,
                seed + 800
        );

        double plateauMask = smoothStep(
                0.12,
                0.58,
                plateauNoise
        );

        double plateauHeight =
                plateauMask
                * landMask
                * 9.0;

        double erosionNoise = fbm(
                wx * 0.012,
                wz * 0.012,
                seed + 900
        );

        double erosion = erosionNoise
                * (3.0 + mountainMask * 5.0);

        double detail = fbm(
                wx * detailScale,
                wz * detailScale,
                seed + 1000
        );

        double microDetail = fbm(
                wx * 0.045,
                wz * 0.045,
                seed + 1100
        );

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

        double canyonNoise = fbm(
                wx * 0.0013,
                wz * 0.0013,
                seed + 1300
        );

        double canyonMask = 1.0 - smoothStep(
                0.006,
                0.026,
                Math.abs(canyonNoise)
        );

        double canyonDepth =
                canyonMask
                * landMask
                * 15.0;

        double landHeight =
                baseHeight
                + continental * 23.0
                + plains
                + detail * detailStrength
                + microDetail * 1.5
                + foothills
                + mountainHeight
                + plateauHeight
                + erosion
                + cliffs
                - valleyDepth
                - canyonDepth;

        double riverValley = getRiverValleyFactor(x, z);
        double riverChannel = getRiverFactor(x, z);

        double valleyCarve =
                riverValley
                * (2.0 + riverDepth * 0.45);

        double channelCarve =
                riverChannel
                * (1.5 + riverDepth * 0.85);

        landHeight -= valleyCarve + channelCarve;

        double oceanHeight =
                baseHeight - 27.0
                + continental * 9.0
                + rolling * 3.0;

        double result = lerp(
                oceanHeight,
                landHeight,
                landMask
        );

        result = Math.max(minHeight, result);
        result = Math.min(maxHeight, result);

        return (int) Math.round(result);
    }

    public double getRiverFactor(int x, int z) {

        double distance = getRiverDistance(x, z);

        double inner = Math.max(
                0.0004,
                riverWidth * 0.00022
        );

        double outer = Math.max(
                inner + 0.001,
                riverWidth * 0.0012
        );

        return 1.0 - smoothStep(
                inner,
                outer,
                distance
        );
    }

    public double getRiverValleyFactor(int x, int z) {

        double distance = getRiverDistance(x, z);

        double channelOuter = Math.max(
                0.0014,
                riverWidth * 0.0012
        );

        double valleyOuter = channelOuter
                + Math.max(0.0035, riverWidth * 0.0025);

        return 1.0 - smoothStep(
                channelOuter,
                valleyOuter,
                distance
        );
    }

    /*
     * Stable river water elevation.
     * Small changes happen over large distances,
     * not from block to block.
     */
    public int getRiverWaterLevel(int x, int z) {

        double regionalLevel = fbm(
                x * 0.00035,
                z * 0.00035,
                seed + 1900
        );

        return (int) Math.round(
                baseHeight - 4.0 + regionalLevel * 2.0
        );
    }

    private double getRiverDistance(int x, int z) {

        double broadWarpX = fbm(
                x * 0.00065,
                z * 0.00065,
                seed + 1500
        ) * 100.0;

        double broadWarpZ = fbm(
                x * 0.00065,
                z * 0.00065,
                seed + 1600
        ) * 100.0;

        double detailWarpX = fbm(
                x * 0.0022,
                z * 0.0022,
                seed + 1700
        ) * 22.0;

        double detailWarpZ = fbm(
                x * 0.0022,
                z * 0.0022,
                seed + 1800
        ) * 22.0;

        double wx = x + broadWarpX + detailWarpX;
        double wz = z + broadWarpZ + detailWarpZ;

        double mainRiver = fbm(
                wx * 0.0011,
                wz * 0.0011,
                seed + 1400
        );

        double secondaryShape = fbm(
                wx * 0.0020,
                wz * 0.0020,
                seed + 1450
        );

        double riverShape =
                mainRiver * 0.82
                + secondaryShape * 0.18;

        return Math.abs(riverShape);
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
        double t = Math.max(
                0.0,
                Math.min(
                        1.0,
                        (value - edge0) / (edge1 - edge0)
                )
        );

        return t * t * (3.0 - 2.0 * t);
    }

    private int fastFloor(double value) {
        int integer = (int) value;

        return value < integer
                ? integer - 1
                : integer;
    }
}
