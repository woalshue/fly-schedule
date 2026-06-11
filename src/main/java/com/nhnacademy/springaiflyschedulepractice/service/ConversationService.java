package com.nhnacademy.springaiflyschedulepractice.service;

import com.nhnacademy.springaiflyschedulepractice.domain.Conversation;
import com.nhnacademy.springaiflyschedulepractice.domain.ConversationMessage;
import com.nhnacademy.springaiflyschedulepractice.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 대화 관리 서비스
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;

    /**
     * 새 대화 생성
     */
    public Conversation createConversation(String firstMessage) {

        String conversationId = UUID.randomUUID().toString();

        Conversation conversation = Conversation.create(conversationId, firstMessage);

        this.conversationRepository.save(conversation);

        log.info("[ConversationService] 새 대화 생성: {}", conversationId);

        return conversation;
    }

    /**
     * 메시지 추가
     */
    public Conversation addMessage(String conversationId, String userMessage, String assistantMessage) {

        Conversation conversation = this.conversationRepository.findById(conversationId);

        if (Objects.isNull(conversation)) {
            log.info("[ConversationService] 대화 없음 -> 새로 생성: {}", conversationId);
            conversation = Conversation.create(conversationId, userMessage);
        }

        List<ConversationMessage> messages = new ArrayList<>(conversation.messages());
        messages.add(ConversationMessage.ofUser(userMessage));
        messages.add(ConversationMessage.ofAssistant(assistantMessage));

        Conversation updated = new Conversation(
                conversation.conversationId(),
                conversation.title(),
                conversation.createdAt(),
                LocalDateTime.now(),
                messages
        );

        this.conversationRepository.save(updated);

        return updated;
    }

    /**
     * 대화 조회
     */
    public Conversation getConversation(String conversationId) {
        return this.conversationRepository.findById(conversationId);
    }

    /**
     * 전체 대화 목록 조회
     */
    public List<Conversation> getAllConversations() {
        return this.conversationRepository.findAll();
    }

    /**
     * 대화 삭제
     */
    public void deleteConversation(String conversationId) {
        this.conversationRepository.delete(conversationId);

        log.info("[ConversationService] 대화 삭제: {}", conversationId);
    }
}