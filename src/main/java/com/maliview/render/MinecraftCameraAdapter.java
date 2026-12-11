package com.maliview.render;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

public final class MinecraftCameraAdapter {
    private MinecraftCameraAdapter() {}

    public static CameraSnapshot capture(Camera camera) {
        if (camera == null || !camera.isInitialized()) {
            throw new IllegalArgumentException("Camera is not initialized");
        }

        Vec3 position = camera.position();

        return new CameraSnapshot(
                position.x,
                position.y,
                position.z,
                camera.yaw(),
                camera.xRot()
        );
    }

    public record CameraSnapshot(
            double x,
            double y,
            double z,
            float yaw,
            float pitch
    ) {}
}
