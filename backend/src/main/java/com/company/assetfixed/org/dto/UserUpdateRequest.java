package com.company.assetfixed.org.dto;

import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(
  @NotBlank String displayName,
  String password,
  Long departmentId,
  String email,
  String phone,
  boolean active
) {}
