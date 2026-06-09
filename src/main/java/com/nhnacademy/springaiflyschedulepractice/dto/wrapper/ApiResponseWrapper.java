package com.nhnacademy.springaiflyschedulepractice.dto.wrapper;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 공공데이터 API 응답 구조(GetArprtList 예시):
 *  * {
 *  *   "response": {
 *  *     "header": {
 *  *       "resultCode": "00",
 *  *       "resultMsg": "NORMAL SERVICE."
 *  *     },
 *  *     "body": {
 *  *       "items": {
 *  *         "item": [
 *  *           {
 *  *             "airportId": "NAARKJB",
 *  *             "airportNm": "무안"
 *  *           },
 *  *           {
 *  *             "airportId": "NAARKJJ",
 *  *             "airportNm": "광주"
 *  *           }, ...
 *  *         ]
 *  *       }
 *  *     }
 *  *   }
 *  * }
 * -> 실제로 필요한 데이터는 items 안에 있는데 제이슨 구조상 response -> body -> items로 거쳐 들어가야 함. 그래서 전체 구조를 감싸는 래퍼가 필요한 것임.
 *
 * @Data : 잭슨이 역직렬화(제이슨->객체)할 때 기본생성자로 객체를 만들고 세터로 값을 넣는 방식이라 필요함 (게터, 세터, 기본생성자만 있어도 동작은 함. 얘가 한 번에 다 해주는 것)
 *
 * 왜 제네릭 썼나?
 * 공공데이터 API는 항공편 조회, 공항 목록 조회, 항공사 목록 조회 등 여러 엔드포인트가 있는데, 응답 구조가 다 똑같음:
 * response -> header / body -> items -> item[]
 * 초기에는 FlightInfoResponse로 타입을 고정한 Wrapper를 썼으나,
 * AirportResponse(공항 목록 조회), 항공사 목록 조회 등 엔드포인트가 추가될 때마다 Wrapper를 매번 새로 만들어야 하는 중복 문제가 있었음
 * 따라서, ApiResponseWrapper<T>로 제네릭화해서 타입만 바꿔서 재사용할 수 있도록 함:
 * ApiResponseWrapper<FlightInfoResponse> - 항공편 조회
 * ApiResponseWrapper<AirportResponse>    - 공항 목록 조회
 * 단, 잭슨이 제네릭 타입 역직렬화할 때 런타임에 타입 정보 날라가니까 .body(new ParameterizedTypeReference<ApiResponseWrapper<T>>() {})를 써야 함.
 */
@Data
public class ApiResponseWrapper<T> {

    @JsonProperty("response")
    private ApiResponse<T> response;

    @Data
    public static class ApiResponse<T> {

        @JsonProperty("header")
        private ResponseHeader header;

        @JsonProperty("body")
        private ResponseBody<T> body;
    }

    @Data
    public static class ResponseHeader {

        @JsonProperty("resultCode")
        private String resultCode;

        @JsonProperty("resultMsg")
        private String resultMessage;
    }

    @Data
    public static class ResponseBody<T> {

        @JsonProperty("items")
        private Items<T> items; // List<T>에서 Items<T>로 변경함

        @JsonProperty("numOfRows")
        private Integer numOfRows;

        @JsonProperty("pageNo")
        private Integer pageNo;

        @JsonProperty("totalCount")
        private Integer totalCount;
    }

    @Data
    public static class Items<T> {

        @JsonProperty("item")
        private List<T> item; // 실제 배열 여기에 있음
    }
}

// 왜 제네릭 T 썼는지 자바독에 정리!!!!!