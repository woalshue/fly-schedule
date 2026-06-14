package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.dto.request.NaturalLanguageRequest;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.dto.response.NaturalLanguageResponse;
import com.nhnacademy.springaiflyschedulepractice.orchestration.NaturalLanguageOrchestrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * HTTP 진입점 (엔드포인트)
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
     * Body:
     * {
     * "message": "내일 오후 2시 이후 광주에서 제주로 가는 항공편 알려줘",
     * "model": "ollama"
     * }
     */
    @PostMapping("/search")
    public ResponseEntity<NaturalLanguageResponse> search(@RequestBody NaturalLanguageRequest request) {

        String message = request.message();
        String model = Objects.requireNonNullElse(request.model(), "ollama"); // 기본값 Ollama

        if (Objects.isNull(message) || message.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new NaturalLanguageResponse(false, "메시지를 입력해주세요", null));
        }

        log.info("[NaturalLanguageSearchController] 자연어 검색 요청: {}", message);

        Map<String, List<FlightInfoResponse>> result = this.service.orchestrateFlightSearch(message, model);

        if (result.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new NaturalLanguageResponse(false, "항공편을 찾을 수 없습니다", null));
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new NaturalLanguageResponse(true, "검색 완료", result));
    }
}