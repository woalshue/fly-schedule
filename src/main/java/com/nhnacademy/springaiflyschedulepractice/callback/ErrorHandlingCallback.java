package com.nhnacademy.springaiflyschedulepractice.callback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 에러 핸들링
 */
@Component
@Slf4j
public class ErrorHandlingCallback {

    public Object handleToolError(String toolName, Exception e) {

        log.error("Tool 실행 실패: {}", toolName, e);

        // 사용자 친화적인 에러 메시지 반환
        return Map.of(
                "error", true,
                "message", "일시적인 오류가 발생했습니다. 다시 시도해주세요.",
                "toolName", toolName
        );
    }
}