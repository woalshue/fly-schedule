package com.nhnacademy.springaiflyschedulepractice.handler;

import com.nhnacademy.springaiflyschedulepractice.controller.ChatController;
import com.nhnacademy.springaiflyschedulepractice.exception.AirlineNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.exception.AirportNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.exception.FlightApiException;
import com.nhnacademy.springaiflyschedulepractice.exception.InvalidDateFormatException;
import com.nhnacademy.springaiflyschedulepractice.service.ChatService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @RestControllerAdvice 이므로 @WebMvcTest
 * 특정 컨트롤러 필요하므로 ChatController랑 같이 테스트
 */
@WebMvcTest(ChatController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    @DisplayName("FlightApiException - 502")
    void handleFlightApiExceptionTest() throws Exception {

        when(this.chatService.askOllama(any(), any())).thenThrow(new FlightApiException("외부 API 호출 실패"));

        this.mockMvc.perform(get("/api/chat/ollama")
                .param("question", "테스트"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.message").value("외부 API 호출 실패"));
    }

    @Test
    @DisplayName("InvalidDateFormatException - 400")
    void handleInvalidDateFormatExceptionTest() throws Exception {

        when(this.chatService.askOllama(any(), any())).thenThrow(new InvalidDateFormatException("잘못된 날짜 포맷"));

        this.mockMvc.perform(get("/api/chat/ollama")
                .param("question", "테스트"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("AirportNotFoundException - 404")
    void handleAirportNotFoundExceptionTest() throws Exception {

        when(this.chatService.askOllama(any(), any())).thenThrow(new AirportNotFoundException("존재하지않는공항"));

        this.mockMvc.perform(get("/api/chat/ollama")
                .param("question", "테스트"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("AirlineNotFoundException - 404")
    void handleAirlineNotFoundExceptionTest() throws Exception {

        when(this.chatService.askOllama(any(), any())).thenThrow(new AirlineNotFoundException("존재하지않는항공사"));

        this.mockMvc.perform(get("/api/chat/ollama")
                .param("question", "테스트"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("RuntimeException - 500")
    void handelRuntimeExceptionTest() throws Exception {

        when(chatService.askOllama(any(), any())).thenThrow(new RuntimeException("알 수 없는 에러"));

        this.mockMvc.perform(get("/api/chat/ollama")
                        .param("question", "테스트"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}