package com.maliview.lod;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public final class LodTerrainSampler {
    private LodTerrainSampler() {}

    public static TerrainData sample(Level level, LodTile tile, int tileSize, int step) {
        if (level == null || tile == null || tileSize <= 0 || step <= 0 || tileSize % step != 0) {
            throw new IllegalArgumentException("Invalid terrain sampler input");
        }

        int originX = tile.x() * tileSize;
        int originZ = tile.z() * tileSize;
        int cells = tileSize / step;
        int width = cells + 1;

        // Periksa setiap chunk yang diperlukan hanya satu kali.
        int minChunkX = originX >> 4;
        int minChunkZ = originZ >> 4;
        int maxChunkX = (originX + cells * step) >> 4;
        int maxChunkZ = (originZ + cells * step) >> 4;

        for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                if (!level.hasChunk(chunkX, chunkZ)) {
                    return null;
                }
            }
        }

        int[] heights = new int[width * width];
        for (int z = 0; z <= cells; z++) {
            for (int x = 0; x <= cells; x++) {
                heights[z * width + x] = level.getHeight(
                    Heightmap.Types.WORLD_SURFACE,
                    originX + x * step,
                    originZ + z * step
                );
            }
        }

        return new TerrainData(originX, originZ, step, width, heights);
    }

    public static final class TerrainData {
        private final int originX, originZ, step, width;
        private final int[] heights;

        TerrainData(int originX, int originZ, int step, int width, int[] heights) {
            this.originX = originX;
            this.originZ = originZ;
            this.step = step;
            this.width = width;
            this.heights = heights;
        }

        public int originX() { return originX; }
        public int originZ() { return originZ; }
        public int step() { return step; }
        public int width() { return width; }

        public int heightAt(int x, int z) {
            if (x < 0 || z < 0 || x >= width || z >= width) {
                throw new IndexOutOfBoundsException("Terrain grid coordinate");
            }
            return heights[z * width + x];
        }

        public int[] copyHeights() { return heights.clone(); }
    }
}
