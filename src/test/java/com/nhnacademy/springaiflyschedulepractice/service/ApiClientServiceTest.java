package com.nhnacademy.springaiflyschedulepractice.service;

import com.nhnacademy.springaiflyschedulepractice.config.DataGoKrApiProperties;
import com.nhnacademy.springaiflyschedulepractice.dto.response.AirlineInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.dto.response.AirportInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.dto.wrapper.ApiResponseWrapper;
import com.nhnacademy.springaiflyschedulepractice.exception.FlightApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 공공데이터 API에서 HTTP 상태코드와 별개로 응답 본문에 resultCode 라는 코드가 있음
 * "00" 이면 정상 응답 (NORMAL SERVICE.)
 * "99" 이면 에러 응답
 * HTTP 상태코드는 200으로 오지만 실제 처리 결과는 resultCode로 구분함
 * 00인지 체크해서 다른 코드면 FlightApiException
 */
@ExtendWith(MockitoExtension.class)
class ApiClientServiceTest {

    @Mock
    private DataGoKrApiProperties dataGoKrApiProperties;

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @InjectMocks
    private ApiClientService apiClientService;

    @BeforeEach
    void setUp() {

        when(this.dataGoKrApiProperties.url()).thenReturn("https://apis.data.go.kr/1613000/DmstcFlightNvgInfo");
        when(this.dataGoKrApiProperties.serviceKey()).thenReturn("test-key");
        when(this.restClient.get()).thenReturn(this.requestHeadersUriSpec);
        when(this.requestHeadersUriSpec.uri(any(URI.class))).thenReturn(this.requestHeadersSpec);
        when(this.requestHeadersSpec.retrieve()).thenReturn(this.responseSpec);
    }

    @Test
    @DisplayName("항공편 조회 성공")
    void getFlightScheduleSuccessTest() {

        List<FlightInfoResponse> mockFlights = List.of(
                new FlightInfoResponse("OZ8141", "아시아나항공", "202606121000", "202606121055", 49800, "광주", "제주")
        );

        when(this.responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("00", mockFlights));

        List<FlightInfoResponse> result = this.apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260612");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).flightId()).isEqualTo("OZ8141");
    }

    @Test
    @DisplayName("항공편 조회 - resultCode 에러 시 FlightApiException")
    void getFlightScheduleResultCodeErrorThrowsExceptionTest() {

        when(this.responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("99", null));

        assertThatThrownBy(() -> this.apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260612"))
                .isInstanceOf(FlightApiException.class);
    }

    @Test
    @DisplayName("항공편 조회 - items 널이면 빈 리스트 리턴")
    void getFlightScheduleNullItemsReturnEmptyListTest() {

        when(this.responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("00", null));

        List<FlightInfoResponse> result = this.apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260612");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("공항 목록 조회 성공")
    void getAirportListSuccessTest() {

        List<AirportInfoResponse> mockAirports = List.of(
                new AirportInfoResponse("NAARKJJ", "광주", null),
                new AirportInfoResponse("NAARKPC", "제주", null)
        );

        when(this.responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("00", mockAirports));

        List<AirportInfoResponse> result = this.apiClientService.getAirportList();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("공항 목록 조회 - resultCode 에러 시 FlightApiException")
    void getAirportListErrorResultCodeThrowsExceptionTest() {

        when(responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("99", null));

        assertThatThrownBy(() -> this.apiClientService.getAirportList())
                .isInstanceOf(FlightApiException.class);
    }

    @Test
    @DisplayName("공항 목록 조회 - items 널이면 빈 리스트 리턴")
    void getAirportListItemsNullReturnEmptyListTest() {

        when(responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("00", null));

        List<AirportInfoResponse> result = this.apiClientService.getAirportList();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("항공사 목록 조회 성공")
    void getAirlineListSuccessTest() {

        List<AirlineInfoResponse> mockAirlines = List.of(
                new AirlineInfoResponse("AAR", "아시아나항공", null),
                new AirlineInfoResponse("KAL", "대한항공", null)
        );

        when(this.responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("00", mockAirlines));

        List<AirlineInfoResponse> result = this.apiClientService.getAirlineList();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("항공사 목록 조회 - resultCode 에러 시 FlightApiException")
    void getAirlineListErrorResultCodeThrowsFlightApiExceptionTest() {

        when(this.responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn("99", null);

        assertThatThrownBy(() -> this.apiClientService.getAirlineList())
                .isInstanceOf(FlightApiException.class);
    }

    @Test
    @DisplayName("항공사 목록 조회 - items null 시 빈 리스트 리턴")
    void getAirlineListItemsNullReturnEmptyListTest() {

        when(this.responseSpec.body(any(ParameterizedTypeReference.class)))
                .thenReturn(this.createResponse("00", null));

        List<AirlineInfoResponse> result = this.apiClientService.getAirlineList();

        assertThat(result).isEmpty();
    }

    private <T> ApiResponseWrapper<T> createResponse(String resultCode, List<T> items) {

        ApiResponseWrapper<T> wrapper = new ApiResponseWrapper<>();
        ApiResponseWrapper.ApiResponse<T> response = new ApiResponseWrapper.ApiResponse<>();
        ApiResponseWrapper.ResponseHeader header = new ApiResponseWrapper.ResponseHeader();

        header.setResultCode(resultCode);
        header.setResultMessage("NORMAL SERVICE.");

        ApiResponseWrapper.ResponseBody<T> body = new ApiResponseWrapper.ResponseBody<>();
        ApiResponseWrapper.Items<T> itemsWrapper = new ApiResponseWrapper.Items<>();

        itemsWrapper.setItem(items);

        body.setItems(itemsWrapper);

        response.setHeader(header);
        response.setBody(body);

        wrapper.setResponse(response);

        return wrapper;
    }
}