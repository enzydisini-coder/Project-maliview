package com.maliview.lod;

public final class LodMeshGenerator {
    private LodMeshGenerator() {}

    public static MeshData generate(
            LodTerrainSampler.TerrainData terrain
    ) {
        if (terrain == null) {
            throw new IllegalArgumentException(
                    "Terrain data cannot be null"
            );
        }

        int width = terrain.width();

        if (width < 2) {
            throw new IllegalArgumentException(
                    "Terrain grid is too small"
            );
        }

        long vertexCountLong = (long) width * width;
        long indexCountLong =
                (long) (width - 1) * (width - 1) * 6;

        if (vertexCountLong > Integer.MAX_VALUE / 3
                || indexCountLong > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Terrain mesh is too large"
            );
        }

        int vertexCount = (int) vertexCountLong;
        int[] indices = new int[(int) indexCountLong];
        float[] vertices = new float[vertexCount * 3];

        for (int z = 0; z < width; z++) {
            for (int x = 0; x < width; x++) {
                int index = (z * width + x) * 3;

                vertices[index] = x * terrain.step();
                vertices[index + 1] =
                        terrain.heightAt(x, z);
                vertices[index + 2] = z * terrain.step();
            }
        }

        int cursor = 0;
        int cells = width - 1;

        for (int z = 0; z < cells; z++) {
            for (int x = 0; x < cells; x++) {
                int topLeft = z * width + x;
                int topRight = topLeft + 1;
                int bottomLeft = topLeft + width;
                int bottomRight = bottomLeft + 1;

                indices[cursor++] = topLeft;
                indices[cursor++] = bottomLeft;
                indices[cursor++] = topRight;

                indices[cursor++] = topRight;
                indices[cursor++] = bottomLeft;
                indices[cursor++] = bottomRight;
            }
        }

        return new MeshData(vertices, indices);
    }

    public static final class MeshData {
        private final float[] vertices;
        private final int[] indices;

        private MeshData(float[] vertices, int[] indices) {
            this.vertices = vertices;
            this.indices = indices;
        }

        public float[] vertices() {
            return vertices;
        }

        public int[] indices() {
            return indices;
        }

        public int vertexCount() {
            return vertices.length / 3;
        }

        public int triangleCount() {
            return indices.length / 3;
        }

        public int indexCount() {
            return indices.length;
        }

        public long estimatedBytes() {
            return (long) vertices.length * Float.BYTES
                    + (long) indices.length * Integer.BYTES;
        }
    }
}
