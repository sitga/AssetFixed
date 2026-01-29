package com.company.assetfixed.approval;

import com.company.assetfixed.approval.dto.ApprovalNodeRequest;
import com.company.assetfixed.approval.dto.ApprovalTemplateRequest;
import com.company.assetfixed.common.PageResponse;
import java.util.List;

public interface ApprovalTemplateService {
  PageResponse<ApprovalTemplate> listTemplates(String businessType, int page, int size);

  ApprovalTemplate createTemplate(ApprovalTemplateRequest request);

  ApprovalTemplate updateTemplate(Long id, ApprovalTemplateRequest request);

  ApprovalTemplate activateTemplate(Long id);

  void deleteTemplate(Long id);

  List<ApprovalNode> listNodes(Long templateId);

  ApprovalNode createNode(Long templateId, ApprovalNodeRequest request);

  ApprovalNode updateNode(Long templateId, Long nodeId, ApprovalNodeRequest request);

  void deleteNode(Long templateId, Long nodeId);

  ApprovalTemplate findActiveTemplate(String businessType);
}
