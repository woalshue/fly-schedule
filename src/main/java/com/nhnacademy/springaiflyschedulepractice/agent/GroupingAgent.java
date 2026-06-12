package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 그룹핑 A2A 에이전트
 * 항공편을 다양한 기준으로 그룹핑
 */
@Service
@Slf4j
public class GroupingAgent {

    /**
     * 항공사별로 항공편 그룹핑
     *
     * @param flightInfoResponseList 항공편 목록
     * @return 항공사별로 그룹핑된 항공편
     */
    public Map<String, List<FlightInfoResponse>> groupByAirline(List<FlightInfoResponse> flightInfoResponseList) {

        if (Objects.isNull(flightInfoResponseList) || flightInfoResponseList.isEmpty()) {
            log.info("[GroupingAgent] 항공편 목록이 null이거나 비어있습니다.");
            return Map.of();
        }

        log.info("[GroupingAgent] 항공사별 그룹핑 시작 ({}편)", flightInfoResponseList.size());

        Map<String, List<FlightInfoResponse>> grouped = flightInfoResponseList.stream()
                .collect(Collectors.groupingBy(FlightInfoResponse::airlineName));

        grouped.forEach((airline, flightInfoResponses) -> {
            log.info("[GroupingAgent] {}: {}편", airline, flightInfoResponses.size());
        });

        log.info("[GroupingAgent] 그룹핑 완료 ({}개 항공사)", grouped.size());

        return grouped;
    }

    /**
     * 시간대별로 항공편 그룹핑
     * departurePlanTime 형식: YYYYMMDDHHMI (예: 202606111000)
     *
     * @param flightInfoResponseList 항공편 목록
     * @return 시간대별로 그룹핑된 항공편
     */
    public Map<String, List<FlightInfoResponse>> groupByTimeSlot(List<FlightInfoResponse> flightInfoResponseList) {

        if (Objects.isNull(flightInfoResponseList) || flightInfoResponseList.isEmpty()) {
            log.info("[GroupingAgent] 항공편 목록이 null이거나 비어있습니다.");
            return Map.of();
        }

        log.info("[GroupingAgent] 시간대별 그룹핑 시작 ({}편)", flightInfoResponseList.size());

        return flightInfoResponseList.stream()
                .collect(Collectors.groupingBy(flightInfoResponse -> {

                    // YYYYMMDDHHMI에서 HH 추출 (인덱스 8 ~ 10)
                    int hour = Integer.parseInt(flightInfoResponse.departurePlanTime().substring(8, 10));

                    if (hour < 12) {
                        return "오전";
                    } else if (hour < 18) {
                        return "오후";
                    } else {
                        return "저녁";
                    }
                }));
    }
}