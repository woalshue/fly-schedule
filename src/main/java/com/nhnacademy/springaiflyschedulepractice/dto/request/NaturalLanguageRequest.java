package com.nhnacademy.springaiflyschedulepractice.dto.request;

/**
 * 자연어 항공편 검색 요청 DTO
 * NaturalLanguageSearchController (/api/nl-search/search) (오케스트레이션 검색) 에서 RequestBody로 사용
 */
public record NaturalLanguageRequest(
        String message, // 사용자가 입력한 자연어 문장
        String model // 파라미터 추출에 사용할 LLM
) {
}