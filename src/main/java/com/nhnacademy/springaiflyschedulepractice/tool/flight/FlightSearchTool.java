package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.AirportCodeAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.exception.AirportNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 항공편 검색 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class FlightSearchTool {

    private final ApiClientService apiClientService;
    private final AirportCodeAgent airportCodeAgent;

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
        String formattedDate = this.parseDate(date);


        // 공항 코드 변환 ("광주" -> "NAARKJJ")
        // AirportNotFoundException 터지면 ToolCallMonitoringAspect의 캐치 블락에서 ErrorHandlingCallback이 잡아서 메시지를 LLM에게 전달함
        String depAirportId = this.airportCodeAgent.getAirportCode(departure);
        String arrAirportId = this.airportCodeAgent.getAirportCode(arrival);

        // API 호출
        List<FlightInfoResponse> allFlights = this.apiClientService.getFlightSchedule(depAirportId, arrAirportId, formattedDate);

        // 항공사 별 그룹핑
        Map<String, List<FlightInfoResponse>> groupedFlights = allFlights.stream()
                .collect(Collectors.groupingBy(FlightInfoResponse::airlineName));

        // 항공사 별 최대 3편만 반환 (LLM 타임아웃 방지)
        Map<String, List<FlightInfoResponse>> limitedFlights = new HashMap<>();
        groupedFlights.forEach((airline, flights) -> {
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

    /**
     * 날짜 포맷 변환 헬퍼
     * 별도의 Tool로 빼는 것이 옳을까 생각했지만, 빼지 않음
     * 그 이유는, parseDate는 FlightSearchTool 내부에서만 쓰는 헬퍼이고 LLM이 직접 호출할 필요가 없음.
     * 그리고 이미 DateTimeTool이 별도로 있음. Tool이 너무 잘게 쪼개지면 LLM이 여러 번 Tool을 호출해야 해서 응답이 느려질 수 있음
     */
    private String parseDate(String date) {

        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

        if ("내일".equals(date)) {
            return today.plusDays(1).format(formatter);
        } else if ("모레".equals(date)) {
            return today.plusDays(2).format(formatter);
        } else if (date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return date.replace("-", "");
        } else {
            return today.format(formatter);
        }
    }
}