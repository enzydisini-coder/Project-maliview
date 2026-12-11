package com.maliview.render;

public final class MaliRenderProfile {
    private final MobileGlCapabilities.Snapshot capabilities;
    private final boolean maliGpu;
    private final boolean targetGpu;

    private MaliRenderProfile(
            MobileGlCapabilities.Snapshot capabilities,
            boolean maliGpu,
            boolean targetGpu
    ) {
        this.capabilities = capabilities;
        this.maliGpu = maliGpu;
        this.targetGpu = targetGpu;
    }

    public static MaliRenderProfile detect() {
        MobileGlCapabilities.Snapshot snapshot =
                MobileGlCapabilities.detect();

        return new MaliRenderProfile(
                snapshot,
                MaliGpuDetector.isMali(snapshot.renderer()),
                MaliGpuDetector.isTargetGpu(snapshot.renderer())
        );
    }

    public MobileGlCapabilities.Snapshot capabilities() {
        return capabilities;
    }

    public boolean isMaliGpu() {
        return maliGpu;
    }

    public boolean isTargetGpu() {
        return targetGpu;
    }
}
