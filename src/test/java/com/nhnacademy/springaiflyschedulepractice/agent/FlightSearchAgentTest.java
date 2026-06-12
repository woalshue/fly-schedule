package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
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
class FlightSearchAgentTest {

    @Mock
    private ApiClientService apiClientService;

    @Mock
    private DateParserAgent dateParserAgent;

    @Mock
    private AirportCodeAgent airportCodeAgent;

    @Mock
    private GroupingAgent groupingAgent;

    @InjectMocks
    private FlightSearchAgent flightSearchAgent;

    private List<FlightInfoResponse> mockFlights;

    @BeforeEach
    void setUp() {

        this.mockFlights = List.of(
                new FlightInfoResponse("OZ8141", "아시아나항공", "202606111000", "202606111055", 49800, "광주", "제주"),
                new FlightInfoResponse("KAL1607", "대한항공", "202606111040", "202606111135", 49900, "광주", "제주")
        );
    }

    @Test
    @DisplayName("항공편 검색 및 그룹핑 성공")
    void searchAndGroupByAirlineSuccessTest() {

        when(this.dateParserAgent.parseDate("내일")).thenReturn("20260612");
        when(this.airportCodeAgent.getAirportCode("광주")).thenReturn("NAARKJJ");
        when(this.airportCodeAgent.getAirportCode("제주")).thenReturn("NAARKPC");
        when(this.apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260612")).thenReturn(mockFlights);
        when(this.groupingAgent.groupByAirline(this.mockFlights)).thenReturn(Map.of(
                "아시아나항공", List.of(this.mockFlights.get(0)),
                "대한항공", List.of(this.mockFlights.get(1))
        ));

        Map<String, List<FlightInfoResponse>> result = this.flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일");

        assertThat(result).hasSize(2);
        assertThat(result).containsKey("아시아나항공");
        assertThat(result).containsKey("대한항공");

        verify(dateParserAgent, times(1)).parseDate("내일");
        verify(airportCodeAgent, times(1)).getAirportCode("광주");
        verify(airportCodeAgent, times(1)).getAirportCode("제주");
        verify(apiClientService, times(1)).getFlightSchedule("NAARKJJ", "NAARKPC", "20260612");
        verify(groupingAgent, times(1)).groupByAirline(mockFlights);
    }

    @Test
    @DisplayName("항공편 검색 결과 없으면 빈 Map 리턴")
    void searchAndGroupByAirlineNoFlightsReturnEmptyMapTest() {

        when(this.dateParserAgent.parseDate("내일")).thenReturn("20260612");
        when(this.airportCodeAgent.getAirportCode("광주")).thenReturn("NAARKJJ");
        when(this.airportCodeAgent.getAirportCode("제주")).thenReturn("NAARKPC");
        when(this.apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260612")).thenReturn(List.of());
        when(groupingAgent.groupByAirline(List.of())).thenReturn(Map.of());

        Map<String, List<FlightInfoResponse>> result = this.flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일");

        assertThat(result).isEmpty();
    }
}