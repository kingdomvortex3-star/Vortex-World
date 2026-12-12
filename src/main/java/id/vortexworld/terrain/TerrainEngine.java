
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

        double continental = noise(
                x * continentalScale,
                z * continentalScale,
                seed
        );

        double detail = noise(
                x * detailScale,
                z * detailScale,
                seed + 1000
        );

        double mountain = noise(
                x * mountainScale,
                z * mountainScale,
                seed + 2000
        );

        double ridge = 1.0 - Math.abs(mountain);

        ridge *= ridge;

        double terrain =
                baseHeight
                + continental * 18.0
                + detail * detailStrength
                + ridge * mountainStrength;

        return (int) Math.max(
                minHeight,
                Math.min(maxHeight, terrain)
        );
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
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private int fastFloor(double value) {
        int integer = (int) value;
        return value < integer ? integer - 1 : integer;
    }
}
