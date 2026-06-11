package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.domain.Conversation;
import com.nhnacademy.springaiflyschedulepractice.service.ConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
@Slf4j
public class ConversationController {

    private final ConversationService conversationService;

    /**
     * 전체 대화 목록 조회
     * GET /api/conversations
     */
    @GetMapping
    public List<Conversation> getAllConversations() {

        return this.conversationService.getAllConversations();
    }

    /**
     * 특정 대화 조회
     * GET /api/conversations/{conversationId}
     */
    @GetMapping("/{conversationId}")
    public Conversation getConversation(@PathVariable String conversationId) {

        return this.conversationService.getConversation(conversationId);
    }

    /**
     * 대화 삭제
     * DELETE /api/conversations/{conversationId}
     */
    @DeleteMapping("{conversationId}")
    public void deleteConversation(@PathVariable String conversationId) {

        this.conversationService.deleteConversation(conversationId);
    }
}