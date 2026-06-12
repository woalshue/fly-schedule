package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.service.ChatService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    @DisplayName("Gemini - conversationId 없이 요청하면 새 ID 생성")
    void askGeminiWithoutConversationIdTest() throws Exception {

        when(this.chatService.askGemini(any(), any())).thenReturn("제주 항공편 안내드립니다.");

        this.mockMvc.perform(get("/api/chat/gemini")
                        .param("question", "내일 광주에서 제주 가는 항공편 알려줘")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").isNotEmpty()) // UUID로 만들어서 넣어주니까
                .andExpect(jsonPath("$.answer").value("제주 항공편 안내드립니다."));
    }

    @Test
    @DisplayName("Gemini - conversationId 있으면 그대로 사용")
    void askGeminiWithConversationIdTest() throws Exception {

        String convId = "test-conversation-id";
        when(this.chatService.askGemini(any(), any())).thenReturn("14시 이후 항공편입니다.");

        this.mockMvc.perform(get("/api/chat/gemini")
                .param("question", "14시 이후 것만 보여줘")
                .param("conversationId", convId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value(convId))
                .andExpect(jsonPath("$.answer").value("14시 이후 항공편입니다."));
    }

    @Test
    @DisplayName("Ollama - conversationId 없이 요청하면 새 ID 생성")
    void askOllamaWithoutConversationIdTest() throws Exception {

        when(this.chatService.askOllama(any(), any())).thenReturn("올라마 응답입니다.");

        this.mockMvc.perform(get("/api/chat/ollama")
                        .param("question", "내일 광주에서 제주 가는 항공편 알려줘")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").isNotEmpty()) // UUID로 만들어서 넣어주니까
                .andExpect(jsonPath("$.answer").value("올라마 응답입니다."));
    }

    @Test
    @DisplayName("Ollama - conversationId 있으면 그대로 사용")
    void askOllamaWithConversationIdTest() throws Exception {

        String convId = "test-conversation-id";
        when(this.chatService.askOllama(any(), any())).thenReturn("올라마 응답입니다.");

        this.mockMvc.perform(get("/api/chat/ollama")
                        .param("question", "14시 이후 것만 보여줘")
                        .param("conversationId", convId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value(convId))
                .andExpect(jsonPath("$.answer").value("올라마 응답입니다."));
    }
}