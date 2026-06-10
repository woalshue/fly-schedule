package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 시간 필터 A2A 에이전트
 * 특정 시간 이후/이전 항공편만 필터링
 */
@Service
@Slf4j
public class TimeFilterAgent {

    /**
     * 특정 시간 이후의 항공편 필터링
     */
    public Map<String, List<FlightInfoResponse>> filterAfterTime(
            Map<String, List<FlightInfoResponse>> grouped, String afterTime) {

        log.info("[TimeFilterAgent] {} 이후 시간 필터링 시작", afterTime);

        String timeCompare = afterTime.replace(":", "");

        return this.filter(grouped, flight -> {
            String flightTime = flight.departurePlanTime().substring(8, 12);

            return flightTime.compareTo(timeCompare) >= 0;
        });
    }

    /**
     * 특정 시간 이전의 항공편 필터링
     */
    public Map<String, List<FlightInfoResponse>> filterBeforeTime(
            Map<String, List<FlightInfoResponse>> grouped, String beforeTime) {

        log.info("[TimeFilterAgent] {} 이전 시간 필터링 시작", beforeTime);

        String timeCompare = beforeTime.replace(":", "");

        return this.filter(grouped, flight -> {
            String flightTime = flight.departurePlanTime().substring(8, 12);

            return flightTime.compareTo(timeCompare) <= 0;
        });
    }

    /**
     * 공통 필터링 헬퍼
     */
    private Map<String, List<FlightInfoResponse>> filter(Map<String, List<FlightInfoResponse>> grouped,
                                                         Predicate<FlightInfoResponse> predicate) {

        // grouped.entrySet(): Map의 키-밸류 쌍 목록 {아시아나항공=[...], 대한항공=[...]}
        return grouped.entrySet().stream()
                // 각 항공사별로 항공편 목록 필터링
                .collect(Collectors.toMap(
                        Map.Entry::getKey, // 키는 그대로 (항공사명)
                        e -> e.getValue().stream()
                                .filter(predicate) // 조건에 맞는 항공편만
                                .toList()
                ))
                // 빈 리스트인 항공사 제거
                .entrySet().stream()
                .filter(e -> !e.getValue().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // Predicate<FlightInfoResponse>: 항공편 하나를 받아서 true|false 리턴하는 함수
        // "1440" >= "1400" -> true 이런 식으로
    }
}