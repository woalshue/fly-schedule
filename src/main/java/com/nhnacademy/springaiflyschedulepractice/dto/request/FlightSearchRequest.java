package com.nhnacademy.springaiflyschedulepractice.dto.request;

/**
 * 항공편 검색 요청 DTO
 * FlightSearchController (/api/flight-search/search) (폼 기반 직접 검색) 에서 RequestBody로 사용
 * 출발지, 도착지, 날짜는 필수
 * 시간, 가격 필터는 선택 (널 허용)
 */
public record FlightSearchRequest(
        String departure,
        String arrival,
        String date,
        String afterTime,
        String beforeTime,
        Integer minPrice,
        Integer maxPrice
) {
}