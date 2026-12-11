package com.maliview.lod;

import java.util.Comparator;
import java.util.List;

public final class LodPriorityManager {
    private LodPriorityManager() {}

    public static List<LodTile> sort(List<LodTile> tiles) {
        if (tiles == null) {
            throw new IllegalArgumentException("Tile list cannot be null");
        }

        return tiles.stream()
                .sorted(Comparator
                        .comparingInt((LodTile tile) ->
                                priority(tile.level()))
                        .thenComparingInt(LodTile::x)
                        .thenComparingInt(LodTile::z))
                .toList();
    }

    private static int priority(LodDistanceClassifier.Level level) {
        return switch (level) {
            case FULL -> 0;
            case HIGH -> 1;
            case MEDIUM -> 2;
            case LOW -> 3;
            case CULLED -> 4;
        };
    }
}
