package com.nhnacademy.springaiflyschedulepractice.dto.response;

import java.util.List;
import java.util.Map;

/**
 * NaturalLanguageSearchController에서 응답 DTO 객체로 사용
 */
public record NaturalLanguageResponse(

        boolean success,
        String message,
        Map<String, List<FlightInfoResponse>> data
) {
}