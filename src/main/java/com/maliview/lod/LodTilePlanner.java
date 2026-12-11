package com.maliview.lod;

import java.util.ArrayList;
import java.util.List;

public final class LodTilePlanner {
    private LodTilePlanner() {}

    public static List<LodTile> plan(
            double playerX, double playerZ, int tileSize,
            int radiusTiles, LodSettings settings
    ) {
        return planBatch(playerX, playerZ, tileSize, radiusTiles,
                settings, 0, 128);
    }

    public static List<LodTile> planBatch(
            double playerX, double playerZ, int tileSize,
            int radiusTiles, LodSettings settings,
            int startIndex, int maxTiles
    ) {
        if (!Double.isFinite(playerX) || !Double.isFinite(playerZ)
                || tileSize <= 0 || radiusTiles < 0 || radiusTiles > 256
                || settings == null || startIndex < 0 || maxTiles < 0) {
            throw new IllegalArgumentException("Invalid LOD planner input");
        }

        if (maxTiles == 0) return List.of();

        int diameter = radiusTiles * 2 + 1;
        long total = (long) diameter * diameter;
        if (startIndex >= total) return List.of();

        int centerX = (int) Math.floor(playerX / tileSize);
        int centerZ = (int) Math.floor(playerZ / tileSize);

        List<LodTile> tiles = new ArrayList<>(maxTiles);
        long end = Math.min(total, (long) startIndex + maxTiles);

        for (long index = startIndex; index < end; index++) {
            int[] offset = spiralOffset(index);
            int dx = offset[0];
            int dz = offset[1];

            if (Math.abs(dx) > radiusTiles || Math.abs(dz) > radiusTiles) {
                continue;
            }

            double worldX = (centerX + dx + 0.5) * tileSize;
            double worldZ = (centerZ + dz + 0.5) * tileSize;
            double distance = Math.hypot(
                    worldX - playerX, worldZ - playerZ);

            if (distance > settings.lowDistance()) continue;

            LodDistanceClassifier.Level level =
                    LodDistanceClassifier.classify(distance, settings);

            if (level != LodDistanceClassifier.Level.CULLED) {
                tiles.add(new LodTile(centerX + dx, centerZ + dz, level));
            }
        }

        return List.copyOf(tiles);
    }

    private static int[] spiralOffset(long index) {
        if (index == 0) return new int[]{0, 0};

        int ring = (int) Math.ceil(
                (Math.sqrt(index + 1.0) - 1.0) / 2.0);

        long first = (2L * ring - 1L) * (2L * ring - 1L);
        long k = index - first;

        int x;
        int z;

        if (k < ring) {
            x = ring;
            z = -ring + 1 + (int) k;
        } else if (k < 3L * ring) {
            x = ring - 1 - (int) (k - ring);
            z = ring;
        } else if (k < 5L * ring) {
            x = -ring;
            z = ring - 1 - (int) (k - 3L * ring);
        } else if (k < 7L * ring) {
            x = -ring + 1 + (int) (k - 5L * ring);
            z = -ring;
        } else {
            x = ring;
            z = -ring + 1 + (int) (k - 7L * ring);
        }

        return new int[]{x, z};
    }
}
