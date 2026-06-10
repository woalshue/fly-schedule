package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.dto.response.AirlineInfoResponse;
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
 * 항공사 정보 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AirlineInfoTool {

    private final ApiClientService apiClientService;

    // {항공사명:ID} 캐싱
    private Map<String, String> airlineIdCache = new ConcurrentHashMap<>();

    /**
     * 전체 항공사 목록 조회
     */
    @Tool(description = """
            전체 항공사 목록을 조회합니다.
            국내 모든 항공사의 코드와 이름을 반환합니다.
            사용자가 '항공사 리스트', '어떤 항공사가 있어?' 등을 물을 때 사용합니다.
            """)
    public List<AirlineInfoResponse> getAirlineList() {

        log.info("[AirlineInfoTool] MCP Tool 호출: getAirlineList()");

        List<AirlineInfoResponse> airlineInfoResponseList = this.apiClientService.getAirlineList();

        // 캐싱 업데이트
        // 참조 교체는 airportCodeCache 필드자체를 새 객체로 바꾸는거라 다른 스레드가 이전 객체를 계속 바라볼 수가 있음
        // 새 HashMap으로 교체하는 순간 다른 스레드가 이전 참조 볼 수 있으므로 ConcurrentHashMap 유지하면서 덮어쓰기
        // 모든 스레드가 항상 같은 Map 인스턴스를 참조하니까 안전
        log.info("[AirlineInfoTool] API에서 가져온 데이터로 캐시를 업데이트합니다.");
        this.airlineIdCache.clear(); // 기존 맵 비우기
        this.airlineIdCache.putAll(airlineInfoResponseList.stream()
                .collect(Collectors.toMap(
                        AirlineInfoResponse::airlineName,
                        AirlineInfoResponse::airlineId
                )));

        // pretty printing 위해서
        String airlineMapStrForPrettyPrinting = this.airlineIdCache.entrySet().stream()
                        .map(e -> "  " + e.getKey() + " -> " + e.getValue())
                                .collect(Collectors.joining("\n"));

        log.info("[AirlineInfoTool] 항공사 {}개 캐싱 완료: \n{}", this.airlineIdCache.size(), airlineMapStrForPrettyPrinting);

        return airlineInfoResponseList;
    }

    /**
     * 항공사 이름으로 항공사 ID 조회
     */
    @Tool(description = """
            항공사 이름으로 항공사 ID를 조회합니다.
            항공사 이름을 입력하면 해당 항공사의 IATA 코드를 반환합니다. 
            지원하는 항공사: 대한항공, 아시아나항공, 제주항공, 에어부산, 에어서울, 진에어, 티웨이항공 등
            """)
    public String getAirlineId(@ToolParam(description = "항공사 이름 (예: 아시아나항공, 대한항공, 제주항공)") String airlineName) {

        log.info("[AirlineInfoTool] MCP Tool 호출: getAirlineId(airlineName={})", airlineName);

        // 캐시가 없으면 먼저 로드
        if (this.airlineIdCache.isEmpty()) { // ConcurrentHashMap으로 초기화 해 놨으니 null일수는 없음 (비었는지 체크)
            log.info("[AirlineInfoTool] 항공사 목록 캐시가 비어있습니다. API 호출하여 캐싱합니다.");
            this.getAirlineList();
        } else {
            log.info("[AirlineInfoTool] 항공사 목록 캐시가 이미 존재합니다. 캐시에서 조회합니다.");
        }

        String airlineId = this.airlineIdCache.get(airlineName);

        if (Objects.isNull(airlineId)) {
            log.warn("[AirlineInfoTool] 항공사 ID를 찾을 수 없습니다: {}", airlineName);
            return "알 수 없는 항공사입니다: " + airlineName;
        }

        log.info("[AirlineInfoTool] 항공사 ID 조회 결과 - airlineName: {}, airlineId: {}", airlineName, airlineId);
        return airlineId;
    }
}