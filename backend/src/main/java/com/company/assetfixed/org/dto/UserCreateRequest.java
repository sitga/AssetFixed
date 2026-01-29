package com.company.assetfixed.org.dto;

import jakarta.validation.constraints.NotBlank;

public record UserCreateRequest(
  @NotBlank String username,
  @NotBlank String displayName,
  @NotBlank String password,
  Long departmentId,
  String email,
  String phone
) {}
