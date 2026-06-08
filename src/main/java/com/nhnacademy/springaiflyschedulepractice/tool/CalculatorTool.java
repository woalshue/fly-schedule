package com.nhnacademy.springaiflyschedulepractice.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTool {

    /**
     * 두 숫자의 합을 계산하는 Tool
     * description을 보고 언제 호출할지 결정
     * a, b: LLM이 자동으로 추출한 값
     * LLM이 a + b를 사용하여 답변 생성
     */
    @Tool(description = "두 숫자의 합을 계산합니다.")
    public int add(@ToolParam(description = "첫 번쨰 숫자") int a,
                   @ToolParam(description = "두 번째 숫자") int b) {

        return a + b;
    }

    @Tool(description = "두 숫자의 곱을 계산합니다.")
    public int multiply(@ToolParam(description = "첫 번째 숫자") int a,
                        @ToolParam(description = "두 번째 숫자") int b) {

        return a * b;
    }
}