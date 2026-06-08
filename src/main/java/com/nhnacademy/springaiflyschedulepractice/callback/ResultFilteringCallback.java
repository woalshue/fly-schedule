package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tool 실행 결과가 너무 크면 잘라내는 필터링 역할
 * ToolCallMonitoringAspect에서 Tool 실행 직후 로깅/캐싱 전에 호출됨
 */
@Component
@Slf4j
public class ResultFilteringCallback {
    /**
     * instanceof로 타입을 먼저 확인하고, 그 외 타입(Map, List 제외)은 그대로 리턴함
     *
     * @param toolName 실행된 Tool 이름
     * @param result   Tool 실행 결과
     * @return 필터링된 결과 (Map 혹은 List 100개 초과 시 50개로 제한, 그 외 원본 리턴)
     */
    public Object afterToolCall(String toolName, Object result) {

        // 결과가 너무 크면 요약
        if (result instanceof Map<?, ?> map && map.size() > 100) {
            log.warn("결과가 너무 큽니다: {}개 항목 -> 50개로 제한", map.size());
            return map.entrySet().stream()
                    .limit(50)
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue
                    ));
        }

        if (result instanceof List<?> list && list.size() > 100) {
            log.warn("결과가 너무 큽니다: {}개 항목 -> 50개로 제한", list.size());
            return list.stream()
                    .limit(50)
                    .toList();
        }

        return result;
    }
}