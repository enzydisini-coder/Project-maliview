package com.maliview.render;

import com.maliview.lod.LodMeshGenerator;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.function.Supplier;

public final class LodGpuMesh implements AutoCloseable {
    private final GpuBuffer vertexBuffer;
    private final GpuBuffer indexBuffer;
    private final int vertexCount;
    private final int indexCount;
    private final double originX;
    private final double originZ;

    private LodGpuMesh(
            GpuBuffer vertexBuffer,
            GpuBuffer indexBuffer,
            int vertexCount,
            int indexCount,
            double originX,
            double originZ
    ) {
        this.vertexBuffer = vertexBuffer;
        this.indexBuffer = indexBuffer;
        this.vertexCount = vertexCount;
        this.indexCount = indexCount;
        this.originX = originX;
        this.originZ = originZ;
    }

    public static LodGpuMesh upload(
            LodMeshGenerator.MeshData mesh,
            double originX,
            double originZ
    ) {
        RenderSystem.assertOnRenderThread();

        if (mesh == null) {
            throw new IllegalArgumentException("Mesh cannot be null");
        }

        float[] positions = mesh.vertices();
        int[] indices = mesh.indices();

        if (positions.length == 0 || indices.length == 0
                || positions.length % 3 != 0) {
            throw new IllegalArgumentException("Invalid mesh data");
        }

        int vertexCount = positions.length / 3;

        long vertexBytes = (long) vertexCount * 16L;
        long indexBytes = (long) indices.length * Integer.BYTES;

        if (vertexBytes > Integer.MAX_VALUE
                || indexBytes > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "GPU mesh buffer is too large"
            );
        }

        for (int index : indices) {
            if (index < 0 || index >= vertexCount) {
                throw new IllegalArgumentException("Mesh index out of range");
            }
        }

        ByteBuffer vertices = ByteBuffer
                .allocateDirect(vertexCount * 16)
                .order(ByteOrder.nativeOrder());

        for (int i = 0; i < positions.length; i += 3) {
            vertices.putFloat(positions[i]);
            vertices.putFloat(positions[i + 1]);
            vertices.putFloat(positions[i + 2]);

            // Warna terrain sementara: hijau alami.
            vertices.put((byte) 95);
            vertices.put((byte) 145);
            vertices.put((byte) 75);
            vertices.put((byte) 255);
        }
        vertices.flip();

        ByteBuffer indexData = ByteBuffer
                .allocateDirect(indices.length * Integer.BYTES)
                .order(ByteOrder.nativeOrder());

        for (int index : indices) {
            indexData.putInt(index);
        }
        indexData.flip();

        var device = RenderSystem.getDevice();

        GpuBuffer vertexBuffer = device.createBuffer(
                () -> "MaliView LOD vertices",
                GpuBuffer.USAGE_VERTEX,
                vertices
        );

        try {
            GpuBuffer indexBuffer = device.createBuffer(
                    () -> "MaliView LOD indices",
                    GpuBuffer.USAGE_INDEX,
                    indexData
            );

            return new LodGpuMesh(
                    vertexBuffer,
                    indexBuffer,
                    vertexCount,
                    indices.length,
                    originX,
                    originZ
            );
        } catch (RuntimeException exception) {
            vertexBuffer.close();
            throw exception;
        }
    }

    public GpuBuffer vertexBuffer() {
        return vertexBuffer;
    }

    public GpuBuffer indexBuffer() {
        return indexBuffer;
    }

    public int vertexCount() {
        return vertexCount;
    }

    public int indexCount() {
        return indexCount;
    }

    public double originX() {
        return originX;
    }

    public double originZ() {
        return originZ;
    }

    @Override
    public void close() {
        RenderSystem.assertOnRenderThread();
        indexBuffer.close();
        vertexBuffer.close();
    }
}
