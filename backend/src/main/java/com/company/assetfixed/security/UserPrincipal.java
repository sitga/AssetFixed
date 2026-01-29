package com.company.assetfixed.security;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UserPrincipal implements UserDetails {
  private final Long id;
  private final String username;
  private final String password;
  private final Long departmentId;
  private final boolean active;
  private final List<String> permissions;

  public UserPrincipal(Long id, String username, String password, Long departmentId, boolean active, List<String> permissions) {
    this.id = id;
    this.username = username;
    this.password = password;
    this.departmentId = departmentId;
    this.active = active;
    this.permissions = permissions == null ? List.of() : permissions;
  }

  public Long getId() {
    return id;
  }

  public Long getDepartmentId() {
    return departmentId;
  }

  public List<String> getPermissions() {
    return permissions;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    if (permissions == null || permissions.isEmpty()) {
      return Collections.emptyList();
    }
    return permissions.stream().map(SimpleGrantedAuthority::new).toList();
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return username;
  }

  @Override
  public boolean isAccountNonExpired() {
    return active;
  }

  @Override
  public boolean isAccountNonLocked() {
    return active;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return active;
  }

  @Override
  public boolean isEnabled() {
    return active;
  }
}
