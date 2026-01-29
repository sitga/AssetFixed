package com.company.assetfixed.security;

import com.company.assetfixed.org.RolePermissionRepository;
import com.company.assetfixed.org.RoleRepository;
import com.company.assetfixed.org.UserAccount;
import com.company.assetfixed.org.UserAccountRepository;
import com.company.assetfixed.org.UserRoleRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
  private final UserAccountRepository userAccountRepository;
  private final UserRoleRepository userRoleRepository;
  private final RolePermissionRepository rolePermissionRepository;
  private final RoleRepository roleRepository;

  public UserDetailsServiceImpl(
    UserAccountRepository userAccountRepository,
    UserRoleRepository userRoleRepository,
    RolePermissionRepository rolePermissionRepository,
    RoleRepository roleRepository
  ) {
    this.userAccountRepository = userAccountRepository;
    this.userRoleRepository = userRoleRepository;
    this.rolePermissionRepository = rolePermissionRepository;
    this.roleRepository = roleRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    UserAccount user = userAccountRepository.findByUsername(username)
      .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
    List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(user.getId());
    List<String> permissions = new ArrayList<>();
    if (!roleIds.isEmpty()) {
      permissions = new ArrayList<>(rolePermissionRepository.findPermissionsByRoleIds(roleIds));
      List<String> roleCodes = roleRepository.findCodesByIdIn(roleIds);
      if (roleCodes.contains("ADMIN") && !permissions.contains(PermissionConstants.ADMIN_ALL)) {
        permissions.add(PermissionConstants.ADMIN_ALL);
      }
    }
    if ("admin".equalsIgnoreCase(user.getUsername()) && !permissions.contains(PermissionConstants.ADMIN_ALL)) {
      permissions.add(PermissionConstants.ADMIN_ALL);
    }
    if (permissions.isEmpty()) {
      permissions.add(PermissionConstants.ASSET_READ);
      permissions.add(PermissionConstants.APPROVAL_READ);
      permissions.add(PermissionConstants.APPROVAL_WRITE);
    }
    return new UserPrincipal(user.getId(), user.getUsername(), user.getPasswordHash(), user.getDepartmentId(), user.isActive(), permissions);
  }
}
