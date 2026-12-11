package com.maliview.lod;

public final class LodTile {
    private final int x;
    private final int z;
    private final LodDistanceClassifier.Level level;

    public LodTile(int x, int z, LodDistanceClassifier.Level level) {
        if (level == null) {
            throw new IllegalArgumentException("LOD level cannot be null");
        }

        this.x = x;
        this.z = z;
        this.level = level;
    }

    public int x() {
        return x;
    }

    public int z() {
        return z;
    }

    public LodDistanceClassifier.Level level() {
        return level;
    }
}
