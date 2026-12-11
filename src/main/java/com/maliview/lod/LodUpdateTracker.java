package com.maliview.lod;

public final class LodUpdateTracker {
    private double lastX;
    private double lastZ;
    private boolean initialized;

    public boolean shouldUpdate(double playerX, double playerZ, double threshold) {
        if (!Double.isFinite(playerX) || !Double.isFinite(playerZ)
                || !Double.isFinite(threshold) || threshold < 0) {
            throw new IllegalArgumentException("Invalid update parameters");
        }

        if (!initialized) {
            lastX = playerX;
            lastZ = playerZ;
            initialized = true;
            return true;
        }

        double distance = Math.hypot(playerX - lastX, playerZ - lastZ);

        if (distance >= threshold) {
            lastX = playerX;
            lastZ = playerZ;
            return true;
        }

        return false;
    }

    public void reset() {
        initialized = false;
    }
}
