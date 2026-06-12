package com.nhnacademy.springaiflyschedulepractice.orchestration;

import com.nhnacademy.springaiflyschedulepractice.agent.FlightSearchAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.PriceFilterAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.TimeFilterAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MultiAgentOrchestratorTest {

    @Mock
    private FlightSearchAgent flightSearchAgent;

    @Mock
    private TimeFilterAgent timeFilterAgent;

    @Mock
    private PriceFilterAgent priceFilterAgent;

    @InjectMocks
    private MultiAgentOrchestrator orchestrator;

    private Map<String, List<FlightInfoResponse>> mockGrouped;

    @BeforeEach
    void setUp() {
        this.mockGrouped = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8141", "아시아나항공", "202606111000", "202606111055", 49800, "광주", "제주")
                ),
                "대한항공", List.of(
                        new FlightInfoResponse("KAL1607", "대한항공", "202606111040", "202606111135", 49900, "광주", "제주")
                )
        );
    }

    @Test
    @DisplayName("기본 검색 조율 성공")
    void coordinateBasicSearchSuccessTest() {

        when(this.flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일")).thenReturn(this.mockGrouped);

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateBasicSearch("광주", "제주", "내일");

        assertThat(result).hasSize(2);

        verify(this.flightSearchAgent, times(1)).searchAndGroupByAirline("광주", "제주", "내일");
    }

    @Test
    @DisplayName("복합 조건 검색 - 시간 이후 필터 적용")
    void coordinateComplexSearchWithAfterTimeTest() {

        Map<String, List<FlightInfoResponse>> filteredResult = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8145", "아시아나항공", "202606111440", "202606111535", 49800, "광주", "제주")
                )
        );

        when(this.flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일")).thenReturn(this.mockGrouped);
        when(this.timeFilterAgent.filterAfterTime(this.mockGrouped, "14:00")).thenReturn(filteredResult);

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateComplexSearch("광주", "제주", "내일", "14:00", null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result).containsKey("아시아나항공");

        verify(this.timeFilterAgent, times(1)).filterAfterTime(this.mockGrouped, "14:00");
        verify(this.priceFilterAgent, never()).filterByPriceRange(any(), anyInt(), anyInt());
    }

    @Test
    @DisplayName("복합 조건 검색 - 가격 범위 필터 적용")
    void coordinateComplexSearchWithPriceRangeTest() {

        Map<String, List<FlightInfoResponse>> filteredResult = Map.of(
                "아시아나항공", List.of(this.mockGrouped.get("아시아나항공").get(0))
        );

        when(this.flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일")).thenReturn(this.mockGrouped);
        when(this.priceFilterAgent.filterByPriceRange(this.mockGrouped, 40000, 49800)).thenReturn(filteredResult);

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateComplexSearch("광주", "제주", "내일", null, null, 40000, 49800);

        assertThat(result).containsKey("아시아나항공");
        assertThat(result).doesNotContainKey("대한항공");

        verify(this.priceFilterAgent, times(1)).filterByPriceRange(this.mockGrouped, 40000, 49800);
        verify(this.timeFilterAgent, never()).filterAfterTime(any(), any());
    }

    @Test
    @DisplayName("복합 조건 검색 - 시간 + 가격 복합 필터 적용")
    void coordinateComplexSearchWithAfterTimeAndPriceRangeTest() {

        Map<String, List<FlightInfoResponse>> timeFiltered = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8145", "아시아나항공", "202606111440", "202606111535", 49800, "광주", "제주")
                )
        );

        Map<String, List<FlightInfoResponse>> priceFiltered = Map.of(
                "아시아나항공", List.of(timeFiltered.get("아시아나항공").get(0))
        );

        when(this.flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일")).thenReturn(this.mockGrouped);
        when(this.timeFilterAgent.filterAfterTime(this.mockGrouped, "14:00")).thenReturn(timeFiltered);
        when(this.priceFilterAgent.filterByPriceRange(timeFiltered, 40000, 50000)).thenReturn(priceFiltered);

        Map<String, List<FlightInfoResponse>> result = this.orchestrator.coordinateComplexSearch("광주", "제주", "내일", "14:00", null, 40000, 50000);

        assertThat(result).hasSize(1);

        verify(this.timeFilterAgent, times(1)).filterAfterTime(this.mockGrouped, "14:00");
        verify(this.priceFilterAgent, times(1)).filterByPriceRange(timeFiltered, 40000, 50000);
    }
}