package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tool 실행 결과를 메모리에 캐싱해서, 같은 파라미터로 같은 Tool이 호출되면 실제 실행 없이 캐시된 결과를 바로 리턴
 * ToolCallMonitorAspect에서 Tool 실행 전에 캐시를 먼저 확인하고, 실행 후에 결과를 저장함
 */
@Component
@Slf4j
public class CachingCallback {

    // 멀티스레드 세이프티
    // key는 toolName + args.hashCode(), Value는 Tool 실행 결과
    private final Map<String, Object> cache = new ConcurrentHashMap<>();

    /**
     * Tool 실행이 끝난 후 ToolCallMonitoringAspect에서 호출됨
     * 결과를 캐시에 저장하고 어떤 Key로 저장했는지 로그로 남김
     *
     * @param toolName
     * @param args
     * @param result
     */
    public void afterToolCall(String toolName, Map<String, Object> args, Object result) {

        /**
         * 캐시 Key
         * toolName 만으로는 같은 Tool이라도 파라미터가 다르면 다른 결과가 나오니까, args.hashCode()를 붙여서 파라미터까지 구분
         * 예: parseDate{relativeDate=내일} 과 parseDate{relativeDate=모레} 는 다른 Key가 됨
         */
        String cacheKey = toolName + args.hashCode();

        this.cache.put(cacheKey, result);

        log.info("결과 캐싱: {} (키: {})", toolName, cacheKey);
    }

    /**
     * Tool 실행 전에 ToolCallMonitoringAspect에서 먼저 호출됨
     * 캐시 히트면 로그를 찍고 결과 리턴하고, 미스면 널 리턴함
     * 관점에서 널이면 실제 Tool을 실행하는 구조임
     *
     * @param toolName
     * @param args
     * @return
     */
    public Object getCacheResult(String toolName, Map<String, Object> args) {

        String cacheKey = toolName + args.hashCode();

        Object cached = this.cache.get(cacheKey);

        if (Objects.nonNull(cached)) {
            log.info("캐시 히트: {}", cacheKey);
        }

        return cached;
    }
}

// TODO 지금 캐시는 만료 시간 없어서 서버 재시작되기 전까지 계속 쌓임.
//  내일 날짜를 캐싱하면 다음 날에도 같은 값을 리턴하는 문제가 있을 수 있음
//  TTL 추가하거나 Spring Cache(@Cacheable)로 교체할 수 있음. 고민해보자...