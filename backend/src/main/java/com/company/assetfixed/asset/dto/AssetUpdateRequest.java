package com.company.assetfixed.asset.dto;

import com.company.assetfixed.asset.AssetStatus;
import java.math.BigDecimal;

public record AssetUpdateRequest(
  String name,
  String deviceCode,
  String category,
  String brand,
  String model,
  String location,
  String useDepartmentName,
  String usePersonName,
  Long departmentId,
  Long assignedUserId,
  AssetStatus status,
  String purchaseDate,
  String startUseDate,
  BigDecimal originalValue,
  BigDecimal netValue,
  String depreciationMethod,
  Integer usefulLifeMonths,
  BigDecimal residualRate,
  String remark,
  ComputerDetailInput computerDetail,
  PhysicalDetailInput physicalDetail
) {}
