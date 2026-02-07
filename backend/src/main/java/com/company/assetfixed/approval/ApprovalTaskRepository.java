package com.company.assetfixed.approval;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalTaskRepository extends JpaRepository<ApprovalTask, Long> {
  List<ApprovalTask> findByApprovalInstanceId(Long approvalInstanceId);

  void deleteByApprovalInstanceIdIn(List<Long> approvalInstanceIds);

  Page<ApprovalTask> findByApproverId(Long approverId, Pageable pageable);

  Page<ApprovalTask> findByApproverIdAndStatus(Long approverId, ApprovalTask.Status status, Pageable pageable);

  Page<ApprovalTask> findByStatus(ApprovalTask.Status status, Pageable pageable);

  boolean existsByApproverIdAndStatus(Long approverId, ApprovalTask.Status status);
}
