package com.company.assetfixed.approval;

import com.company.assetfixed.approval.dto.ApproveActionRequest;
import com.company.assetfixed.approval.dto.AssetApprovalRequest;
import com.company.assetfixed.approval.dto.ApprovalCallbackRequest;
import com.company.assetfixed.approval.dto.StartApprovalRequest;
import com.company.assetfixed.asset.Asset;
import com.company.assetfixed.asset.AssetEvent;
import com.company.assetfixed.asset.AssetEventRepository;
import com.company.assetfixed.asset.AssetRepository;
import com.company.assetfixed.asset.AssetStatus;
import com.company.assetfixed.audit.AuditAction;
import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.org.RoleRepository;
import com.company.assetfixed.org.UserAccountRepository;
import com.company.assetfixed.org.UserRoleRepository;
import com.company.assetfixed.security.SecurityUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;

@Service
public class ApprovalServiceImpl implements ApprovalService {
  private final ApprovalInstanceRepository instanceRepository;
  private final ApprovalTaskRepository taskRepository;
  private final AssetRepository assetRepository;
  private final AssetEventRepository assetEventRepository;
  private final ApprovalTemplateService templateService;
  private final ApprovalNodeRepository nodeRepository;
  private final RoleRepository roleRepository;
  private final UserRoleRepository userRoleRepository;
  private final UserAccountRepository userAccountRepository;
  private final ObjectMapper objectMapper;

  public ApprovalServiceImpl(
    ApprovalInstanceRepository instanceRepository,
    ApprovalTaskRepository taskRepository,
    AssetRepository assetRepository,
    AssetEventRepository assetEventRepository,
    ApprovalTemplateService templateService,
    ApprovalNodeRepository nodeRepository,
    RoleRepository roleRepository,
    UserRoleRepository userRoleRepository,
    UserAccountRepository userAccountRepository,
    ObjectMapper objectMapper
  ) {
    this.instanceRepository = instanceRepository;
    this.taskRepository = taskRepository;
    this.assetRepository = assetRepository;
    this.assetEventRepository = assetEventRepository;
    this.templateService = templateService;
    this.nodeRepository = nodeRepository;
    this.roleRepository = roleRepository;
    this.userRoleRepository = userRoleRepository;
    this.userAccountRepository = userAccountRepository;
    this.objectMapper = objectMapper;
  }

  @Override
  @Transactional
  @AuditAction(action = "APPROVAL_START", resourceType = "APPROVAL")
  public ApprovalInstance startApproval(StartApprovalRequest request) {
    ApprovalInstance instance = new ApprovalInstance();
    instance.setBusinessType(request.businessType());
    instance.setBusinessId(request.businessId());
    instance.setTitle(request.title());
    instance.setRequesterId(request.requesterId() == null ? SecurityUtils.currentUserId() : request.requesterId());
    instance.setExternalInstanceId(request.externalInstanceId());
    instance.setPayload(request.payload());
    instance.setStatus(ApprovalInstance.Status.PENDING);
    ApprovalTemplate template = templateService.findActiveTemplate(request.businessType());
    if (template != null) {
      instance.setTemplateId(template.getId());
    }
    ApprovalInstance saved = instanceRepository.save(instance);

    createFirstTask(saved);
    return saved;
  }

