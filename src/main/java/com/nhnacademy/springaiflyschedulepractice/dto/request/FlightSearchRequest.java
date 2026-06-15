package com.nhnacademy.springaiflyschedulepractice.dto.request;

/**
 * FlightSearchController 에서 요청 DTO로 사용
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