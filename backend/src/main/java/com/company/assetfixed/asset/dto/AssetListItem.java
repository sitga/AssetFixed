package com.company.assetfixed.asset.dto;

import com.company.assetfixed.asset.AssetStatus;
import com.company.assetfixed.asset.AssetType;

public record AssetListItem(
  Long id,
  AssetType type,
  String assetCode,
  String deviceCode,
  String name,
  String category,
  String brand,
  String model,
  String location,
  String useDepartmentName,
  String usePersonName,
  Long departmentId,
  Long assignedUserId,
  AssetStatus status
) {}
