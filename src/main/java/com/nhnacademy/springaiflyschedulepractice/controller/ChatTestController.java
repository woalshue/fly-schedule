package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.service.SimpleChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * URL에 한글과 공백이 들어가서 문제 발생했음. 공백과 한글을 URL 인코딩하거나 따옴표 처리를 해줘야 함
 * -> --data-urlencode 사용
 * <p>
 * 테스트 (터미널에서)
 * curl -G "http://localhost:8080/api/chat/ollama" --data-urlencode "question=who are you?"
 * curl -G "http://localhost:8080/api/chat/gemini" --data-urlencode "question=who are you?"
 * curl -G "http://localhost:8080/api/chat/ollama" --data-urlencode "question=내일날짜알려줘"
 * curl -G "http://localhost:8080/api/chat/ollama" --data-urlencode "question=10과20의합은얼마야"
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