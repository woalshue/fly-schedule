package com.nhnacademy.springaiflyschedulepractice.service;

import com.nhnacademy.springaiflyschedulepractice.dto.response.AirportInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.exception.AirportNotFoundException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 공항 코드 캐싱하는 서비스
 * 애플리케이션 시작 시 @PostConstruct로 공항 목록 한 번만 로드해서 메모리에 캐싱
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AirportCodeService {

    private final ApiClientService apiClientService;

    // 공항명:공항ID 매 (예: "광주":"NAARKJJ")
    private final Map<String, String> airportCodeMap = new ConcurrentHashMap<>(); // 멀티스레드 세이프티 하도록 ConcurrentHashMap 사용

    @PostConstruct
    public void loadAirportCodes() {

        log.info("[AirportCodeService] 공항 코드 로딩 시작");

        List<AirportInfoResponse> airportResponses = this.apiClientService.getAirportList();

        airportResponses.forEach(airportResponse -> {
            this.airportCodeMap.put(airportResponse.airportName(), airportResponse.airportId());
        });

        String airportMapForPrettyPrinting = this.airportCodeMap.entrySet().stream()
                .map(entry -> "  " + entry.getKey() + " -> " + entry.getValue())
                .collect(Collectors.joining("\n"));

        log.info("[AirportCodeService] 공항 코드 {}개 로딩 완료: \n{}", airportCodeMap.size(), airportMapForPrettyPrinting);
    }

    /**
     * 공항명으로 공항 코드 조회
     *
     * @param airportName 공항명 (예: 광주, 제주)
     * @return 공항 ID (예: NAARKJJ)
     */
    public String getAirportCode(String airportName) {
        String airportCode = this.airportCodeMap.get(airportName);

        if (Objects.isNull(airportCode)) {
            log.warn("[AirportCodeService] 공항 코드를 찾을 수 없습니다: {}", airportName);
            throw new AirportNotFoundException(airportName);
        }

        return airportCode;
    }

    /**
     * 전체 공항 목록 조회
     */
    public Map<String, String> getAllAirports() {
        // 외부에서 변경 못 하도록 copyOf 사용 (불변 Map 리턴 -> 외부에서 수정 시도하면 예외 터짐)
        return Map.copyOf(this.airportCodeMap);
    }
}