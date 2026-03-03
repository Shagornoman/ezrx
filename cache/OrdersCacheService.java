package com.example.ezrx.cache;

/**
 * Abstraction for orders cache backend (local memory or Redis).
 * Allows switching implementations without code changes.
 */
public interface OrdersCacheService {

    /**
     * Get cached order bytes for a user.
     */
    byte[] get(String userId);

    /**
     * Store compressed order bytes for a user.
     */
    void put(String userId, byte[] data);

    /**
     * Remove user from cache.
     */
    void remove(String userId);

    /**
     * Clear entire cache.
     */
    void clear();

    /**
     * Get current cache size in bytes (approximate, for monitoring).
     */
    long getCurrentSizeBytes();

    /**
     * Get max allowed size in bytes.
     */
    long getMaxSizeBytes();
}
