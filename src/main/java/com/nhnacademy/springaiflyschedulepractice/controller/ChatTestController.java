package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.service.SimpleChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 테스트 용도 컨트롤러
 * SimpleChatService를 통해 올라마 혹은 제미나이에게 질문 가능
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatTestController {

    private final SimpleChatService simpleChatService;

    // GET /api/chat/ollama?question=안녕
    @GetMapping("/ollama")
    public String askOllama(@RequestParam String question) {

        return this.simpleChatService.askOllama(question);
    }

    // GET /api/chat/gemini?question=안녕
    @GetMapping("/gemini")
    public String askGemini(@RequestParam String question) {

        return this.simpleChatService.askGemini(question);
    }
}