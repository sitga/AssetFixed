package com.company.assetfixed.security;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
  private SecurityUtils() {}

  public static UserPrincipal getCurrentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
      return principal;
    }
    return null;
  }

  public static Long currentUserId() {
    UserPrincipal principal = getCurrentUser();
    return principal == null ? null : principal.getId();
  }

  public static Long currentDepartmentId() {
    UserPrincipal principal = getCurrentUser();
    return principal == null ? null : principal.getDepartmentId();
  }

  public static List<String> currentPermissions() {
    UserPrincipal principal = getCurrentUser();
    return principal == null ? List.of() : principal.getPermissions();
  }

  public static boolean hasPermission(String permission) {
    List<String> perms = currentPermissions();
    return perms.contains(permission) || perms.contains("admin:all");
  }
}
