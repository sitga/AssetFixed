package com.company.assetfixed.approval.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StartApprovalRequest(
  @NotBlank String businessType,
  @NotNull Long businessId,
  @NotBlank String title,
  Long requesterId,
  String externalInstanceId,
  String payload
) {}
