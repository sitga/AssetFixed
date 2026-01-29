package com.company.assetfixed.approval.dto;

import com.company.assetfixed.approval.ApprovalNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ApprovalNodeRequest(
  @NotNull Integer nodeOrder,
  @NotBlank String name,
  @NotNull ApprovalNode.ApproverType approverType,
  String roleCode,
  Long userId,
  boolean autoAssign
) {}
