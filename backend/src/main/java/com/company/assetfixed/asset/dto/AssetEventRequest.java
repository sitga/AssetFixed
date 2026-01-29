package com.company.assetfixed.asset.dto;

import com.company.assetfixed.asset.AssetEvent;
import jakarta.validation.constraints.NotNull;

public record AssetEventRequest(
  @NotNull AssetEvent.EventType eventType,
  Long fromDepartmentId,
  Long toDepartmentId,
  Long fromUserId,
  Long toUserId,
  String note
) {}
