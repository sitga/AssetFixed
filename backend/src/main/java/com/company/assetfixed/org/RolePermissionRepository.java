package com.company.assetfixed.org;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {
  @Query("select rp.permissionCode from RolePermission rp where rp.roleId in :roleIds")
  List<String> findPermissionsByRoleIds(@Param("roleIds") List<Long> roleIds);

  @Query("select rp.permissionCode from RolePermission rp where rp.roleId = :roleId")
  List<String> findPermissionsByRoleId(@Param("roleId") Long roleId);

  void deleteByRoleId(Long roleId);
}
