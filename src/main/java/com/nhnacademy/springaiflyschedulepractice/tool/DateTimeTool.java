package com.nhnacademy.springaiflyschedulepractice.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// 날짜 계산 Tool
@Component
public class DateTimeTool {

    /**
     * '내일', '모레' 같은 날짜를 실제 날짜로 변환
     */
    @Tool(description = "상대적 날짜를 실제 날짜(YYYY-MM-DD)로 변환합니다. '내일', '모레', '일주일 뒤' 등을 지원합니다.")
    public String parseDate(@ToolParam(description = "상대적 날짜 표현 (예: 내일, 모레, 3일 뒤)") String relativeDate) {

        LocalDateTime today = LocalDateTime.now();

        String result = "날짜를 인식할 수 없습니다: " + relativeDate;

        if (relativeDate.equals("내일")) {
            result = today.plusDays(1).toLocalDate().toString();
        } else if (relativeDate.equals("모레")) {
            result = today.plusDays(2).toLocalDate().toString();
        } else if (relativeDate.equals("글피")) {
            result = today.plusDays(3).toLocalDate().toString();
        } else if (relativeDate.contains("일 뒤")) {
            int days = Integer.parseInt(relativeDate.replaceAll("[^0-9]", ""));
            result = today.plusDays(days).toLocalDate().toString();
        }

        return result;
    }
}