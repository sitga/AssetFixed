package com.company.assetfixed.org;

import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.org.dto.DepartmentCreateRequest;
import com.company.assetfixed.org.dto.DepartmentUpdateRequest;
import com.company.assetfixed.org.dto.RoleCreateRequest;
import com.company.assetfixed.org.dto.RoleUpdateRequest;
import com.company.assetfixed.org.dto.UserCreateRequest;
import com.company.assetfixed.org.dto.UserUpdateRequest;
import java.util.List;

public interface OrgService {
  PageResponse<Department> listDepartments(int page, int size);

  Department getDepartment(Long id);

  Department createDepartment(DepartmentCreateRequest request);

  Department updateDepartment(Long id, DepartmentUpdateRequest request);

  void deleteDepartment(Long id);

  PageResponse<UserAccount> listUsers(Long departmentId, int page, int size);

  UserAccount getUser(Long id);

  UserAccount createUser(UserCreateRequest request);

  UserAccount updateUser(Long id, UserUpdateRequest request);

  void deactivateUser(Long id);

  PageResponse<Role> listRoles(int page, int size);

  Role getRole(Long id);

  Role createRole(RoleCreateRequest request);

  Role updateRole(Long id, RoleUpdateRequest request);

  void deleteRole(Long id);

  void assignRoles(Long userId, List<Long> roleIds);

  void updateRolePermissions(Long roleId, List<String> permissionCodes);

  List<String> listRolePermissions(Long roleId);

  List<Long> listUserRoles(Long userId);
}
