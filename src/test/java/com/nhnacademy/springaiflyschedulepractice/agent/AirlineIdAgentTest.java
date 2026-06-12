package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.AirlineInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.exception.AirlineNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirlineIdAgentTest {

    @Mock
    private ApiClientService apiClientService;

    @InjectMocks
    private AirlineIdAgent airlineIdAgent;

    private List<AirlineInfoResponse> mockAirlines;

    @BeforeEach
    void setUp() {

        this.mockAirlines = List.of(
                new AirlineInfoResponse("AAR", "아시아나항공", null),
                new AirlineInfoResponse("KAL", "대한항공", null),
                new AirlineInfoResponse("JJA", "제주항공", null)
        );
    }

    @Test
    @DisplayName("캐시가 비어있을 때 API 호출하여 캐싱 후 아이디 리턴")
    void getAirlineIdCacheEmptyCallsApiAndReturnIdTest() {

        when(this.apiClientService.getAirlineList()).thenReturn(this.mockAirlines);

        String result = this.airlineIdAgent.getAirlineId("아시아나항공");

        assertThat(result).isEqualTo("AAR");
        verify(this.apiClientService, times(1)).getAirlineList();
    }

    @Test
    @DisplayName("캐시가 있을 때 API 호출하지 않고 캐시에서 리턴")
    void getAirlineIdCacheExistsNotCallApiTest() {

        when(this.apiClientService.getAirlineList()).thenReturn(this.mockAirlines);

        this.airlineIdAgent.getAirlineId("아시아나항공"); // API 호출해서 캐싱
        this.airlineIdAgent.getAirlineId("대한항공"); // API 호출하지 않고 캐시 사용

        verify(this.apiClientService, times(1)).getAirlineList();
    }

    @Test
    @DisplayName("존재하지 않는 항공사 이름 입력 시 AirlineNotFoundException")
    void getAirlineUnknownAirlineThrowExceptionTest() {

        when(this.apiClientService.getAirlineList()).thenReturn(this.mockAirlines);

        assertThatThrownBy(() -> this.airlineIdAgent.getAirlineId("알수없는항공사"))
                .isInstanceOf(AirlineNotFoundException.class);
    }
}