package com.nhnacademy.springaiflyschedulepractice.tool.flight;

import com.nhnacademy.springaiflyschedulepractice.agent.AirportCodeAgent;
import com.nhnacademy.springaiflyschedulepractice.dto.response.AirportInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 공항 정보 MCP Tool
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AirportInfoTool {

    private final ApiClientService apiClientService;
    private final AirportCodeAgent airportCodeAgent;

    /**
     * 전체 공항 목록 조회
     */
    @Tool(description = """
            전체 공항 목록을 조회합니다.
            국내 모든 공항의 코드와 이름을 반환합니다.
            사용자가 '공항 리스트', '공항 목록', '어느 공항이 있어?' 등을 물을 때 사용합니다.
            """)
    public List<AirportInfoResponse> getAirportList() {

        log.info("[AirportInfoTool] MCP Tool 호출: getAirportList()");
        return this.apiClientService.getAirportList();
    }

    /**
     * 공항 이름으로 공항 코드 조회
     */
    @Tool(description = """
            공항 이름으로 공항 코드를 조회합니다.
            공항 이름을 입력하면 해당 공항의 IATA 코드를 반환합니다.
            지원하는 공항: 김포, 인천, 김해, 광주, 제주, 대구, 청주, 양양, 울산, 여수, 사천, 무안 등
            """)
    public String getAirportCode(@ToolParam(description = "공항 이름 (예: 광주, 김포, 제주)") String airportName) {


        log.info("[AirportInfoTool] MCP Tool 호출: getAirportCode(airportName={})", airportName);
        return this.airportCodeAgent.getAirportCode(airportName); // 위임

        // ErrorHandlingCallback이 AirportNotFoundException 터지면 잡아서 LLM에게 메시지 전달함
    }
}