package com.nhnacademy.springaiflyschedulepractice.dto.error;

import java.time.LocalDateTime;

public record ErrorResponse(
        boolean error,
        String message,
        int status,
        LocalDateTime timestamp
) {}