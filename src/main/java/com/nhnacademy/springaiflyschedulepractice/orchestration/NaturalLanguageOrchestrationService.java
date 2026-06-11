package com.nhnacademy.springaiflyschedulepractice.orchestration;

import com.nhnacademy.springaiflyschedulepractice.agent.FlightSearchAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.PriceFilterAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.TimeFilterAgent;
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
 * LLM 파라미터 추출 + A2A 에이전트 조율
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NaturalLanguageOrchestrationService {

    private final LlmAnalysisService llmAnalysisService;
    private final FlightSearchAgent flightSearchAgent;
    private final TimeFilterAgent timeFilterAgent;
    private final PriceFilterAgent priceFilterAgent;

    /**
     * 자연어 메시지를 분석해서 항공편을 검색
     *
     * @param message 자연어 메시지
     * @return 항공사별 그룹핑된 항공편
     */
    public Map<String, List<FlightInfoResponse>> orchestrateFlightSearch(String message) {

        log.info("[NaturalLanguageOrchestrationService] 자연어 항공편 검색 시작");
        log.info("[NaturalLanguageOrchestrationService] 메시지: {}", message);

        // 단계 1: LLM으로 파라미터 추출
        log.info("[NaturalLanguageOrchestrationService] LLM 파라미터 추출");
        Map<String, Object> params = this.llmAnalysisService.extractFlightSearchParams(message);

        if (params.isEmpty()) {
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

        // 단계 3: FlightSearchAgent로 검색
        log.info("[NaturalLanguageOrchestrationService] 항공편 검색 (departure={}, arrival={}, date={})", departure, arrival, date);
        Map<String, List<FlightInfoResponse>> grouped = this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date);

        // 단계 4: 시간 필터링 (선택)
        if (Objects.nonNull(afterTime)) {
            log.info("[NaturalLanguageOrchestrationService] 시간 이후 필터링 ({})", afterTime);
            grouped = this.timeFilterAgent.filterAfterTime(grouped, afterTime);
        }
        if (Objects.nonNull(beforeTime)) {
            log.info("[NaturalLanguageOrchestrationService] 시간 이전 필터링 ({})", beforeTime);
            grouped = this.timeFilterAgent.filterBeforeTime(grouped, beforeTime);
        }

        // 단계 5: 가격 필터링 (선택)
        if (Objects.nonNull(minPrice) && Objects.nonNull(maxPrice)) {
            log.info("[NaturalLanguageOrchestrationService] 가격 범위 필터링 ({}~{}원)", minPrice, maxPrice);
            grouped = this.priceFilterAgent.filterByPriceRange(grouped, minPrice, maxPrice);
        } else if (Objects.nonNull(minPrice)) {
            log.info("[NaturalLanguageOrchestrationService] 최소 가격 필터링 ({}원 이상)", minPrice);
            grouped = this.priceFilterAgent.filterByMinPrice(grouped, minPrice);
        } else if (Objects.nonNull(maxPrice)) {
            log.info("[NaturalLanguageOrchestrationService] 최대 가격 필터링 ({}원 이하)", maxPrice);
            grouped = this.priceFilterAgent.filterByMaxPrice(grouped, maxPrice);
        }

        log.info("[NaturalLanguageOrchestrationService] 자연어 항공편 검색 완료 ({}개 항공사)", grouped.size());

        return grouped;
    }
}