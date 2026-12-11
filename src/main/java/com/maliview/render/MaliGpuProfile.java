package com.maliview.render;

public record MaliGpuProfile(
        String renderer,
        String vendor,
        String openGlVersion,
        int maxTextureSize,
        boolean maliDetected,
        boolean targetGpuDetected
) {
    public static MaliGpuProfile from(
            MobileGlCapabilities.Snapshot snapshot
    ) {
        if (snapshot == null) {
            throw new IllegalArgumentException("GPU snapshot cannot be null");
        }

        return new MaliGpuProfile(
                snapshot.renderer(),
                snapshot.vendor(),
                snapshot.version(),
                snapshot.maxTextureSize(),
                MaliGpuDetector.isMali(snapshot.renderer()),
                MaliGpuDetector.isTargetGpu(snapshot.renderer())
        );
    }
}
