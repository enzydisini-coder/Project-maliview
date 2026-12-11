package com.maliview.render;

import com.mojang.blaze3d.systems.RenderSystem;

public final class MaliGpuInfo {
    private MaliGpuInfo() {}

    public static void print() {
        var device = RenderSystem.tryGetDevice();
        if (device == null) {
            System.out.println("[MaliView] GPU device unavailable");
            return;
        }

        System.out.println("[MaliView] GPU: " + device.getRenderer());
        System.out.println("[MaliView] Backend: " + device.getBackendName());
        System.out.println("[MaliView] OpenGL: " + device.getVersion());
    }
}
