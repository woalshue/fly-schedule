package com.nhnacademy.springaiflyschedulepractice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * LLM을 통한 자연어 파라미터 추출 서비스
 * Tool Calling 없이 LLM을 파라미터 추출기로만 사용하는 형식임
 */
@Service
@Slf4j
public class LlmAnalysisService {

    private final ChatClient pureChatClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 모델 갈아끼우고 싶으면 퀄리파이어만 바꿔주면 됨
    public LlmAnalysisService(@Qualifier("geminiPureChatClient") ChatClient pureChatClient) {
        this.pureChatClient = pureChatClient;
    }


    public Map<String, Object> extractFlightSearchParams(String message) {

        log.info("[LlmAnalysisService] 파라미터 추출 시작: {}", message);

        String systemPrompt = """
                너는 항공편 검색 파라미터 추출 전문가야.
                
                사용자 메시지에서 다음 파라미터를 추출해서 JSON 형식으로만 반환해줘:
                - departure: 출발 공항 이름 (예: "광주", "김포", "제주")
                - arrival: 도착 공항 이름 (예: "제주", "김포", "부산")
                - date: 날짜 (예: "내일", "모레", "2026-03-10")
                - afterTime: "이후" 시간 조건 (예: "14:00")
                - beforeTime: "이전" 시간 조건 (예: "18:00")
                - minPrice: 최소 가격 (숫자만, 예: 30000)
                - maxPrice: 최대 가격 (숫자만, 예: 70000)
                
                파라미터가 없으면 null로 설정해줘.
                반드시 유효한 JSON만 반환해줘. 마크다운 코드블록 없이 순수 JSON만.
                """;

        try {
            String response = this.pureChatClient.prompt()
                    .system(systemPrompt)
                    .user(message)
                    .call()
                    .content();

            log.info("[LlmAnalysisService] LLM 응답: {}", response);

            // JSON 파싱
            Map<String, Object> params = this.objectMapper.readValue(
                    response,
                    new TypeReference<Map<String, Object>>() {
                    }
            );

            log.info("[LlmAnalysisService] 추출된 파라미터: {}", params);

            return params;
        } catch (Exception e) {
            log.error("[LlmAnalysisService] 파라미터 추출 실패", e);
            return Map.of(); // 빈 Map 리턴
        }
    }
}