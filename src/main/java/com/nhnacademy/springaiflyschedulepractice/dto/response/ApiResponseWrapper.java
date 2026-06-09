package com.nhnacademy.springaiflyschedulepractice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 공공데이터 API 응답 구조:
 * {
 *   "response": {
 *     "header": {
 *       "resultCode": "00",
 *       "resultMsg": "NORMAL SERVICE"
 *     },
 *     "body": {
 *       "items": [...],
 *       "numOfRows": 10,
 *       "pageNo": 1,
 *       "totalCount": 6
 *     }
 *   }
 * }
 * -> 실제로 필요한 데이터는 items 안에 있는데 제이슨 구조상 response -> body -> items로 거쳐 들어가야 함. 그래서 전체 구조를 감싸는 래퍼가 필요한 것임.
 *
 * @Data : 잭슨이 역직렬화(제이슨->객체)할 때 기본생성자로 객체를 만들고 세터로 값을 넣는 방식이라 필요함 (게터, 세터, 기본생성자만 있어도 동작은 함. 얘가 한 번에 다 해주는 것)
 */
@Data
public class ApiResponseWrapper {

    @JsonProperty("response")
    private ApiResponse response;

    @Data
    public static class ApiResponse {

        @JsonProperty("header")
        private ResponseHeader header;

        @JsonProperty("body")
        private ResponseBody body;
    }

    @Data
    public static class ResponseHeader {

        @JsonProperty("resultCode")
        private String resultCode;

        @JsonProperty("resultMsg")
        private String resultMessage;
    }

    @Data
    public static class ResponseBody {

        @JsonProperty("items")
        private List<FlightInfoResponse> items;

        @JsonProperty("numOfRows")
        private Integer numOfRows;

        @JsonProperty("pageNo")
        private Integer pageNo;

        @JsonProperty("totalCount")
        private Integer totalCount;
    }
}