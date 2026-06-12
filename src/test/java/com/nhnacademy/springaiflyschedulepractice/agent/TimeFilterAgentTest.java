package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class TimeFilterAgentTest {

    private TimeFilterAgent timeFilterAgent;

    private Map<String, List<FlightInfoResponse>> mockGrouped;

    @BeforeEach
    void setUp() {

        this.timeFilterAgent = new TimeFilterAgent();

        this.mockGrouped = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8141", "아시아나항공", "202606111000", "202606111055", 49800, "광주", "제주"),
                        new FlightInfoResponse("OZ8143", "아시아나항공", "202606111300", "202606111355", 49800, "광주", "제주"),
                        new FlightInfoResponse("OZ8145", "아시아나항공", "202606111440", "202606111535", 49800, "광주", "제주")
                ),
                "진에어", List.of(
                        new FlightInfoResponse("LJ451", "진에어", "202606110915", "202606111010", 0, "광주", "제주"),
                        new FlightInfoResponse("LJ453", "진에어", "202606111630", "202606111725", 0, "광주", "제주")
                )
        );
    }

    @Test
    @DisplayName("14:00 이후 필터링")
    void afterTimeFilteringTest() {

        Map<String, List<FlightInfoResponse>> result = this.timeFilterAgent.filterAfterTime(this.mockGrouped, "14:00");

        assertThat(result.get("아시아나항공")).hasSize(1); // 14:40
        assertThat(result.get("진에어")).hasSize(1); // 16:30
    }

    @Test
    @DisplayName("09:30 이전 필터링")
    void beforeTimeFilteringTest() {

        Map<String, List<FlightInfoResponse>> result = this.timeFilterAgent.filterBeforeTime(this.mockGrouped, "09:30");

        assertThat(result).containsKey("진에어");
        assertThat(result.get("진에어")).hasSize(1); // 09:15
        assertThat(result).doesNotContainKey("아시아나항공"); // 10:00 이전 없음
    }

    @Test
    @DisplayName("모든 항공편 이후 시간 필터링 시 빈 Map 반환")
    void filterAfterTimeNoMatchingFlightsReturnsEmptyMap() {

        Map<String, List<FlightInfoResponse>> result = this.timeFilterAgent.filterAfterTime(mockGrouped, "23:00");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("모든 항공편 이전 시간 필터링 시 빈 Map 반환")
    void filterBeforeTimeNoMatchingFlightsReturnsEmptyMap() {

        Map<String, List<FlightInfoResponse>> result = this.timeFilterAgent.filterBeforeTime(mockGrouped, "08:00");

        assertThat(result).isEmpty();
    }
}