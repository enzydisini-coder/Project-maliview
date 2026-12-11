package com.maliview.lod;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class LodTileBuildTracker {

    public enum Status {
        PENDING,
        WAITING_FOR_CHUNK,
        BUILT
    }

    private static final int MAX_ENTRIES = 1024;
    private static final long RETRY_DELAY_NANOS = 1_000_000_000L;

    private final LinkedHashMap<Long, Status> states =
            new LinkedHashMap<>(16, 0.75f, true);

    private final Map<Long, Long> retryAt = new HashMap<>();

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    public synchronized Status get(int x, int z) {
        return states.get(key(x, z));
    }

    public synchronized void markPending(int x, int z) {
        long k = key(x, z);
        retryAt.remove(k);
        put(k, Status.PENDING);
    }

    public synchronized void markWaiting(int x, int z) {
        long k = key(x, z);
        retryAt.put(k, System.nanoTime() + RETRY_DELAY_NANOS);
        put(k, Status.WAITING_FOR_CHUNK);
    }

    public synchronized void markBuilt(int x, int z) {
        long k = key(x, z);
        retryAt.remove(k);
        put(k, Status.BUILT);
    }

    public synchronized boolean needsBuild(int x, int z) {
        long k = key(x, z);
        Status status = states.get(k);

        if (status == null || status == Status.PENDING) {
            return true;
        }

        if (status == Status.WAITING_FOR_CHUNK) {
            Long nextRetry = retryAt.get(k);
            return nextRetry == null || System.nanoTime() >= nextRetry;
        }

        return false;
    }

    public synchronized void invalidate(int x, int z) {
        long k = key(x, z);
        states.remove(k);
        retryAt.remove(k);
    }

    public synchronized void clear() {
        states.clear();
        retryAt.clear();
    }

    public synchronized int size() {
        return states.size();
    }

    private void put(long k, Status status) {
        states.put(k, status);

        while (states.size() > MAX_ENTRIES) {
            Long oldest = states.keySet().iterator().next();
            states.remove(oldest);
            retryAt.remove(oldest);
        }
    }
}