  @Override
  @Transactional
  @AuditAction(action = "APPROVAL_START_ASSET_EVENT", resourceType = "APPROVAL")
  public ApprovalInstance startAssetEventApproval(AssetApprovalRequest request) {
    validateAssetApproval(request);
    Asset asset = assetRepository.findById(request.assetId())
      .orElseThrow(() -> new IllegalArgumentException("资产不存在"));

    String title = request.title();
    if (title == null || title.isBlank()) {
      title = defaultTitle(request.eventType(), asset);
    }

    ApprovalInstance instance = new ApprovalInstance();
    instance.setBusinessType("ASSET_EVENT");
    instance.setBusinessId(asset.getId());
    instance.setTitle(title);
    instance.setRequesterId(request.requesterId() == null ? SecurityUtils.currentUserId() : request.requesterId());
    instance.setStatus(ApprovalInstance.Status.PENDING);
    instance.setPayload(buildPayload(request, asset));
    ApprovalTemplate template = templateService.findActiveTemplate("ASSET_EVENT");
    if (template != null) {
      instance.setTemplateId(template.getId());
    }
    ApprovalInstance saved = instanceRepository.save(instance);

    createFirstTask(saved);

    AssetEvent event = new AssetEvent();
    event.setAssetId(asset.getId());
    event.setEventType(request.eventType());
    event.setFromDepartmentId(request.fromDepartmentId() == null ? asset.getDepartmentId() : request.fromDepartmentId());
    event.setToDepartmentId(request.toDepartmentId());
    event.setFromUserId(request.fromUserId() == null ? asset.getAssignedUserId() : request.fromUserId());
    event.setToUserId(request.toUserId());
    event.setNote(buildEventNote(request));
    event.setApprovalInstanceId(String.valueOf(saved.getId()));
    Instant eventTime = parseEventTime(request.eventTime());
    if (eventTime != null) {
      event.setEventTime(eventTime);
    }
    assetEventRepository.save(event);
    return saved;
  }

  @Override
  @Transactional
  @AuditAction(action = "APPROVAL_ACTION", resourceType = "APPROVAL")
  public void handleApprovalAction(ApproveActionRequest request) {
    ApprovalTask task = taskRepository.findById(request.taskId())
      .orElseThrow(() -> new IllegalArgumentException("审批任务不存在"));
    Long currentUserId = SecurityUtils.currentUserId();
    if (task.getApproverId() != null
      && currentUserId != null
      && !task.getApproverId().equals(currentUserId)
      && !SecurityUtils.hasPermission("admin:all")) {
      throw new IllegalArgumentException("当前账号无权处理该任务");
    }
    if (task.getApproverId() == null) {
      task.setApproverId(currentUserId);
    }
    task.setStatus(request.approved() ? ApprovalTask.Status.APPROVED : ApprovalTask.Status.REJECTED);
    task.setComment(request.comment());
    taskRepository.save(task);

    ApprovalInstance instance = instanceRepository.findById(task.getApprovalInstanceId())
      .orElseThrow(() -> new IllegalArgumentException("审批实例不存在"));
    if (!request.approved()) {
      instance.setStatus(ApprovalInstance.Status.REJECTED);
      instanceRepository.save(instance);
      return;
    }

    ApprovalNode nextNode = findNextNode(instance.getTemplateId(), task.getNodeOrder());
    if (nextNode == null) {
      instance.setStatus(ApprovalInstance.Status.APPROVED);
      instanceRepository.save(instance);
      applyBusinessApproval(instance);
      return;
    }

    instance.setStatus(ApprovalInstance.Status.PENDING);
    instanceRepository.save(instance);
    createTaskForNode(instance, nextNode);
  }

  @Override
  @Transactional
  @AuditAction(action = "APPROVAL_CALLBACK", resourceType = "APPROVAL")
  public void handleExternalCallback(ApprovalCallbackRequest request) {
    ApprovalInstance instance = instanceRepository.findByExternalInstanceId(request.externalInstanceId())
      .orElseThrow(() -> new IllegalArgumentException("审批实例不存在"));
    instance.setStatus(request.status());
    instance.setPayload(request.payload());
    instanceRepository.save(instance);
    if (request.status() == ApprovalInstance.Status.APPROVED) {
      applyBusinessApproval(instance);
    }
  }

