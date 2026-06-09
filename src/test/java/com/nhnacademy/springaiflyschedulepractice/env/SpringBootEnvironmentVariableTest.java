package com.nhnacademy.springaiflyschedulepractice.env;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest
@Slf4j
class SpringBootEnvironmentVariableTest {

    @Autowired
    Environment environment;

    @Test
    @DisplayName(".env 파일 환경변수 테스트 (Gemini API Key)")
    void geminiApiKeyEnvVarTest() {

        String result = this.environment.getProperty("spring.ai.google.genai.api-key");
        log.info("Gemini API Key: {}", result);

        Assertions.assertNotNull(result, "Gemini API Key가 null이면 안 됩니다.");
    }

    @Test
    @DisplayName(".env 파일 환경변수 테스트 (공공데이터 API Key)")
    void dataGoKrApiKeyEnvVarTest() {

        String result = this.environment.getProperty("data-go-kr.api.service-key");
        log.info("공공데이터 API Key: {}", result);

        Assertions.assertNotNull(result, "Data.go.kr API Key가 null이면 안 됩니다.");
    }
}