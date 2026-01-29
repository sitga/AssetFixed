package com.company.assetfixed.asset.dto;

import com.company.assetfixed.asset.AssetCodeRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AssetCodeRuleRequest(
  @NotBlank String name,
  @NotBlank String pattern,
  String prefix,
  Integer sequenceLength,
  @NotNull AssetCodeRule.ResetCycle resetCycle,
  boolean active
) {}
