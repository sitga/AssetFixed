package com.company.assetfixed.security.dto;

public record LoginResponse(
  String token,
  String tokenType,
  long expiresInMinutes
) {}
