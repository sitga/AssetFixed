package com.company.assetfixed.audit;

import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.security.SecurityUtils;
import com.company.assetfixed.security.UserPrincipal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.Predicate;

@Service
public class AuditServiceImpl implements AuditService {
  private final AuditLogRepository auditLogRepository;

  public AuditServiceImpl(AuditLogRepository auditLogRepository) {
    this.auditLogRepository = auditLogRepository;
  }

  @Override
  public void log(String action, String resourceType, Long resourceId, String detail) {
    AuditLog log = new AuditLog();
    UserPrincipal principal = SecurityUtils.getCurrentUser();
    if (principal != null) {
      log.setUserId(principal.getId());
      log.setUsername(principal.getUsername());
    }
    log.setAction(action);
    log.setResourceType(resourceType);
    log.setResourceId(resourceId);
    log.setDetail(detail);
    auditLogRepository.save(log);
  }

  @Override
  public PageResponse<AuditLog> list(String action, String resourceType, Long resourceId, int page, int size) {
    Specification<AuditLog> spec = (root, query, cb) -> {
      List<Predicate> predicates = new java.util.ArrayList<>();
      if (action != null && !action.isBlank()) {
        predicates.add(cb.equal(root.get("action"), action));
      }
      if (resourceType != null && !resourceType.isBlank()) {
        predicates.add(cb.equal(root.get("resourceType"), resourceType));
      }
      if (resourceId != null) {
        predicates.add(cb.equal(root.get("resourceId"), resourceId));
      }
      return cb.and(predicates.toArray(new Predicate[0]));
    };
    var result = auditLogRepository.findAll(spec, PageRequest.of(page, size));
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }
}
