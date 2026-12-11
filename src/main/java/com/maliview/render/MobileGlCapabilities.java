package com.maliview.render;

import org.lwjgl.opengl.GL11;

public final class MobileGlCapabilities {
    private MobileGlCapabilities() {}

    public static Snapshot detect() {
        String version = GL11.glGetString(GL11.GL_VERSION);
        String vendor = GL11.glGetString(GL11.GL_VENDOR);
        String renderer = GL11.glGetString(GL11.GL_RENDERER);
        int maxTextureSize = GL11.glGetInteger(GL11.GL_MAX_TEXTURE_SIZE);

        if (version == null || renderer == null || maxTextureSize <= 0) {
            throw new IllegalStateException(
                    "Unable to read OpenGL capabilities"
            );
        }

        return new Snapshot(
                version,
                vendor == null ? "Unknown" : vendor,
                renderer,
                maxTextureSize
        );
    }

    public record Snapshot(
            String version,
            String vendor,
            String renderer,
            int maxTextureSize
    ) {}
}
