package com.maliview.lod;

import com.maliview.render.MaliGpuProfile;

public final class MaliLodPresets {
    private MaliLodPresets() {}

    public static LodSettings forGpu(MaliGpuProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("GPU profile cannot be null");
        }

        if (profile.targetGpuDetected()) {
            return new LodSettings(48, 96, 192, 384);
        }

        if (profile.maliDetected()) {
            return new LodSettings(64, 128, 256, 512);
        }

        return LodSettings.maliDefault();
    }
}
