package com.nhnacademy.springaiflyschedulepractice.aspect;

import com.nhnacademy.springaiflyschedulepractice.tool.FlightSearchTool;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

/**
 * 프록시 생성 여부만 확인
 * FlightSearchTool에 @Tool 어노테이션 붙어있으니 AOP가 제대로 걸리는지만 확인.
 */
@SpringBootTest
class ToolCallMonitoringAspectTest {

    @Autowired
    private FlightSearchTool flightSearchTool;

    @Test
    @DisplayName("FlightSearchTool이 AOP 프록시로 감싸져 있는지 확인")
    void flightSearchToolIsProxyTest() {

        assertThat(AopUtils.isAopProxy(this.flightSearchTool)).isTrue();
    }
}