package com.maliview;

import com.maliview.config.MaliViewConfig;
import com.maliview.mixin.RenderPipelinesInvoker;
import com.maliview.render.MaliViewRenderPipeline;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.RenderPipelines;

public final class MaliView implements ClientModInitializer {
    public static final String MOD_ID = "maliview";

    @Override
    public void onInitializeClient() {
        MaliViewConfig.load();

        var lod = MaliViewRenderPipeline.LOD;
        boolean exists = RenderPipelines.getStaticPipelines().stream()
                .anyMatch(p -> p.getLocation().equals(lod.getLocation()));

        if (!exists) {
            RenderPipelinesInvoker.maliview$register(lod);
        }

        System.out.println("[MaliView] LOD pipeline: " + lod.getLocation());
        System.out.println("[MaliView] Registered: " +
                RenderPipelines.getStaticPipelines().stream()
                        .anyMatch(p -> p.getLocation().equals(lod.getLocation())));
    }
}
