package com.company.assetfixed.approval;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalNodeRepository extends JpaRepository<ApprovalNode, Long> {
  List<ApprovalNode> findByTemplateIdOrderByNodeOrder(Long templateId);

  Optional<ApprovalNode> findFirstByTemplateIdOrderByNodeOrder(Long templateId);

  Optional<ApprovalNode> findFirstByTemplateIdAndNodeOrderGreaterThanOrderByNodeOrder(Long templateId, Integer nodeOrder);

  boolean existsByRoleCode(String roleCode);
}
