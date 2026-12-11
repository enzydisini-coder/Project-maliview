package com.maliview.lod;

import com.maliview.render.MaliGpuProfile;

public final class MaliLodPipelineFactory {
    private MaliLodPipelineFactory() {}

    public static LodPipelineCoordinator create(
            MaliGpuProfile profile
    ) {
        if (profile == null) {
            throw new IllegalArgumentException("GPU profile cannot be null");
        }

        LodSettings settings = LodSettings.maliDefault();

        LodWorkBudget budget = LodWorkBudget.maliDefault();

        return new LodPipelineCoordinator(
                settings,
                budget,
                16,
                24,
                512
        );
    }
}
