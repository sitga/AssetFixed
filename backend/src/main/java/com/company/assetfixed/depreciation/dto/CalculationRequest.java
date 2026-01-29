package com.company.assetfixed.depreciation.dto;

import jakarta.validation.constraints.NotNull;

public record CalculationRequest(
  @NotNull Long assetId,
  @NotNull String asOfDate
) {}
