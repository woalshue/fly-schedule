package com.nhnacademy.springaiflyschedulepractice.service;

import com.nhnacademy.springaiflyschedulepractice.domain.Conversation;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatClient ollamaChatClient;
    private final ChatClient geminiChatClient;
    private final ConversationService conversationService;

    public ChatService(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
                       @Qualifier("geminiChatClient") ChatClient geminiChatClient,
                       ConversationService conversationService) {

        this.ollamaChatClient = ollamaChatClient;
        this.geminiChatClient = geminiChatClient;
        this.conversationService = conversationService;
    }

    // 올라마로 질문
    public String askOllama(String question, String conversationId) {

        String response = this.ollamaChatClient.prompt() // 프롬프트 빌더 시작
                .messages(this.getHistory(conversationId)) // 이전 대화 기록 추가
                .user(question) // 사용자 질문 설정
                .call() // 올라마 호출 (동기, blocking)
                .content(); // 응답 내용 리턴

        this.conversationService.addMessage(conversationId, question, response); // 대화 저장

        return response;
    }

    // 제미나이로 질문
    public String askGemini(String question, String conversationId) {

        String response = this.geminiChatClient.prompt()
                .messages(getHistory(conversationId)) // 이전 대화 기록 추가
                .user(question)
                .call()
                .content();

        this.conversationService.addMessage(conversationId, question, response); // 대화 저장
        return response;
    }

    /**
     * 이전 대화 기록을 Message 목록으로 변환
     */
    private List<Message> getHistory(String conversationId) {

        if (Objects.isNull(conversationId) || conversationId.isBlank()) {
            return List.of();
        }

        Conversation conversation = this.conversationService.getConversation(conversationId);

        if (Objects.isNull(conversation)) {
            return List.of();
        }

        return conversation.messages().stream()
                .map(msg -> {
                    if ("user".equals(msg.role())) {
                        return new UserMessage(msg.content());
                    } else {
                        return new AssistantMessage(msg.content());
                    }
                })
                .collect(Collectors.toList());
    }
}