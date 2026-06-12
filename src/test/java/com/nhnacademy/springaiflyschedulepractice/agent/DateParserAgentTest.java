package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.exception.InvalidDateFormatException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.*;

class DateParserAgentTest {

    private DateParserAgent dateParserAgent;

    // API 요청 방식: YYYYMMDD (예: 20260310)
    private static final DateTimeFormatter API_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @BeforeEach
    void setUp() {
        this.dateParserAgent = new DateParserAgent();
    }

    @Test
    @DisplayName("널 입력 시 오늘 날짜 리턴")
    void nullInputReturnTodayTest() {

        String result = this.dateParserAgent.parseDate(null);

        assertThat(result).isEqualTo(LocalDate.now().format(API_DATE_FORMATTER));
    }

    @Test
    @DisplayName("빈 문자열 입력 시 오늘 날짜 리턴")
    void blankInputReturnTodayTest() {

        String result = this.dateParserAgent.parseDate("");

        assertThat(result).isEqualTo(LocalDate.now().format(API_DATE_FORMATTER));
    }

    @Test
    @DisplayName("오늘 입력 시 오늘 날짜 리턴")
    void todayInputReturnTodayTest() {

        String result = this.dateParserAgent.parseDate("오늘");

        assertThat(result).isEqualTo(LocalDate.now().format(API_DATE_FORMATTER));
    }

    @Test
    @DisplayName("내일 입력 시 내일 날짜 리턴")
    void tomorrowInputTomorrowTest() {

        String result = this.dateParserAgent.parseDate("내일");

        assertThat(result).isEqualTo(LocalDate.now().plusDays(1).format(API_DATE_FORMATTER));
    }

    @Test
    @DisplayName("모레 입력 시 모레 날짜 리턴")
    void afterTomorrowReturnAfterTomorrowTest() {

        String result = this.dateParserAgent.parseDate("모레");

        assertThat(result).isEqualTo(LocalDate.now().plusDays(2).format(API_DATE_FORMATTER));
    }

    @Test
    @DisplayName("글피 입력 시 3일 후 날짜 리턴")
    void threeDaysLaterReturnThreeDaysLaterTest() {

        String result = this.dateParserAgent.parseDate("글피");

        assertThat(result).isEqualTo(LocalDate.now().plusDays(3).format(API_DATE_FORMATTER));
    }

    @Test
    @DisplayName("yyyy-MM-dd 입력 시 yyMMdd 리턴")
    void formatReturnConvertFormatTest() {

        String result = this.dateParserAgent.parseDate("2026-03-10");

        assertThat(result).isEqualTo("20260310");
    }

    @Test
    @DisplayName("yyyyMMdd 입력 시 그대로 리턴")
    void formatReturnFormatTest() {

        String result = this.dateParserAgent.parseDate("20260310");

        assertThat(result).isEqualTo("20260310");
    }

    @Test
    @DisplayName("잘못된 날짜 형식 입력 시 InvalidDateFormatException")
    void invalidFormatThrowException() {

        assertThatThrownBy(() -> this.dateParserAgent.parseDate("잘못된날짜입니다"))
                .isInstanceOf(InvalidDateFormatException.class);
    }
}