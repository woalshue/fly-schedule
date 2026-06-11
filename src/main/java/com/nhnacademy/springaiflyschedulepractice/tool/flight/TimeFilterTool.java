package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.TimeFilterAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 시간 필터 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TimeFilterTool {

    private final TimeFilterAgent timeFilterAgent;

    /**
     * 특정 시간 이후 항공편 필터링
     */
    @Tool(description = """
            특정 시간 이후의 항공편만 필터링합니다.
            항공사별로 그룹핑된 항공편 목록과 기준 시간을 받아 해당 시간 이후 항공편만 반환합니다.
            시간 형식은 'HH:mm' (예: 14:00, 09:30) 입니다.
            """)
    public Map<String, List<FlightInfoResponse>> filterAfterTime(
            @ToolParam(description = "항공사별 그룹핑된 항공편 목록") Map<String, List<FlightInfoResponse>> grouped,
            @ToolParam(description = "기준 시간 (예: 14:00, 09:30") String afterTime) {

        log.info("[TimeFilterTool] MCP Tool 호출: filterAfterTime(afterTime: {})", afterTime);
        return this.timeFilterAgent.filterAfterTime(grouped, afterTime);
    }

    /**
     * 특정 시간 이전 항공편 필터링
     */
    @Tool(description = """
            특정 시간 이전의 항공편만 필터링합니다.
            항공사별로 그룹핑된 항공편 목록과 기준 시간을 받아 해당 시간 이전 항공편만 반환합니다.
            시간 형식은 'HH:mm' (예: 14:00, 09:30) 입니다.
            """)
    public Map<String, List<FlightInfoResponse>> filterBeforeTime(
            @ToolParam(description = "항공사별 그룹핑된 항공편 목록") Map<String, List<FlightInfoResponse>> grouped,
            @ToolParam(description = "기준 시간 (예: 14:00, 09:30") String beforeTime) {

        log.info("[TimeFilterTool] MCP Tool 호출: filterBeforeTime(beforeTIme: {})", beforeTime);
        return this.timeFilterAgent.filterBeforeTime(grouped, beforeTime);
    }
}