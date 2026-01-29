package com.company.assetfixed.asset.dto;

public record PhysicalDetailInput(
  String material,
  String size,
  String color,
  String weight,
  String manufacturer,
  String serialNumber
) {}
