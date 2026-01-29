package com.company.assetfixed.asset.dto;

public record ComputerDetailInput(
  String cpu,
  String memory,
  String storage,
  String diskType,
  String diskSerialNumber,
  String graphics,
  String monitorSize,
  String os,
  String osInstallDate,
  String ipAddress,
  String macAddress,
  Boolean usbBlocked,
  String serialNumber,
  String warrantyEndDate
) {}
