package com.maliview.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class LodGpuMeshRenderer {
    private static final Vector4f WHITE =
            new Vector4f(1.0f, 1.0f, 1.0f, 1.0f);

    private LodGpuMeshRenderer() {}

    public static GpuBufferSlice prepare(
            LodGpuMesh mesh,
            double cameraX,
            double cameraY,
            double cameraZ
    ) {
        if (mesh == null || mesh.indexCount() <= 0
                || mesh.vertexCount() <= 0) {
            return null;
        }

        Vector3f offset = new Vector3f(
                (float) (mesh.originX() - cameraX),
                (float) -cameraY,
                (float) (mesh.originZ() - cameraZ)
        );

        return RenderSystem.getDynamicUniforms().writeTransform(
                new Matrix4f(RenderSystem.getModelViewMatrix()),
                WHITE,
                offset,
                new Matrix4f()
        );
    }

    public static void draw(
            RenderPass pass,
            LodGpuMesh mesh,
            GpuBufferSlice dynamic
    ) {
        if (pass == null || mesh == null || dynamic == null) return;
        if (mesh.indexCount() <= 0 || mesh.vertexCount() <= 0) return;

        pass.setPipeline(MaliViewRenderPipeline.LOD);
        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("DynamicTransforms", dynamic);
        pass.setVertexBuffer(0, mesh.vertexBuffer());
        pass.setIndexBuffer(
                mesh.indexBuffer(),
                VertexFormat.IndexType.INT
        );
        pass.drawIndexed(mesh.indexCount(), 1, 0, 0);
    }
}
