package com.nhnacademy.springaiflyschedulepractice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.springaiflyschedulepractice.dto.request.FlightSearchRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * LLM을 통해 자연어에서 파라미터를 추출하는 서비스
 * Tool Calling 없이 LLM을 파라미터 추출기로만 사용하는 형식
 * <p>
 * Tool Calling 방식과 다르게, 오케스트레이션 방식은 LLM이 직접 Tool 호출하지 않음
 * 대신, LLM에게 '이 문장에서 검색 조건을 제이슨으로 뽑아줘' 라고 요청
 * -> LLM이 제이슨으로 응답 {"departure": "광주", "arrival": "제주", ...}
 * -> 그 제이슨을 파싱해서 Java 코드가 직접 에이전트들을 조율
 * <p>
 * 즉, LLM은 '자연어 -> 파라미터' 변환기로만 쓰임
 */
@Service
@Slf4j
public class LlmAnalysisService {

    /**
     * Pure ChatClient가 필요한 이유:
     * 일반 gemini, ollama ChatClient는 Tool이 등록돼 있음
     * -> LLM한테 JSON만 주라고 시켜도 중간에 막 Tool을 호출하려고 시도할 수 있음
     * -> 그러면 파라미터 추출이라는 단순한 작업이 복잡해짐
     * -> 그래서 Tool도 없고 대화 메모리도 없는 퓨어한 클라이언트 따로 만들었음
     * (오직 시스템 프롬프트로 시킨 작업(제이슨 추출)만 하도록)
     */
    private final ChatClient ollamaPureChatClient;
    private final ChatClient geminiPureChatClient;

    // 모델 갈아끼우고 싶으면 퀄리파이어만 바꿔주면 됨
    public LlmAnalysisService(@Qualifier("geminiPureChatClient") ChatClient geminiPureChatClient,
                              @Qualifier("ollamaPureChatClient") ChatClient ollamaPureChatClient) {

        this.ollamaPureChatClient = ollamaPureChatClient;
        this.geminiPureChatClient = geminiPureChatClient;
    }

    public FlightSearchRequest extractFlightSearchParams(String message, String model) {

        /**
         * 사용자가 오케스트레이션 방식을 사용하고자 할 때에도 모델을 선택할 수 있도록 하기 위해
         */
        ChatClient client = "ollama".equals(model)
                ? this.ollamaPureChatClient
                : this.geminiPureChatClient;

        log.info("[LlmAnalysisService] 파라미터 추출 시작 (message: {}, model: {})", message, model);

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
                """;

        try {
            FlightSearchRequest request = client.prompt()
                    .system(systemPrompt)
                    .user(message)
                    .call()
                    .entity(FlightSearchRequest.class);

            log.info("[LlmAnalysisService] 추출된 파라미터: {}", request);

            return request;
        } catch (Exception e) {
            log.error("[LlmAnalysisService] 파라미터 추출 실패", e);
            return null;
        }
    }
}