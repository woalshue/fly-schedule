package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.AirportInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.exception.AirportNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirportCodeAgentTest {

    @Mock
    private ApiClientService apiClientService;

    @InjectMocks
    private AirportCodeAgent airportCodeAgent;

    private List<AirportInfoResponse> mockAirports;

    @BeforeEach
    void setUp() {
        this.mockAirports = List.of(
                new AirportInfoResponse("NAARKJJ", "광주", null),
                new AirportInfoResponse("NAARKPC", "제주", null),
                new AirportInfoResponse("NAARKSS", "김포", null)
        );
    }

    @Test
    @DisplayName("캐시가 비어있을 때 API 호출하여 캐싱 후 공항 코드 리턴")
    void getAirportCodeCacheEmptyCallsApiAndReturnAirportCodeTest() {

        when(this.apiClientService.getAirportList()).thenReturn(this.mockAirports);

        String result = this.airportCodeAgent.getAirportCode("광주");

        assertThat(result).isEqualTo("NAARKJJ");
        verify(this.apiClientService, times(1)).getAirportList();
    }

    @Test
    @DisplayName("캐시가 있을 때 API 호출하지 않고 캐시에서 리턴")
    void getAirportCodeCacheExistsTest() {

        when(this.apiClientService.getAirportList()).thenReturn(this.mockAirports);

        this.airportCodeAgent.getAirportCode("광주");
        this.airportCodeAgent.getAirportCode("제주");

        verify(this.apiClientService, times(1)).getAirportList(); // API 한 번만 호출
    }

    @Test
    @DisplayName("존재하지 않는 공항 이름 입력 시 AirportNotFoundException")
    void getAirportCodeUnknownAirportThrowExceptionTest() {

        when(this.apiClientService.getAirportList()).thenReturn(this.mockAirports);

        assertThatThrownBy(() -> this.airportCodeAgent.getAirportCode("알수없는공항"))
                .isInstanceOf(AirportNotFoundException.class);
    }
}