package com.company.assetfixed.approval.dto;

import com.company.assetfixed.asset.AssetEvent;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record AssetApprovalRequest(
  @NotNull Long assetId,
  @NotNull AssetEvent.EventType eventType,
  String title,
  Long requesterId,
  Long fromDepartmentId,
  Long toDepartmentId,
  Long fromUserId,
  Long toUserId,
  String reason,
  String note,
  String eventTime,
  Map<String, Object> extra
) {}
