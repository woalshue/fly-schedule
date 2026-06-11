package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.orchestration.NaturalLanguageOrchestrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 자연어 항공편 검색 컨트롤러
 * LLM으로 파라미터 추출 + A2A 에이전트 조율
 */
@RestController
@RequestMapping("/api/nl-search")
@RequiredArgsConstructor
@Slf4j
public class NaturalLanguageSearchController {

    private final NaturalLanguageOrchestrationService service;

    /**
     * 자연어 항공편 검색
     * POST /api/nl-search/search
     * Body: {"message": "내일 오후 2시 이후 광주에서 제주로 가는 항공편 알려줘"}
     */
    @PostMapping("/search")
    public Map<String, Object> search(@RequestBody Map<String, String> request) {

        String message = request.get("message");

        if (Objects.isNull(message) || message.isBlank()) {
            return Map.of(
                    "success", false,
                    "message", "메시지를 입력해주세요."
            );
        }

        log.info("[NaturalLanguageOrcheestrationService] 자연어 검색 요청: {}", message);

        Map<String, List<FlightInfoResponse>> result = this.service.orchestrateFlightSearch(message);

        if (result.isEmpty()) {
            return Map.of(
                    "success", false,
                    "message", "항공편을 찾을 수 없습니다."
            );
        }

        return Map.of(
                "success", true,
                "message", "검색 완료",
                "data", result
        );
    }
}