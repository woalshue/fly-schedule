package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.AirportCodeAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.DateParserAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.GroupingAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 항공편 검색 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class FlightSearchTool {

    private final ApiClientService apiClientService;
    private final AirportCodeAgent airportCodeAgent;
    private final DateParserAgent dateParserAgent;
    private final GroupingAgent groupingAgent;

    /**
     * 항공편을 검색하여 항공사별로 그룹핑
     */
    @Tool(description = """
            항공편을 검색하여 항공사별로 그룹핑하여 반환합니다.
            출발 공항, 도착 공항, 날짜를 받아 항공사별로 정리된 항공편 목록을 제공합니다.
            날짜는 '내일', '모레', '2026-03-10' 형식을 지원합니다.
            빠른 응답을 위해 항공사별 최대 3편만 반환합니다.
            economyCharge(요금 정보)가 0(0원)인 경우 '요금 정보 없음'으로 표시하고 임의로 추측하지 마세요.
            """)
    public Map<String, List<FlightInfoResponse>> searchFlightsByAirline(
            @ToolParam(description = "출발 공항 이름 (예: 광주, 김포, 제주)") String departure,
            @ToolParam(description = "도착 공항 이름 (예: 제주, 김포, 부산)") String arrival,
            @ToolParam(description = "날짜 (예: 내일, 모레, 2026-03-10") String date) {

        log.info("[FlightSearchTool] MCP Tool 호출: searchFlightsByAirline(departure={}, arrival={}, date={})", departure, arrival, date);

        // 날짜 포맷 변환 ("내일" -> "20260310")
        String formattedDate = this.dateParserAgent.parseDate(date); // 위임

        // 공항 코드 변환 ("광주" -> "NAARKJJ")
        // AirportNotFoundException 터지면 ToolCallMonitoringAspect의 캐치 블락에서 ErrorHandlingCallback이 잡아서 메시지를 LLM에게 전달함
        String depAirportId = this.airportCodeAgent.getAirportCode(departure); // 위임
        String arrAirportId = this.airportCodeAgent.getAirportCode(arrival);

        // API 호출
        List<FlightInfoResponse> allFlights = this.apiClientService.getFlightSchedule(depAirportId, arrAirportId, formattedDate);

        // 항공사 별 그룹핑
        Map<String, List<FlightInfoResponse>> grouped = this.groupingAgent.groupByAirline(allFlights); // 위임

        // 항공사 별 최대 3편만 반환 (LLM 타임아웃 방지)
        Map<String, List<FlightInfoResponse>> limitedFlights = new HashMap<>();
        grouped.forEach((airline, flights) -> {
            if (flights.size() > 3) {
                limitedFlights.put(airline, flights.subList(0, 3));
            } else {
                limitedFlights.put(airline, flights);
            }
        });

        log.info("MCP Tool 응답: {}개 항공사, {}편",
                limitedFlights.size(),
                limitedFlights.values().stream().mapToInt(List::size).sum());

        return limitedFlights;
    }
}