package com.maliview.lod;

public final class LodWorkBudget {
    private final int maxTilesPerCycle;

    public LodWorkBudget(int maxTilesPerCycle) {
        if (maxTilesPerCycle < 1 || maxTilesPerCycle > 256) {
            throw new IllegalArgumentException("Invalid tile budget");
        }
        this.maxTilesPerCycle = maxTilesPerCycle;
    }

    public static LodWorkBudget maliDefault() {
        return new LodWorkBudget(16);
    }

    public int maxTilesPerCycle() {
        return maxTilesPerCycle;
    }

    public int limit(int availableTiles) {
        if (availableTiles < 0) {
            throw new IllegalArgumentException("Invalid tile count");
        }
        return Math.min(availableTiles, maxTilesPerCycle);
    }
}
