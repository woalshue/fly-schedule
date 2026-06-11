package com.nhnacademy.springaiflyschedulepractice.domain;

import java.time.LocalDateTime;

/**
 * 대화 메시지 도메인
 */
public record ConversationMessage(

        String role, // 'user' 혹은 'assistant'
        String content, // 메시지 내용
        LocalDateTime timestamp // 메시지 시간
) {
    public static ConversationMessage ofUser(String content) {
        return new ConversationMessage("user", content, LocalDateTime.now());
    }

    public static ConversationMessage ofAssistant(String contetn) {
        return new ConversationMessage("assistant", contetn, LocalDateTime.now());
    }
}