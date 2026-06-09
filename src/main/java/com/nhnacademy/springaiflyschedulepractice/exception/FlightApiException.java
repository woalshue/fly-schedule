package com.nhnacademy.springaiflyschedulepractice.exception;

/**
 * 기존에는 ApiClientService에서 빈 리스트를 반환하는데, 이러면 호출하는 쪽에서 에러인지 결과가 없는건지 구분이 안 됨.
 * 그래서 커스텀 예외 만들었음
 */
public class FlightApiException extends RuntimeException {

    public FlightApiException(String message) {
        super(message);
    }

    public FlightApiException(String message, Throwable cause) {
        super(message, cause);
    }
}