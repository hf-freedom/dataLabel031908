package com.datalabel.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@Aspect
@Component
public class ApiTimeAspect {

    @Around("execution(* com.datalabel.controller.*.*(..))")
    public Object logApiTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String requestUri = "";
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            requestUri = request.getRequestURI();
        }

        try {
            Object result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();
            long costTime = endTime - startTime;

            log.info("[API耗时] URI={}, 类名={}, 方法名={}, 耗时={}ms", requestUri, className, methodName, costTime);

            return result;
        } catch (Throwable e) {
            long endTime = System.currentTimeMillis();
            long costTime = endTime - startTime;

            log.error("[API耗时-异常] URI={}, 类名={}, 方法名={}, 耗时={}ms, 异常={}", 
                    requestUri, className, methodName, costTime, e.getMessage());

            throw e;
        }
    }
}
