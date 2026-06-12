package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class GroupingAgentTest {

    private GroupingAgent groupingAgent;
    private List<FlightInfoResponse> mockFlights;

    @BeforeEach
    void setUp() {
        this.groupingAgent = new GroupingAgent();

        this.mockFlights = List.of(
                new FlightInfoResponse("OZ8141", "아시아나항공", "202606111000", "202606111055", 49800, "광주", "제주"),
                new FlightInfoResponse("OZ8143", "아시아나항공", "202606111300", "202606111355", 49800, "광주", "제주"),
                new FlightInfoResponse("KAL1607", "대한항공", "202606111040", "202606111135", 49900, "광주", "제주"),
                new FlightInfoResponse("LJ451", "진에어", "202606110915", "202606111010", 0, "광주", "제주")
        );
    }

    @Test
    @DisplayName("항공사별 그룹핑 - 항공사 수 확인")
    void airlineCountTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByAirline(this.mockFlights);

        assertThat(result).hasSize(3);
    }

    @Test
    @DisplayName("항공사별 그룹핑 - 아시아나항공 2편")
    void asianaHasTwoFlightsTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByAirline(this.mockFlights);

        assertThat(result.get("아시아나항공")).hasSize(2);
    }

    @Test
    @DisplayName("항공사별 그룹핑 - 대한항공 1편")
    void koreanAirHasOnFlightsTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByAirline(this.mockFlights);

        assertThat(result.get("대한항공")).hasSize(1);
    }

    @Test
    @DisplayName("빈 목록 그룹핑 시 빈 Map 리턴")
    void emptyListReturnEmptyMapTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByAirline(List.of());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("null 입력 시 빈 Map 리턴")
    void nullListReturnEmptyMapTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByAirline(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("시간대별 그룹핑 - 오전, 오후, 저녁 구분")
    void groupByTimeSlotReturnCorrectTimeSlotsTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByTimeSlot(this.mockFlights);

        assertThat(result).containsKey("오전");
        assertThat(result.get("오전")).hasSize(3); // 09:15, 10:00, 10:40
    }

    @Test
    @DisplayName("시간대별 그룹핑 - 오후 항공편 확인")
    void groupByTimeSlotAfternoonHasCorrectFlightsTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByTimeSlot(this.mockFlights);

        assertThat(result.get("오후")).hasSize(1); // 13:00
    }

    @Test
    @DisplayName("시간대별 그룹핑 - 빈 목록 그룹핑 시 빈 Map 리턴")
    void groupByTimeSlotEmptyListReturnsEmptyMapTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByTimeSlot(List.of());
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("null 입력 시 빈 Map 반환 - 시간대별")
    void groupByTimeSlotNullInputReturnsEmptyMapTest() {

        Map<String, List<FlightInfoResponse>> result = this.groupingAgent.groupByTimeSlot(null);
        assertThat(result).isEmpty();
    }
}