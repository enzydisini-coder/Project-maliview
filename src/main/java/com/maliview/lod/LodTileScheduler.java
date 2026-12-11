package com.maliview.lod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LodTileScheduler {
    private LodTileScheduler() {}

    public static List<LodTile> prioritize(
            List<LodTile> tiles,
            double playerX,
            double playerZ,
            int maxTiles,
            int tileSize,
            int startOffset
    ) {
        if (tiles == null || !Double.isFinite(playerX)
                || !Double.isFinite(playerZ)
                || maxTiles < 0 || tileSize <= 0) {
            throw new IllegalArgumentException("Invalid scheduler input");
        }

        if (tiles.isEmpty() || maxTiles == 0) {
            return List.of();
        }

        List<LodTile> sorted = new ArrayList<>(tiles);

        sorted.sort(Comparator.comparingDouble(tile -> {
            double centerX = (tile.x() + 0.5) * tileSize;
            double centerZ = (tile.z() + 0.5) * tileSize;
            return Math.hypot(centerX - playerX, centerZ - playerZ);
        }));

        int count = Math.min(maxTiles, sorted.size());
        int start = Math.floorMod(startOffset, sorted.size());

        List<LodTile> result = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            result.add(sorted.get((start + i) % sorted.size()));
        }

        return List.copyOf(result);
    }
}
