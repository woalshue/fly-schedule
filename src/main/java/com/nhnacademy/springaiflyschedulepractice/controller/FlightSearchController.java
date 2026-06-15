package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.dto.request.FlightSearchRequest;
import com.nhnacademy.springaiflyschedulepractice.dto.flight.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightSearchResponse;
import com.nhnacademy.springaiflyschedulepractice.orchestration.MultiAgentOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Spring AI 없이 그냥 MVC
 * 폼 기반 항공편 검색 컨트롤러
 * LLM 없이 사용자가 직접 선택한 파라미터로 검색
 * (NaturalLanguageOrchestrationService에서 LLM 파싱하는 부분만 빼고, 폼 파라미터를 직접 MultiAgentOrchestrator에 넘기는 것임)
 */
@RestController
@RequestMapping("/api/flight-search")
@RequiredArgsConstructor
@Slf4j
public class FlightSearchController {

    private final MultiAgentOrchestrator multiAgentOrchestrator;

    /**
     * 폼 기반 항공편 검색
     */
    @PostMapping("/search")
    public ResponseEntity<FlightSearchResponse> search(@RequestBody FlightSearchRequest request) {

        log.info("[FlightSearchController] 폼 기반 검색 요청 - departure: {}, arrival: {}, date: {}, afterTime: {}, beforeTime: {}, minPrice: {}, maxPrice: {}",
                request.departure(), request.arrival(), request.date(), request.afterTime(), request.beforeTime(), request.minPrice(), request.maxPrice());

        Map<String, List<FlightInfoResponse>> result = this.multiAgentOrchestrator.coordinateComplexSearch(request);

        if (result.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new FlightSearchResponse(false, "항공편을 찾을 수 없습니다", null));
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new FlightSearchResponse(true, "검색완료", result));
    }
}