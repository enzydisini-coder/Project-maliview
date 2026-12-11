package com.maliview.lod;

import java.util.LinkedHashMap;

public final class LodMeshCache {
    private final int capacity;
    private long maxBytes = 64L * 1024L * 1024L;
    private long currentBytes;

    private final LinkedHashMap<Long, LodMeshGenerator.MeshData> meshes =
            new LinkedHashMap<>(16, 0.75f, true);

    public LodMeshCache(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
    }

    public synchronized void setMaxBytes(long bytes) {
        if (bytes < 1_048_576L) {
            throw new IllegalArgumentException("Memory budget must be at least 1 MiB");
        }
        maxBytes = bytes;
        evictIfNeeded();
    }

    public synchronized long usedBytes() {
        return currentBytes;
    }

    public synchronized long maxBytes() {
        return maxBytes;
    }

    public synchronized LodMeshGenerator.MeshData get(int tileX, int tileZ) {
        return meshes.get(key(tileX, tileZ));
    }

    public synchronized void put(
            int tileX,
            int tileZ,
            LodMeshGenerator.MeshData mesh
    ) {
        if (mesh == null) {
            throw new IllegalArgumentException("Mesh cannot be null");
        }

        long meshBytes = mesh.estimatedBytes();
        if (meshBytes > maxBytes) {
            remove(tileX, tileZ);
            return;
        }

        long meshKey = key(tileX, tileZ);
        LodMeshGenerator.MeshData previous = meshes.remove(meshKey);

        if (previous != null) {
            currentBytes -= previous.estimatedBytes();
        }

        meshes.put(meshKey, mesh);
        currentBytes += meshBytes;
        evictIfNeeded();
    }

    private void evictIfNeeded() {
        while (!meshes.isEmpty()
                && (meshes.size() > capacity || currentBytes > maxBytes)) {
            Long oldest = meshes.keySet().iterator().next();
            LodMeshGenerator.MeshData removed = meshes.remove(oldest);
            currentBytes -= removed.estimatedBytes();
        }
    }

    public synchronized void remove(int tileX, int tileZ) {
        LodMeshGenerator.MeshData removed = meshes.remove(key(tileX, tileZ));
        if (removed != null) {
            currentBytes -= removed.estimatedBytes();
        }
    }

    public synchronized void clear() {
        meshes.clear();
        currentBytes = 0;
    }

    public synchronized int size() {
        return meshes.size();
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }
}
