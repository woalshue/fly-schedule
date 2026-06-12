package com.nhnacademy.springaiflyschedulepractice.callback;

import com.nhnacademy.springaiflyschedulepractice.exception.AirportNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class ErrorHandlingCallbackTest {

    private ErrorHandlingCallback errorHandlingCallback;

    @BeforeEach
    void setUp() {
        this.errorHandlingCallback = new ErrorHandlingCallback();
    }

    @Test
    @DisplayName("에러 발생 시 error, message, toolName 포함한 Map 리턴")
    void handleToolErrorReturnMapTest() {

        AirportNotFoundException e = new AirportNotFoundException("논산");

        Object result = this.errorHandlingCallback.handleToolError("getAirportCode", e);

        assertThat(result).isInstanceOf(Map.class);

        Map<String, Object> resultMap = (Map<String, Object>) result;

        assertThat(resultMap)
                .containsEntry("error", true)
                .containsEntry("message", "알 수 없는 공항입니다: 논산")
                .containsEntry("toolName", "getAirportCode");
    }

    @Test
    @DisplayName("에러 메시지가 널이어도 Map 리턴")
    void handleToolErrorErrorMessageNullTest() {

        AirportNotFoundException e = new AirportNotFoundException(null);

        Object result = this.errorHandlingCallback.handleToolError("getAirportCode", e);

        assertThat(result).isInstanceOf(Map.class);

        Map<String, Object> resultMap = (Map<String, Object>) result;

        assertThat((Boolean) resultMap.get("error")).isTrue();
        assertThat(resultMap).containsEntry("toolName", "getAirportCode");
    }
}