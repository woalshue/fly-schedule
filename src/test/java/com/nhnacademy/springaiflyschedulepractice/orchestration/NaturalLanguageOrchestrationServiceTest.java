package com.nhnacademy.springaiflyschedulepractice.orchestration;

import com.nhnacademy.springaiflyschedulepractice.dto.request.FlightSearchRequest;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.LlmAnalysisService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NaturalLanguageOrchestrationServiceTest {

    @Mock
    private LlmAnalysisService llmAnalysisService;

    @Mock
    private MultiAgentOrchestrator multiAgentOrchestrator;

    @InjectMocks
    private NaturalLanguageOrchestrationService service;

    @Test
    @DisplayName("파라미터 추출 실패 시 빈 Map 리턴")
    void returnEmptyMapWhenFailToExtractParamTest() {

        when(this.llmAnalysisService.extractFlightSearchParams(any(), any())).thenReturn(Map.of());

        Map<String, List<FlightInfoResponse>> result = this.service.orchestrateFlightSearch("테스트", "ollama");

        assertThat(result).isEmpty();

        verify(this.multiAgentOrchestrator, never()).coordinateComplexSearch(any(FlightSearchRequest.class));
    }

    @Test
    @DisplayName("파라미터 추출 null 시 빈 Map 리턴")
    void returnEmptyMapWhenNullParamExtractedTest() {

        when(this.llmAnalysisService.extractFlightSearchParams(any(), any())).thenReturn(null);

        Map<String, List<FlightInfoResponse>> result = this.service.orchestrateFlightSearch("테스트", "ollama");

        assertThat(result).isEmpty();

        verify(this.multiAgentOrchestrator, never()).coordinateComplexSearch(any(FlightSearchRequest.class));
    }

    @Test
    @DisplayName("기본 파라미터만 있을 때 coordinateComplexSearch 호출")
    void callsCoordinateComplexSearchWhenBasicParamsTest() {

        Map<String, Object> params = Map.of(
                "departure", "광주",
                "arrival", "제주",
                "date", "내일"
        );

        Map<String, List<FlightInfoResponse>> mockResult = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8141", "아시아나항공", "202606121000", "202606121055", 49800, "광주", "제주")
                )
        );

        FlightSearchRequest request = new FlightSearchRequest("광주", "제주", "내일", null, null, null, null);

        when(this.llmAnalysisService.extractFlightSearchParams(any(), any())).thenReturn(params);
        when(this.multiAgentOrchestrator.coordinateComplexSearch(request)).thenReturn(mockResult);

        Map<String, List<FlightInfoResponse>> result = this.service.orchestrateFlightSearch("내일 광주에서 제주 가는 항공편", "ollama");

        assertThat(result)
                .hasSize(1)
                .containsKey("아시아나항공");

        verify(this.multiAgentOrchestrator, times(1)).coordinateComplexSearch(request);
    }

    @Test
    @DisplayName("시간 + 가격 복합 파라미터 있을 때 coordinateComplexSearch 호출")
    void callsCoordinateComplexSearchWhenComplexParamsTest() {

        Map<String, Object> params = Map.of(
                "departure", "광주",
                "arrival", "제주",
                "date", "내일",
                "afterTime", "14:00",
                "minPrice", 40000,
                "maxPrice", 50000
        );

        FlightSearchRequest request = new FlightSearchRequest("광주", "제주", "내일", "14:00", null, 40000, 50000);

        when(this.llmAnalysisService.extractFlightSearchParams(any(), any())).thenReturn(params);
        when(this.multiAgentOrchestrator.coordinateComplexSearch(request)).thenReturn(Map.of());

        this.service.orchestrateFlightSearch("내일 광주에서 제주 14시 이후 5만원 이하 항공편", "ollama");

        verify(this.multiAgentOrchestrator, times(1)).coordinateComplexSearch(request);
    }
}