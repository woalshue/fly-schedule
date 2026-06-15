package com.nhnacademy.springaiflyschedulepractice.dto.response;

import com.nhnacademy.springaiflyschedulepractice.dto.flight.FlightInfoResponse;

import java.util.List;
import java.util.Map;

/**
 * 항공편 검색 결과 응답 DTO
 * FlightSearchController (/api/flight-search/search), NaturalLanguageSearchController (/api/nl-search/search) 공통 응답 형식
 */
public record FlightSearchResponse(

        boolean success, // 검색 성공 여부
        String message, // 결과 안내 메시지
        Map<String, List<FlightInfoResponse>> data // 항공사 이름을 key로 하는 항공편 목록 (검색 결과 없으면 널)
) {
}