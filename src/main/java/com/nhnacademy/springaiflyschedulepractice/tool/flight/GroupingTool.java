package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.GroupingAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 그룹핑 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class GroupingTool {

    private final GroupingAgent groupingAgent;

    /**
     * 항공사별 그룹핑
     */
    @Tool(description = """
            항공편 목록을 항공사별로 그룹핑합니다.
            항공편 목록을 받아 항공사별로 정리된 Map을 반환합니다.
            """)
    public Map<String, List<FlightInfoResponse>> groupByAirline(
            @ToolParam(description = "항공편 목록") List<FlightInfoResponse> flights) {

        log.info("[GroupingTool] MCP Tool 호출: groupByAirline(flights={}편)", flights.size());
        return this.groupingAgent.groupByAirline(flights);
    }

    /**
     * 시간대별 그룹핑
     */
    @Tool(description = """
            항공편 목록을 시간대별로 그룹핑합니다.
            오전(~12시), 오후(12~18시), 저녁(18시~)으로 구분합니다.
            """)
    public Map<String, List<FlightInfoResponse>> groupByTimeSlot(
            @ToolParam(description = "항공편 목록") List<FlightInfoResponse> flights) {

        log.info("[GroupingTool] MCP Tool 호출: groupByTimeSlot(flights={}편)", flights.size());
        return this.groupingAgent.groupByTimeSlot(flights);
    }
}