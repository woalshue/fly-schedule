package com.nhnacademy.springaiflyschedulepractice.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 대화 세션 도메인
 */
public record Conversation(

        String conversationId, // 대화 ID
        String title, // 대화 제목 (첫 번째 메시지 기반으로)
        LocalDateTime createdAt, // 생성 시간
        LocalDateTime updatedAt, // 마지막 업데이트 시간
        List<ConversationMessage> messages // 메시지 목록
) {
    public static Conversation create(String conversationId, String firstMessage) {

        return new Conversation(
                conversationId,
                firstMessage.length() > 30 ? firstMessage.substring(0, 30) + "..." : firstMessage,
                LocalDateTime.now(),
                LocalDateTime.now(),
                new ArrayList<>()
        );
    }
}