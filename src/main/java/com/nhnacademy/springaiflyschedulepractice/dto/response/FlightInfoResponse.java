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

        @JsonProperty("depTime")
        String departureTime, // 출발 시간 (예: "09:55")

        @JsonProperty("arrTime")
        String arrivalTime, // 도착 시간 (예: "11:25")

        @JsonProperty("economyCharge")
        Integer economyCharge, // Economy 요금

        @JsonProperty("depPlandTime")
        String scheduleDate, // 스케줄 날짜 (YYYYMMDD)

        @JsonProperty("depAirportNm")
        String departureAirport, // 출발 공항명

        @JsonProperty("arrAirportNm")
        String arrivalAirport // 도착 공항명
) {
}