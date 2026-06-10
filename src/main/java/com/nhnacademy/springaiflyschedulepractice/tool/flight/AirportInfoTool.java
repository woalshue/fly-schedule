package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.dto.response.AirportInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 공항 정보 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AirportInfoTool {

    private final ApiClientService apiClientService;

    // {공항명:코드} 캐싱
    private Map<String, String> airportCodeCache = new ConcurrentHashMap<>();

    /**
     * 전체 공항 목록 조회
     */
    @Tool(description = """
            전체 공항 목록을 조회합니다.
            국내 모든 공항의 코드와 이름을 반환합니다.
            사용자가 '공항 리스트', '공항 목록', '어느 공항이 있어?' 등을 물을 때 사용합니다.
            """)
    public List<AirportInfoResponse> getAirportList() {

        log.info("[AirportInfoTool] MCP Tool 호출: getAirportList()");

        List<AirportInfoResponse> airportInfoResponseList = this.apiClientService.getAirportList();

        // 캐싱 업데이트
        // 참조 교체는 airportCodeCache 필드자체를 새 객체로 바꾸는거라 다른 스레드가 이전 객체를 계속 바라볼 수가 있음
        // 새 HashMap으로 교체하는 순간 다른 스레드가 이전 참조 볼 수 있으므로 ConcurrentHashMap 유지하면서 덮어쓰기
        // 모든 스레드가 항상 같은 Map 인스턴스를 참조하니까 안전
        log.info("[AirportInfoTool] API에서 가져온 데이터로 공항 목록 캐시를 업데이트합니다.");
        this.airportCodeCache.clear(); // 기존 맵 비우기
        this.airportCodeCache.putAll(airportInfoResponseList.stream() // 기존 맵에 새 데이터 넣기
                .collect(Collectors.toMap(
                        AirportInfoResponse::airportName,
                        AirportInfoResponse::airportId
                )));

        // pretty printing 위해서
        String airportMapStrForPrettyPrinting = this.airportCodeCache.entrySet().stream()
                .map(e -> "  " + e.getKey() + " -> " + e.getValue())
                .collect(Collectors.joining("\n"));

        log.info("[AirportInfoTool] 공항 {}개 캐싱 완료: \n{}", this.airportCodeCache.size(), airportMapStrForPrettyPrinting);


        return airportInfoResponseList;
    }

    /**
     * 공항 이름으로 공항 코드 조회
     */
    @Tool(description = """
            공항 이름으로 공항 코드를 조회합니다.
            공항 이름을 입력하면 해당 공항의 IATA 코드를 반환합니다.
            지원하는 공항: 김포, 인천, 김해, 광주, 제주, 대구, 청주, 양양, 울산, 여수, 사천, 무안 등
            """)
    public String getAirportCode(@ToolParam(description = "공항 이름 (예: 광주, 김포, 제주)") String airportName) {

        log.info("[AirportInfoTool] MCP Tool 호출: getAirportCode(airportName={})", airportName);

        // 캐시가 없으면 먼저 로드
        if (this.airportCodeCache.isEmpty()) { // ConcurrentHashMap으로 초기화 해 놨으니 null일수는 없음 (비었는지 체크)
            log.info("[AirportInfoTool] 공항 목록 캐시가 비어있습니다. API 호출하여 캐싱합니다.");
            this.getAirportList();
        } else {
            log.info("[AirportInfoTool] 공항 목록 캐시가 이미 존재합니다. 캐시에서 조회합니다.");
        }

        String airportCode = this.airportCodeCache.get(airportName);

        if (Objects.isNull(airportCode)) {
            log.warn("[AirportInfoTool] 공항 코드를 찾을 수 없습니다: {}", airportName);
            return "알 수 없는 공항입니다: " + airportName;
        }

        log.info("[AirportInfoTool] 공항 코드 조회 결과 - airportName: {}, airportCode = {}", airportName, airportCode);
        return airportCode;
    }
}