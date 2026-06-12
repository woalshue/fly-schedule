package com.nhnacademy.springaiflyschedulepractice.callback;

import org.junit.jupiter.api.BeforeEach;

import org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class ResultFilteringCallbackTest {

    private ResultFilteringCallback resultFilteringCallback;

    @BeforeEach
    void setUp() {
        this.resultFilteringCallback = new ResultFilteringCallback();
    }

    @Test
    @DisplayName("List 100개 이하면 그대로 리턴")
    void under100ReturnSameTest() {

        List<String> list = IntStream.range(0, 100)
                .mapToObj(String::valueOf)
                .toList();

        Object result = this.resultFilteringCallback.afterToolCall("testTool", list);

        assertThat((List<?>) result).hasSize(100);
    }

    @Test
    @DisplayName("List 100개 초과면 50개로 제한")
    void over100Returns50Test() {

        List<String> list = IntStream.range(0, 101)
                .mapToObj(String::valueOf)
                .toList();

        Object result = this.resultFilteringCallback.afterToolCall("testTool", list);

        assertThat((List<?>) result).hasSize(50);
    }

    @Test
    @DisplayName("Map 100개 이하면 그대로 리턴")
    void mapUnder100ReturnSameTest() {

        Map<String, String> map = new HashMap<>();
        IntStream.range(0, 100).forEach(i -> map.put(String.valueOf(i), String.valueOf(i)));

        Object result = this.resultFilteringCallback.afterToolCall("testTool", map);

        assertThat((Map<?, ?>) result).hasSize(100);
    }

    @Test
    @DisplayName("Map 100개 초과면 50개로 제한")
    void mapOver100Return50Test() {

        Map<String, String> map = new HashMap<>();
        IntStream.range(0, 101).forEach(i -> map.put(String.valueOf(i), String.valueOf(i)));

        Object result = this.resultFilteringCallback.afterToolCall("testTool", map);

        assertThat((Map<?, ?>) result).hasSize(50);
    }

    @Test
    @DisplayName("String 타입은 그대로 리턴")
    void stringReturnSameTest() {

        String result = (String) this.resultFilteringCallback.afterToolCall("testTool", "테스트 결과");

        assertThat(result).isEqualTo("테스트 결과");
    }

    @Test
    @DisplayName("널 결과는 그대로 리턴")
    void nullReturnSameTest() {

        Object result = this.resultFilteringCallback.afterToolCall("testTool", null);

        assertThat(result).isNull();
    }
}