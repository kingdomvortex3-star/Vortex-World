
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
                x * 0.0012,
                z * 0.0012,
                seed + 100
        ) * 45.0;

        double warpZ = fbm(
                x * 0.0012,
                z * 0.0012,
                seed + 200
        ) * 45.0;

        double wx = x + warpX;
        double wz = z + warpZ;

        double continental = fbm(
                wx * continentalScale,
                wz * continentalScale,
                seed + 300
        );

        double detail = fbm(
                wx * detailScale,
                wz * detailScale,
                seed + 400
        );

        double hills = fbm(
                wx * 0.009,
                wz * 0.009,
                seed + 500
        );

        double mountainRegion = fbm(
                wx * 0.002,
                wz * 0.002,
                seed + 600
        );

        double mountainMask = smoothStep(
                -0.05,
                0.55,
                mountainRegion
        );

        double mountainNoise = fbm(
                wx * mountainScale,
                wz * mountainScale,
                seed + 700
        );

        double ridge = Math.pow(
                1.0 - Math.abs(mountainNoise),
                1.7
        );

        double secondaryRidge = Math.pow(
                1.0 - Math.abs(
                        fbm(
                                wx * mountainScale * 2.1,
                                wz * mountainScale * 2.1,
                                seed + 710
                        )
                ),
                2.0
        );

        double mountains =
                (ridge * 0.75 + secondaryRidge * 0.25)
                * mountainMask
                * mountainStrength;

        double foothills = hills * mountainMask * 12.0;

        double valleyNoise = fbm(
                wx * 0.0028,
                wz * 0.0028,
                seed + 800
        );

        double valleyMask = smoothStep(
                -0.25,
                0.45,
                valleyNoise
        );

        double valleys = (1.0 - valleyMask) * 10.0;

        double river = getRiverFactor(x, z);
        double riverCarve = river * riverDepth;

        double canyonNoise = fbm(
                wx * 0.0011,
                wz * 0.0011,
                seed + 1000
        );

        double canyonMask = 1.0 - smoothStep(
                0.008,
                0.035,
                Math.abs(canyonNoise)
        );

        double canyonDepth = canyonMask * 18.0;

        double erosion = fbm(
                wx * 0.018,
                wz * 0.018,
                seed + 1100
        );

        double terrain =
                baseHeight
                + continental * 22.0
                + hills * 8.0
                + detail * detailStrength
                + mountains
                + foothills
                - valleys
                - riverCarve
                - canyonDepth;

        terrain += erosion * 2.0;

        terrain += fbm(
                wx * 0.04,
                wz * 0.04,
                seed + 1200
        ) * 1.5;

        terrain = Math.max(minHeight, terrain);
        terrain = Math.min(maxHeight, terrain);

        return (int) Math.round(terrain);
    }

    public double getRiverFactor(int x, int z) {

        double warpX = fbm(
                x * 0.0012,
                z * 0.0012,
                seed + 100
        ) * 45.0;

        double warpZ = fbm(
                x * 0.0012,
                z * 0.0012,
                seed + 200
        ) * 45.0;

        double wx = x + warpX;
        double wz = z + warpZ;

        double riverNoise = fbm(
                wx * 0.0015,
                wz * 0.0015,
                seed + 900
        );

        double inner = Math.max(
                0.0005,
                riverWidth * 0.00025
        );

        double outer = Math.max(
                inner + 0.001,
                riverWidth * 0.0015
        );

        return 1.0 - smoothStep(
                inner,
                outer,
                Math.abs(riverNoise)
        );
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
