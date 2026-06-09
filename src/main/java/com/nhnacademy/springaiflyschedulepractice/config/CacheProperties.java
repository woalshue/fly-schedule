package com.nhnacademy.springaiflyschedulepractice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 메인에다가 @EnableConfigurationProperties(CacheProperties.class) 추가함
 *
 * @param ttlMs CachingCallback에서 TTL (yaml에서 관리)
 */
@ConfigurationProperties(prefix = "cache")
public record CacheProperties(
        long ttlMs
) {}