package com.nhnacademy.springaiflyschedulepractice.orchestration;

import com.nhnacademy.springaiflyschedulepractice.agent.FlightSearchAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.PriceFilterAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.TimeFilterAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 여러 에이전트를 조율
 * 예외 발생 시 예외가 GlobalExceptionHandler로 전파됨
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MultiAgentOrchestrator {

    private final FlightSearchAgent flightSearchAgent;
    private final TimeFilterAgent timeFilterAgent;
    private final PriceFilterAgent priceFilterAgent;

    /**
     * 복합 조건 검색 조율기 (파라미터 null 받을 수 있음)
     */
    public Map<String, List<FlightInfoResponse>> coordinateComplexSearch(String departure, String arrival, String date, String afterTime, String beforeTime, Integer minPrice, Integer maxPrice) {

        log.info("[MultiAgentOrchestrator] 복합 조건 검색 조율 시작 (departure={}, arrival={}, date={}, afterTime={}, beforeTime={}, minPrice={}, maxPrice={})", departure, arrival, date, afterTime, beforeTime, minPrice, maxPrice);

        Map<String, List<FlightInfoResponse>> result = this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date); // 항공편 검색하여 항공사별로 그룹핑

        if (Objects.nonNull(afterTime)) {
            log.info("[MultiAgentOrchestrator] 시간 이후 필터링 ({} 이후)", afterTime);
            result = this.timeFilterAgent.filterAfterTime(result, afterTime);
        }

        if (Objects.nonNull(beforeTime)) {
            log.info("[MultiAgentOrchestrator] 시간 이전 필터링 ({} 이전)", beforeTime);
            result = this.timeFilterAgent.filterBeforeTime(result, beforeTime);
        }

        if (Objects.nonNull(minPrice) && Objects.nonNull(maxPrice)) {
            log.info("[MultiAgentOrchestrator] 가격 범위 필터링 ({}원 ~ {}원)", minPrice, maxPrice);
            result = this.priceFilterAgent.filterByPriceRange(result, minPrice, maxPrice);
        } else if (Objects.nonNull(minPrice)) {
            log.info("[MultiAgentOrchestrator] 최소 가격 필터링 ({}원 이상)", minPrice);
            result = this.priceFilterAgent.filterByMinPrice(result, minPrice);
        } else if (Objects.nonNull(maxPrice)) {
            log.info("[MultiAgentOrchestrator] 최대 가격 필터링 ({}원 이하)", maxPrice);
            result = this.priceFilterAgent.filterByMaxPrice(result, maxPrice);
        }

        log.info("[MultiAgentOrchestrator] 복합 조건 검색 조율 완료 ({}개 항공사)", result.size());

        return result;
    }
}