package com.nhnacademy.springaiflyschedulepractice;

import com.nhnacademy.springaiflyschedulepractice.config.DataGoKrApiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DataGoKrApiProperties.class)
public class SpringAiFlySchedulePracticeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiFlySchedulePracticeApplication.class, args);
    }
}