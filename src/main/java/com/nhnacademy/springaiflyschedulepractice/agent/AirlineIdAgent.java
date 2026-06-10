package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.AirlineInfoResponse;
import com.nhnacademy.springaiflyschedulepractice.exception.AirlineNotFoundException;
import com.nhnacademy.springaiflyschedulepractice.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 항공사 ID 매핑 A2A 에이전트
 * 항공사 이름 -> 항공사 ID 변환
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AirlineIdAgent {

    private final ApiClientService apiClientService;

    // {항공사명:ID} 캐싱
    private Map<String, String> airlineIdCache = new ConcurrentHashMap<>();

    public String getAirlineId(String airlineName) {

        log.info("[AirlineIdAgent] getAirlineId(airlineName={}) 호출", airlineName);

        // 캐시가 없으면 먼저 로드
        if (this.airlineIdCache.isEmpty()) { // ConcurrentHashMap으로 초기화 해 놨으니 null일수는 없음 (비었는지 체크)
            log.info("[AirlineIdAgent] 항공사 목록 캐시가 비어있습니다. API 호출하여 캐싱합니다.");
            this.loadAirlineCodes();
        } else {
            log.info("[AirlineIdAgent] 항공사 목록 캐시가 이미 존재합니다. 캐시에서 조회합니다.");
        }

        String airlineId = this.airlineIdCache.get(airlineName);

        if (Objects.isNull(airlineId)) {
            log.warn("[AirlineIdAgent] 항공사 ID를 찾을 수 없습니다: {}", airlineName);
            throw new AirlineNotFoundException(airlineName);
        }

        log.info("[AirlineIdAgent] 항공사 ID 조회 결과 - airlineName: {}, airlineId: {}", airlineName, airlineId);
        return airlineId;
    }

    private void loadAirlineCodes() {

        log.info("[AirlineIdAgent] getAirlineList() 호출");

        List<AirlineInfoResponse> airlineInfoResponseList = this.apiClientService.getAirlineList();

        // 캐싱 업데이트
        // 참조 교체는 airlineIdCache 필드자체를 새 객체로 바꾸는거라 다른 스레드가 이전 객체를 계속 바라볼 수가 있음
        // 새 HashMap으로 교체하는 순간 다른 스레드가 이전 참조 볼 수 있으므로 ConcurrentHashMap 유지하면서 덮어쓰기
        // 모든 스레드가 항상 같은 Map 인스턴스를 참조하니까 안전
        log.info("[AirlineIdAgent] API에서 가져온 데이터로 항공사 목록 캐시를 업데이트합니다.");
        this.airlineIdCache.clear(); // 기존 맵 비우기
        this.airlineIdCache.putAll(airlineInfoResponseList.stream()
                .collect(Collectors.toMap(
                        AirlineInfoResponse::airlineName,
                        AirlineInfoResponse::airlineId
                )));

        // pretty printing 위해서
        String airlineMapStrForPrettyPrinting = this.airlineIdCache.entrySet().stream()
                .map(e -> "  " + e.getKey() + " -> " + e.getValue())
                .collect(Collectors.joining("\n"));

        log.info("[AirlineIdAgent] 항공사 {}개 캐싱 완료: \n{}", this.airlineIdCache.size(), airlineMapStrForPrettyPrinting);
    }
}