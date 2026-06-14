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
                /**
                 * conversationId 로 대화 세션을 구분
                 * 같은 conversationId로 요청하면 이전 대화를 기억해서 문맥 유지
                 * 다른 conversationId면 새 대화로 시작
                 */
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