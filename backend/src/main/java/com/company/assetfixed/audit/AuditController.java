package com.company.assetfixed.audit;

import com.company.assetfixed.common.ApiResponse;
import com.company.assetfixed.common.PageResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
  private final AuditService auditService;

  public AuditController(AuditService auditService) {
    this.auditService = auditService;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('audit:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<AuditLog>> list(
    @RequestParam(name = "action", required = false) String action,
    @RequestParam(name = "resourceType", required = false) String resourceType,
    @RequestParam(name = "resourceId", required = false) Long resourceId,
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(auditService.list(action, resourceType, resourceId, page, size));
  }
}
