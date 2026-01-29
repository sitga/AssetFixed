package com.company.assetfixed.org.dto;

import jakarta.validation.constraints.NotBlank;

public record DepartmentCreateRequest(
  @NotBlank String name,
  @NotBlank String code,
  Long parentId
) {}
