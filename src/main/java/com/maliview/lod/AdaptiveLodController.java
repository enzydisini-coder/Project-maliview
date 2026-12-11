package com.maliview.lod;

public final class AdaptiveLodController {
    private static final int MIN_TILES = 1;
    private static final int MAX_TILES = 16;
    private static final int DEFAULT_TILES = 8;

    private int maxTilesPerCycle = DEFAULT_TILES;
    private int lowFpsSamples;
    private int highFpsSamples;

    public int update(double measuredFps, double targetFps) {
        if (!Double.isFinite(measuredFps)
                || !Double.isFinite(targetFps)
                || measuredFps < 0
                || targetFps <= 0) {
            throw new IllegalArgumentException("Invalid FPS values");
        }

        if (measuredFps < targetFps * 0.75) {
            lowFpsSamples++;
            highFpsSamples = 0;
        } else if (measuredFps > targetFps * 0.95) {
            highFpsSamples++;
            lowFpsSamples = 0;
        } else {
            lowFpsSamples = 0;
            highFpsSamples = 0;
        }

        if (lowFpsSamples >= 3) {
            maxTilesPerCycle = Math.max(
                    MIN_TILES, maxTilesPerCycle - 2
            );
            lowFpsSamples = 0;
        }

        if (highFpsSamples >= 5) {
            maxTilesPerCycle = Math.min(
                    MAX_TILES, maxTilesPerCycle + 1
            );
            highFpsSamples = 0;
        }

        return maxTilesPerCycle;
    }

    public int maxTilesPerCycle() {
        return maxTilesPerCycle;
    }

    public void reset() {
        maxTilesPerCycle = DEFAULT_TILES;
        lowFpsSamples = 0;
        highFpsSamples = 0;
    }
}
