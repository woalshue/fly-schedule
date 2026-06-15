package com.nhnacademy.springaiflyschedulepractice.dto.response;

import java.util.List;
import java.util.Map;

/**
 * NaturalLanguageSearchController, FlightSearchController 에서 응답 DTO로 사용
 */
public record FlightSearchResponse(

        boolean success,
        String message,
        Map<String, List<FlightInfoResponse>> data
) {
}