package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.PriceFilterAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 가격 필터 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PriceFilterTool {

    private final PriceFilterAgent priceFilterAgent;

    /**
     * 가격 범위로 항공편 필터링
     */
    @Tool(description = """
            최소~최대 가격 범위로 항공편을 필터링합니다.
            economyCharge가 0인 항공편은 요금 정보 없음으로 필터링 대상에서 제외됩니다.
            """)
    public Map<String, List<FlightInfoResponse>> filterByPriceRange(
            @ToolParam(description = "항공사별 그룹핑된 항공편 목록") Map<String, List<FlightInfoResponse>> grouped,
            @ToolParam(description = "최소 가격 (예: 30000)") int minPrice,
            @ToolParam(description = "최대 가격 (예: 70000)") int maxPrice) {

        log.info("[PriceFilterTool] MCP Tool 호출: filterByPriceRange(minPrice={}, maxPrice={})", minPrice, maxPrice);
        return this.priceFilterAgent.filterByPriceRange(grouped, minPrice, maxPrice);
    }

    /**
     * 최소 가격 이상 항공편 필터링
     */
    @Tool(description = """
            최소 가격 이상의 항공편만 필터링합니다.
            economyCharge가 0인 항공편은 요금 정보 없음으로 필터링 대상에서 제외됩니다.
            """)
    public Map<String, List<FlightInfoResponse>> filterByMinPrice(
            @ToolParam(description = "항공사별 그룹핑된 항공편 목록") Map<String, List<FlightInfoResponse>> grouped,
            @ToolParam(description = "최소 가격 (예: 30000)") int minPrice) {

        log.info("[PriceFilterTool] MCP Tool 호출: filterByMinPrice(minPrice={})", minPrice);
        return this.priceFilterAgent.filterByMinPrice(grouped, minPrice);
    }

    /**
     * 최대 가격 이하 항공편 필터링
     */
    @Tool(description = """
            최대 가격 이하의 항공편만 필터링합니다.
            economyCharge가 0인 항공편은 요금 정보 없음으로 필터링 대상에서 제외됩니다.
            """)
    public Map<String, List<FlightInfoResponse>> filterByMaxPrice(
            @ToolParam(description = "항공사별 그룹핑된 항공편 목록") Map<String, List<FlightInfoResponse>> grouped,
            @ToolParam(description = "최대 가격 (예: 70000)") int maxPrice) {

        log.info("[PriceFilterTool] MCP Tool 호출: filterByMaxPrice(maxPrice={})", maxPrice);
        return this.priceFilterAgent.filterByMaxPrice(grouped, maxPrice);
    }
}