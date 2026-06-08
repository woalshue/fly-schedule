package com.nhnacademy.springaiflyschedulepractice.aspect;

import com.nhnacademy.springaiflyschedulepractice.callback.LoggingCallback;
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

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class ToolCallMonitoringAspect {

    private final LoggingCallback loggingCallback;
    private final PerformanceMonitor performanceMonitor;

    @Around("@annotation(org.springframework.ai.tool.annotation.Tool)")
    public Object monitorToolCall(ProceedingJoinPoint joinPoint) throws Throwable {

        // joinPoint.getSignature(): 현재 실행중인 메서드에 대한 시그니처 객체 가져옴
        // getDeclaringType(): 해당 메서드가 선언된 클래스의 Class 객체 리턴(예: com.nhnacademy.springaiflyschedulepractice.service.SimpleChatService.class)
        // getSimpleName(): 패키지 경로 제외한 순수 클래스명만 문자열로 가져옴 (예: SimpleChatService)
        // getName(): 현재 호출된 메서드의 이름을 문자열로 리턴 (예: askOllama)
        String toolName = joinPoint.getSignature().getName();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Parameter[] parameters = signature.getMethod().getParameters();
        Object[] args = joinPoint.getArgs();

        Map<String, Object> argsMap = new LinkedHashMap<>();
        for (int i = 0; i < parameters.length; i++) {
            argsMap.put(parameters[i].getName(), args[i]);
        }

        this.loggingCallback.beforeToolCall(toolName, argsMap);

        Object result = null;
        long startTime = System.currentTimeMillis();

        try {
            result = joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            this.loggingCallback.afterToolCall(toolName, result, duration);
            this.performanceMonitor.recordToolCall(toolName, duration);
            this.performanceMonitor.printStatistics();
        }

        return result;
    }
}