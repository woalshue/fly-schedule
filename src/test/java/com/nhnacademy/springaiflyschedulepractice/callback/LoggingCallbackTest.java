package com.nhnacademy.springaiflyschedulepractice.callback;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class LoggingCallbackTest {

    private LoggingCallback loggingCallback;

    @BeforeEach
    void setUp() {
        this.loggingCallback = new LoggingCallback();
    }

    @Test
    @DisplayName("beforeToolCall 정상 실행")
    void beforeToolCallSuccessTest() {

        assertThatCode(() -> this.loggingCallback.beforeToolCall("searchFlights", Map.of("departure", "광주")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("afterToolCall 정상 실행")
    void afterToolCallSuccessTest() {

        assertThatCode(() -> this.loggingCallback.afterToolCall("searchFlights", "결과", 100L))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("afterToolCall 결과가 500자 초과면 요약 로깅")
    void afterToolCallLongResultTest() {

        String longResult = "a".repeat(501);

        assertThatCode(() -> this.loggingCallback.afterToolCall("searchFlights", longResult, 100L))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("afterToolCall 널 결과도 정상 실행")
    void afterToolCallNullResultTest() {

        assertThatCode(() -> this.loggingCallback.afterToolCall("searchFlights", null, 100L))
                .doesNotThrowAnyException();
    }
}