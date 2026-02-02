package com.company.assetfixed.config;

import com.company.assetfixed.org.Department;
import com.company.assetfixed.org.DepartmentRepository;
import com.company.assetfixed.org.Role;
import com.company.assetfixed.org.RolePermission;
import com.company.assetfixed.org.RolePermissionRepository;
import com.company.assetfixed.org.RoleRepository;
import com.company.assetfixed.org.UserAccount;
import com.company.assetfixed.org.UserAccountRepository;
import com.company.assetfixed.org.UserRole;
import com.company.assetfixed.org.UserRoleRepository;
import com.company.assetfixed.security.PermissionConstants;
import com.company.assetfixed.asset.AssetCodeRule;
import com.company.assetfixed.asset.AssetCodeRuleRepository;
import com.company.assetfixed.approval.ApprovalNode;
import com.company.assetfixed.approval.ApprovalNodeRepository;
import com.company.assetfixed.approval.ApprovalTemplate;
import com.company.assetfixed.approval.ApprovalTemplateRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {
  private final DepartmentRepository departmentRepository;
  private final RoleRepository roleRepository;
  private final RolePermissionRepository rolePermissionRepository;
  private final UserAccountRepository userAccountRepository;
  private final UserRoleRepository userRoleRepository;
  private final AssetCodeRuleRepository assetCodeRuleRepository;
  private final ApprovalTemplateRepository approvalTemplateRepository;
  private final ApprovalNodeRepository approvalNodeRepository;
  private final PasswordEncoder passwordEncoder;

  public DataInitializer(
    DepartmentRepository departmentRepository,
    RoleRepository roleRepository,
    RolePermissionRepository rolePermissionRepository,
    UserAccountRepository userAccountRepository,
    UserRoleRepository userRoleRepository,
    AssetCodeRuleRepository assetCodeRuleRepository,
    ApprovalTemplateRepository approvalTemplateRepository,
    ApprovalNodeRepository approvalNodeRepository,
    PasswordEncoder passwordEncoder
  ) {
    this.departmentRepository = departmentRepository;
    this.roleRepository = roleRepository;
    this.rolePermissionRepository = rolePermissionRepository;
    this.userAccountRepository = userAccountRepository;
    this.userRoleRepository = userRoleRepository;
    this.assetCodeRuleRepository = assetCodeRuleRepository;
    this.approvalTemplateRepository = approvalTemplateRepository;
    this.approvalNodeRepository = approvalNodeRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  @Transactional
  public void run(String... args) {
    Department root = departmentRepository.findAll().stream().findFirst().orElse(null);
    if (root == null) {
      Department dept = new Department();
      dept.setName("总部");
      dept.setCode("HQ");
      dept.setPath("/HQ");
      dept.setActive(true);
      root = departmentRepository.save(dept);
    }

    Role adminRole = roleRepository.findByCode("ADMIN").orElseGet(() -> {
      Role role = new Role();
      role.setCode("ADMIN");
      role.setName("系统管理员");
      role.setType(Role.Type.SYSTEM);
      return roleRepository.save(role);
    });

    rolePermissionRepository.deleteByRoleId(adminRole.getId());
    List<String> permissions = List.of(
      PermissionConstants.ADMIN_ALL,
      PermissionConstants.ORG_MANAGE,
      PermissionConstants.ORG_READ,
      PermissionConstants.ASSET_READ,
      PermissionConstants.ASSET_WRITE,
      PermissionConstants.APPROVAL_READ,
      PermissionConstants.APPROVAL_SUBMIT,
      PermissionConstants.APPROVAL_WRITE,
      PermissionConstants.DEPRECIATION_READ,
      PermissionConstants.DEPRECIATION_WRITE,
      PermissionConstants.ATTACHMENT_READ,
      PermissionConstants.ATTACHMENT_WRITE,
      PermissionConstants.AUDIT_READ
    );
    for (String code : permissions) {
      RolePermission permission = new RolePermission();
      permission.setRoleId(adminRole.getId());
      permission.setPermissionCode(code);
      rolePermissionRepository.save(permission);
    }

    UserAccount admin = userAccountRepository.findByUsername("admin").orElse(null);
    if (admin == null) {
      UserAccount user = new UserAccount();
      user.setUsername("admin");
      user.setDisplayName("系统管理员");
      user.setPasswordHash(passwordEncoder.encode("admin123"));
      user.setDepartmentId(root.getId());
      user.setActive(true);
      admin = userAccountRepository.save(user);
    }

    List<Long> existingRoles = userRoleRepository.findRoleIdsByUserId(admin.getId());
    if (existingRoles.isEmpty()) {
      UserRole userRole = new UserRole();
      userRole.setUserId(admin.getId());
      userRole.setRoleId(adminRole.getId());
      userRoleRepository.save(userRole);
    }

    if (assetCodeRuleRepository.count() == 0) {
      AssetCodeRule rule = new AssetCodeRule();
      rule.setName("默认资产编号规则");
      rule.setPattern("AST-{YYYY}{MM}-{SEQ}");
      rule.setPrefix("");
      rule.setSequenceLength(4);
      rule.setResetCycle(AssetCodeRule.ResetCycle.MONTH);
      rule.setActive(true);
      assetCodeRuleRepository.save(rule);
    }

    if (approvalTemplateRepository.count() == 0) {
      ApprovalTemplate template = new ApprovalTemplate();
      template.setBusinessType("ASSET_EVENT");
      template.setName("默认资产审批模板");
      template.setActive(true);
      ApprovalTemplate savedTemplate = approvalTemplateRepository.save(template);

      ApprovalNode node = new ApprovalNode();
      node.setTemplateId(savedTemplate.getId());
      node.setNodeOrder(1);
      node.setName("系统管理员审批");
      node.setApproverType(ApprovalNode.ApproverType.ROLE);
      node.setRoleCode("ADMIN");
      node.setAutoAssign(true);
      approvalNodeRepository.save(node);
    }
  }
}
