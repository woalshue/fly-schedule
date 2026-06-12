package com.nhnacademy.springaiflyschedulepractice.agent;

import com.nhnacademy.springaiflyschedulepractice.dto.response.FlightInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class PriceFilterAgentTest {

    private PriceFilterAgent priceFilterAgent;
    private Map<String, List<FlightInfoResponse>> mockGrouped;

    @BeforeEach
    void setUp() {

        this.priceFilterAgent = new PriceFilterAgent();

        this.mockGrouped = Map.of(
                "아시아나항공", List.of(
                        new FlightInfoResponse("OZ8141", "아시아나항공", "202606111000", "202606111055", 49800, "광주", "제주"),
                        new FlightInfoResponse("OZ8143", "아시아나항공", "202606111300", "202606111355", 49800, "광주", "제주")
                ),
                "대한항공", List.of(
                        new FlightInfoResponse("KAL1607", "대한항공", "202606111040", "202606111135", 49900, "광주", "제주")
                ),
                "진에어", List.of(
                        new FlightInfoResponse("LJ451", "진에어", "202606110915", "202606111010", 0, "광주", "제주")
                )
        );
    }

    @Test
    @DisplayName("최소 가격 필터링 - 49900원 이상 - 대한항공")
    void filterByMinPriceTest() {

        Map<String, List<FlightInfoResponse>> result = this.priceFilterAgent.filterByMinPrice(this.mockGrouped, 49900);

        assertThat(result).containsKey("대한항공");
        assertThat(result).doesNotContainKey("아시아나항공");
        assertThat(result).doesNotContainKey("진에어"); // 0원은 필터링에서 아예 제외니까
    }

    @Test
    @DisplayName("최대 가격 필터링 - 49800원 이하 - 아시아나항공")
    void filterByMaxPriceTest() {

        Map<String, List<FlightInfoResponse>> result = this.priceFilterAgent.filterByMaxPrice(this.mockGrouped, 49800);

        assertThat(result).containsKey("아시아나항공");
        assertThat(result).doesNotContainKey("대한항공");
        assertThat(result).doesNotContainKey("진에어"); // 0원은 필터링에서 아예 제외니까
    }

    @Test
    @DisplayName("가격 범위 필터링 - 49800원 ~ 49900원 - 아시아나항공, 대한항공")
    void filterByPriceRangeTest() {

        Map<String, List<FlightInfoResponse>> result = this.priceFilterAgent.filterByPriceRange(this.mockGrouped, 49800, 49900);

        assertThat(result).containsKey("아시아나항공");
        assertThat(result).containsKey("대한항공");
        assertThat(result).doesNotContainKey("진에어"); // 0원은 필터링에서 아예 제외니까
    }

    @Test
    @DisplayName("가격 범위 필터링 - 필터링되는 항공편 없으면 빈 Map 리턴")
    void filterByPriceRangeNoMatchReturnsEmptyMapTest() {

        Map<String, List<FlightInfoResponse>> result = this.priceFilterAgent.filterByPriceRange(this.mockGrouped, 100000, 200000);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("0원(요금 정보 없음) 항공편은 모든 필터에서 제외")
    void zeroChargeExcludedTest() {

        Map<String, List<FlightInfoResponse>> result = this.priceFilterAgent.filterByMinPrice(this.mockGrouped, 1);

        assertThat(result).doesNotContainKey("진에어");
    }
}