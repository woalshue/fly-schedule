package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.orchestration.MultiAgentOrchestrator;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FlightSearchController.class)
class FlightSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MultiAgentOrchestrator multiAgentOrchestrator;

    @Test
    @DisplayName("폼 기반 검색 성공")
    void search_success_returnsSuccessTrue() throws Exception {

        Map<String, List<FlightInfoResponse>> mockResult = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8141", "아시아나항공", "202606121000", "202606121055", 49800, "광주", "제주")
                )
        );

        when(multiAgentOrchestrator.coordinateComplexSearch(any())).thenReturn(mockResult);

        mockMvc.perform(post("/api/flight-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "departure": "광주",
                                  "arrival": "제주",
                                  "date": "내일"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("검색완료"))
                .andExpect(jsonPath("$.data.아시아나항공").isArray());
    }

    @Test
    @DisplayName("검색 결과 없으면 success false 반환")
    void search_noResult_returnsSuccessFalse() throws Exception {
        when(multiAgentOrchestrator.coordinateComplexSearch(any())).thenReturn(Map.of());

        mockMvc.perform(post("/api/flight-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "departure": "광주",
                                  "arrival": "제주",
                                  "date": "내일"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("항공편을 찾을 수 없습니다"));
    }

    @Test
    @DisplayName("복합 조건 검색 - 시간 및 가격 필터 포함")
    void search_withFilters_success() throws Exception {
        Map<String, List<FlightInfoResponse>> mockResult = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8145", "아시아나항공", "202606121440", "202606121535", 49800, "광주", "제주")
                )
        );

        when(multiAgentOrchestrator.coordinateComplexSearch(any())).thenReturn(mockResult);

        mockMvc.perform(post("/api/flight-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "departure": "광주",
                                  "arrival": "제주",
                                  "date": "내일",
                                  "afterTime": "14:00",
                                  "minPrice": 30000,
                                  "maxPrice": 70000
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}