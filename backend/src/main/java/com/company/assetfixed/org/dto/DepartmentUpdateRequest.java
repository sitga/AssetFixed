package com.company.assetfixed.org.dto;

import jakarta.validation.constraints.NotBlank;

public record DepartmentUpdateRequest(
  @NotBlank String name,
  @NotBlank String code,
  Long parentId,
  boolean active
) {}
