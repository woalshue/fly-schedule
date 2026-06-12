package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.orchestration.NaturalLanguageOrchestrationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NaturalLanguageSearchController.class)
class NaturalLanguageSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NaturalLanguageOrchestrationService service;

    @Test
    @DisplayName("메시지 없이 요청하면 400 리턴")
    void searchRequestWithoutMessageReturn400Test() throws Exception {

        this.mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("메시지를 입력해주세요"));
    }

    @Test
    @DisplayName("검색 결과 없으면 success false 리턴")
    void searchNoResultTest() throws Exception {

        this.mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"내일 광주에서 제주 가는 항공편 알려줘\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("항공편을 찾을 수 없습니다"));
    }

    @Test
    @DisplayName("검색 성공하면 success true와 데이터 리턴")
    void searchSuccessTest() throws Exception {

        Map<String, List<FlightInfoResponse>> mockResult = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8141", "아시아나항공", "202606121000", "202606121055", 49800, "광주", "제주")
                )
        );

        when(this.service.orchestrateFlightSearch(any(), any())).thenReturn(mockResult);

        this.mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"내일 광주에서 제주 가는 항공편 알려줘\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("검색 완료"))
                .andExpect(jsonPath("$.data.아시아나항공").isArray());
    }
}