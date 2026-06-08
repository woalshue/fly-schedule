package com.nhnacademy.springaiflyschedulepractice.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

// ChatTestController의 시간 측정 코드를 AOP로 옮김
// 컨트롤러에 안 걸고 서비스에 걸었음.
@Aspect
@Component
@Slf4j
public class AopElapsedTimeAspect {

    @Pointcut("execution(* com.nhnacademy.springaiflyschedulepractice.service.SimpleChatService.*(..))")
    public void cut() {

    }

    @Around("cut()")
    public Object checkElapsedTime(ProceedingJoinPoint joinPoint) throws Throwable {

        // joinPoint.getSignature(): 현재 실행중인 메서드에 대한 시그니처 객체 가져옴
        // getDeclaringType(): 해당 메서드가 선언된 클래스의 Class 객체 리턴(예: com.nhnacademy.springaiflyschedulepractice.service.SimpleChatService.class)
        // getSimpleName(): 패키지 경로 제외한 순수 클래스명만 문자열로 가져옴 (예: SimpleChatService)
        // getName(): 현재 호출된 메서드의 이름을 문자열로 리턴 (예: askOllama)
        String methodName = joinPoint.getSignature().getName();

        StopWatch stopWatch = new StopWatch();
        log.info("===== StopWatch Start =====");
        stopWatch.start(methodName);

        Object object = null;

        try {
            object = joinPoint.proceed();
        } finally {
            stopWatch.stop();
            log.info("===== StopWatch Stop =====");
            log.info(stopWatch.prettyPrint());
        }

        return object;
    }
}