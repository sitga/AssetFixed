package com.company.assetfixed.approval;

import com.company.assetfixed.approval.dto.ApproveActionRequest;
import com.company.assetfixed.approval.dto.AssetApprovalRequest;
import com.company.assetfixed.approval.dto.ApprovalNodeRequest;
import com.company.assetfixed.approval.dto.ApprovalCallbackRequest;
import com.company.assetfixed.approval.dto.ApprovalTemplateRequest;
import com.company.assetfixed.approval.dto.StartApprovalRequest;
import com.company.assetfixed.common.ApiResponse;
import com.company.assetfixed.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {
  private final ApprovalService approvalService;
  private final ApprovalTemplateService templateService;

  public ApprovalController(ApprovalService approvalService, ApprovalTemplateService templateService) {
    this.approvalService = approvalService;
    this.templateService = templateService;
  }

  @PostMapping("/start")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalInstance> startApproval(@Valid @RequestBody StartApprovalRequest request) {
    return ApiResponse.ok(approvalService.startApproval(request));
  }

  @PostMapping("/asset-events")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalInstance> startAssetEventApproval(@Valid @RequestBody AssetApprovalRequest request) {
    return ApiResponse.ok(approvalService.startAssetEventApproval(request));
  }

  @GetMapping("/templates")
  @PreAuthorize("hasAuthority('approval:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<ApprovalTemplate>> listTemplates(
    @RequestParam(name = "businessType", required = false) String businessType,
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(templateService.listTemplates(businessType, page, size));
  }

  @PostMapping("/templates")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalTemplate> createTemplate(@Valid @RequestBody ApprovalTemplateRequest request) {
    return ApiResponse.ok(templateService.createTemplate(request));
  }

  @PutMapping("/templates/{id}")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalTemplate> updateTemplate(
    @PathVariable("id") Long id,
    @Valid @RequestBody ApprovalTemplateRequest request
  ) {
    return ApiResponse.ok(templateService.updateTemplate(id, request));
  }

  @PostMapping("/templates/{id}/activate")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalTemplate> activateTemplate(@PathVariable("id") Long id) {
    return ApiResponse.ok(templateService.activateTemplate(id));
  }

  @PostMapping("/templates/{id}/delete")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<Void> deleteTemplate(@PathVariable("id") Long id) {
    templateService.deleteTemplate(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/templates/{id}/nodes")
  @PreAuthorize("hasAuthority('approval:read') or hasAuthority('admin:all')")
  public ApiResponse<java.util.List<ApprovalNode>> listNodes(@PathVariable("id") Long id) {
    return ApiResponse.ok(templateService.listNodes(id));
  }

  @PostMapping("/templates/{id}/nodes")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalNode> createNode(
    @PathVariable("id") Long id,
    @Valid @RequestBody ApprovalNodeRequest request
  ) {
    return ApiResponse.ok(templateService.createNode(id, request));
  }

  @PutMapping("/templates/{id}/nodes/{nodeId}")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalNode> updateNode(
    @PathVariable("id") Long id,
    @PathVariable("nodeId") Long nodeId,
    @Valid @RequestBody ApprovalNodeRequest request
  ) {
    return ApiResponse.ok(templateService.updateNode(id, nodeId, request));
  }

  @PostMapping("/templates/{id}/nodes/{nodeId}/delete")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<Void> deleteNode(
    @PathVariable("id") Long id,
    @PathVariable("nodeId") Long nodeId
  ) {
    templateService.deleteNode(id, nodeId);
    return ApiResponse.ok(null);
  }

  @PostMapping("/action")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<Void> handleAction(@Valid @RequestBody ApproveActionRequest request) {
    approvalService.handleApprovalAction(request);
    return ApiResponse.ok(null);
  }

  @GetMapping
  @PreAuthorize("hasAuthority('approval:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<ApprovalInstance>> listApprovals(
    @RequestParam(name = "businessType", required = false) String businessType,
    @RequestParam(name = "businessId", required = false) Long businessId,
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(approvalService.listApprovals(businessType, businessId, page, size));
  }

  @PostMapping("/callback")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<Void> approvalCallback(@Valid @RequestBody ApprovalCallbackRequest request) {
    approvalService.handleExternalCallback(request);
    return ApiResponse.ok(null);
  }

  @GetMapping("/tasks")
  @PreAuthorize("hasAuthority('approval:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<ApprovalTask>> listTasks(
    @RequestParam(name = "approverId", required = false) Long approverId,
    @RequestParam(name = "status", required = false) ApprovalTask.Status status,
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    if (approverId == null) {
      approverId = com.company.assetfixed.security.SecurityUtils.currentUserId();
    }
    return ApiResponse.ok(approvalService.listTasks(approverId, status, page, size));
  }

  @PostMapping("/tasks/{id}/assign")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<ApprovalTask> assignTask(
    @PathVariable("id") Long id,
    @RequestParam(name = "approverId") Long approverId
  ) {
    return ApiResponse.ok(approvalService.assignTask(id, approverId));
  }
}
