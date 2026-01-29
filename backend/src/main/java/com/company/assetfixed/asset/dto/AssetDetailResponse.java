package com.company.assetfixed.asset.dto;

import com.company.assetfixed.asset.AssetStatus;
import com.company.assetfixed.asset.AssetType;
import java.math.BigDecimal;
import java.util.List;

public record AssetDetailResponse(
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
  PhysicalDetailInput physicalDetail,
  List<AttachmentSummary> attachments
) {
  public record AttachmentSummary(Long id, String filename, String url) {}
}
