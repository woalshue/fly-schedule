package com.nhnacademy.springaiflyschedulepractice.dto.error;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * 에러 응답 DTO
 * GlobalExceptionHandler에서 예외 발생 시 공통 응답 형식으로 사용
 */
public record ErrorResponse(

        String message, // 에러 메시지

        int status, // HTTP 상태코드

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime timestamp // 에러 발생 시각
) {}