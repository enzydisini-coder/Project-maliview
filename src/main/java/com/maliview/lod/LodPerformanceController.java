package com.maliview.lod;

public final class LodPerformanceController {
    private final LodFrameRateTracker frameRateTracker =
            new LodFrameRateTracker();

    private final AdaptiveLodController adaptiveController =
            new AdaptiveLodController();

    private double updateTimer;

    public void recordFrame(long frameTimeNanos) {
        frameRateTracker.recordFrame(frameTimeNanos);
        updateTimer += frameTimeNanos / 1_000_000_000.0;
    }

    public int updateBudget(double targetFps) {
        if (updateTimer < 1.0) {
            return adaptiveController.maxTilesPerCycle();
        }

        updateTimer = 0;

        return adaptiveController.update(
                frameRateTracker.framesPerSecond(),
                targetFps
        );
    }

    public double currentFps() {
        return frameRateTracker.framesPerSecond();
    }

    public void reset() {
        frameRateTracker.reset();
        adaptiveController.reset();
        updateTimer = 0;
    }
}
