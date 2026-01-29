package com.company.assetfixed.asset.dto;

public record AssetImportResult(
  int total,
  int created,
  int updated,
  int skipped,
  java.util.List<String> errors
) {}
