package com.example.ezrx.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Redis cache implementation for products.
 */
@Service
@ConditionalOnProperty(name = "cache.backend", havingValue = "redis")
public class RedisProductsCacheService implements ProductsCacheService {

    private static final Logger logger = LoggerFactory.getLogger(RedisProductsCacheService.class);
    private static final String KEY = "products:data";

    private final RedisTemplate<String, byte[]> redisTemplate;
    private final long ttlSeconds;
    private final long maxSizeBytes;

    public RedisProductsCacheService(
            RedisTemplate<String, byte[]> redisTemplate,
            @Value("${cache.ttl:86400}") long ttlSeconds,
            @Value("${cache.max-size:500}") long maxSizeMb) {
        this.redisTemplate = redisTemplate;
        this.ttlSeconds = ttlSeconds;
        this.maxSizeBytes = maxSizeMb * 1024 * 1024;
        logger.info("RedisProductsCacheService initialized with TTL: {} seconds", ttlSeconds);
    }

    @Override
    public byte[] get() {
        try {
            byte[] data = redisTemplate.opsForValue().get(KEY);
            if (data != null) {
                logger.debug("Cache HIT (Redis) for products");
            }
            return data;
        } catch (Exception e) {
            logger.warn("Redis get failed for products: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public void put(byte[] data) {
        try {
            redisTemplate.opsForValue().set(KEY, data, java.time.Duration.ofSeconds(ttlSeconds));
            logger.debug("Cached products in Redis ({} bytes, TTL: {} seconds)", data.length, ttlSeconds);
        } catch (Exception e) {
            logger.warn("Redis put failed for products: {}", e.getMessage());
        }
    }

    @Override
    public void clear() {
        try {
            redisTemplate.delete(KEY);
            logger.info("Products cache cleared from Redis");
        } catch (Exception e) {
            logger.warn("Redis clear failed: {}", e.getMessage());
        }
    }

    @Override
    public long getCurrentSizeBytes() {
        return -1; // unknown for Redis
    }

    @Override
    public long getMaxSizeBytes() {
        return maxSizeBytes;
    }
}
