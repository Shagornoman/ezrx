package com.example.ezrx.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Redis cache implementation for customers.
 */
@Service
@ConditionalOnProperty(name = "cache.backend", havingValue = "redis")
public class RedisCustomersCacheService implements CustomersCacheService {

    private static final Logger logger = LoggerFactory.getLogger(RedisCustomersCacheService.class);
    private static final String KEY = "customers:data";

    private final RedisTemplate<String, byte[]> redisTemplate;
    private final long ttlSeconds;
    private final long maxSizeBytes;

    public RedisCustomersCacheService(
            RedisTemplate<String, byte[]> redisTemplate,
            @Value("${cache.ttl:86400}") long ttlSeconds,
            @Value("${cache.max-size:500}") long maxSizeMb) {
        this.redisTemplate = redisTemplate;
        this.ttlSeconds = ttlSeconds;
        this.maxSizeBytes = maxSizeMb * 1024 * 1024;
        logger.info("RedisCustomersCacheService initialized with TTL: {} seconds", ttlSeconds);
    }

    @Override
    public byte[] get() {
        try {
            byte[] data = redisTemplate.opsForValue().get(KEY);
            if (data != null) {
                logger.debug("Cache HIT (Redis) for customers");
            }
            return data;
        } catch (Exception e) {
            logger.warn("Redis get failed for customers: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public void put(byte[] data) {
        try {
            redisTemplate.opsForValue().set(KEY, data, java.time.Duration.ofSeconds(ttlSeconds));
            logger.debug("Cached customers in Redis ({} bytes, TTL: {} seconds)", data.length, ttlSeconds);
        } catch (Exception e) {
            logger.warn("Redis put failed for customers: {}", e.getMessage());
        }
    }

    @Override
    public void clear() {
        try {
            redisTemplate.delete(KEY);
            logger.info("Customers cache cleared from Redis");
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
