package com.nhnacademy.springaiflyschedulepractice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AirlineInfoResponse(

        @JsonProperty("airlineId")
        String airlineId, // 항공사 ID (예: AAR)

        @JsonProperty("airlineNm")
        String airlineName, // 항공사명 (예: 아시아나항공)

        @JsonProperty("category")
        String category // FSC/LCC 구분
) {
}