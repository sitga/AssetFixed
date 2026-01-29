package com.company.assetfixed.org;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByCode(String code);

  @Query("select r.code from Role r where r.id in :roleIds")
  List<String> findCodesByIdIn(@Param("roleIds") List<Long> roleIds);
}
