package com.nhnacademy.springaiflyschedulepractice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AirportResponse(
        @JsonProperty("airportId")
        String airportId,

        @JsonProperty("airportNm")
        String airportName
) {
}