package com.company.assetfixed.asset;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "asset_computer_detail")
public class AssetComputerDetail extends BaseEntity {
  private Long assetId;
  private String cpu;
  private String memory;
  private String storage;
  private String diskType;
  private String diskSerialNumber;
  private String graphics;
  private String monitorSize;
  private String os;
  private LocalDate osInstallDate;
  private String ipAddress;
  private String macAddress;
  private Boolean usbBlocked;
  private String serialNumber;
  private LocalDate warrantyEndDate;

  public Long getAssetId() {
    return assetId;
  }

  public void setAssetId(Long assetId) {
    this.assetId = assetId;
  }

  public String getCpu() {
    return cpu;
  }

  public void setCpu(String cpu) {
    this.cpu = cpu;
  }

  public String getMemory() {
    return memory;
  }

  public void setMemory(String memory) {
    this.memory = memory;
  }

  public String getStorage() {
    return storage;
  }

  public void setStorage(String storage) {
    this.storage = storage;
  }

  public String getDiskType() {
    return diskType;
  }

  public void setDiskType(String diskType) {
    this.diskType = diskType;
  }

  public String getDiskSerialNumber() {
    return diskSerialNumber;
  }

  public void setDiskSerialNumber(String diskSerialNumber) {
    this.diskSerialNumber = diskSerialNumber;
  }

  public String getGraphics() {
    return graphics;
  }

  public void setGraphics(String graphics) {
    this.graphics = graphics;
  }

  public String getMonitorSize() {
    return monitorSize;
  }

  public void setMonitorSize(String monitorSize) {
    this.monitorSize = monitorSize;
  }

  public String getOs() {
    return os;
  }

  public void setOs(String os) {
    this.os = os;
  }

  public LocalDate getOsInstallDate() {
    return osInstallDate;
  }

  public void setOsInstallDate(LocalDate osInstallDate) {
    this.osInstallDate = osInstallDate;
  }

  public String getIpAddress() {
    return ipAddress;
  }

  public void setIpAddress(String ipAddress) {
    this.ipAddress = ipAddress;
  }

  public String getMacAddress() {
    return macAddress;
  }

  public void setMacAddress(String macAddress) {
    this.macAddress = macAddress;
  }

  public Boolean getUsbBlocked() {
    return usbBlocked;
  }

  public void setUsbBlocked(Boolean usbBlocked) {
    this.usbBlocked = usbBlocked;
  }

  public String getSerialNumber() {
    return serialNumber;
  }

  public void setSerialNumber(String serialNumber) {
    this.serialNumber = serialNumber;
  }

  public LocalDate getWarrantyEndDate() {
    return warrantyEndDate;
  }

  public void setWarrantyEndDate(LocalDate warrantyEndDate) {
    this.warrantyEndDate = warrantyEndDate;
  }
}
