package com.nhnacademy.springaiflyschedulepractice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * NaturalLanguageSearchController에서 응답 DTO 객체로 사용
 */
public record NaturalLanguageResponse(

        @JsonProperty("success")
        boolean success,

        @JsonProperty("message")
        String message,

        @JsonProperty("result")
        Map<String, List<FlightInfoResponse>> data
) {}