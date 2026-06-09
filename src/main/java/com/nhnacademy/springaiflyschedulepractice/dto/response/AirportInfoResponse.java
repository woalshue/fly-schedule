package com.nhnacademy.springaiflyschedulepractice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AirportInfoResponse(
        @JsonProperty("airportId")
        String airportId, // 공항 ID (예: NAARKJJ)

        @JsonProperty("airportNm")
        String airportName, // 공항명 (예: 광주)

        @JsonProperty("region")
        String region // 지역 (예: 호남권)
) {
}