package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * Tool Calling의 각 단계에서 호출되는 콜백 메서드들을 모아놓은 클래스
 * Function Calling의 모든 단계 모니터링
 * 직접 실행되지 않고 ToolCallMonitoringAspect에서 호출됨
 */
@Component
@Slf4j
public class LoggingCallback {

    /**
     * Tool 호출 전 실행되는 메서드
     * LLM이 Tool 호출을 결정하고 실제 Java 메서드가 실행되기 직전에 호출됨
     * args 에는 LLM이 추출한 파라미터가 들어있음 (예: "내일 날짜 알려줘" -> {relativeDate=내일})
     *
     * @param toolName Tool 이름
     * @param args     Tool 파라미터
     */
    public void beforeToolCall(String toolName, Map<String, Object> args) {

        log.info("========================================");
        log.info(" <Tool 호출 시작>");
        log.info("Tool 이름: {}", toolName);
        log.info("파라미터: {}", args);
        log.info("========================================");
    }

    /**
     * Tool 호출 후 실행되는 메서드
     * Tool 실행이 끝난 후 호출됨
     * duration은 ToolCallMonitorAspect에서 직접 측정해서 넘겨줌
     * 결과가 500자 넘으면 요약해서 찍음
     *
     * @param toolName Tool 이름
     * @param result   Tool 실행 결과
     * @param duration AOP에서 측정한 실행 시간
     */
    public void afterToolCall(String toolName, Object result, long duration) {

        log.info("========================================");
        log.info(" <Tool 호출 완료>");
        log.info("Tool 이름: {}", toolName);
        log.info("실행 시간: {}ms", duration);
        log.info("결과 타입: {}", Objects.nonNull(result)
                ? result.getClass().getSimpleName()
                : "null");

        // 결과가 너무 크면 요약해서 로깅
        if (Objects.nonNull(result)) {
            String resultStr = result.toString();

            if (resultStr.length() > 500) { // 500 넘으면 (너무 크면)
                log.info("결과 (요약): {}... (총 {}글자)", resultStr.substring(0, 500), resultStr.length());
            } else {
                log.info("결과: {}", resultStr);
            }
        }

        log.info("========================================");
    }
}