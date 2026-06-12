package com.nhnacademy.springaiflyschedulepractice.aspect;

import com.nhnacademy.springaiflyschedulepractice.service.ChatService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

/**
 * 프록시 생성 여부만 확인
 */
@SpringBootTest
class ElapsedTimeAspectTest {

    @Autowired
    private ChatService chatService;

    @Test
    @DisplayName("ChatService가 AOP 프록시로 감싸져 있는지 확인")
    void chatServiceIsProxyTest() {

        assertThat(AopUtils.isAopProxy(this.chatService)).isTrue();
    }
}