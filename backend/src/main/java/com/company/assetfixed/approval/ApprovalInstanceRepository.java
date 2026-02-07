package com.company.assetfixed.approval;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ApprovalInstanceRepository extends JpaRepository<ApprovalInstance, Long>, JpaSpecificationExecutor<ApprovalInstance> {
  Optional<ApprovalInstance> findByExternalInstanceId(String externalInstanceId);

  List<ApprovalInstance> findByBusinessTypeAndBusinessId(String businessType, Long businessId);

  void deleteByBusinessTypeAndBusinessId(String businessType, Long businessId);

  boolean existsByTemplateIdAndStatus(Long templateId, ApprovalInstance.Status status);
}
