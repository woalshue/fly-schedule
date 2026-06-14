package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.dto.response.ChatResponse;
import com.nhnacademy.springaiflyschedulepractice.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    /**
     * conversationId 생성/관리
     * 첫 요청: conversationId가 당연히 없을테니 null -> 새 UUID 생성
     * 그 다음 요청: 클라이언트가 받은 conversationId를 다시 전송
     * 응답에 conversationId 포함해서 리턴
     */
    @GetMapping("/ollama")
    public ResponseEntity<ChatResponse> askOllama(@RequestParam String question,
                                                  @RequestParam(required = false) String conversationId) {

        String convId = this.resolveConversationId(conversationId);
        String answer = this.chatService.askOllama(question, convId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ChatResponse(convId, answer));
    }

    @GetMapping("/gemini")
    public ResponseEntity<ChatResponse> askGemini(@RequestParam String question,
                                                  @RequestParam(required = false) String conversationId) {

        String convId = this.resolveConversationId(conversationId);
        String answer = this.chatService.askGemini(question, convId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ChatResponse(convId, answer));
    }

    // convId 생성 로직 중복이니까 헬퍼로 뺌
    private String resolveConversationId(String conversationId) {

        return Objects.nonNull(conversationId)
                ? conversationId
                : UUID.randomUUID().toString();
    }
}