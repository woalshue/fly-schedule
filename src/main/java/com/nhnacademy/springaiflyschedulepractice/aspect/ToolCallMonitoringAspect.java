package com.nhnacademy.springaiflyschedulepractice.aspect;

import com.nhnacademy.springaiflyschedulepractice.callback.CachingCallback;
import com.nhnacademy.springaiflyschedulepractice.callback.ErrorHandlingCallback;
import com.nhnacademy.springaiflyschedulepractice.callback.LoggingCallback;
import com.nhnacademy.springaiflyschedulepractice.callback.ResultFilteringCallback;
import com.nhnacademy.springaiflyschedulepractice.monitor.PerformanceMonitor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Tool 어노테이션 붙은 모든 메서드에 자동으로 적용되는 관점
 * 콜백들과 PerformanceMonitor를 통해 Tool Calling 전체 흐름 제어
 *
 * 흐름:
 * 1. 캐시 확인 -> 히트면 바로 리턴
 * 2. beforeToolCall 로깅
 * 3. Tool 실행 -> 결과 필터링
 * 4. 에러 시 handleToolError
 * 5. afterToolCall 로깅 + 캐싱 + 성능 통계
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class ToolCallMonitoringAspect {

    private final LoggingCallback loggingCallback;
    private final PerformanceMonitor performanceMonitor;
    private final CachingCallback cachingCallback;
    private final ResultFilteringCallback resultFilteringCallback;
    private final ErrorHandlingCallback errorHandlingCallback;

    @Around("@annotation(org.springframework.ai.tool.annotation.Tool)")
    public Object monitorToolCall(ProceedingJoinPoint joinPoint) throws Throwable {

        // joinPoint.getSignature(): 현재 실행중인 메서드에 대한 시그니처 객체 가져옴
        // getDeclaringType(): 해당 메서드가 선언된 클래스의 Class 객체 리턴(예: com.nhnacademy.springaiflyschedulepractice.service.SimpleChatService.class)
        // getSimpleName(): 패키지 경로 제외한 순수 클래스명만 문자열로 가져옴 (예: SimpleChatService)
        // getName(): 현재 호출된 메서드의 이름을 문자열로 리턴 (예: askOllama)

        String toolName = joinPoint.getSignature().getName();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Parameter[] parameters = signature.getMethod().getParameters(); // 파라미터 이름
        Object[] args = joinPoint.getArgs(); // 실제 파라미터 값

        /**
         * LinkedHashMap으로 합치기 (파라미터 순서 보장 위해 LinkedHashMap 씀)
         *
         * LLM이 searchFlightsByAirline(departure="광주", arrival="제주", date="내일")을 호출했다면,
         * toolName = "searchFlightsByAirline"
         * argsMap = {"departure": "광주", "arrival": "제주", "date": "내일", ...}
         * 이렇게 메서드 이름과 파라미터를 동적으로 추출해서 Map으로 만듬
         * 이게 CachingCallback이 캐시 키를 만들 때 쓰는 toolName과 args임
         */
        Map<String, Object> argsMap = new LinkedHashMap<>();
        for (int i = 0; i < parameters.length; i++) {
            argsMap.put(parameters[i].getName(), args[i]);
        }

        /**
         * 캐시 확인
         * 캐시에 있고 만료되지 않았으면 (캐시 히트) -> 그 값을 바로 리턴 (메서드 종료) (joinPoint.proceed() 실행 안 됨)
         * 캐시가 없거나 만료됐으면 -> null이 들어와서 다음 단계 진행
         */
        Object cached = this.cachingCallback.getCacheResult(toolName, argsMap);
        if (Objects.nonNull(cached)) {
            return cached;
        }

        // 로깅 -> 캐시 미스일때만 beforeToolCall 호출
        this.loggingCallback.beforeToolCall(toolName, argsMap);

        Object result = null;
        long startTime = System.currentTimeMillis(); // 시작 시간 측정

        boolean isError = false;
        try {
            result = joinPoint.proceed(); // 실제 Tool 메서드 실행 -> 결과를 resultFilterCallback으로 넘김 (크기 제한 필터링 위해)
            result = this.resultFilteringCallback.afterToolCall(toolName, result); // 필터링

        } catch (Exception e) {
            // 예외 발생 시 ErrorHandlingCallback이 로깅하고 사용자 친화적 에러 메시지 리턴함
            result = this.errorHandlingCallback.handleToolError(toolName, e); // 에러 처리
            isError = true;

            // throw e;
            // TODO 예외 삼켜버리니까 LLM 입장에선 Tool이 성공한 것처럼 보일 수 있음
            //  에러를 LLM이 인지하고 재시도하게 하려면 throw e 하는게 맞고, 에러 메시지를 LLM 응답으로 자연스럽게 보내려면 던지지 않는 것이 맞음. 고민하자..

        } finally {
            // 성공인지 실패인지 관계 없이 항상 실행됨
            long duration = System.currentTimeMillis() - startTime; // 소요 시간 측정

            this.loggingCallback.afterToolCall(toolName, result, duration); // 결과 로깅

            if(!isError) { // 에러 시 캐싱 스킵
                this.cachingCallback.afterToolCall(toolName, argsMap, result); // 결과 캐싱
            }

            // 성능 통계 기록, 출력
            this.performanceMonitor.recordToolCall(toolName, duration);
            this.performanceMonitor.printStatistics();
        }

        return result;
    }
}