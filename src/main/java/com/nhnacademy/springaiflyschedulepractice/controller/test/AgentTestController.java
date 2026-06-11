package com.nhnacademy.springaiflyschedulepractice.controller.test;

import com.nhnacademy.springaiflyschedulepractice.agent.AirportCodeAgent;
import com.nhnacademy.springaiflyschedulepractice.agent.DateParserAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 에이전트 자체의 테스트
 * DateParserAgent.parseDate()가 "내일"을 올바르게 변환하는지
 * AirportCodeAgent.getAirportCode()가 공항 코드를 올바르게 반환하는지
 * 두 에이전트가 체이닝됐을 때 올바르게 동작하는지
 */
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentTestController {

    private final DateParserAgent dateParserAgent;
    private final AirportCodeAgent airportCodeAgent;

    /**
     * 날짜 파싱 테스트
     * GET /api/agent/date-parse?input=내일
     */
    @GetMapping("/date-parse")
    public String testeDateParser(@RequestParam String input) {

        try {
            String result = this.dateParserAgent.parseDate(input);
            return "날짜 파싱 결과: " + input + " -> " + result;
        } catch (Exception e) {
            return "파싱 실패: " + e.getMessage();
        }
    }

    /**
     * 공항 코드 변환 테스트
     * GET /api/agent/airport-code?input=광주
     */
    @GetMapping("/airport-code")
    public String testAirportCode(@RequestParam String input) {

        try {
            String result = this.airportCodeAgent.getAirportCode(input);
            return "공항 코드 변환: " + input + " -> " + result;
        } catch (Exception e) {
            return "변환 실패: " + e.getMessage();
        }
    }

    /**
     * 에이전트 체이닝 테스트
     * GET /api/agent/chain?departure=광주&arrival=제주&date=내일
     */
    @GetMapping("/chain")
    public String testAgentChaining(@RequestParam String departure,
                                    @RequestParam String arrival,
                                    @RequestParam String date) {

        try {
            String depCode = this.airportCodeAgent.getAirportCode(departure);
            String arrCode = this.airportCodeAgent.getAirportCode(arrival);
            String formattedDate = this.dateParserAgent.parseDate(date);

            return String.format(
                    "에이전트 체이닝 결과:\n" +
                            "  출발: %s → %s\n" +
                            "  도착: %s → %s\n" +
                            "  날짜: %s → %s",
                    departure, depCode,
                    arrival, arrCode,
                    date, formattedDate
            );
        } catch (Exception e) {
            return "처리 실패: " + e.getMessage();
        }
    }
}