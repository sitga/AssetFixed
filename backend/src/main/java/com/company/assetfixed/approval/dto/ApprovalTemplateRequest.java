package com.company.assetfixed.approval.dto;

import jakarta.validation.constraints.NotBlank;

public record ApprovalTemplateRequest(
  @NotBlank String businessType,
  @NotBlank String name,
  boolean active
) {}
