package com.company.assetfixed.integration;

import com.company.assetfixed.approval.ApprovalInstance;
import com.company.assetfixed.approval.ApprovalService;
import com.company.assetfixed.approval.dto.ApprovalCallbackRequest;
import com.company.assetfixed.common.ApiResponse;
import com.company.assetfixed.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/integration/approvals")
public class ApprovalIntegrationController {
  private final ApprovalService approvalService;

  public ApprovalIntegrationController(ApprovalService approvalService) {
    this.approvalService = approvalService;
  }

  @GetMapping("/pending")
  @PreAuthorize("hasAuthority('approval:read') or hasAuthority('admin:all')")
  public ApiResponse<PageResponse<ApprovalInstance>> listPending(
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "50") int size
  ) {
    return ApiResponse.ok(approvalService.listApprovals(null, null, page, size));
  }

  @PostMapping("/status")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  public ApiResponse<Void> updateStatus(@Valid @RequestBody ApprovalCallbackRequest request) {
    approvalService.handleExternalCallback(request);
    return ApiResponse.ok(null);
  }
}
