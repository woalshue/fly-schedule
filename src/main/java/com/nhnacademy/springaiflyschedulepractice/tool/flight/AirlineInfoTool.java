package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.AirlineIdAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.AirlineInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 항공사 정보 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AirlineInfoTool {

    private final ApiClientService apiClientService;
    private final AirlineIdAgent airlineIdAgent;

    /**
     * 전체 항공사 목록 조회
     */
    @Tool(description = """
            전체 항공사 목록을 조회합니다.
            국내 모든 항공사의 코드와 이름을 반환합니다.
            사용자가 '항공사 리스트', '어떤 항공사가 있어?' 등을 물을 때 사용합니다.
            """)
    public List<AirlineInfoResponse> getAirlineList() {

        log.info("[AirlineInfoTool] MCP Tool 호출: getAirlineList()");
        return this.apiClientService.getAirlineList();
    }

    /**
     * 항공사 이름으로 항공사 ID 조회
     */
    @Tool(description = """
            항공사 이름으로 항공사 ID를 조회합니다.
            항공사 이름을 입력하면 해당 항공사의 IATA 코드를 반환합니다. 
            지원하는 항공사: 대한항공, 아시아나항공, 제주항공, 에어부산, 에어서울, 진에어, 티웨이항공 등
            """)
    public String getAirlineId(@ToolParam(description = "항공사 이름 (예: 아시아나항공, 대한항공, 제주항공)") String airlineName) {

        log.info("[AirlineInfoTool] MCP Tool 호출: getAirlineId(airlineName={})", airlineName);
        return this.airlineIdAgent.getAirlineId(airlineName);
    }
}