package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Tool 실행 중 예외가 발생했을 때 호출되는 에러 핸들러
 * ToolCallMonitorAspect의 캐치 블락에서 호출됨
 */
@Component
@Slf4j
public class ErrorHandlingCallback {
    /**
     * @param toolName
     * @param e 스택트레이스까지 찍힘
     * @return 예외를 로그로 남기고 사용자 친화적인 에러 메시지를 Map으로 리턴함
     */
    public Object handleToolError(String toolName, Exception e) {

        log.error("Tool 실행 실패: {}", toolName, e);

        /**
         * LLM에게 Tool 결과로 전달됨
         * LLM은 이걸 보고 오류 발생했다는 걸 인지하고 자연어로 사용자에게 알려줄 수 있음
         */
        return Map.of(
                "error", true,
                "message", "일시적인 오류가 발생했습니다. 다시 시도해주세요.",
                "toolName", toolName
        );
    }
}