package tn.esprit.autoloc.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    @Pointcut("execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        log.info("Entering service method {}", joinPoint.getSignature().toShortString());
    }

    @Around("serviceMethods()")
    public Object measureMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMillis = (System.nanoTime() - startTime) / 1_000_000;
            log.info("Service method {} finished in {} ms",
                    joinPoint.getSignature().toShortString(), durationMillis);
        }
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logSuccessfulReturn(JoinPoint joinPoint, Object result) {
        String resultType = result == null ? "null" : result.getClass().getSimpleName();
        log.info("Service method {} returned {}",
                joinPoint.getSignature().toShortString(), resultType);
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logFailure(JoinPoint joinPoint, Throwable exception) {
        log.error("Service method {} failed",
                joinPoint.getSignature().toShortString(), exception);
    }

    @After("serviceMethods()")
    public void logMethodExit(JoinPoint joinPoint) {
        log.info("Exiting service method {}", joinPoint.getSignature().toShortString());
    }
}
