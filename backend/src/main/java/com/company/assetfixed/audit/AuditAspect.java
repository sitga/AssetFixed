package com.company.assetfixed.audit;

import java.lang.reflect.Method;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {
  private final AuditService auditService;

  public AuditAspect(AuditService auditService) {
    this.auditService = auditService;
  }

  @AfterReturning(value = "@annotation(auditAction)", returning = "result")
  public void after(JoinPoint joinPoint, AuditAction auditAction, Object result) {
    Long resourceId = null;
    for (Object arg : joinPoint.getArgs()) {
      if (arg instanceof Long) {
        resourceId = (Long) arg;
        break;
      }
    }
    if (resourceId == null && result != null) {
      try {
        Method getId = result.getClass().getMethod("getId");
        Object id = getId.invoke(result);
        if (id instanceof Long) {
          resourceId = (Long) id;
        }
      } catch (Exception ignored) {
        // ignore reflection errors
      }
    }
    auditService.log(auditAction.action(), auditAction.resourceType(), resourceId, joinPoint.getSignature().toShortString());
  }
}
