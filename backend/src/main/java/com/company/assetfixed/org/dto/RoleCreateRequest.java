package com.company.assetfixed.org.dto;

import com.company.assetfixed.org.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoleCreateRequest(
  @NotBlank String code,
  @NotBlank String name,
  @NotNull Role.Type type
) {}
