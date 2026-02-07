package com.company.assetfixed.approval;

import com.company.assetfixed.approval.dto.ApprovalNodeRequest;
import com.company.assetfixed.approval.dto.ApprovalTemplateRequest;
import com.company.assetfixed.common.PageResponse;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprovalTemplateServiceImpl implements ApprovalTemplateService {
  private final ApprovalTemplateRepository templateRepository;
  private final ApprovalNodeRepository nodeRepository;
  private final ApprovalInstanceRepository instanceRepository;

  public ApprovalTemplateServiceImpl(
    ApprovalTemplateRepository templateRepository,
    ApprovalNodeRepository nodeRepository,
    ApprovalInstanceRepository instanceRepository
  ) {
    this.templateRepository = templateRepository;
    this.nodeRepository = nodeRepository;
    this.instanceRepository = instanceRepository;
  }

  @Override
  public PageResponse<ApprovalTemplate> listTemplates(String businessType, int page, int size) {
    var pageable = PageRequest.of(page, size);
    var result = businessType == null || businessType.isBlank()
      ? templateRepository.findAll(pageable)
      : templateRepository.findByBusinessType(businessType, pageable);
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  @Transactional
  public ApprovalTemplate createTemplate(ApprovalTemplateRequest request) {
    ApprovalTemplate template = new ApprovalTemplate();
    template.setBusinessType(request.businessType());
    template.setName(request.name());
    template.setActive(request.active());
    ApprovalTemplate saved = templateRepository.save(template);
    if (request.active()) {
      deactivateOthers(saved);
    }
    return saved;
  }

  @Override
  @Transactional
  public ApprovalTemplate updateTemplate(Long id, ApprovalTemplateRequest request) {
    ApprovalTemplate template = templateRepository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException("模板不存在"));
    template.setBusinessType(request.businessType());
    template.setName(request.name());
    template.setActive(request.active());
    ApprovalTemplate saved = templateRepository.save(template);
    if (request.active()) {
      deactivateOthers(saved);
    }
    return saved;
  }

  @Override
  @Transactional
  public ApprovalTemplate activateTemplate(Long id) {
    ApprovalTemplate template = templateRepository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException("模板不存在"));
    template.setActive(true);
    ApprovalTemplate saved = templateRepository.save(template);
    deactivateOthers(saved);
    return saved;
  }

  @Override
  @Transactional
  public void deleteTemplate(Long id) {
    if (instanceRepository.existsByTemplateIdAndStatus(id, ApprovalInstance.Status.PENDING)) {
      throw new IllegalArgumentException("该模板存在待处理审批，无法删除");
    }
    nodeRepository.findByTemplateIdOrderByNodeOrder(id).forEach(nodeRepository::delete);
    templateRepository.deleteById(id);
  }

  @Override
  public List<ApprovalNode> listNodes(Long templateId) {
    return nodeRepository.findByTemplateIdOrderByNodeOrder(templateId);
  }

  @Override
  @Transactional
  public ApprovalNode createNode(Long templateId, ApprovalNodeRequest request) {
    ApprovalNode node = new ApprovalNode();
    node.setTemplateId(templateId);
    applyNode(node, request);
    return nodeRepository.save(node);
  }

  @Override
  @Transactional
  public ApprovalNode updateNode(Long templateId, Long nodeId, ApprovalNodeRequest request) {
    ApprovalNode node = nodeRepository.findById(nodeId)
      .orElseThrow(() -> new IllegalArgumentException("节点不存在"));
    if (!node.getTemplateId().equals(templateId)) {
      throw new IllegalArgumentException("节点不属于该模板");
    }
    applyNode(node, request);
    return nodeRepository.save(node);
  }

  @Override
  @Transactional
  public void deleteNode(Long templateId, Long nodeId) {
    ApprovalNode node = nodeRepository.findById(nodeId)
      .orElseThrow(() -> new IllegalArgumentException("节点不存在"));
    if (!node.getTemplateId().equals(templateId)) {
      throw new IllegalArgumentException("节点不属于该模板");
    }
    if (instanceRepository.existsByTemplateIdAndStatus(templateId, ApprovalInstance.Status.PENDING)) {
      throw new IllegalArgumentException("模板存在待处理审批，无法调整节点");
    }
    nodeRepository.delete(node);
  }

  @Override
  public ApprovalTemplate findActiveTemplate(String businessType) {
    if (businessType == null || businessType.isBlank()) {
      return null;
    }
    return templateRepository.findByBusinessTypeAndActive(businessType, true).orElse(null);
  }

  private void applyNode(ApprovalNode node, ApprovalNodeRequest request) {
    node.setNodeOrder(request.nodeOrder());
    node.setName(request.name());
    node.setApproverType(request.approverType());
    node.setRoleCode(request.roleCode());
    node.setUserId(request.userId());
    node.setAutoAssign(request.autoAssign());
  }

  private void deactivateOthers(ApprovalTemplate active) {
    templateRepository.findByBusinessType(active.getBusinessType(), PageRequest.of(0, 200))
      .getContent()
      .forEach(template -> {
        if (!template.getId().equals(active.getId()) && template.isActive()) {
          template.setActive(false);
          templateRepository.save(template);
        }
      });
  }
}
