package com.audit.logapi.aspect;

import com.audit.logapi.model.AuditLog;
import com.audit.logapi.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * AuditAspect — Spring AOP Aspect that intercepts GET requests
 * on the UserController and logs the access to the database.
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    /**
     * Pointcut that matches the getUserById method in UserController.
     */
    @Pointcut("execution(* com.audit.logapi.controller.UserController.getUserById(..))")
    public void getUserByIdPointcut() {}

    /**
     * After the getUserById method returns successfully,
     * capture the userId, endpoint, and timestamp, then save an audit log entry.
     */
    @AfterReturning(pointcut = "getUserByIdPointcut()", returning = "result")
    public void logUserAccess(JoinPoint joinPoint, Object result) {
        try {
            // Extract userId from method arguments
            Object[] args = joinPoint.getArgs();
            Long userId = (Long) args[0];

            // Extract endpoint from the current HTTP request
            String endpoint = getRequestEndpoint();

            // Build and save the audit log
            AuditLog auditLog = AuditLog.builder()
                    .userId(userId)
                    .actionType("READ")
                    .timestamp(LocalDateTime.now())
                    .endpoint(endpoint)
                    .build();

            auditLogRepository.save(auditLog);

            log.info("✅ Audit Log Saved — userId: {}, endpoint: {}, time: {}",
                    userId, endpoint, auditLog.getTimestamp());

        } catch (Exception e) {
            log.error("❌ Failed to save audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Retrieves the URI of the current HTTP request.
     */
    private String getRequestEndpoint() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getMethod() + " " + request.getRequestURI();
            }
        } catch (Exception e) {
            log.warn("Could not retrieve request endpoint: {}", e.getMessage());
        }
        return "UNKNOWN";
    }
}
