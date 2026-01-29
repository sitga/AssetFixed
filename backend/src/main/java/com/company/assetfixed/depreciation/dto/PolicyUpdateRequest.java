package com.company.assetfixed.depreciation.dto;

import com.company.assetfixed.depreciation.DepreciationMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PolicyUpdateRequest(
  @NotBlank String name,
  @NotNull DepreciationMethod method,
  @NotNull Integer usefulLifeMonths,
  @NotNull BigDecimal residualRate,
  boolean active
) {}
