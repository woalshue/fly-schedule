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
 * 여러 에이전트를 조율하여 항공편 검색 및 추천 작업 수행
 * 예외 발생 시 예외가 GlobalExceptionHandler로 전파됨
 *
 * View에서 자연어 입력만 받으면 NaturalLanguageOrchestrationService가 에이전트 직접 조율하니까 필요 x (CoordinatorTestController에서만 사용)
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MultiAgentOrchestrator {

    private final FlightSearchAgent flightSearchAgent;
    private final TimeFilterAgent timeFilterAgent;
    private final PriceFilterAgent priceFilterAgent;

    /**
     * 기본 항공편 검색 조율
     */
    public Map<String, List<FlightInfoResponse>> coordinateBasicSearch(String departure, String arrival, String date) {

        log.info("[MultiAgentOrchestrator] 기본 검색 조율 시작");
        Map<String, List<FlightInfoResponse>> result = this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date);
        log.info("[MultiAgentOrchestrator] 기본 검색 조율 완료");

        return result;
    }

    /**
     * 시간 이후 필터 검색 조율
     */
    public Map<String, List<FlightInfoResponse>> coordinateTimeAfterFilterSearch(String departure, String arrival, String date, String afterTime) {

        log.info("[MultiAgentOrchestrator] 시간 이후 필터 검색 조율 시작");
        log.info("[MultiAgentOrchestrator] 시간 조건: {} 이후", afterTime);

        // 시간 필터링
        Map<String, List<FlightInfoResponse>> filtered = this.timeFilterAgent.filterAfterTime(this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date), afterTime);

        log.info("[MultiAgentOrchestrator] 시간 이후 필터 검색 조율 완료");

        return filtered;
    }

    /**
     * 시간 이전 필터 검색 조율
     */
    public Map<String, List<FlightInfoResponse>> coordinateTimeBeforeFilterSearch(String departure, String arrival, String date, String beforeTime) {

        log.info("[MultiAgentOrchestrator] 시간 이전 필터 검색 조율 시작");
        log.info("[MultiAgentOrchestrator] 시간 조건: {} 이전", beforeTime);

        // 시간 필터링
        Map<String, List<FlightInfoResponse>> filtered = this.timeFilterAgent.filterBeforeTime(this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date), beforeTime);

        log.info("[MultiAgentOrchestrator] 시간 이전 필터 검색 조율 완료");

        return filtered;
    }

    /**
     * 범위 가격 필터 검색 조율
     */
    public Map<String, List<FlightInfoResponse>> coordinatePriceRangeFilterSearch(String departure, String arrival, String date, Integer minPrice, Integer maxPrice) {

        log.info("[MultiAgentOrchestrator] 범위 가격 필터 검색 조율 시작");
        log.info("[MultiAgentOrchestrator] 가격 조건: {} ~ {}원", minPrice, maxPrice);

        // 가격 필터링
        Map<String, List<FlightInfoResponse>> filtered = this.priceFilterAgent.filterByPriceRange(this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date), minPrice, maxPrice);

        log.info("[MultiAgentOrchestrator] 범위 필터 검색 조율 완료");

        return filtered;
    }

    /**
     * 최소 가격 필터 검색 조율
     */
    public Map<String, List<FlightInfoResponse>> coordinateMinPriceFilterSearch(String departure, String arrival, String date, Integer minPrice) {

        log.info("[MultiAgentOrchestrator] 최소 가격 필터 검색 조율 시작 ({}원 이상)", minPrice);

        // 가격 필터링
        Map<String, List<FlightInfoResponse>> filtered =  this.priceFilterAgent.filterByMinPrice(this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date), minPrice);

        log.info("[MultiAgentOrchestrator] 최소 가격 필터 검색 조율 완료");

        return filtered;
    }

    /**
     * 최대 가격 필터 검색 조율
     */
    public Map<String, List<FlightInfoResponse>> coordinateMaxPriceFilterSearch(String departure, String arrival, String date, Integer maxPrice) {

        log.info("[MultiAgentOrchestrator] 최대 가격 필터 검색 조율 시작 ({}원 이하)", maxPrice);

        // 가격 필터링
        Map<String, List<FlightInfoResponse>> filtered =  this.priceFilterAgent.filterByMaxPrice(this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date), maxPrice);

        log.info("[MultiAgentOrchestrator] 최대 가격 필터 검색 조율 완료");

        return filtered;
    }

    /**
     * 복합 조건 메서드
     */
    public Map<String, List<FlightInfoResponse>> coordinateComplexSearch(String departure, String arrival, String date, String afterTime, String beforeTime, Integer minPrice, Integer maxPrice) {

        log.info("[MultiAgentOrchestrator] 복합 조건 검색 조율 시작 (departure={}, arrival={}, date={}, afterTime={}, beforeTime={}, minPrice={}, maxPrice={})", departure, arrival, date, afterTime, beforeTime, minPrice, maxPrice);

        Map<String, List<FlightInfoResponse>> result = this.flightSearchAgent.searchAndGroupByAirline(departure, arrival, date); // 항공편 검색하여 항공사별로 그룹핑

        if(Objects.nonNull(afterTime)) {
            log.info("[MultiAgentOrchestrator] 시간 이후 필터링 ({} 이후)", afterTime);
            result = this.timeFilterAgent.filterAfterTime(result, afterTime);
        }

        if(Objects.nonNull(beforeTime)) {
            log.info("[MultiAgentOrchestrator] 시간 이전 필터링 ({} 이전)", beforeTime);
            result = this.timeFilterAgent.filterBeforeTime(result, beforeTime);
        }

        if(Objects.nonNull(minPrice) && Objects.nonNull(maxPrice)) {
            log.info("[MultiAgentOrchestrator] 가격 범위 필터링 ({}원 ~ {}원)", minPrice, maxPrice);
            result = this.priceFilterAgent.filterByPriceRange(result, minPrice, maxPrice);
        } else if(Objects.nonNull(minPrice)) {
            log.info("[MultiAgentOrchestrator] 최소 가격 필터링 ({}원 이상)", minPrice);
            result = this.priceFilterAgent.filterByMinPrice(result, minPrice);
        } else if(Objects.nonNull(maxPrice)) {
            log.info("[MultiAgentOrchestrator] 최대 가격 필터링 ({}원 이하)", maxPrice);
            result = this.priceFilterAgent.filterByMaxPrice(result, maxPrice);
        }

        log.info("[MultiAgentOrchestrator] 복합 조건 검색 조율 완료 ({}개 항공사)", result.size());

        return result;
    }
}