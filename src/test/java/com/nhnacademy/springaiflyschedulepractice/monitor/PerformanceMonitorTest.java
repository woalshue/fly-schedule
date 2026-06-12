package com.nhnacademy.springaiflyschedulepractice.monitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatCode;

class PerformanceMonitorTest {

    private PerformanceMonitor performanceMonitor;

    @BeforeEach
    void setUp() {
        this.performanceMonitor = new PerformanceMonitor();
    }

    @Test
    @DisplayName("여러 Tool 동시 기록")
    void recordToolCallMultipleToolsTest() {

        this.performanceMonitor.recordToolCall("searchFlight", 100L);
        this.performanceMonitor.recordToolCall("getAirportCode", 50L);
        this.performanceMonitor.recordToolCall("searchFlight", 200L);

        assertThatCode(() -> this.performanceMonitor.printStatistics())
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("기록 없이 printStatistics 호출해도 예외 X")
    void printStatisticsNoRecordsSuccessTest() {

        assertThatCode(() -> this.performanceMonitor.printStatistics())
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("Tool 호출 기록 (통계 정상 출력)")
    @MethodSource("provideDurationScenarios")
    void recordToolCallUpdateStatistics(long[] durations) {

        for(long duration : durations) {
            this.performanceMonitor.recordToolCall("searchFlights", duration);
        }

        assertThatCode(() -> this.performanceMonitor.printStatistics())
                .doesNotThrowAnyException();
    }

    static Stream<Arguments> provideDurationScenarios() {

        return Stream.of(
                Arguments.of((Object) new long[]{100L, 200L}), // 호출 횟수
                Arguments.of((Object) new long[]{300L, 100L, 200L}), // 최솟값
                Arguments.of((Object) new long[]{100L, 500L, 200L}) // 최댓값
        );
    }
}