package com.maliview.render;

import com.maliview.lod.LodPipelineCoordinator;
import com.maliview.lod.LodMeshGenerator;
import com.maliview.lod.LodTile;
import com.mojang.blaze3d.systems.RenderSystem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MaliViewGpuCache implements AutoCloseable {

    private static final int MAX_GPU_MESHES = 128;

    private static final class Entry {
        final LodMeshGenerator.MeshData source;
        final LodGpuMesh gpu;

        Entry(LodMeshGenerator.MeshData source, LodGpuMesh gpu) {
            this.source = source;
            this.gpu = gpu;
        }
    }

    private final LinkedHashMap<Long, Entry> meshes =
            new LinkedHashMap<>(16, 0.75f, true);

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    public synchronized void sync(
            LodPipelineCoordinator pipeline,
            Iterable<LodTile> tiles,
            int tileSize
    ) {
        RenderSystem.assertOnRenderThread();

        for (LodTile tile : tiles) {
            long key = key(tile.x(), tile.z());

            LodMeshGenerator.MeshData data =
                    pipeline.getCachedMesh(tile.x(), tile.z());

            if (data == null) continue;

            Entry current = meshes.get(key);

            if (current != null && current.source == data) {
                continue;
            }

            double originX = (double) tile.x() * tileSize;
            double originZ = (double) tile.z() * tileSize;

            LodGpuMesh replacement;

            try {
                replacement = LodGpuMesh.upload(
                        data, originX, originZ
                );
            } catch (RuntimeException e) {
                System.err.println(
                        "[MaliView] GPU upload failed: " + e
                );
                continue;
            }

            Entry previous = meshes.put(
                    key, new Entry(data, replacement)
            );

            if (previous != null) {
                previous.gpu.close();
            }

            evictExcess();
        }
    }

    private void evictExcess() {
        while (meshes.size() > MAX_GPU_MESHES) {
            Map.Entry<Long, Entry> oldest =
                    meshes.entrySet().iterator().next();

            meshes.remove(oldest.getKey());
            oldest.getValue().gpu.close();
        }
    }

    public synchronized LodGpuMesh get(int x, int z) {
        Entry entry = meshes.get(key(x, z));
        return entry == null ? null : entry.gpu;
    }

    public synchronized List<LodGpuMesh> all() {
        RenderSystem.assertOnRenderThread();

        return meshes.values().stream()
                .map(entry -> entry.gpu)
                .toList();
    }

    public synchronized int size() {
        return meshes.size();
    }

    @Override
    public synchronized void close() {
        RenderSystem.assertOnRenderThread();

        for (Entry entry : meshes.values()) {
            entry.gpu.close();
        }

        meshes.clear();
    }
}
