package com.nhnacademy.springaiflyschedulepractice.exception;

public class AirportNotFoundException extends RuntimeException {
    public AirportNotFoundException(String airportName) {
        super("알 수 없는 공항입니다: " + airportName);
    }
}
