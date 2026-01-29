package com.company.assetfixed.org;

import com.company.assetfixed.common.ApiResponse;
import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.org.dto.DepartmentCreateRequest;
import com.company.assetfixed.org.dto.DepartmentUpdateRequest;
import com.company.assetfixed.org.dto.RoleCreateRequest;
import com.company.assetfixed.org.dto.RoleUpdateRequest;
import com.company.assetfixed.org.dto.UserCreateRequest;
import com.company.assetfixed.org.dto.UserUpdateRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/org")
public class OrgController {
  private final OrgService orgService;

  public OrgController(OrgService orgService) {
    this.orgService = orgService;
  }

  @GetMapping("/departments")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<Department>> listDepartments(
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(orgService.listDepartments(page, size));
  }

  @GetMapping("/departments/{id}")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<Department> getDepartment(@PathVariable("id") Long id) {
    return ApiResponse.ok(orgService.getDepartment(id));
  }

  @PostMapping("/departments")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Department> createDepartment(@Valid @RequestBody DepartmentCreateRequest request) {
    return ApiResponse.ok(orgService.createDepartment(request));
  }

  @PutMapping("/departments/{id}")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Department> updateDepartment(
    @PathVariable("id") Long id,
    @Valid @RequestBody DepartmentUpdateRequest request
  ) {
    return ApiResponse.ok(orgService.updateDepartment(id, request));
  }

  @PostMapping("/departments/{id}/delete")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Void> deleteDepartment(@PathVariable("id") Long id) {
    orgService.deleteDepartment(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/users")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<UserAccount>> listUsers(
    @RequestParam(name = "departmentId", required = false) Long departmentId,
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(orgService.listUsers(departmentId, page, size));
  }

  @GetMapping("/users/{id}")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<UserAccount> getUser(@PathVariable("id") Long id) {
    return ApiResponse.ok(orgService.getUser(id));
  }

  @PostMapping("/users")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<UserAccount> createUser(@Valid @RequestBody UserCreateRequest request) {
    return ApiResponse.ok(orgService.createUser(request));
  }

  @PutMapping("/users/{id}")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<UserAccount> updateUser(
    @PathVariable("id") Long id,
    @Valid @RequestBody UserUpdateRequest request
  ) {
    return ApiResponse.ok(orgService.updateUser(id, request));
  }

  @PostMapping("/users/{id}/deactivate")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Void> deactivateUser(@PathVariable("id") Long id) {
    orgService.deactivateUser(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/roles")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<Role>> listRoles(
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(orgService.listRoles(page, size));
  }

  @GetMapping("/roles/{id}")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<Role> getRole(@PathVariable("id") Long id) {
    return ApiResponse.ok(orgService.getRole(id));
  }

  @PostMapping("/roles")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Role> createRole(@Valid @RequestBody RoleCreateRequest request) {
    return ApiResponse.ok(orgService.createRole(request));
  }

  @PutMapping("/roles/{id}")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Role> updateRole(
    @PathVariable("id") Long id,
    @Valid @RequestBody RoleUpdateRequest request
  ) {
    return ApiResponse.ok(orgService.updateRole(id, request));
  }

  @PostMapping("/roles/{id}/delete")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Void> deleteRole(@PathVariable("id") Long id) {
    orgService.deleteRole(id);
    return ApiResponse.ok(null);
  }

  @PostMapping("/users/{id}/roles")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Void> assignRoles(@PathVariable("id") Long id, @RequestBody List<Long> roleIds) {
    orgService.assignRoles(id, roleIds);
    return ApiResponse.ok(null);
  }

  @GetMapping("/users/{id}/roles")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<List<Long>> listUserRoles(@PathVariable("id") Long id) {
    return ApiResponse.ok(orgService.listUserRoles(id));
  }

  @PostMapping("/roles/{id}/permissions")
  @PreAuthorize("hasAuthority('org:manage') or hasAuthority('admin:all')")
  public ApiResponse<Void> updateRolePermissions(
    @PathVariable("id") Long id,
    @RequestBody List<String> permissionCodes
  ) {
    orgService.updateRolePermissions(id, permissionCodes);
    return ApiResponse.ok(null);
  }

  @GetMapping("/roles/{id}/permissions")
  @PreAuthorize("hasAuthority('org:read') or hasAuthority('admin:all')")
  public ApiResponse<List<String>> listRolePermissions(@PathVariable("id") Long id) {
    return ApiResponse.ok(orgService.listRolePermissions(id));
  }
}
