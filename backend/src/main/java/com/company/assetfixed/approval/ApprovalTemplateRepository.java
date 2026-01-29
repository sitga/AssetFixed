package com.company.assetfixed.approval;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalTemplateRepository extends JpaRepository<ApprovalTemplate, Long> {
  Page<ApprovalTemplate> findByBusinessType(String businessType, Pageable pageable);

  Optional<ApprovalTemplate> findByBusinessTypeAndActive(String businessType, boolean active);
}
