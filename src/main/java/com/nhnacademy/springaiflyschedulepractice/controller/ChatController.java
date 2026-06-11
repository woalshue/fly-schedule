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

/**
 * 테스트 용도 컨트롤러
 * SimpleChatService를 통해 올라마 혹은 제미나이에게 질문 가능
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    // GET /api/chat/ollama?question=안녕
    @GetMapping("/ollama")
    public ResponseEntity<ChatResponse> askOllama(@RequestParam String question,
                                                  @RequestParam(required = false) String conversationId) {

        String convId = Objects.nonNull(conversationId)
                ? conversationId
                : UUID.randomUUID().toString();

        String answer = this.chatService.askOllama(question, convId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ChatResponse(convId, answer));
    }

    // GET /api/chat/gemini?question=안녕
    @GetMapping("/gemini")
    public ResponseEntity<ChatResponse> askGemini(@RequestParam String question,
                                                  @RequestParam(required = false) String conversationId) {

        String convId = Objects.nonNull(conversationId)
                ? conversationId
                : UUID.randomUUID().toString();

        String answer = this.chatService.askGemini(question, convId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ChatResponse(convId, answer));
    }
}