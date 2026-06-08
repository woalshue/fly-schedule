package com.nhnacademy.springaiflyschedulepractice.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class SimpleChatService {

    private final ChatClient ollamaChatClient;
    private final ChatClient geminiChatClient;

    public SimpleChatService(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
                             @Qualifier("geminiChatClient") ChatClient geminiChatClient) {

        this.ollamaChatClient = ollamaChatClient;
        this.geminiChatClient = geminiChatClient;
    }

    // 올라마로 질문
    public String askOllama(String question) {

        return this.ollamaChatClient.prompt() // 프롬프트 빌더 시작
                .user(question) // 사용자 질문 설정
                .call() // 올라마 호출 (동기, blocking)
                .content(); // 응답 내용 리턴
    }

    // 제미나이로 질문
    public String askGemini(String question) {

        return this.geminiChatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}