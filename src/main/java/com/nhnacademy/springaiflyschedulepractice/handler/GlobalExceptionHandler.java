package com.nhnacademy.springaiflyschedulepractice.handler;

import com.nhnacademy.springaiflyschedulepractice.dto.error.ErrorResponse;
import com.nhnacademy.springaiflyschedulepractice.exception.AirlineNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.exception.AirportNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.exception.FlightApiException;
import com.nhnacademy.springaiflyschedulepractice.exception.InvalidDateFormatException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(FlightApiException.class)
    public ResponseEntity<ErrorResponse> handleFlightApiException(FlightApiException e) {

        log.error("[GlobalExceptionHandler] FlightApiException: {}", e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY) // 502 (외부 API 호출 실패는 우리 서버 내부 오류가 아니라 외부 서비스 문제라서 502로 함)
                .body(new ErrorResponse(e.getMessage(), HttpStatus.BAD_GATEWAY.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(InvalidDateFormatException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDateFormatException(InvalidDateFormatException e) {

        log.error("[GlobalExceptionHandler] InvalidDateFormatException: {}", e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST) // 400 (사용자의 잘못된 입력 문제니까)
                .body(new ErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(AirportNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAirportNotFoundException(AirportNotFoundException e) {

        log.error("[GlobalExceptionHandler] AirportNotFoundException: {}", e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // 404
                .body(new ErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(AirlineNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAirlineNotFoundException(AirlineNotFoundException e) {

        log.error("[GlobalExceptionHandler] AirlineNotFoundException: {}", e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // 404
                .body(new ErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException e) {

        log.error("[GlobalExceptionHandler] RuntimeException: {}", e.getMessage(), e);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR) // 500
                .body(new ErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), LocalDateTime.now()));
    }
}