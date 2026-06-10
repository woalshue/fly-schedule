package com.nhnacademy.springaiflyschedulepractice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 요구사항에는 클래스로 되어 있는데, 레코드로 변경함 (DTO도 한 번 만들면 바뀌지 않는 불변이니까)
 * @Data : getter, toString, equals, hashCode 자동 생성
 * @Builder : 생성자로 대체 가능
 * @NoArgsConstructor : 레코드는 불변이라 기본 생성자 개념 없음
 * @AllArgsConstructor : 모든 필드 받는 생성자 자동 생성
 * -> 전부 필요 없음 (레코드가 자동으로 제공)
 */
public record FlightInfoResponse(

        @JsonProperty("vihicleId")
        String flightId, // 편명 (예: OZ8141)

        @JsonProperty("airlineNm")
        String airlineName, // 항공사명 (예: 아시아나항공)

        @JsonProperty("depPlandTime")
        String departurePlanTime, // 출발 예정 시간 (YYYYMMDDHHMI) (숫자로 넘어오는데 잭슨이 문자열로 잘 변환해주고 LLM이 잘 파싱해줌)

        @JsonProperty("arrPlandTime")
        String arrivalPlanTime, // 도착 예정 시간 (YYYYMMDDHHMI) (숫자로 넘어오는데 잭슨이 문자열로 잘 변환해주고 LLM이 잘 파싱해줌)

        @JsonProperty("economyCharge")
        Integer economyCharge, // Economy 요금

        @JsonProperty("depAirportNm")
        String departureAirport, // 출발 공항명

        @JsonProperty("arrAirportNm")
        String arrivalAirport // 도착 공항명
) {
}