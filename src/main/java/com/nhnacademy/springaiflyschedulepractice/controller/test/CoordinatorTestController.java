package com.nhnacademy.springaiflyschedulepractice.controller.test;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.orchestration.MultiAgentOrchestrator;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 파라미터 직접 넣는 테스트용
 */
@RestController
@RequestMapping("/api/coordinator")
@RequiredArgsConstructor
public class CoordinatorTestController {

    private final MultiAgentOrchestrator orchestrator;

    /**
     * 기본 검색 테스트
     * GET /api/coordinator/search?departure=광주&arrival=제주&date=내일
     */
    @GetMapping("/search")
    public String search(@RequestParam String departure,
                         @RequestParam String arrival,
                         @RequestParam String date) {

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateBasicSearch(departure, arrival, date);

        StringBuilder sb = new StringBuilder();
        sb.append("조율된 검색 결과:\n\n");

        result.forEach((airline, flights) -> {
            sb.append("[").append(airline).append("] - ").append(flights.size()).append("편\n");
            flights.forEach(f -> {
                sb.append("  ").append(f.flightId())
                        .append(" (").append(f.departurePlanTime())
                        .append(" → ").append(f.arrivalPlanTime())
                        .append(") ").append(f.economyCharge()).append("원\n");
            });
            sb.append("\n");
        });

        return sb.toString();
    }

    /**
     * 시간 이후 필터 테스트
     * GET /api/coordinator/search/time?departure=광주&arrival=제주&date=내일&afterTime=14:00
     */
    @GetMapping("/search/time/after")
    public String searchWithTimeAfterFilter(@RequestParam String departure,
                                            @RequestParam String arrival,
                                            @RequestParam String date,
                                            @RequestParam String afterTime) {

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateTimeAfterFilterSearch(departure, arrival, date, afterTime);

        return "시간 필터 결과 (" + afterTime + " 이후):\n\n" +
                result.values().stream()
                        .mapToInt(List::size)
                        .sum() + "편의 항공편이 있습니다.";
    }

    /**
     * 시간 이전 필터 테스트
     * GET /api/coordinator/search/time/before?departure=광주&arrival=제주&date=내일&beforeTime=14:00
     */
    @GetMapping("/search/time/before")
    public String searchWithTimeBeforeFilter(@RequestParam String departure,
                                             @RequestParam String arrival,
                                             @RequestParam String date,
                                             @RequestParam String beforeTime) {

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateTimeBeforeFilterSearch(departure, arrival, date, beforeTime);

        return "시간 필터 결과 (" + beforeTime + " 이전):\n\n" +
                result.values().stream()
                        .mapToInt(List::size)
                        .sum() + "편의 항공편이 있습니다.";
    }

    /**
     * 범위 가격 필터 테스트
     * GET /api/coordinator/search/price?departure=광주&arrival=제주&date=내일&minPrice=30000&maxPrice=70000
     */
    @GetMapping("/search/price/range")
    public String searchWithPriceRangeFilter(
            @RequestParam String departure,
            @RequestParam String arrival,
            @RequestParam String date,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice) {

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinatePriceRangeFilterSearch(departure, arrival, date, minPrice, maxPrice);

        return "가격 필터 결과 (" + minPrice + "~" + maxPrice + "원):\n\n" +
                result.values().stream()
                        .mapToInt(List::size)
                        .sum() + "편의 항공편이 있습니다.";
    }

    /**
     * 최소 가격 필터 테스트
     * GET /api/coordinator/search/price/min?departure=광주&arrival=제주&date=내일&minPrice=30000
     */
    @GetMapping("/search/price/min")
    public String searchWithMinPriceFilter(@RequestParam String departure,
                                           @RequestParam String arrival,
                                           @RequestParam String date,
                                           @RequestParam Integer minPrice) {

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateMinPriceFilterSearch(departure, arrival, date, minPrice);

        return "최소 가격 필터 결과 (" + minPrice + "원 이상):\n\n" +
                result.values().stream()
                        .mapToInt(List::size)
                        .sum() + "편의 항공편이 있습니다.";
    }

    /**
     * 최대 가격 필터 테스트
     * GET /api/coordinator/search/price/max?departure=광주&arrival=제주&date=내일&maxPrice=70000
     */
    @GetMapping("/search/price/max")
    public String searchWithMaxPriceFilter(@RequestParam String departure,
                                           @RequestParam String arrival,
                                           @RequestParam String date,
                                           @RequestParam Integer maxPrice) {

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateMaxPriceFilterSearch(departure, arrival, date, maxPrice);

        return "최대 가격 필터 결과 (" + maxPrice + "원 이하):\n\n" +
                result.values().stream()
                        .mapToInt(List::size)
                        .sum() + "편의 항공편이 있습니다.";
    }
}