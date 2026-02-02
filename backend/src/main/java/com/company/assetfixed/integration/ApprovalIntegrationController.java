package com.company.assetfixed.integration;

import com.company.assetfixed.approval.ApprovalInstance;
import com.company.assetfixed.approval.ApprovalService;
import com.company.assetfixed.approval.dto.ApprovalCallbackRequest;
import com.company.assetfixed.common.ApiResponse;
import com.company.assetfixed.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "审批集成", description = "对外审批集成接口")
public class ApprovalIntegrationController {
  private final ApprovalService approvalService;

  public ApprovalIntegrationController(ApprovalService approvalService) {
    this.approvalService = approvalService;
  }

  @GetMapping("/pending")
  @PreAuthorize("hasAuthority('approval:read') or hasAuthority('admin:all')")
  @Operation(summary = "查询待处理审批（集成）")
  public ApiResponse<PageResponse<ApprovalInstance>> listPending(
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "50") int size
  ) {
    return ApiResponse.ok(approvalService.listApprovals(null, null, null, page, size));
  }

  @PostMapping("/status")
  @PreAuthorize("hasAuthority('approval:write') or hasAuthority('admin:all')")
  @Operation(summary = "回写审批状态（集成）")
  public ApiResponse<Void> updateStatus(@Valid @RequestBody ApprovalCallbackRequest request) {
    approvalService.handleExternalCallback(request);
    return ApiResponse.ok(null);
  }
}
