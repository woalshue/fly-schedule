package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.*;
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
import java.util.Objects;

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
    private final TimeFilterAgent timeFilterAgent;
    private final PriceFilterAgent priceFilterAgent;
    private final GroupingAgent groupingAgent;

    /**
     * 항공편을 검색하여 항공사별로 그룹핑
     */
    @Tool(description = """
            항공편을 검색하여 항공사별로 그룹핑하여 반환합니다.
            출발 공항, 도착 공항, 날짜는 필수입니다.
            날짜는 '내일', '모레', '2026-03-10' 형식을 지원합니다.
            afterTime: 특정 시간 이후 항공편만 필터링 (예: 14:00), 필요 없으면 null
            beforeTime: 특정 시간 이전 항공편만 필터링 (예: 18:00), 필요 없으면 null
            minPrice: 최소 가격 필터 (예: 30000), 필요 없으면 null
            maxPrice: 최대 가격 필터 (예: 70000), 필요 없으면 null
            economyCharge가 0인 경우 '요금 정보 없음'으로 표시하고 임의로 추측하지 마세요.
            """)
    public Map<String, List<FlightInfoResponse>> searchFlightsByAirline(
            @ToolParam(description = "출발 공항 이름 (예: 광주, 김포, 제주)") String departure,
            @ToolParam(description = "도착 공항 이름 (예: 제주, 김포, 부산)") String arrival,
            @ToolParam(description = "날짜 (예: 내일, 모레, 2026-03-10)") String date,
            @ToolParam(description = "이 시간 이후 항공편만 (예: 14:00), 없으면 null") String afterTime,
            @ToolParam(description = "이 시간 이전 항공편만 (예: 18:00), 없으면 null") String beforeTime,
            @ToolParam(description = "최소 가격 (예: 30000), 없으면 null") Integer minPrice,
            @ToolParam(description = "최대 가격 (예: 70000), 없으면 null") Integer maxPrice) {

        log.info("[FlightSearchTool] searchFlightsByAirline(departure={}, arrival={}, date={}, afterTime={}, beforeTime={}, minPrice={}, maxPrice={})",
                departure, arrival, date, afterTime, beforeTime, minPrice, maxPrice);

        // 날짜 포맷 변환 ("내일" -> "20260310")
        String formattedDate = this.dateParserAgent.parseDate(date); // 위임

        // 공항 코드 변환 ("광주" -> "NAARKJJ")
        // AirportNotFoundException 터지면 ToolCallMonitoringAspect의 캐치 블락에서 ErrorHandlingCallback이 잡아서 메시지를 LLM에게 전달함
        String depAirportId = this.airportCodeAgent.getAirportCode(departure); // 위임
        String arrAirportId = this.airportCodeAgent.getAirportCode(arrival);

        // API 호출
        List<FlightInfoResponse> allFlights = this.apiClientService.getFlightSchedule(depAirportId, arrAirportId, formattedDate);

        // 항공사 별 그룹핑
        Map<String, List<FlightInfoResponse>> grouped = this.groupingAgent.groupByAirline(allFlights);

        // 시간 필터 (선택적)
        if (Objects.nonNull(afterTime)) {
            grouped = this.timeFilterAgent.filterAfterTime(grouped, afterTime);
        }
        if (Objects.nonNull(beforeTime)) {
            grouped = this.timeFilterAgent.filterBeforeTime(grouped, beforeTime);
        }

        // 가격 필터 (선택적)
        if (Objects.nonNull(minPrice) && Objects.nonNull(maxPrice)) {
            grouped = this.priceFilterAgent.filterByPriceRange(grouped, minPrice, maxPrice);
        } else if (Objects.nonNull(minPrice)) {
            grouped = this.priceFilterAgent.filterByMinPrice(grouped, minPrice);
        } else if (Objects.nonNull(maxPrice)) {
            grouped = this.priceFilterAgent.filterByMaxPrice(grouped, maxPrice);
        }

        // 항공사 별 최대 3편만 반환 (LLM 타임아웃 방지)
        Map<String, List<FlightInfoResponse>> limitedFlights = new HashMap<>();
        grouped.forEach((airline, flights) -> {
            if (flights.size() > 3) {
                limitedFlights.put(airline, flights.subList(0, 3));
            } else {
                limitedFlights.put(airline, flights);
            }
        });

        log.info("[FlightSearchTool] MCP Tool 응답: {}개 항공사, {}편",
                limitedFlights.size(),
                limitedFlights.values().stream().mapToInt(List::size).sum());

        return limitedFlights;
    }
}