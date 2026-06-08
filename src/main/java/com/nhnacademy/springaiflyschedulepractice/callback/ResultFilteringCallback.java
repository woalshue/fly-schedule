package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 결과 필터링
 */
@Component
@Slf4j
public class ResultFilteringCallback {

    public Object afterToolCall(String toolName, Object result) {

        // 결과가 너무 크면 요약
        if (result instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) result;

            if(map.size() > 100) {
                log.warn("결과가 너무 큽니다: {}개 항목 -> 50개로 제한", map.size());

                return map.entrySet().stream()
                        .limit(50)
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue
                        ));
            }
        }

        return result;
    }
}