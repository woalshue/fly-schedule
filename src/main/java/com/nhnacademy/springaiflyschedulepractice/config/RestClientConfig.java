package com.nhnacademy.springaiflyschedulepractice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * RestClient를 외부에서 직접 생성하지 말고, Spring Bean으로 주입받기 위해 Bean으로 등록
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}