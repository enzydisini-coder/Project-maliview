package com.maliview.mixin;

import com.maliview.lod.LodPipelineCoordinator;
import com.maliview.lod.LodSettings;
import com.maliview.lod.LodTile;
import com.maliview.lod.LodWorkBudget;
import com.maliview.lod.LodPerformanceController;
import com.maliview.config.MaliViewConfig;
import com.maliview.render.MinecraftCameraAdapter;
import com.maliview.render.MaliViewRenderManager;
import com.maliview.render.MaliGpuInfo;
import com.maliview.render.LodGpuMeshRenderer;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

@Mixin(LevelRenderer.class)
public abstract class MaliViewLevelRendererMixin {
    private static int meshUpdateCounter = 0;


    private static final LodPipelineCoordinator MALIVIEW_PIPELINE =
            new LodPipelineCoordinator(
                    LodSettings.maliDefault(),
                    LodWorkBudget.maliDefault(),
                    16,
                    256,
                    512
            );

    private static final LodPerformanceController PERFORMANCE =
            new LodPerformanceController();
    private static long lastFrameNanos;
    private static boolean gpuInfoPrinted;

    private static volatile double cameraX;
    private static volatile double cameraY;
    private static volatile double cameraZ;

    @Inject(method = "extractLevel", at = @At("TAIL"))
    private void maliview$updateLod(
            DeltaTracker deltaTracker,
            Camera camera,
            float partialTick,
            CallbackInfo ci
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (!MaliViewConfig.lodEnabled) {
            return;
        }

        long now = System.nanoTime();

        if (lastFrameNanos != 0) {
            long frameTime = now - lastFrameNanos;

            if (frameTime > 0 && frameTime < 1_000_000_000L) {
                PERFORMANCE.recordFrame(frameTime);
            }
        }

        lastFrameNanos = now;

        int budget = MaliViewConfig.adaptiveLod
                ? PERFORMANCE.updateBudget(30.0)
                : 8;

        MALIVIEW_PIPELINE.setAdaptiveBudget(budget);

        if (camera == null || !camera.isInitialized()
                || minecraft.level == null) {
            return;
        }

        MinecraftCameraAdapter.CameraSnapshot snapshot =
                MinecraftCameraAdapter.capture(camera);

        cameraX = snapshot.x();
        cameraY = snapshot.y();
        cameraZ = snapshot.z();

        MALIVIEW_PIPELINE.updateSettings(LodSettings.maliDefault());
        MALIVIEW_PIPELINE.setMemoryBudgetMb(MaliViewConfig.memoryBudgetMb);

        List<LodTile> tiles = MALIVIEW_PIPELINE.update(
                cameraX,
                cameraZ
        );

        int qualityBudget = switch (MaliViewConfig.detailLevel) {
            case 0 -> 1;
            case 2 -> 4;
            default -> 2;
        };
        int meshBudget = Math.min(budget, qualityBudget);

        int updateInterval = Math.max(
                1, Math.min(4, MaliViewConfig.updateRate)
        );

        if (meshUpdateCounter++ % updateInterval == 0) {
            MALIVIEW_PIPELINE.buildMeshes(
                    minecraft.level,
                    tiles,
                    1,
                    meshBudget
            );
        }

        MaliViewRenderManager.update(
                MALIVIEW_PIPELINE,
                tiles,
                16
        );
    }

    @Redirect(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;execute(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder$Inspector;)V"
            )
    )
    private void maliview$registerLodPass(
            FrameGraphBuilder graph,
            GraphicsResourceAllocator allocator,
            FrameGraphBuilder.Inspector inspector
    ) {
        LevelTargetBundle targets =
                ((LevelRendererTargetsAccessor) (Object) this)
                        .maliview$getTargets();

        ResourceHandle<RenderTarget> mainTarget = targets.main;

        FramePass pass = graph.addPass("MaliView LOD Terrain");

        ResourceHandle<RenderTarget> output =
                pass.readsAndWrites(mainTarget);

        pass.disableCulling();

        pass.executes(() -> {
            if (!gpuInfoPrinted) {
                MaliGpuInfo.print();
                gpuInfoPrinted = true;
            }
            if (!MaliViewConfig.lodEnabled) {
                return;
            }

            RenderTarget target = output.get();

            if (target == null
                    || target.getColorTextureView() == null
                    || target.getDepthTextureView() == null) {
                return;
            }

            CommandEncoder encoder =
                    RenderSystem.getDevice().createCommandEncoder();

            var meshes = MaliViewRenderManager.meshes();
            var transforms = new java.util.ArrayList<
                    com.mojang.blaze3d.buffers.GpuBufferSlice>(meshes.size());

            // Prepare dynamic uniforms BEFORE opening the render pass.
            for (var mesh : meshes) {
                transforms.add(LodGpuMeshRenderer.prepare(
                        mesh, cameraX, cameraY, cameraZ
                ));
            }

            try (RenderPass renderPass = encoder.createRenderPass(
                    () -> "MaliView LOD",
                    target.getColorTextureView(),
                    OptionalInt.empty(),
                    target.getDepthTextureView(),
                    OptionalDouble.empty()
            )) {
                for (int i = 0; i < meshes.size(); i++) {
                    LodGpuMeshRenderer.draw(
                            renderPass,
                            meshes.get(i),
                            transforms.get(i)
                    );
                }
            }
        });

        graph.execute(allocator, inspector);
    }
}
