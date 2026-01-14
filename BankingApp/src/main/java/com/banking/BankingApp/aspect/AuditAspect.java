package com.banking.BankingApp.aspect;

import com.banking.BankingApp.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;

    @Before("@annotation(com.banking.BankingApp.aspect.Audit)")
    public void auditBefore(JoinPoint joinPoint) {
        String username = getCurrentUsername();
        String methodName = joinPoint.getSignature().getName();

        auditService.log(
                username,
                "METHOD_CALL",
                "Aspect",
                methodName,
                "Method called: " + methodName
        );
    }

    @AfterReturning(pointcut = "@annotation(com.banking.BankingApp.aspect.Audit)", returning = "result")
    public void auditAfterReturning(JoinPoint joinPoint, Object result) {
        String username = getCurrentUsername();
        String methodName = joinPoint.getSignature().getName();

        auditService.log(
                username,
                "METHOD_SUCCESS",
                "Aspect",
                methodName,
                "Method completed successfully: " + methodName
        );
    }

    @AfterThrowing(pointcut = "@annotation(com.banking.BankingApp.aspect.Audit)", throwing = "error")
    public void auditAfterThrowing(JoinPoint joinPoint, Throwable error) {
        String username = getCurrentUsername();
        String methodName = joinPoint.getSignature().getName();

        auditService.log(
                username,
                "METHOD_ERROR",
                "Aspect",
                methodName,
                "Method failed with error: " + error.getMessage()
        );
    }

    private String getCurrentUsername() {
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        }
        return "SYSTEM";
    }
}