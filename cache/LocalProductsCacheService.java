package com.example.ezrx.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Local JVM in-memory cache for products.
 */
@Service
@ConditionalOnProperty(name = "cache.backend", havingValue = "local", matchIfMissing = true)
public class LocalProductsCacheService implements ProductsCacheService {

    private static final Logger logger = LoggerFactory.getLogger(LocalProductsCacheService.class);
    private final long maxSizeBytes = 500L * 1024 * 1024; // 500 MB
    private volatile byte[] data;
    private volatile long currentSize = 0;

    public LocalProductsCacheService() {
        logger.info("LocalProductsCacheService initialized");
    }

    @Override
    public byte[] get() {
        if (data != null) {
            logger.debug("Cache HIT for products");
        }
        return data;
    }

    @Override
    public void put(byte[] newData) {
        this.data = newData;
        this.currentSize = (newData != null ? newData.length : 0);
        logger.debug("Cached products ({} bytes)", currentSize);
    }

    @Override
    public void clear() {
        this.data = null;
        this.currentSize = 0;
        logger.info("Products cache cleared");
    }

    @Override
    public long getCurrentSizeBytes() {
        return currentSize;
    }

    @Override
    public long getMaxSizeBytes() {
        return maxSizeBytes;
    }
}
