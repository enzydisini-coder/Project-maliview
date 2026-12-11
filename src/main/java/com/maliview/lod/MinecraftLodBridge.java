package com.maliview.lod;

import com.maliview.render.MinecraftCameraAdapter;

import java.util.List;

public final class MinecraftLodBridge {
    private final LodPipelineCoordinator pipeline;

    public MinecraftLodBridge(LodPipelineCoordinator pipeline) {
        if (pipeline == null) {
            throw new IllegalArgumentException("Pipeline cannot be null");
        }
        this.pipeline = pipeline;
    }

    public List<LodTile> update(
            MinecraftCameraAdapter.CameraSnapshot camera
    ) {
        if (camera == null) {
            throw new IllegalArgumentException("Camera snapshot cannot be null");
        }

        return pipeline.update(camera.x(), camera.z());
    }

    public void clear() {
        pipeline.clearCache();
    }
}
