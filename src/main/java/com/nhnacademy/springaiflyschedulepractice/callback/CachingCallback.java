package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 결과 캐
 */
@Component
@Slf4j
public class CachingCallback {

    private final Map<String, Object> cache = new ConcurrentHashMap<>();

    public void afterToolCall(String toolName, Map<String, Object> args, Object result) {

        String cacheKey = toolName + args.hashCode();

        this.cache.put(cacheKey, result);

        log.info("결과 캐싱: {} (키: {})", toolName, cacheKey);
    }

    public Object getCacheResult(String toolName, Map<String, Object> args) {

        String cacheKey = toolName + args.hashCode();

        Object cached = this.cache.get(cacheKey);

        if (Objects.nonNull(cached)) {
            log.info("캐시 히트: {}", cacheKey);
        }

        return cached;
    }
}