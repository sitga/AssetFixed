package com.company.assetfixed.org;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
  Optional<UserAccount> findByUsername(String username);

  Page<UserAccount> findByDepartmentId(Long departmentId, Pageable pageable);

  boolean existsByDepartmentId(Long departmentId);

  List<UserAccount> findByIdInAndActiveTrue(List<Long> ids);

  List<UserAccount> findByIdInAndDepartmentIdAndActiveTrue(List<Long> ids, Long departmentId);
}
