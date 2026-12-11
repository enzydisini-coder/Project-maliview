package com.maliview.lod;

public final class LodDistanceClassifier {
    public enum Level {
        FULL, HIGH, MEDIUM, LOW, CULLED
    }

    private LodDistanceClassifier() {}

    public static Level classify(double distance) {
        return classify(distance, LodSettings.maliDefault());
    }

    public static Level classify(double distance, LodSettings settings) {
        if (!Double.isFinite(distance) || distance < 0) {
            throw new IllegalArgumentException("Invalid distance: " + distance);
        }

        if (settings == null) {
            throw new IllegalArgumentException("LOD settings cannot be null");
        }

        if (distance <= settings.fullDistance()) return Level.FULL;
        if (distance <= settings.highDistance()) return Level.HIGH;
        if (distance <= settings.mediumDistance()) return Level.MEDIUM;
        if (distance <= settings.lowDistance()) return Level.LOW;

        return Level.CULLED;
    }
}
