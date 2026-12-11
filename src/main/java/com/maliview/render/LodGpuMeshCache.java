package com.maliview.render;

import java.util.LinkedHashMap;
import java.util.Map;

public final class LodGpuMeshCache implements AutoCloseable {
    private final int capacity;

    private final LinkedHashMap<Long, LodGpuMesh> meshes =
            new LinkedHashMap<>(16, 0.75f, true);

    public LodGpuMeshCache(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    public synchronized LodGpuMesh get(int x, int z) {
        return meshes.get(key(x, z));
    }

    public synchronized void put(int x, int z, LodGpuMesh mesh) {
        if (mesh == null) {
            throw new IllegalArgumentException("Mesh cannot be null");
        }

        long key = key(x, z);
        LodGpuMesh previous = meshes.put(key, mesh);

        if (previous != null && previous != mesh) {
            previous.close();
        }

        while (meshes.size() > capacity) {
            Map.Entry<Long, LodGpuMesh> eldest =
                    meshes.entrySet().iterator().next();

            meshes.remove(eldest.getKey());
            eldest.getValue().close();
        }
    }

    public synchronized int size() {
        return meshes.size();
    }

    public synchronized void clear() {
        for (LodGpuMesh mesh : meshes.values()) {
            mesh.close();
        }
        meshes.clear();
    }

    @Override
    public void close() {
        clear();
    }
}
