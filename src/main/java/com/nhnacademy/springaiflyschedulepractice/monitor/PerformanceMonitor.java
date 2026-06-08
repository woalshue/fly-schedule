package com.nhnacademy.springaiflyschedulepractice.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tool 성능 모니터링
 * Tool 별 실행 통계를 누적해서 관리하는 클래스 (멀티스레드 세이프티 함)
 */
@Component
@Slf4j
public class PerformanceMonitor {

    // Tool 별 호출 횟수
    private final ConcurrentHashMap<String, AtomicInteger> callCounts = new ConcurrentHashMap<>();

    // Tool 별 총 실행 시간 (누적임. 평균 계산에 사용)
    private final ConcurrentHashMap<String, AtomicLong> totalDurations = new ConcurrentHashMap<>();

    // Tool 별 최소/최대 실행 시간
    private final ConcurrentHashMap<String, AtomicLong> minDurations = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> maxDurations = new ConcurrentHashMap<>();


    /**
     * Tool 실행 기록
     * ToolCallMonitoringAspect의 finally 블락에서 호출됨
     * computeIfAbsent: 해당 Tool 키가 없으면 새로 만들고 있으면 기존 값 가져옴
     * updateAndGet: 현재 값과 새 값을 비교해서 업데이트
     */
    public void recordToolCall(String toolName, long duration) {

        // 호출 횟수 증가
        this.callCounts.computeIfAbsent(toolName, k -> new AtomicInteger(0)).incrementAndGet();

        // 총 실행 시간 증가
        this.totalDurations.computeIfAbsent(toolName, k -> new AtomicLong(0)).addAndGet(duration);

        // 최소 시간 업데이트
        // 초기값이 Long.MAX_VALUE인 이유는 첫 번째 값이 무조건 최솟값이 되게 하려고
        this.minDurations.computeIfAbsent(toolName, k -> new AtomicLong(Long.MAX_VALUE))
                .updateAndGet(current -> Math.min(current, duration));

        // 최대 시간 업데이트
        // 초기값 0에서 시작
        this.maxDurations.computeIfAbsent(toolName, k -> new AtomicLong(0))
                .updateAndGet(current -> Math.max(current, duration));
    }

    /**
     * 성능 통계 출력
     * callCounts를 기준으로 순회하면서 나머지 Map에서 값을 꺼내 통계를 출력함
     */
    public void printStatistics() {

        log.info("==================== Tool 성능 통계 ====================");

        this.callCounts.forEach((toolName, count) -> {
            long total = this.totalDurations.get(toolName).get();
            long min = this.minDurations.get(toolName).get();
            long max = this.maxDurations.get(toolName).get();
            double avg = (double) total / count.get();

            log.info("Tool: {}", toolName);
            log.info("  호출 횟수: {}", count.get());
            log.info("  총 실행 시간: {}ms ({}초)", total, total / 1000.0);
            log.info("  평균 실행 시간: {}ms", String.format("%.2f", avg));
            log.info("  최소 실행 시간: {}ms", min);
            log.info("  최대 실행 시간: {}ms", max);
            log.info("--------------------------------------------------");
        });

        log.info("======================================================");
    }

    /**
     * 4개 Map 전부 비워서 통계 초기화 TODO 나중에 관리용 API 만들어서 연결하면 될듯
     */
    public void reset() {
        callCounts.clear();
        totalDurations.clear();
        minDurations.clear();
        maxDurations.clear();
        log.info("성능 통계가 초기화되었습니다.");
    }
}