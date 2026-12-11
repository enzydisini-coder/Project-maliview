package com.maliview.lod;

public final class LodMemoryBudget {
    private final long maxBytes;

    public LodMemoryBudget(long maxBytes) {
        if (maxBytes < 1_048_576L) {
            throw new IllegalArgumentException("Memory budget must be at least 1 MiB");
        }
        this.maxBytes = maxBytes;
    }

    public static LodMemoryBudget maliDefault() {
        return new LodMemoryBudget(64L * 1024L * 1024L);
    }

    public long maxBytes() {
        return maxBytes;
    }

    public boolean canAllocate(long currentBytes, long requestedBytes) {
        if (currentBytes < 0 || requestedBytes < 0) {
            throw new IllegalArgumentException("Invalid memory size");
        }

        return requestedBytes <= maxBytes
                && currentBytes <= maxBytes - requestedBytes;
    }

    public long remainingBytes(long currentBytes) {
        if (currentBytes < 0) {
            throw new IllegalArgumentException("Invalid memory usage");
        }
        return Math.max(0L, maxBytes - currentBytes);
    }
}
