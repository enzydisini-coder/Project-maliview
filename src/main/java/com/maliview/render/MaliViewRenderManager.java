package com.maliview.render;

import com.maliview.lod.LodPipelineCoordinator;
import com.maliview.lod.LodTile;

public final class MaliViewRenderManager {
    private static final MaliViewGpuCache CACHE = new MaliViewGpuCache();

    private MaliViewRenderManager() {}

    public static void update(
            LodPipelineCoordinator pipeline,
            Iterable<LodTile> tiles,
            int tileSize) {
        CACHE.sync(pipeline, tiles, tileSize);
    }

    public static LodGpuMesh get(int x, int z) {
        return CACHE.get(x, z);
    }

    public static java.util.List<LodGpuMesh> meshes() {
        return CACHE.all();
    }

    public static int meshCount() {
        return CACHE.size();
    }

    public static void clear() {
        CACHE.close();
    }
}
