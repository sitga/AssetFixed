package com.company.assetfixed.org;

import com.company.assetfixed.approval.ApprovalNodeRepository;
import com.company.assetfixed.approval.ApprovalTask;
import com.company.assetfixed.approval.ApprovalTaskRepository;
import com.company.assetfixed.asset.AssetRepository;
import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.audit.AuditAction;
import com.company.assetfixed.org.dto.DepartmentCreateRequest;
import com.company.assetfixed.org.dto.DepartmentUpdateRequest;
import com.company.assetfixed.org.dto.RoleCreateRequest;
import com.company.assetfixed.org.dto.RoleUpdateRequest;
import com.company.assetfixed.org.dto.UserCreateRequest;
import com.company.assetfixed.org.dto.UserUpdateRequest;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrgServiceImpl implements OrgService {
  private final DepartmentRepository departmentRepository;
  private final UserAccountRepository userAccountRepository;
  private final AssetRepository assetRepository;
  private final RoleRepository roleRepository;
  private final UserRoleRepository userRoleRepository;
  private final RolePermissionRepository rolePermissionRepository;
  private final ApprovalNodeRepository approvalNodeRepository;
  private final ApprovalTaskRepository approvalTaskRepository;
  private final PasswordEncoder passwordEncoder;

  public OrgServiceImpl(
    DepartmentRepository departmentRepository,
    UserAccountRepository userAccountRepository,
    AssetRepository assetRepository,
    RoleRepository roleRepository,
    UserRoleRepository userRoleRepository,
    RolePermissionRepository rolePermissionRepository,
    ApprovalNodeRepository approvalNodeRepository,
    ApprovalTaskRepository approvalTaskRepository,
    PasswordEncoder passwordEncoder
  ) {
    this.departmentRepository = departmentRepository;
    this.userAccountRepository = userAccountRepository;
    this.assetRepository = assetRepository;
    this.roleRepository = roleRepository;
    this.userRoleRepository = userRoleRepository;
    this.rolePermissionRepository = rolePermissionRepository;
    this.approvalNodeRepository = approvalNodeRepository;
    this.approvalTaskRepository = approvalTaskRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public PageResponse<Department> listDepartments(int page, int size) {
    var result = departmentRepository.findAll(PageRequest.of(page, size));
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  public Department getDepartment(Long id) {
    return departmentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("部门不存在"));
  }

  @Override
  @Transactional
  @AuditAction(action = "DEPARTMENT_CREATE", resourceType = "DEPARTMENT")
  public Department createDepartment(DepartmentCreateRequest request) {
    departmentRepository.findByCode(request.code()).ifPresent(dep -> {
      throw new IllegalArgumentException("部门编码已存在");
    });
    Department department = new Department();
    department.setName(request.name());
    department.setCode(request.code());
    department.setParentId(request.parentId());
    department.setActive(true);
    department.setPath(buildPath(request.parentId(), request.code()));
    return departmentRepository.save(department);
  }

  @Override
  @Transactional
  @AuditAction(action = "DEPARTMENT_UPDATE", resourceType = "DEPARTMENT")
  public Department updateDepartment(Long id, DepartmentUpdateRequest request) {
    Department department = getDepartment(id);
    String oldPath = department.getPath();
    department.setName(request.name());
    department.setCode(request.code());
    department.setParentId(request.parentId());
    department.setActive(request.active());
    String newPath = buildPath(request.parentId(), request.code());
    department.setPath(newPath);
    if (!oldPath.equals(newPath)) {
      List<Department> children = departmentRepository.findByPathStartingWith(oldPath + "/");
      for (Department child : children) {
        child.setPath(child.getPath().replaceFirst(oldPath, newPath));
        departmentRepository.save(child);
      }
    }
    return departmentRepository.save(department);
  }

  @Override
  @Transactional
  @AuditAction(action = "DEPARTMENT_DELETE", resourceType = "DEPARTMENT")
  public void deleteDepartment(Long id) {
    Department department = getDepartment(id);
    List<Department> children = departmentRepository.findByPathStartingWith(department.getPath() + "/");
    if (!children.isEmpty()) {
      throw new IllegalArgumentException("部门存在下级节点");
    }
    if (userAccountRepository.existsByDepartmentId(id)) {
      throw new IllegalArgumentException("部门下存在用户，无法删除");
    }
    if (assetRepository.existsByDepartmentId(id)) {
      throw new IllegalArgumentException("部门下存在资产，无法删除");
    }
    departmentRepository.deleteById(id);
  }

  @Override
  public PageResponse<UserAccount> listUsers(Long departmentId, int page, int size) {
    if (departmentId != null) {
      var result = userAccountRepository.findByDepartmentId(departmentId, PageRequest.of(page, size));
      return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
    }
    var result = userAccountRepository.findAll(PageRequest.of(page, size));
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  public UserAccount getUser(Long id) {
    return userAccountRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
  }

  @Override
  @Transactional
  @AuditAction(action = "USER_CREATE", resourceType = "USER")
  public UserAccount createUser(UserCreateRequest request) {
    userAccountRepository.findByUsername(request.username()).ifPresent(user -> {
      throw new IllegalArgumentException("用户名已存在");
    });
    UserAccount user = new UserAccount();
    user.setUsername(request.username());
    user.setDisplayName(request.displayName());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setDepartmentId(request.departmentId());
    user.setEmail(request.email());
    user.setPhone(request.phone());
    user.setActive(true);
    return userAccountRepository.save(user);
  }

  @Override
  @Transactional
  @AuditAction(action = "USER_UPDATE", resourceType = "USER")
  public UserAccount updateUser(Long id, UserUpdateRequest request) {
    UserAccount user = getUser(id);
    user.setDisplayName(request.displayName());
    if (request.password() != null && !request.password().isBlank()) {
      user.setPasswordHash(passwordEncoder.encode(request.password()));
    }
    user.setDepartmentId(request.departmentId());
    user.setEmail(request.email());
    user.setPhone(request.phone());
    user.setActive(request.active());
    return userAccountRepository.save(user);
  }

  @Override
  @Transactional
  @AuditAction(action = "USER_DEACTIVATE", resourceType = "USER")
  public void deactivateUser(Long id) {
    UserAccount user = getUser(id);
    if (approvalTaskRepository.existsByApproverIdAndStatus(id, ApprovalTask.Status.PENDING)) {
      throw new IllegalArgumentException("用户存在待处理审批任务，无法停用");
    }
    user.setActive(false);
    userAccountRepository.save(user);
  }

  @Override
  public PageResponse<Role> listRoles(int page, int size) {
    var result = roleRepository.findAll(PageRequest.of(page, size));
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  public Role getRole(Long id) {
    return roleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("角色不存在"));
  }

  @Override
  @Transactional
  @AuditAction(action = "ROLE_CREATE", resourceType = "ROLE")
  public Role createRole(RoleCreateRequest request) {
    Role role = new Role();
    role.setCode(request.code());
    role.setName(request.name());
    role.setType(request.type());
    return roleRepository.save(role);
  }

  @Override
  @Transactional
  @AuditAction(action = "ROLE_UPDATE", resourceType = "ROLE")
  public Role updateRole(Long id, RoleUpdateRequest request) {
    Role role = getRole(id);
    role.setName(request.name());
    role.setType(request.type());
    return roleRepository.save(role);
  }

  @Override
  @Transactional
  @AuditAction(action = "ROLE_DELETE", resourceType = "ROLE")
  public void deleteRole(Long id) {
    Role role = getRole(id);
    if (approvalNodeRepository.existsByRoleCode(role.getCode())) {
      throw new IllegalArgumentException("审批节点仍在使用该角色，无法删除");
    }
    userRoleRepository.deleteByRoleId(id);
    rolePermissionRepository.deleteByRoleId(id);
    roleRepository.deleteById(id);
  }

  @Override
  @Transactional
  @AuditAction(action = "ROLE_ASSIGN", resourceType = "USER")
  public void assignRoles(Long userId, List<Long> roleIds) {
    userRoleRepository.deleteByUserId(userId);
    for (Long roleId : roleIds) {
      UserRole userRole = new UserRole();
      userRole.setUserId(userId);
      userRole.setRoleId(roleId);
      userRoleRepository.save(userRole);
    }
  }

  @Override
  @Transactional
  @AuditAction(action = "ROLE_PERMISSION_UPDATE", resourceType = "ROLE")
  public void updateRolePermissions(Long roleId, List<String> permissionCodes) {
    rolePermissionRepository.deleteByRoleId(roleId);
    for (String code : permissionCodes) {
      RolePermission permission = new RolePermission();
      permission.setRoleId(roleId);
      permission.setPermissionCode(code);
      rolePermissionRepository.save(permission);
    }
  }

  @Override
  public List<String> listRolePermissions(Long roleId) {
    return rolePermissionRepository.findPermissionsByRoleId(roleId);
  }

  @Override
  public List<Long> listUserRoles(Long userId) {
    return userRoleRepository.findRoleIdsByUserId(userId);
  }

  private String buildPath(Long parentId, String code) {
    if (parentId == null) {
      return "/" + code;
    }
    Department parent = departmentRepository.findById(parentId)
      .orElseThrow(() -> new IllegalArgumentException("上级部门不存在"));
    return parent.getPath() + "/" + code;
  }
}
