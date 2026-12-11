package com.maliview.lod;

import java.util.LinkedHashMap;
import java.util.Map;

public final class LodTileCache {
    private final int maxEntries;

    private final LinkedHashMap<Long, LodTile> cache =
            new LinkedHashMap<>(16, 0.75f, true);

    public LodTileCache(int maxEntries) {
        if (maxEntries < 1) {
            throw new IllegalArgumentException("Cache size must be positive");
        }
        this.maxEntries = maxEntries;
    }

    public synchronized void put(LodTile tile) {
        if (tile == null) {
            throw new IllegalArgumentException("Tile cannot be null");
        }

        long key = key(tile.x(), tile.z());
        cache.put(key, tile);

        while (cache.size() > maxEntries) {
            Long oldestKey = cache.keySet().iterator().next();
            cache.remove(oldestKey);
        }
    }

    public synchronized LodTile get(int x, int z) {
        return cache.get(key(x, z));
    }

    public synchronized void clear() {
        cache.clear();
    }

    public synchronized int size() {
        return cache.size();
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }
}
