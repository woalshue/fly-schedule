package com.nhnacademy.springaiflyschedulepractice.exception;

public class InvalidDateFormatException extends RuntimeException {
    public InvalidDateFormatException(String format) {
        super("날짜 형식이 올바르지 않습니다: " + format);
    }
}