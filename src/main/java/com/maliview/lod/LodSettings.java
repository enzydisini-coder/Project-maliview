package com.maliview.lod;

import com.maliview.config.MaliViewConfig;

public final class LodSettings {
    private final double fullDistance;
    private final double highDistance;
    private final double mediumDistance;
    private final double lowDistance;

    public LodSettings(double fullDistance, double highDistance,
                       double mediumDistance, double lowDistance) {
        if (!Double.isFinite(fullDistance)
                || !Double.isFinite(highDistance)
                || !Double.isFinite(mediumDistance)
                || !Double.isFinite(lowDistance)
                || fullDistance < 0
                || highDistance <= fullDistance
                || mediumDistance <= highDistance
                || lowDistance <= mediumDistance) {
            throw new IllegalArgumentException("Invalid LOD distances");
        }

        this.fullDistance = fullDistance;
        this.highDistance = highDistance;
        this.mediumDistance = mediumDistance;
        this.lowDistance = lowDistance;
    }

    public static LodSettings maliDefault() {
        double max = Math.max(8, Math.min(4096, MaliViewConfig.lodDistance));
        return new LodSettings(
                max * 0.125,
                max * 0.25,
                max * 0.5,
                max
        );
    }

    public double fullDistance() { return fullDistance; }
    public double highDistance() { return highDistance; }
    public double mediumDistance() { return mediumDistance; }
    public double lowDistance() { return lowDistance; }
}
