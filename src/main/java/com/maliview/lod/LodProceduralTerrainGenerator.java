package com.maliview.lod;

public final class LodProceduralTerrainGenerator {
    private static final long SEED = 0x4D414C4956494557L;
    private static final int BASE_HEIGHT = 72;

    private LodProceduralTerrainGenerator() {}

    public static LodTerrainSampler.TerrainData generate(
            LodTile tile, int tileSize, int step) {
        if (tile == null || tileSize <= 0 || step <= 0 || tileSize % step != 0) {
            throw new IllegalArgumentException("Invalid procedural terrain input");
        }

        int originX = tile.x() * tileSize;
        int originZ = tile.z() * tileSize;
        int cells = tileSize / step;
        int width = cells + 1;
        int[] heights = new int[width * width];

        for (int z = 0; z < width; z++) {
            for (int x = 0; x < width; x++) {
                int worldX = originX + x * step;
                int worldZ = originZ + z * step;

                double broad = noise(worldX, worldZ, 192.0, 0);
                double medium = noise(worldX, worldZ, 64.0, 1);
                double detail = noise(worldX, worldZ, 24.0, 2);

                double height = BASE_HEIGHT
                        + broad * 38.0
                        + medium * 13.0
                        + detail * 4.0;

                heights[z * width + x] =
                        (int) Math.max(8, Math.min(240, Math.round(height)));
            }
        }

        return new LodTerrainSampler.TerrainData(
                originX, originZ, step, width, heights);
    }

    private static double noise(int x, int z, double scale, int octave) {
        double px = x / scale;
        double pz = z / scale;

        int x0 = (int) Math.floor(px);
        int z0 = (int) Math.floor(pz);
        double fx = fade(px - x0);
        double fz = fade(pz - z0);

        double a = random(x0, z0, octave);
        double b = random(x0 + 1, z0, octave);
        double c = random(x0, z0 + 1, octave);
        double d = random(x0 + 1, z0 + 1, octave);

        return lerp(lerp(a, b, fx), lerp(c, d, fx), fz);
    }

    private static double random(int x, int z, int octave) {
        long value = SEED
                ^ ((long) x * 0x9E3779B97F4A7C15L)
                ^ ((long) z * 0xC2B2AE3D27D4EB4FL)
                ^ ((long) octave * 0x165667B19E3779F9L);

        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        value ^= value >>> 31;

        return ((value >>> 11) * 0x1.0p-52) - 1.0;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
