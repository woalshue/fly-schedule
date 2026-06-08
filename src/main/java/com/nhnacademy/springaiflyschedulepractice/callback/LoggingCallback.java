package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * Tool Calling 실행 과정을 로깅하는 콜백
 * Function Calling의 모든 단계 모니터링
 */
@Component
@Slf4j
public class LoggingCallback {

    /**
     * Tool 호출 전 실행되는 메서드
     *
     * @param toolName Tool 이름
     * @param args     Tool 파라미터
     */
    public void beforeToolCall(String toolName, Map<String, Object> args) {

        log.info("========================================");
        log.info(" Tool 호출 시작");
        log.info("Tool 이름: {}", toolName);
        log.info("파라미터: {}", args);
        log.info("========================================");
    }

    /**
     * Tool 호출 후 실행되는 메서드
     *
     * @param toolName Tool 이름
     * @param result   Tool 실행 결과
     * @param duration AOP에서 측정한 실행 시간
     */
    public void afterToolCall(String toolName, Object result, long duration) {

        log.info("========================================");
        log.info(" Tool 호출 완료");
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

    // TODO 아직 활용 안 하고 있음. 차후에 서비스 만들면 적용하는 걸로.
    public void onResponse(String request, ChatResponse response, long duration) {

        log.info("========================================");
        log.info(" LLM 응답 생성 완료");
        log.info("요청: {}", request);
        log.info("전체 실행 시간: {}ms ({}초)", duration, duration / 1000.0);

        // Tool 호출 횟수 확인
        if (Objects.nonNull(response) && Objects.nonNull(response.getMetadata())) {
            ChatResponseMetadata metadata = response.getMetadata();
            log.info("모델: {}", metadata.getModel());
            log.info("토큰 사용량: {}", metadata.getUsage());
        }

        // 생성된 응답
        if (Objects.nonNull(response) && !response.getResults().isEmpty()) {
            Generation generation = response.getResults().get(0);
            String content = generation.getOutput().getText();
            log.info("응답: {}", content);
        }

        log.info("========================================");
    }
}