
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

    public TerrainEngine(
            long seed,
            double continentalScale,
            double detailScale,
            double mountainScale,
            double mountainStrength,
            double detailStrength,
            double baseHeight,
            double minHeight,
            double maxHeight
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
    }

    public int getHeight(int x, int z) {

        // Domain warping untuk membuat daratan lebih natural.
        double warpX = fbm(
                x * 0.0015,
                z * 0.0015,
                seed + 100
        ) * 35.0;

        double warpZ = fbm(
                x * 0.0015,
                z * 0.0015,
                seed + 200
        ) * 35.0;

        double wx = x + warpX;
        double wz = z + warpZ;

        // Continental terrain.
        double continental = fbm(
                wx * continentalScale,
                wz * continentalScale,
                seed + 300
        );

        // Detail permukaan.
        double detail = fbm(
                wx * detailScale,
                wz * detailScale,
                seed + 400
        );

        // Bukit skala menengah.
        double hills = fbm(
                wx * 0.012,
                wz * 0.012,
                seed + 500
        );

        // Area pembentukan pegunungan.
        double mountainRegion = fbm(
                wx * 0.0025,
                wz * 0.0025,
                seed + 600
        );

        double mountainMask = smoothStep(
                0.05,
                0.65,
                mountainRegion
        );

        // Bentuk punggung gunung.
        double mountainNoise = fbm(
                wx * mountainScale,
                wz * mountainScale,
                seed + 700
        );

        double ridge = 1.0 - Math.abs(mountainNoise);

        ridge = ridge * ridge;

        // Variasi ketinggian gunung.
        double mountains =
                ridge * mountainMask * mountainStrength;

        // Pembentukan lembah.
        double valleyNoise = fbm(
                wx * 0.0035,
                wz * 0.0035,
                seed + 800
        );

        double valleyMask = smoothStep(
                0.15,
                0.75,
                valleyNoise
        );

        double valleys = (1.0 - valleyMask) * 8.0;

        // Canyon dengan jalur yang berkelok.
        double canyonNoise = fbm(
                wx * 0.0018,
                wz * 0.0018,
                seed + 900
        );

        double canyonLine = Math.abs(canyonNoise);

        double canyonMask = 1.0 - smoothStep(
                0.015,
                0.055,
                canyonLine
        );

        double canyonDepth = canyonMask * 13.0;

        // Gabungan semua komponen terrain.
        double terrain =
                baseHeight
                + continental * 20.0
                + hills * 9.0
                + detail * detailStrength
                + mountains
                - valleys
                - canyonDepth;

        // Detail lereng tambahan.
        terrain += fbm(
                wx * 0.035,
                wz * 0.035,
                seed + 1000
        ) * 1.5;

        terrain = Math.max(minHeight, terrain);
        terrain = Math.min(maxHeight, terrain);

        return (int) Math.round(terrain);
    }

    private double fbm(double x, double z, long offset) {

        double total = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double maxAmplitude = 0.0;

        for (int octave = 0; octave < 4; octave++) {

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

    private double noise(double x, double z, long offset) {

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

        double top = lerp(a, b, fx);
        double bottom = lerp(c, d, fx);

        return lerp(top, bottom, fz);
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

    private double smoothStep(double edge0, double edge1, double value) {

        double t = Math.max(
                0.0,
                Math.min(1.0, (value - edge0) / (edge1 - edge0))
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
