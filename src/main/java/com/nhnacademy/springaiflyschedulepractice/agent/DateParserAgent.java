package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.exception.InvalidDateFormatException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * 날짜 파싱 A2A 에이전트
 * Spring Service로 구현된 에이전트 (에이전트 = 전문화된 역할을 가진 Service 컴포넌트)
 * <p>
 * A2A에서 에이전트란:
 * 특정 도메인(날짜, 공항코드 등)에 특화된 컴포넌트
 * Spring의 @Service, @Component로 구현
 * 다른 에이저트/서비스에서 주입받아서 사용
 * 단일 책임 원칙(SRP) 따름
 */
@Service
@Slf4j
public class DateParserAgent {

    // API 요청 방식: YYYYMMDD (예: 20260310)
    private static final DateTimeFormatter API_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    // 입력 형식: YYYY-MM-DD (예: 2026-03-10)
    private static final DateTimeFormatter INPUT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 사용자의 날짜 표현을 API 요청 방식(yyyyMMdd)으로 변환
     * Spring Service의 일반 메서드와 동일하게 구현
     * A2A Agent = 전문화된 역할을 가진 Spring Service
     *
     * @param dateInput 날짜 입력 (예: "내일", "2026-03-10", "20260310")
     * @return API 요청 형식 날짜 (예: "20260310")
     */
    public String parseDate(String dateInput) {

        log.info("[DateParserAgent] 날짜 파싱 요청 - 사용자 입력: {}", dateInput);

        // 널이거나 빈 문자열이면 오늘 날짜 리턴 (TODO 오늘 날짜 리턴으로 교재에 되어 있어서 이렇게 했는데, 다른 방어적 프로그래밍도 고민해보자..)
        if (Objects.isNull(dateInput) || dateInput.isBlank()) {
            log.info("[DateParserAgent] 사용자 입력이 null이거나 비어있으므로 오늘 날짜를 반환합니다.");
            return LocalDate.now().format(API_DATE_FORMATTER);
        }

        String normalized = dateInput.trim(); // 공백 제거

        // 이미 API 요청 형식(yyyyMMdd)인지 체크
        // 정규표현식: 숫자 8개 (예: 20260310)
        if (normalized.matches("\\d{8}")) {
            log.info("[DateParserAgent] 사용자 입력이 이미 API 형식의 날짜입니다 - {}", normalized);
            return normalized;
        }

        normalized = normalized.toLowerCase(); // 한글은 상관없는데 영어라면 TOMORROW -> tomorrow

        LocalDate today = LocalDate.now();

        // 자연어 표현 처리 ("내일", "모레" 등의 상대적 날짜를 실제 날짜로 변환
        if ("오늘".equals(normalized)) {
            return today.format(API_DATE_FORMATTER);
        } else if ("내일".equals(normalized)) {
            return today.plusDays(1).format(API_DATE_FORMATTER);
        } else if ("모레".equals(normalized) || "내일모레".equals(normalized) || "내일 모레".equals(normalized)) {
            return today.plusDays(2).format(API_DATE_FORMATTER);
        } else if ("글피".equals(normalized)) {
            return today.plusDays(3).format(API_DATE_FORMATTER);
        } else {
            return this.parseSpecificDate(normalized); // 헬퍼 호출
        }
    }

    /**
     * 특정 날짜 형식(yyyy-MM-dd)을 파싱
     *
     * @param dateInput "2026-03-10" 형식의 날짜 문자열
     * @return "20260310" 형식으로 변환된 날짜
     */
    private String parseSpecificDate(String dateInput) {

        try {
            // String -> LocalDate 변환
            LocalDate inputDate = LocalDate.parse(dateInput, INPUT_DATE_FORMATTER);

            // LocalDate -> String(yyyyMMdd) 변환
            return inputDate.format(API_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.error("[DateParserAgent] 잘못된 날짜 형식: {}", dateInput);

            // 커스텀 예외 던짐
            throw new InvalidDateFormatException(dateInput);
        }
    }
}