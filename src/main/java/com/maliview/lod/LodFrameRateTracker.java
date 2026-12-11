package com.maliview.lod;

public final class LodFrameRateTracker {
    private static final double ALPHA = 0.1;

    private double averageFrameTimeNanos;
    private boolean initialized;

    public void recordFrame(long frameTimeNanos) {
        if (frameTimeNanos <= 0) {
            throw new IllegalArgumentException("Frame time must be positive");
        }

        if (!initialized) {
            averageFrameTimeNanos = frameTimeNanos;
            initialized = true;
            return;
        }

        averageFrameTimeNanos += ALPHA
                * (frameTimeNanos - averageFrameTimeNanos);
    }

    public double framesPerSecond() {
        if (!initialized) {
            return 0.0;
        }

        return 1_000_000_000.0 / averageFrameTimeNanos;
    }

    public void reset() {
        averageFrameTimeNanos = 0;
        initialized = false;
    }
}