  @Override
  public PageResponse<ApprovalInstance> listApprovals(
    String businessType,
    Long businessId,
    Long requesterId,
    int page,
    int size
  ) {
    Specification<ApprovalInstance> spec = (root, query, cb) -> {
      List<Predicate> predicates = new java.util.ArrayList<>();
      if (businessType != null && !businessType.isBlank()) {
        predicates.add(cb.equal(root.get("businessType"), businessType));
      }
      if (businessId != null) {
        predicates.add(cb.equal(root.get("businessId"), businessId));
      }
      if (requesterId != null) {
        predicates.add(cb.equal(root.get("requesterId"), requesterId));
      }
      return cb.and(predicates.toArray(new Predicate[0]));
    };
    var result = instanceRepository.findAll(spec, PageRequest.of(page, size));
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  public PageResponse<ApprovalTask> listTasks(Long approverId, ApprovalTask.Status status, int page, int size) {
    var pageable = PageRequest.of(page, size);
    if (approverId != null && status != null) {
      var result = taskRepository.findByApproverIdAndStatus(approverId, status, pageable);
      return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
    }
    if (approverId != null) {
      var result = taskRepository.findByApproverId(approverId, pageable);
      return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
    }
    if (status != null) {
      var result = taskRepository.findByStatus(status, pageable);
      return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
    }
    var result = taskRepository.findAll(pageable);
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  @Transactional
  public ApprovalTask assignTask(Long taskId, Long approverId) {
    ApprovalTask task = taskRepository.findById(taskId)
      .orElseThrow(() -> new IllegalArgumentException("审批任务不存在"));
    task.setApproverId(approverId);
    return taskRepository.save(task);
  }

  private void applyBusinessApproval(ApprovalInstance instance) {
    AssetEvent event = assetEventRepository.findByApprovalInstanceId(String.valueOf(instance.getId())).orElse(null);
    if (event == null) {
      return;
    }
    Asset asset = assetRepository.findById(event.getAssetId()).orElse(null);
    if (asset == null) {
      return;
    }
    switch (event.getEventType()) {
      case ASSIGN -> {
        asset.setAssignedUserId(event.getToUserId());
        asset.setDepartmentId(event.getToDepartmentId());
        asset.setStatus(AssetStatus.IN_USE);
      }
      case RETURN -> {
        asset.setAssignedUserId(null);
        asset.setStatus(AssetStatus.IN_STOCK);
      }
      case TRANSFER -> {
        if (event.getToDepartmentId() != null) {
          asset.setDepartmentId(event.getToDepartmentId());
        }
        if (event.getToUserId() != null) {
          asset.setAssignedUserId(event.getToUserId());
          asset.setStatus(AssetStatus.IN_USE);
        }
      }
      case REPAIR -> asset.setStatus(AssetStatus.MAINTENANCE);
      case SCRAP -> asset.setStatus(AssetStatus.SCRAPPED);
      case DISPOSE -> asset.setStatus(AssetStatus.DISPOSED);
      case INBOUND -> asset.setStatus(AssetStatus.IN_STOCK);
      case INVENTORY, CHANGE -> asset.setStatus(asset.getStatus());
    }
    assetRepository.save(asset);
  }

  private void createFirstTask(ApprovalInstance instance) {
    ApprovalNode node = findFirstNode(instance.getTemplateId());
    if (node == null) {
      ApprovalTask task = new ApprovalTask();
      task.setApprovalInstanceId(instance.getId());
      task.setApproverId(null);
      task.setNodeOrder(1);
      task.setStatus(ApprovalTask.Status.PENDING);
      taskRepository.save(task);
      return;
    }
    createTaskForNode(instance, node);
  }

  private ApprovalNode findFirstNode(Long templateId) {
    if (templateId == null) {
      return null;
    }
    return nodeRepository.findFirstByTemplateIdOrderByNodeOrder(templateId).orElse(null);
  }

  private ApprovalNode findNextNode(Long templateId, Integer currentOrder) {
    if (templateId == null || currentOrder == null) {
      return null;
    }
    return nodeRepository.findFirstByTemplateIdAndNodeOrderGreaterThanOrderByNodeOrder(templateId, currentOrder).orElse(null);
  }

  private void createTaskForNode(ApprovalInstance instance, ApprovalNode node) {
    ApprovalTask task = new ApprovalTask();
    task.setApprovalInstanceId(instance.getId());
    task.setNodeId(node.getId());
    task.setNodeOrder(node.getNodeOrder());
    task.setStatus(ApprovalTask.Status.PENDING);
    if (node.isAutoAssign()) {
      task.setApproverId(resolveApprover(instance, node));
    } else if (node.getApproverType() == ApprovalNode.ApproverType.USER) {
      task.setApproverId(node.getUserId());
    }
    taskRepository.save(task);
  }

  private Long resolveApprover(ApprovalInstance instance, ApprovalNode node) {
    if (node.getApproverType() == ApprovalNode.ApproverType.USER) {
      return node.getUserId();
    }
    if (node.getApproverType() != ApprovalNode.ApproverType.ROLE || node.getRoleCode() == null) {
      return null;
    }
    var role = roleRepository.findByCode(node.getRoleCode()).orElse(null);
    if (role == null) {
      return null;
    }
    List<Long> userIds = userRoleRepository.findUserIdsByRoleId(role.getId());
    if (userIds.isEmpty()) {
      return null;
    }
    Long requesterId = instance.getRequesterId();
    Long requesterDeptId = null;
    if (requesterId != null) {
      var requester = userAccountRepository.findById(requesterId).orElse(null);
      if (requester != null) {
        requesterDeptId = requester.getDepartmentId();
      }
    }
    if (requesterDeptId != null) {
      var candidates = userAccountRepository.findByIdInAndDepartmentIdAndActiveTrue(userIds, requesterDeptId);
      if (!candidates.isEmpty()) {
        return candidates.get(0).getId();
      }
    }
    var fallback = userAccountRepository.findByIdInAndActiveTrue(userIds);
    return fallback.isEmpty() ? null : fallback.get(0).getId();
  }

  private String defaultTitle(AssetEvent.EventType type, Asset asset) {
    String prefix = switch (type) {
      case CHANGE -> "资产变更";
      case TRANSFER -> "资产调拨";
      case ASSIGN -> "资产领用";
      case RETURN -> "资产归还";
      case REPAIR -> "资产维修";
      case SCRAP -> "资产报废";
      case DISPOSE -> "资产处置";
      case INVENTORY -> "资产盘点";
      case INBOUND -> "资产入库";
    };
    return prefix + " - " + asset.getAssetCode() + " " + asset.getName();
  }

  private void validateAssetApproval(AssetApprovalRequest request) {
    switch (request.eventType()) {
      case TRANSFER -> {
        if (request.toDepartmentId() == null) {
          throw new IllegalArgumentException("调拨必须选择目标部门");
        }
      }
      case ASSIGN -> {
        if (request.toUserId() == null) {
          throw new IllegalArgumentException("领用必须选择使用人");
        }
      }
      case REPAIR -> {
        if (request.fromUserId() == null) {
          throw new IllegalArgumentException("维修必须填写送修人");
        }
      }
      case RETURN -> {
        if (request.fromUserId() == null) {
          throw new IllegalArgumentException("归还必须填写归还人");
        }
      }
      case SCRAP, DISPOSE -> {
        if (request.reason() == null || request.reason().isBlank()) {
          throw new IllegalArgumentException("请填写原因");
        }
      }
      default -> {}
    }
  }

  private String buildPayload(AssetApprovalRequest request, Asset asset) {
    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("assetId", asset.getId());
    payload.put("assetCode", asset.getAssetCode());
    payload.put("assetName", asset.getName());
    payload.put("eventType", request.eventType().name());
    payload.put("fromDepartmentId", request.fromDepartmentId());
    payload.put("toDepartmentId", request.toDepartmentId());
    payload.put("fromUserId", request.fromUserId());
    payload.put("toUserId", request.toUserId());
    payload.put("reason", request.reason());
    payload.put("note", request.note());
    payload.put("eventTime", request.eventTime());
    if (request.extra() != null && !request.extra().isEmpty()) {
      payload.putAll(request.extra());
    }
    try {
      return objectMapper.writeValueAsString(payload);
    } catch (JsonProcessingException ex) {
      return "{}";
    }
  }

  private String buildEventNote(AssetApprovalRequest request) {
    StringBuilder builder = new StringBuilder();
    if (request.reason() != null && !request.reason().isBlank()) {
      builder.append("原因：").append(request.reason().trim());
    }
    if (request.note() != null && !request.note().isBlank()) {
      if (!builder.isEmpty()) {
        builder.append("；");
      }
      builder.append(request.note().trim());
    }
    return builder.isEmpty() ? null : builder.toString();
  }

  private Instant parseEventTime(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    try {
      return Instant.parse(value);
    } catch (Exception ignored) {
      try {
        LocalDateTime local = LocalDateTime.parse(value);
        return local.atZone(ZoneId.systemDefault()).toInstant();
      } catch (Exception ignored2) {
        return null;
      }
    }
  }
}
