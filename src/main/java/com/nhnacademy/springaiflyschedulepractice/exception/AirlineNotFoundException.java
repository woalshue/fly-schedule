package com.nhnacademy.springaiflyschedulepractice.exception;

public class AirlineNotFoundException extends RuntimeException {
    public AirlineNotFoundException(String airlineName) {
        super("항공사 ID를 찾을 수 없습니다: " + airlineName);
    }
}