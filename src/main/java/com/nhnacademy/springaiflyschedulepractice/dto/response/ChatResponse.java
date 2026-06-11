package com.nhnacademy.springaiflyschedulepractice.dto.response;

/**
 * 응답 디티오
 */
public record ChatResponse(
        String conversationId,
        String answer
) {
}