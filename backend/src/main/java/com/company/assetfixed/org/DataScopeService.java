package com.company.assetfixed.org;

import com.company.assetfixed.security.PermissionConstants;
import com.company.assetfixed.security.SecurityUtils;
import com.company.assetfixed.security.UserPrincipal;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DataScopeService {
  public record DataScope(boolean unrestricted, List<Long> departmentIds) {}

  private final DepartmentRepository departmentRepository;

  public DataScopeService(DepartmentRepository departmentRepository) {
    this.departmentRepository = departmentRepository;
  }

  public DataScope resolveDepartmentScope() {
    UserPrincipal principal = SecurityUtils.getCurrentUser();
    if (principal == null) {
      return new DataScope(false, Collections.emptyList());
    }
    if (SecurityUtils.hasPermission(PermissionConstants.ADMIN_ALL)
      || SecurityUtils.hasPermission(PermissionConstants.ORG_MANAGE)) {
      return new DataScope(true, Collections.emptyList());
    }
    Long departmentId = principal.getDepartmentId();
    if (departmentId == null) {
      return new DataScope(false, Collections.emptyList());
    }
    Department dept = departmentRepository.findById(departmentId).orElse(null);
    if (dept == null) {
      return new DataScope(false, List.of(departmentId));
    }
    List<Long> ids = departmentRepository.findByPathStartingWith(dept.getPath())
      .stream()
      .map(Department::getId)
      .toList();
    return new DataScope(false, ids);
  }
}
