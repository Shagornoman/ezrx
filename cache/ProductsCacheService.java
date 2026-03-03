package com.example.ezrx.cache;

/**
 * Abstraction for products cache backend (local memory or Redis).
 */
public interface ProductsCacheService {
    byte[] get();
    void put(byte[] data);
    void clear();
    long getCurrentSizeBytes();
    long getMaxSizeBytes();
}
