package com.nhnacademy.springaiflyschedulepractice.dto.request;

/**
 * NaturalLanguageSearchController에서 요청 DTO로 사용
 */
public record NaturalLanguageRequest(
        String message,
        String model
) {
}