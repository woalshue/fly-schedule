package com.nhnacademy.springaiflyschedulepractice.dto.response;

/**
 * 챗봇 응답 DTO
 * /api/chat/ollama, /api/chat/gemini (Tool Calling 방식) 에서 응답으로 사용
 */
public record ChatResponse(
        String conversationId, // 대화 세션 ID (대화 기록 유지 위해 다음 요청에 그대로 전달)
        String answer // LLM이 생성한 자연어 응답
) {
}