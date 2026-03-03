package com.example.ezrx.cache;

/**
 * Abstraction for customers cache backend (local memory or Redis).
 */
public interface CustomersCacheService {
    byte[] get();
    void put(byte[] data);
    void clear();
    long getCurrentSizeBytes();
    long getMaxSizeBytes();
}
