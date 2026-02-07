package com.company.assetfixed.org;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
  @Query("select ur.roleId from UserRole ur where ur.userId = :userId")
  List<Long> findRoleIdsByUserId(@Param("userId") Long userId);

  @Query("select ur.userId from UserRole ur where ur.roleId = :roleId")
  List<Long> findUserIdsByRoleId(@Param("roleId") Long roleId);

  void deleteByUserId(Long userId);

  void deleteByRoleId(Long roleId);
}
