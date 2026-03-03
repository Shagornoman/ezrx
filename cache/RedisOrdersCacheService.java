package com.example.ezrx.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Redis cache implementation.
 * Activated when cache.backend = 'redis'.
 * Useful for distributed systems with multiple app servers.
 */
@Service
@ConditionalOnProperty(name = "cache.backend", havingValue = "redis")
public class RedisOrdersCacheService implements OrdersCacheService {

    private static final Logger logger = LoggerFactory.getLogger(RedisOrdersCacheService.class);
    private static final String KEY_PREFIX = "orders:";

    private final RedisTemplate<String, byte[]> redisTemplate;
    private final long ttlSeconds;
    private final long maxSizeBytes;

    public RedisOrdersCacheService(
            RedisTemplate<String, byte[]> redisTemplate,
            @Value("${cache.ttl:86400}") long ttlSeconds,
            @Value("${cache.max-size:500}") long maxSizeMb) {
        this.redisTemplate = redisTemplate;
        this.ttlSeconds = ttlSeconds;
        this.maxSizeBytes = maxSizeMb * 1024 * 1024;
        logger.info("RedisOrdersCacheService initialized with TTL: {} seconds, max size: {} MB",
                ttlSeconds, maxSizeMb);
    }

    @Override
    public byte[] get(String userId) {
        try {
            byte[] data = redisTemplate.opsForValue().get(KEY_PREFIX + userId);
            if (data != null) {
                logger.debug("Cache HIT (Redis) for user: {}", userId);
            }
            return data;
        } catch (Exception e) {
            logger.warn("Redis get failed for user {}: {}", userId, e.getMessage());
            return null;
        }
    }

    @Override
    public void put(String userId, byte[] data) {
        try {
            redisTemplate.opsForValue().set(KEY_PREFIX + userId, data, java.time.Duration.ofSeconds(ttlSeconds));
            logger.debug("Cached user {} in Redis ({} bytes, TTL: {} seconds)", userId, data.length, ttlSeconds);
        } catch (Exception e) {
            logger.warn("Redis put failed for user {}: {}", userId, e.getMessage());
        }
    }

    @Override
    public void remove(String userId) {
        try {
            Boolean deleted = redisTemplate.delete(KEY_PREFIX + userId);
            if (deleted != null && deleted) {
                logger.debug("Removed user {} from Redis cache", userId);
            }
        } catch (Exception e) {
            logger.warn("Redis delete failed for user {}: {}", userId, e.getMessage());
        }
    }

    @Override
    public void clear() {
        try {
            redisTemplate.delete(redisTemplate.keys(KEY_PREFIX + "*"));
            logger.info("Cleared all orders cache from Redis");
        } catch (Exception e) {
            logger.warn("Redis clear failed: {}", e.getMessage());
        }
    }

    @Override
    public long getCurrentSizeBytes() {
        // For Redis, we can't easily get total size without iterating all keys
        // Return -1 to indicate "unknown"
        return -1;
    }

    @Override
    public long getMaxSizeBytes() {
        return maxSizeBytes;
    }
}
