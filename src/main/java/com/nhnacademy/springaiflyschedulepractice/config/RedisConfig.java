package com.nhnacademy.springaiflyschedulepractice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * RedisTemplate 직접 써서 대화 내용 저장
 * JSON 문자열로 직접 직렬화해서 저장
 * RedisTemplate<String, String>으로 단순하게 처리하고, 객체는 ObjectMapper로 JSON 문자열로 변환해서 저장
 */
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory redisConnectionFactory) {

        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);

        // Key, Value 모두 String으로 직렬화
        // 객체는 ObjectMapper로 JSON 문자열로 변환해서 저장
        StringRedisSerializer serializer = new StringRedisSerializer();
        template.setKeySerializer(serializer);
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(serializer);
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();
        return template;
    }
}