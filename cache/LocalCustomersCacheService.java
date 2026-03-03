package com.example.ezrx.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Local JVM in-memory cache for customers.
 */
@Service
@ConditionalOnProperty(name = "cache.backend", havingValue = "local", matchIfMissing = true)
public class LocalCustomersCacheService implements CustomersCacheService {

    private static final Logger logger = LoggerFactory.getLogger(LocalCustomersCacheService.class);
    private final long maxSizeBytes = 500L * 1024 * 1024; // 500 MB
    private volatile byte[] data;
    private volatile long currentSize = 0;

    public LocalCustomersCacheService() {
        logger.info("LocalCustomersCacheService initialized");
    }

    @Override
    public byte[] get() {
        if (data != null) {
            logger.debug("Cache HIT for customers");
        }
        return data;
    }

    @Override
    public void put(byte[] newData) {
        this.data = newData;
        this.currentSize = (newData != null ? newData.length : 0);
        logger.debug("Cached customers ({} bytes)", currentSize);
    }

    @Override
    public void clear() {
        this.data = null;
        this.currentSize = 0;
        logger.info("Customers cache cleared");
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
