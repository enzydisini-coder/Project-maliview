package com.maliview.render;

import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.Identifier;

public final class MaliViewRenderPipeline {

    public static final RenderPipeline LOD =
            RenderPipeline.builder()
                    .withLocation(Identifier.fromNamespaceAndPath(
                            "maliview", "lod/terrain"))
                    .withVertexShader(Identifier.fromNamespaceAndPath(
                            "maliview", "core/maliview_lod"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath(
                            "maliview", "core/maliview_lod"))
                    .withUniform("Projection", UniformType.UNIFORM_BUFFER)
                    .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                    .withUniform("Fog", UniformType.UNIFORM_BUFFER)
                    .withDepthStencilState(
                            new DepthStencilState(
                                    CompareOp.LESS_THAN_OR_EQUAL,
                                    false
                            ))
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withCull(false)
                    .withVertexFormat(
                            DefaultVertexFormat.POSITION_COLOR,
                            VertexFormat.Mode.TRIANGLES)
                    .build();

    private MaliViewRenderPipeline() {
    }
}
