package com.company.assetfixed.approval.dto;

import jakarta.validation.constraints.NotNull;

public record ApproveActionRequest(
  @NotNull Long taskId,
  boolean approved,
  String comment
) {}
