package com.maliview.render;

public final class MaliGpuDetector {
    private MaliGpuDetector() {}

    public static boolean isMali(String renderer) {
        return renderer != null
                && renderer.toLowerCase(java.util.Locale.ROOT)
                .contains("mali");
    }

    public static boolean isTargetGpu(String renderer) {
        if (renderer == null) {
            return false;
        }

        String normalized = renderer.toLowerCase(java.util.Locale.ROOT);

        return normalized.contains("mali-g52")
                && normalized.contains("mc2");
    }
}
