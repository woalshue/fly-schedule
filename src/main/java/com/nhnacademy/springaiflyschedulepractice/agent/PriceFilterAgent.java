package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 가격 필터 A2A 에이전트
 * 특정 가격 범위의 항공편만 필터링
 * economyCharge가 0인 경우는 '요금 정보 없음' 이라 필터링 대상에서 제외
 */
@Service
@Slf4j
public class PriceFilterAgent {

    /**
     * 최소 가격 이상의 항공편 필터링
     *
     * @param grouped  항공사별 그룹핑된 항공편
     * @param minPrice 최소 가격
     * @return 필터링된 항공편
     */
    public Map<String, List<FlightInfoResponse>> filterByMinPrice(
            Map<String, List<FlightInfoResponse>> grouped, int minPrice) {

        log.info("[PriceFilterAgent] 최소 가격 필터링 시작 ({}원 이상)", minPrice);
        return filter(grouped, flight ->
                Objects.nonNull(flight.economyCharge())
                        && flight.economyCharge() > 0
                        && flight.economyCharge() >= minPrice);
    }

    /**
     * 최대 가격 이하의 항공편 필터링
     *
     * @param grouped  항공사별 그룹핑된 항공편
     * @param maxPrice 최대 가격
     * @return 필터링된 항공편
     */
    public Map<String, List<FlightInfoResponse>> filterByMaxPrice(
            Map<String, List<FlightInfoResponse>> grouped, int maxPrice) {

        log.info("[PriceFilterAgent] 최대 가격 필터링 시작 ({}원 이하)", maxPrice);
        return filter(grouped, flight ->
                Objects.nonNull(flight.economyCharge())
                        && flight.economyCharge() > 0
                        && flight.economyCharge() <= maxPrice);
    }

    /**
     * 가격 범위로 항공편 필터링
     *
     * @param grouped  항공사별 그룹핑된 항공편
     * @param minPrice 최소 가격
     * @param maxPrice 최대 가격
     * @return 필터링된 항공편
     */
    public Map<String, List<FlightInfoResponse>> filterByPriceRange(
            Map<String, List<FlightInfoResponse>> grouped, int minPrice, int maxPrice) {

        log.info("[PriceFilterAgent] 가격 범위 필터링 시작 ({}원 ~ {}원)", minPrice, maxPrice);
        return filter(grouped, flight -> // 이 조건을 각 항공편에 적용
                Objects.nonNull(flight.economyCharge()) // 요금 정보가 존재하고
                        && flight.economyCharge() > 0 // 요금 정보가 0보다 커야 하고 (요금 정보 없음 제외 위해)
                        && flight.economyCharge() >= minPrice // minPrice 이상이고
                        && flight.economyCharge() <= maxPrice); // maxPrice 이하
    }

    /**
     * 공통 필터링 헬퍼
     */
    private Map<String, List<FlightInfoResponse>> filter(Map<String, List<FlightInfoResponse>> grouped,
                                                         Predicate<FlightInfoResponse> predicate) {

        // 각 항공사별로 조건에 맞는 항공편만 남기기
        return grouped.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey, // 항공사명 그대로
                        e -> e.getValue().stream()
                                .filter(predicate) // 조건 적용
                                .toList()
                ))
                // 빈 리스트 항공사 제거
                .entrySet().stream()
                .filter(e -> !e.getValue().isEmpty()) // 빈 리스트 제거
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}