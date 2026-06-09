package com.nhnacademy.springaiflyschedulepractice;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest
@Slf4j
class SpringBootApplicationContextTest {

    @Autowired
    Environment environment;

    @Test
    public void envTest() {

        String result = this.environment.getProperty("spring.ai.google.genai.api-key");
        log.info("제미나이 키에 대한 결과: {}", result);

        Assertions.assertNotNull(result);
    }
}