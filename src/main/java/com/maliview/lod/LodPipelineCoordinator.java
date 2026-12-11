package com.maliview.lod;

import net.minecraft.world.level.Level;
import java.util.List;

public final class LodPipelineCoordinator {
    private LodSettings settings;
    private final LodWorkBudget workBudget;
    private int adaptiveBudget = 8;
    private int schedulerCursor = 0;
    private int plannerCursor = 0;
    private static final int PLANNER_BATCH_SIZE = 16;
    private final LodTileCache cache;
    private final LodMeshCache meshCache;
    private final LodTileBuildTracker buildTracker = new LodTileBuildTracker();
    private final int tileSize;
    private final int radiusTiles;

    public LodPipelineCoordinator(
            LodSettings settings,
            LodWorkBudget workBudget,
            int tileSize,
            int radiusTiles,
            int cacheEntries
    ) {
        if (settings == null || workBudget == null
                || tileSize <= 0 || radiusTiles < 0
                || radiusTiles > 256 || cacheEntries < 1) {
            throw new IllegalArgumentException("Invalid pipeline configuration");
        }

        this.settings = settings;
        this.workBudget = workBudget;
        this.tileSize = tileSize;
        this.radiusTiles = radiusTiles;
        this.cache = new LodTileCache(cacheEntries);
        this.meshCache = new LodMeshCache(cacheEntries);
    }

    public void updateSettings(LodSettings next) {
        if (next == null) {
            throw new IllegalArgumentException("LOD settings cannot be null");
        }

        boolean changed =
                settings.fullDistance() != next.fullDistance()
                || settings.highDistance() != next.highDistance()
                || settings.mediumDistance() != next.mediumDistance()
                || settings.lowDistance() != next.lowDistance();

        if (changed) {
            settings = next;
            plannerCursor = 0;
            schedulerCursor = 0;
            clearCache();
        }
    }

    public List<LodTile> update(double playerX, double playerZ) {
        int limit = Math.min(
                adaptiveBudget,
                workBudget.maxTilesPerCycle()
        );

        int diameter = radiusTiles * 2 + 1;
        int totalCandidates = diameter * diameter;

        List<LodTile> planned = LodTilePlanner.planBatch(
                playerX, playerZ, tileSize, radiusTiles, settings,
                plannerCursor, limit
        );

        plannerCursor += limit;
        if (plannerCursor >= totalCandidates) {
            plannerCursor = 0;
        }

        List<LodTile> prioritized = LodTileScheduler.prioritize(
                planned, playerX, playerZ,
                planned.size(), tileSize, 0
        );

        for (LodTile tile : prioritized) {
            cache.put(tile);
        }

        return LodPriorityManager.sort(prioritized);
    }

    /**
     * Panggil pada thread utama Minecraft.
     * Membuat mesh hanya dari chunk yang sudah tersedia.
     */
    public int buildMeshes(
            Level level,
            List<LodTile> tiles,
            int sampleStep,
            int maxBuilds
    ) {
        if (level == null || tiles == null
                || sampleStep <= 0 || maxBuilds < 0) {
            throw new IllegalArgumentException("Invalid mesh build input");
        }

        int built = 0;

        for (LodTile tile : tiles) {
            if (built >= maxBuilds) break;

            if (meshCache.get(tile.x(), tile.z()) != null) {
                buildTracker.markBuilt(tile.x(), tile.z());
                continue;
            }

            if (buildTracker.get(tile.x(), tile.z())
                    == LodTileBuildTracker.Status.BUILT) {
                buildTracker.invalidate(tile.x(), tile.z());
            }

            if (!buildTracker.needsBuild(tile.x(), tile.z())) {
                continue;
            }

            int effectiveStep = switch (tile.level()) {
                case FULL -> 1;
                case HIGH -> 2;
                case MEDIUM -> 4;
                case LOW, CULLED -> 8;
            };

            LodTerrainSampler.TerrainData terrain =
                    LodTerrainSampler.sample(
                            level, tile, tileSize, effectiveStep
                    );

            if (terrain == null) {
                buildTracker.markWaiting(tile.x(), tile.z());
                continue;
            }

            LodMeshGenerator.MeshData mesh =
                    LodMeshGenerator.generate(terrain);

            meshCache.put(tile.x(), tile.z(), mesh);
            buildTracker.markBuilt(tile.x(), tile.z());
            built++;
        }

        return built;
    }

    /**
     * Membuat mesh LOD dari terrain prosedural mandiri.
     * Tidak membaca atau menunggu chunk Minecraft.
     * Panggil pada thread utama Minecraft.
     */
    public int buildProceduralMeshes(List<LodTile> tiles, int maxBuilds) {
        if (tiles == null || maxBuilds < 0) {
            throw new IllegalArgumentException("Invalid procedural mesh input");
        }

        int built = 0;

        for (LodTile tile : tiles) {
            if (built >= maxBuilds) break;

            if (meshCache.get(tile.x(), tile.z()) != null) {
                buildTracker.markBuilt(tile.x(), tile.z());
                continue;
            }

            if (buildTracker.get(tile.x(), tile.z())
                    == LodTileBuildTracker.Status.BUILT) {
                buildTracker.invalidate(tile.x(), tile.z());
            }

            if (!buildTracker.needsBuild(tile.x(), tile.z())) {
                continue;
            }

            int effectiveStep = switch (tile.level()) {
                case FULL -> 1;
                case HIGH -> 2;
                case MEDIUM -> 4;
                case LOW, CULLED -> 8;
            };

            LodTerrainSampler.TerrainData terrain =
                    LodProceduralTerrainGenerator.generate(
                            tile, tileSize, effectiveStep
                    );

            LodMeshGenerator.MeshData mesh =
                    LodMeshGenerator.generate(terrain);

            meshCache.put(tile.x(), tile.z(), mesh);
            buildTracker.markBuilt(tile.x(), tile.z());
            built++;
        }

        return built;
    }

    public void setAdaptiveBudget(int budget) {
        if (budget < 1 || budget > 16) {
            throw new IllegalArgumentException("Invalid adaptive budget");
        }
        adaptiveBudget = budget;
    }

    public LodTile getCachedTile(int x, int z) {
        return cache.get(x, z);
    }

    public LodMeshGenerator.MeshData getCachedMesh(int x, int z) {
        return meshCache.get(x, z);
    }

    public int cachedTileCount() {
        return cache.size();
    }

    public int cachedMeshCount() {
        return meshCache.size();
    }

    public void setMemoryBudgetMb(int megabytes) {
        if (megabytes < 1 || megabytes > 4096) {
            throw new IllegalArgumentException("Memory budget must be between 1 and 4096 MiB");
        }

        meshCache.setMaxBytes((long) megabytes * 1024L * 1024L);
    }

    public void clearCache() {
        cache.clear();
        meshCache.clear();
        buildTracker.clear();
    }
}
