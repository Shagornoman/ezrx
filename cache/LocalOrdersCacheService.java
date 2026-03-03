package com.example.ezrx.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Local JVM in-memory cache implementation using LRU LinkedHashMap.
 * Activated when cache.backend = 'local' (default).
 */
@Service
@ConditionalOnProperty(name = "cache.backend", havingValue = "local", matchIfMissing = true)
public class LocalOrdersCacheService implements OrdersCacheService {

    private static final Logger logger = LoggerFactory.getLogger(LocalOrdersCacheService.class);

    private final long maxSizeBytes;
    private long currentSize = 0;

    // LRU cache: userId -> compressed gz bytes
    private final java.util.LinkedHashMap<String, byte[]> cache = new java.util.LinkedHashMap<String, byte[]>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<String, byte[]> eldest) {
            if (currentSize > maxSizeBytes) {
                byte[] data = eldest.getValue();
                currentSize -= (data != null ? data.length : 0);
                logger.debug("LRU evicted user: {} (freed {} bytes)", eldest.getKey(), data != null ? data.length : 0);
                return true;
            }
            return false;
        }

        @Override
        public byte[] put(String key, byte[] value) {
            byte[] old = super.put(key, value);
            currentSize -= (old != null ? old.length : 0);
            currentSize += (value != null ? value.length : 0);
            logger.debug("Cached user {} ({} bytes, total cache: {} / {} MB)",
                    key, value != null ? value.length : 0, currentSize / 1024 / 1024, maxSizeBytes / 1024 / 1024);
            return old;
        }
    };

    public LocalOrdersCacheService() {
        // read max-size from application.yaml (in MB) and convert to bytes
        this.maxSizeBytes = 500L * 1024 * 1024; // default 500 MB
        logger.info("LocalOrdersCacheService initialized with max size: {} MB ({} bytes)",
                maxSizeBytes / 1024 / 1024, maxSizeBytes);
    }

    @Override
    public byte[] get(String userId) {
        byte[] data = cache.get(userId);
        if (data != null) {
            logger.debug("Cache HIT for user: {}", userId);
        }
        return data;
    }

    @Override
    public void put(String userId, byte[] data) {
        cache.put(userId, data);
    }

    @Override
    public void remove(String userId) {
        byte[] removed = cache.remove(userId);
        if (removed != null) {
            currentSize -= removed.length;
            logger.debug("Removed user {} from cache (freed {} bytes)", userId, removed.length);
        }
    }

    @Override
    public void clear() {
        int count = cache.size();
        cache.clear();
        currentSize = 0;
        logger.info("Cache cleared ({} users evicted)", count);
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
