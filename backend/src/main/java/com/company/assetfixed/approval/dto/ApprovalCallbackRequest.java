package com.company.assetfixed.approval.dto;

import com.company.assetfixed.approval.ApprovalInstance;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ApprovalCallbackRequest(
  @NotBlank String externalInstanceId,
  @NotNull ApprovalInstance.Status status,
  String comment,
  String payload
) {}
