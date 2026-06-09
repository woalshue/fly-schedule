package com.nhnacademy.springaiflyschedulepractice.service;

import com.nhnacademy.springaiflyschedulepractice.config.DataGoKrApiProperties;
import com.nhnacademy.springaiflyschedulepractice.dto.response.ApiResponseWrapper;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.exception.FlightApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 공공데이터 항공편 API를 호출해서 항공편 목록을 반환하는 서비스
 * RestClient로 HTTP GET 요청을 보내고, 응답을 ApiResponseWrapper로 역직렬화해서 FlightInfoResponse 목록을 반환
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApiClientService {

    private final DataGoKrApiProperties dataGoKrApiProperties;
    private final RestClient restClient;

    /**
     * 항공편 스케줄 조회
     *
     * @param depAirportId 출발 공항 ID (예: NAARKJJ)
     * @param arrAirportId 도착 공항 ID (예: NAARKPC)
     * @param date         조회 일자 (YYYYMMDD)
     * @return 항공편 정보 목록
     */
    public List<FlightInfoResponse> getFlightSchedule(String depAirportId,
                                                      String arrAirportId,
                                                      String date) {

        try {
            // UriComponentsBuilder로 쿼리 파라미터 조립
            String url = UriComponentsBuilder.fromUriString(this.dataGoKrApiProperties.url() + "/getDomesticFlightSchedule")
                    .queryParam("serviceKey", this.dataGoKrApiProperties.serviceKey()) // 공공데이터 인증키
                    .queryParam("depAirportId", depAirportId)
                    .queryParam("arrAirportId", arrAirportId)
                    .queryParam("depPlandTime", date)
                    .queryParam("_type", "json") // XML 대신 JSON으로 받겠다는 것
                    .build()
                    .encode(StandardCharsets.UTF_8) // URL 인코딩
                    .toUriString();

            log.info("[ApiClientService] API 호출: {}", url);

            // RestClient로 GET 요청 보내고, 응답 제이슨을 ApiResponseWrapper로 역직렬화 (잭슨이 자동으로 처리)
            ApiResponseWrapper response = this.restClient.get()
                    .uri(URI.create(url))
                    .retrieve()
                    .body(ApiResponseWrapper.class);

            /**
             * 공공 데이터 API는 HTTP 200이어도 resultCode로 성공-실패 구분함
             * "00" 이면 정상, 그 외엔 에러
             */
            if (Objects.nonNull(response) && Objects.nonNull(response.getResponse())) {
                String resultCode = response.getResponse().getHeader().getResultCode();

                if ("00".equals(resultCode)) {
                    List<FlightInfoResponse> items = response.getResponse().getBody().getItems();

                    // items가 null인 경우(항공편이 없는 경우) NPE 방지 위해 빈 리스트 리턴
                    if (Objects.isNull(items)) {
                        log.info("[ApiClientService] items가 null입니다.");
                        return Collections.emptyList();
                    }

                    log.info("항공편 {}건 조회 완료", items.size());
                    return items;
                } else {
                    // resultCode가 "00"이 아닐 때 (API가 에러를 반환한 것)
                    String resultMessage = response.getResponse().getHeader().getResultMessage();

                    log.error("[ApiClientService] 항공편 API 에러 - resultCode: {}, resultMessage: {}", resultCode, resultMessage);
                    throw new FlightApiException("항공편 API 에러 - resultCode: " + resultCode + ", resultMessage: " + resultMessage);
                }
            }

            return Collections.emptyList();
        } catch (Exception e) {
            log.error("[ApiClientService] 항공편 API 호출 실패", e);
            throw new FlightApiException("항공편 API 호출 실패", e);
        }
    }
}