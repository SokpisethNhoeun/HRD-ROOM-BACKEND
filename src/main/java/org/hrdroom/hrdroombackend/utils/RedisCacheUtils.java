package org.hrdroom.hrdroombackend.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisCacheUtils {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public void save(String key, Object value, Duration duration) {
        try {
            String jsonValue = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, jsonValue, duration);
        } catch (JsonProcessingException e) {
            log.error("Error serializing object to JSON for Redis: {}", e.getMessage());
            throw new RuntimeException("Failed to save to cache", e);
        }
    }

    public <T> T get(String key, Class<T> classObject) {
        String jsonValue = redisTemplate.opsForValue().get(key);
        if (jsonValue == null) {
            return null;
        }
        try {
            return objectMapper.readValue(jsonValue, classObject);
        } catch (JsonProcessingException e) {
            log.error("Error deserializing JSON from Redis: {}", e.getMessage());
            return null;
        }
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public boolean hasKey(String key) {
        Boolean exists = redisTemplate.hasKey(key);
        return exists != null && exists;
    }

    public boolean expire(String key, Duration duration) {
        Boolean result = redisTemplate.expire(key, duration);
        return result != null && result;
    }

    public void saveString(String key, String value, Duration duration) {
        redisTemplate.opsForValue().set(key, value, duration);
    }

    public String getString(String key) {
        return redisTemplate.opsForValue().get(key);
    }
}

