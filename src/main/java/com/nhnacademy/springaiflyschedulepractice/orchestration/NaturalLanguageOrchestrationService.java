package com.nhnacademy.springaiflyschedulepractice.orchestration;

import com.nhnacademy.springaiflyschedulepractice.dto.flight.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.dto.request.FlightSearchRequest;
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
 * <p>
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
     * @param model   사용할 LLM 모델
     * @return 항공사 별 그룹핑된 항공편
     */
    public Map<String, List<FlightInfoResponse>> orchestrateFlightSearch(String message, String model) {

        log.info("[NaturalLanguageOrchestrationService] 자연어 항공편 검색 시작 - 메시지: {}, 모델: {}", message, model);

        // LLM으로 파라미터 추출
        log.info("[NaturalLanguageOrchestrationService] LLM 파라미터 추출");
        FlightSearchRequest request = this.llmAnalysisService.extractFlightSearchParams(message, model);

        // departure, arrival은 항공편 검색에 필수니까
        if (Objects.isNull(request)
                || Objects.isNull(request.departure()) || request.departure().isBlank()
                || Objects.isNull(request.arrival()) || request.arrival().isBlank()) {

            log.error("[NaturalLanguageOrchestrationService] 파라미터 추출 실패 또는 필수값 누락 - request: {}", request);
            return Map.of();
        }

        log.info("[NaturalLanguageOrchestrationService] 추출된 파라미터: {}", request);

        return this.multiAgentOrchestrator.coordinateComplexSearch(request);
    }
}