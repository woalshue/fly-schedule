package com.nhnacademy.springaiflyschedulepractice.callback;

import com.nhnacademy.springaiflyschedulepractice.config.CacheProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CachingCallbackTest {

    @Mock
    private CacheProperties cacheProperties;

    @InjectMocks
    private CachingCallback cachingCallback;

    @BeforeEach
    void setUp() {
        /**
         * Mockito에서 when(..).thenReturn(..)으로 설정한 stub가 테스트에서 한 번도 호출되지 않으면 UnnecessaryStubbingException 던짐
         * lenient()는 stub가 호출되든 안 되든 예외를 안 던짐
         * afterToolCall은 내부적으로 cacheProperties.ttlMs()를 호출하는데, afterToolCall을 호출 안 하는 테스트 메서드도 있으니 lenient() 설정.
         */
        lenient().when(this.cacheProperties.ttlMs()).thenReturn(60000L); // 1분 (호출 안 되어도 괜찮음)
    }

    @Test
    @DisplayName("캐시 저장 후 조회 성공")
    void getCacheResultSuccessAfterSaveCacheTest() {

        Map<String, Object> args = Map.of("date", "내일");
        String toolName = "parseDate";
        String expectedResult = "20260613";

        this.cachingCallback.afterToolCall(toolName, args, expectedResult);
        Object result = this.cachingCallback.getCacheResult(toolName, args);

        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    @DisplayName("캐시 미스 시 널 리턴")
    void getCacheResultCacheMissReturnNullTest() {

        Map<String, Object> args = Map.of("date", "내일");

        Object result = this.cachingCallback.getCacheResult("parseDate", args);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("TTL 만료 시 널 리턴 후 캐시 제거")
    void getCacheResultExpiredTTLReturnNull() throws InterruptedException {

        when(this.cacheProperties.ttlMs()).thenReturn(1L); // 1ms TTL

        Map<String, Object> args = Map.of("date", "내일");
        this.cachingCallback.afterToolCall("parseDate", args, "20260613");

        Thread.sleep(10); // 만료될 때까지 대기

        Object result = this.cachingCallback.getCacheResult("parseDate", args);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("다른 파라미터는 다른 캐시 키로 저장")
    void getCacheResultDifferentArgsDifferentKeyTest() {

        Map<String, Object> args1 = Map.of("date", "내일");
        Map<String, Object> args2 = Map.of("date", "모레");

        this.cachingCallback.afterToolCall("parseDate", args1, "20260613");
        this.cachingCallback.afterToolCall("parseDate", args2, "20260614");

        assertThat(this.cachingCallback.getCacheResult("parseDate", args1)).isEqualTo("20260613");
        assertThat(this.cachingCallback.getCacheResult("parseDate", args2)).isEqualTo("20260614");
    }

    @Test
    @DisplayName("같은 툴, 다른 파라미터는 캐시 미스")
    void getCacheResultSameToolDifferentArgsReturnDifferentResultTest() {

        Map<String, Object> args1 = Map.of("date", "내일");
        Map<String, Object> args2 = Map.of("date", "모레");

        this.cachingCallback.afterToolCall("parseDate", args1, "20260613");

        Object result = this.cachingCallback.getCacheResult("parseDate", args2); // 툴은 parseDate로 같아도 파라미터가 다름

        assertThat(result).isNull();
    }
}