package com.nium.virtual.card.issuance.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class ExecutionLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExecutionLoggingAspect.class);

    @Around("@annotation(logExecution)")
    public Object logExecution(ProceedingJoinPoint joinPoint, LogExecution logExecution) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        String description = logExecution.value().isEmpty() ? methodName : logExecution.value();

        log.info("Start execution {} with args={}", description, Arrays.toString(joinPoint.getArgs()));

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long time = System.currentTimeMillis() - start;
            log.info("End execution {} | result={} | time={}ms", description, result, time);
            return result;
        } catch (Throwable ex) {
            long time = System.currentTimeMillis() - start;
            log.error("Exception in {} after {}ms: {}", description, time, ex.getMessage(), ex);
            throw ex;
        }
    }
}

