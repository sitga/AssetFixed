package com.company.assetfixed.audit;

import com.company.assetfixed.common.PageResponse;

public interface AuditService {
  void log(String action, String resourceType, Long resourceId, String detail);

  PageResponse<AuditLog> list(String action, String resourceType, Long resourceId, int page, int size);
}
