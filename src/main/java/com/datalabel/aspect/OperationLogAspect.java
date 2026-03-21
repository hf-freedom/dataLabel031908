package com.datalabel.aspect;

import com.alibaba.fastjson.JSON;
import com.datalabel.annotation.OperationLog;
import com.datalabel.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @AfterReturning(value = "@annotation(operationLog)", returning = "result")
    public void logOperation(JoinPoint joinPoint, OperationLog operationLog, Object result) {
        doLog(joinPoint, operationLog, null);
    }

    @AfterThrowing(value = "@annotation(operationLog)", throwing = "exception")
    public void logOperationException(JoinPoint joinPoint, OperationLog operationLog, Exception exception) {
        doLog(joinPoint, operationLog, exception);
    }

    private void doLog(JoinPoint joinPoint, OperationLog operationLog, Exception exception) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String methodName = signature.getName();
            String className = signature.getDeclaringType().getSimpleName();

            Long userId = null;
            String ip = "";

            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                ip = getClientIp(request);

                HttpSession session = request.getSession(false);
                if (session != null) {
                    User currentUser = (User) session.getAttribute("currentUser");
                    if (currentUser != null) {
                        userId = currentUser.getId();
                    }
                }
            }

            Object[] args = joinPoint.getArgs();
            String params = JSON.toJSONString(args);

            String operationType = operationLog.type();
            if (operationType.isEmpty()) {
                operationType = inferOperationType(methodName);
            }

            String description = operationLog.value();
            if (description.isEmpty()) {
                description = className + "." + methodName;
            }

            String failReason = exception != null ? exception.getMessage() : "";
            String operationTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            log.info("[操作日志] 用户ID={}, 操作类型={}, 操作描述={}, IP地址={}, 操作时间={}, 操作数据={}, 失败原因={}",
                    userId,
                    operationType,
                    description,
                    ip,
                    operationTime,
                    params,
                    failReason.isEmpty() ? "无" : failReason
            );

        } catch (Exception e) {
            log.error("记录操作日志时发生异常", e);
        }
    }

    private String inferOperationType(String methodName) {
        String lowerMethodName = methodName.toLowerCase();
        if (lowerMethodName.contains("save") || lowerMethodName.contains("insert") || lowerMethodName.contains("add") || lowerMethodName.contains("create")) {
            return "新增";
        } else if (lowerMethodName.contains("update") || lowerMethodName.contains("modify") || lowerMethodName.contains("edit")) {
            return "修改";
        } else if (lowerMethodName.contains("delete") || lowerMethodName.contains("remove") || lowerMethodName.contains("del")) {
            return "删除";
        } else if (lowerMethodName.contains("login")) {
            return "登录";
        } else if (lowerMethodName.contains("logout")) {
            return "登出";
        } else if (lowerMethodName.contains("bind")) {
            return "绑定";
        } else {
            return "操作";
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
