package com.nhnacademy.springaiflyschedulepractice.callback;

import com.nhnacademy.springaiflyschedulepractice.config.CacheProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM이 같은 Tool을 같은 파라미터로 또 호출하면, 굳이 다시 실행(외부 API 호출 등)하지 않고 이전 결과를 재사용하게 해주는 캐시.
 * "광주 공항 코드 알려줘" 라고 물어본 적 있으면, 나중에 또 똑같이 물었을 때 캐시된 결과를 즉시 돌려줌.
 * Tool 실행 결과를 메모리에 캐싱해서, 같은 파라미터로 같은 Tool이 호출되면 실제 실행 없이 캐시된 결과를 바로 리턴
 * ToolCallMonitorAspect에서 Tool 실행 전에 캐시를 먼저 확인하고, 실행 후에 결과를 저장함
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CachingCallback {

    /**
     * @param value 캐시된 값(result)
     * @param expiredAt 만료 시각(ms)
     */
    private record CacheEntry(
            Object value,
            long expiredAt
    ) {
        // 만료 여부 확인
        boolean isExpired() {
            return System.currentTimeMillis() > this.expiredAt;
        }
    }

    // 멀티스레드 세이프티
    // key는 toolName + args.hashCode(), Value는 Tool 실행 결과
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final CacheProperties cacheProperties; // 주입 (TTL 하드코딩 하지 않고 yaml에서 읽어옴)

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

        this.cache.put(cacheKey, new CacheEntry(result, System.currentTimeMillis() + this.cacheProperties.ttlMs()));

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
        CacheEntry cacheEntry = this.cache.get(cacheKey);

        if (Objects.isNull(cacheEntry)) {
            return null;
        }

        // 만료된 엔트리는 캐시에서 제거 후 널 리턴
        if (cacheEntry.isExpired()) {
            this.cache.remove(cacheKey);
            log.info("캐시 만료: {}", cacheKey);

            return null;
        }

        log.info("캐시 히트: {}", cacheKey);

        return cacheEntry.value();
    }
}