package com.nhnacademy.springaiflyschedulepractice.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.nhnacademy.springaiflyschedulepractice.domain.Conversation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 레디스 기반 대화 저장소
 */
@Repository
@Slf4j
public class ConversationRepository {

    private static final String CONVERSATION_KEY_PREFIX = "conversation:";
    private static final String CONVERSATIONS_LIST_KEY = "conversations:list";

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public ConversationRepository(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule()); // LocalDateTime 때문에
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * 대화 저장
     */
    public void save(Conversation conversation) {

        try {
            String key = CONVERSATION_KEY_PREFIX + conversation.conversationId();
            String json = this.objectMapper.writeValueAsString(conversation);

            this.redisTemplate.opsForValue().set(key, json);
            this.redisTemplate.opsForSet().add(CONVERSATIONS_LIST_KEY, conversation.conversationId());

            log.info("[ConversationRepository] 대화 저장 완료: {}", conversation.conversationId());
        } catch (JsonProcessingException e) {
            log.error("[ConversationRepository] 대화 저장 실패: {}", e.getMessage());
        }
    }

    /**
     * 대화 ID로 조회
     */
    public Conversation findById(String conversationId) {

        try {
            String key = CONVERSATION_KEY_PREFIX + conversationId;
            String json = this.redisTemplate.opsForValue().get(key);

            if (Objects.isNull(json)) {
                return null;
            }

            Conversation result = this.objectMapper.readValue(json, Conversation.class);

            log.info("[ConversationRepository] 대화 조회 성공: {}", result.conversationId());

            return result;
        } catch (JsonProcessingException e) {
            log.error("[ConversationRepository] 대화 조회 실패: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 전체 대화 목록 조회
     */
    public List<Conversation> findAll() {

        Set<String> conversationIds = this.redisTemplate.opsForSet().members(CONVERSATIONS_LIST_KEY);

        if (Objects.isNull(conversationIds) || conversationIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Conversation> conversations = new ArrayList<>();

        conversationIds.forEach(id -> {
            Conversation conversation = this.findById(id);

            if(Objects.nonNull(conversation)) {
                conversations.add(conversation);
            }
        });

        // updatedAt 기준 내림차순 정렬
        conversations.sort((a, b) -> b.updatedAt().compareTo(a.updatedAt()));

        return conversations;
    }

    /**
     * 대화 삭제
     */
    public void delete(String conversationId) {

        String key = CONVERSATION_KEY_PREFIX + conversationId;

        this.redisTemplate.delete(key);
        this.redisTemplate.opsForSet().remove(CONVERSATIONS_LIST_KEY, conversationId);

        log.info("[COnversationRepository] 대화 삭제 완료: {}", conversationId);
    }
}