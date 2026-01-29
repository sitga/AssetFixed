package com.company.assetfixed.asset.dto;

import com.company.assetfixed.asset.AssetStatus;
import com.company.assetfixed.asset.AssetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AssetCreateRequest(
  @NotNull AssetType type,
  String assetCode,
  String deviceCode,
  @NotBlank String name,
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
