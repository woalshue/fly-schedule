package com.nhnacademy.springaiflyschedulepractice.orchestration;

import com.nhnacademy.springaiflyschedulepractice.dto.request.FlightSearchRequest;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.LlmAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 자연어 항공편 검색 오케스트레이션 서비스
 * LLM 파라미터 추출 + A2A 에이전트 조율 위임
 *
 * LlmAnalysisService: 자연어 -> 파라미터 (파라미터 추출)
 * MultiAgentOrchestrator: 에이전트들 조율 위임
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NaturalLanguageOrchestrationService {

    private final LlmAnalysisService llmAnalysisService;
    private final MultiAgentOrchestrator multiAgentOrchestrator; // 에이전트 직접 주입하지 않고 위임 (내부적으로 에이전트 3개 들고 있음)

    /**
     * 자연어 메시지를 분석해서 항공편을 검색
     *
     * @param message 자연어 메시지
     * @param model 사용할 LLM 모델
     * @return 항공사 별 그룹핑된 항공편
     */
    public Map<String, List<FlightInfoResponse>> orchestrateFlightSearch(String message, String model) {

        log.info("[NaturalLanguageOrchestrationService] 자연어 항공편 검색 시작 - 메시지: {}, 모델: {}", message, model);

        // 단계 1: LLM으로 파라미터 추출
        log.info("[NaturalLanguageOrchestrationService] LLM 파라미터 추출");
        Map<String, Object> params = this.llmAnalysisService.extractFlightSearchParams(message, model);

        if (Objects.isNull(params) || params.isEmpty()) {
            log.error("[NaturalLanguageOrchestrationService] 파라미터 추출 실패");
            return Map.of(); // 빈 Map 리턴
        }

        log.info("[NaturalLanguageOrchestrationService] 추출된 파라미터: {}", params);

        // 단계 2: 파라미터 추출
        String departure = (String) params.get("departure");
        String arrival = (String) params.get("arrival");
        String date = (String) params.getOrDefault("date", "내일");
        String afterTime = (String) params.get("afterTime");
        String beforeTime = (String) params.get("beforeTime");
        Integer minPrice = Objects.nonNull(params.get("minPrice"))
                ? ((Number) params.get("minPrice")).intValue()
                : null;
        Integer maxPrice = Objects.nonNull(params.get("maxPrice"))
                ? ((Number) params.get("maxPrice")).intValue()
                : null;

        FlightSearchRequest request = new FlightSearchRequest(departure, arrival, date, afterTime, beforeTime, minPrice, maxPrice);

        return this.multiAgentOrchestrator.coordinateComplexSearch(request);
    }
}