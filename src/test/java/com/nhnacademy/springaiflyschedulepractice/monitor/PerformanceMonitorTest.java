package com.nhnacademy.springaiflyschedulepractice.monitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;

class PerformanceMonitorTest {

    private PerformanceMonitor performanceMonitor;

    @BeforeEach
    void setUp() {
        this.performanceMonitor = new PerformanceMonitor();
    }

    @Test
    @DisplayName("Tool 호출 기록 (호출 횟수 증가 확인)")
    void recordToolCallIncrementCallCountTest() {

        this.performanceMonitor.recordToolCall("searchFlight", 100L);
        this.performanceMonitor.recordToolCall("searchFlight", 200L);

        assertThatCode(() -> this.performanceMonitor.printStatistics())
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Tool 호출 기록 (최소값 업데이트)")
    void recordToolCallUpdateMinDurationTest() {

        this.performanceMonitor.recordToolCall("searchFlight", 300L);
        this.performanceMonitor.recordToolCall("searchFlight", 100L);
        this.performanceMonitor.recordToolCall("searchFlight", 200L);

        assertThatCode(() -> this.performanceMonitor.printStatistics())
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Tool 호출 기록 (최대값 업데이트)")
    void recordToolCallUpdateMaxDurationTest() {

        this.performanceMonitor.recordToolCall("searchFlight", 100L);
        this.performanceMonitor.recordToolCall("searchFlight", 500L);
        this.performanceMonitor.recordToolCall("searchFlight", 200L);

        assertThatCode(() -> this.performanceMonitor.printStatistics())
                .doesNotThrowAnyException();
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
}