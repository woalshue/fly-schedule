package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 항공편 검색 A2A 에이전트
 * 다른 에이전트와 협력해서 항공편 검색 (다른 에이전트 활용하여 파라미터 준비)
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FlightSearchAgent {

    private final ApiClientService apiClientService;
    private final DateParserAgent dateParserAgent;
    private final AirportCodeAgent airportCodeAgent;
    private final GroupingAgent groupingAgent;

    /**
     * 항공편 검색하여 항공사별로 그룹핑
     *
     * @param departure 출발 공항 이름
     * @param arrival 도착 공항 이름
     * @param date 날짜
     * @return 항공사별로 그룹핑된 항공편
     */
    public Map<String, List<FlightInfoResponse>> searchAndGroupByAirline(String departure, String arrival, String date) {

        log.info("[FlightSearchAgent] 항공편 검색 시작 (departure: {}, arrival: {}, date: {})", departure, arrival, date);

        log.info("[FlightSearchAgent] 단계 1: 날짜 파싱");
        String formattedDate = this.dateParserAgent.parseDate(date);
        log.info("[FlightSearchAgent] 날짜: {} -> {}", date, formattedDate);

        log.info("[FlightSearchAgent] 단계 2: 공항 코드 변환");
        String depCode = this.airportCodeAgent.getAirportCode(departure);
        String arrCode = this.airportCodeAgent.getAirportCode(arrival);
        log.info("[FlightSearchAgent] 출발: {} -> {}", departure, depCode);
        log.info("[FlightSearchAgent] 도착: {} -> {}", arrival, arrCode);

        log.info("[FlightSearchAgent] 단계 3: 항공편 API 호출");
        List<FlightInfoResponse> flightInfoResponseList = this.apiClientService.getFlightSchedule(depCode, arrCode, formattedDate);
        log.info("[FlightSearchAgent] {}편 조회 완료", flightInfoResponseList.size());

        log.info("[FlightSearchAgent] 단계 4: 항공사별 그룹핑");
        Map<String, List<FlightInfoResponse>> grouped = this.groupingAgent.groupByAirline(flightInfoResponseList);

        log.info("[FlightSearchAgent] 항공편 검색 완료 ({}개 항공사)", grouped.size());

        return grouped;
    }
}