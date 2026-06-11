package com.nhnacademy.springaiflyschedulepractice.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient ollamaChatClient;
    private final ChatClient geminiChatClient;

    public ChatService(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
                       @Qualifier("geminiChatClient") ChatClient geminiChatClient) {

        this.ollamaChatClient = ollamaChatClient;
        this.geminiChatClient = geminiChatClient;
    }

    // 올라마로 질문
    public String askOllama(String question, String conversationId) {

        return this.ollamaChatClient.prompt() // 프롬프트 빌더 시작
                .user(question) // 사용자 질문 설정
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call() // 올라마 호출 (동기, blocking)
                .content(); // 응답 내용 리턴
    }

    // 제미나이로 질문
    public String askGemini(String question, String conversationId) {

        return this.geminiChatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}