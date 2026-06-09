package com.nhnacademy.springaiflyschedulepractice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

//@Data
//@Component
//@ConfigurationProperties(prefix = "data-go-kr.api")
//public class DataGoKrApiProperties {
//
//    private String url;
//    private String serviceKey;
//}

/**
 * 설정 클래스니까 레코드로 변경함 (설정값은 한 번 읽고 나면 바뀌면 안 되는 불변 데이터이므로)
 * @Data 나 @Setter 를 쓰면 바꿔버릴 수 있음. 불변성 보장 안 됨.
 * 레코드로 변경한 대신, 메인 클래스에 @EnableConfigurationProperties(DataGoKrApiProperties.class) 추가함
 * -> 컴포넌트 스캔 없이 명시적으로 Bean 등록 + ConfigurationProperties 바인딩
 * -> @Component(컴포넌트 스캔 자동 등록 + ConfigurationProperties 바인딩)가 없으면 Spring이 Bean으로 자동 등록 안 하기 때문에.
 *
 * @param url https://apis.data.go.kr/1613000/DmstcFlightNvgInfo
 * @param serviceKey 환경변수
 */
@ConfigurationProperties(prefix = "data-go-kr.api")
public record DataGoKrApiProperties(
        String url,
        String serviceKey
) {}