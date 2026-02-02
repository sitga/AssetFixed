package com.company.assetfixed.approval;

import com.company.assetfixed.approval.dto.ApproveActionRequest;
import com.company.assetfixed.approval.dto.AssetApprovalRequest;
import com.company.assetfixed.approval.dto.ApprovalCallbackRequest;
import com.company.assetfixed.approval.dto.StartApprovalRequest;
import com.company.assetfixed.common.PageResponse;

public interface ApprovalService {
  ApprovalInstance startApproval(StartApprovalRequest request);

  ApprovalInstance startAssetEventApproval(AssetApprovalRequest request);

  void handleApprovalAction(ApproveActionRequest request);

  void handleExternalCallback(ApprovalCallbackRequest request);

  PageResponse<ApprovalInstance> listApprovals(String businessType, Long businessId, Long requesterId, int page, int size);

  PageResponse<ApprovalTask> listTasks(Long approverId, ApprovalTask.Status status, int page, int size);

  ApprovalTask assignTask(Long taskId, Long approverId);
}
