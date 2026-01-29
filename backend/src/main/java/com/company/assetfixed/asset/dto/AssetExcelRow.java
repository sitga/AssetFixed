package com.company.assetfixed.asset.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;

public class AssetExcelRow {
  @ExcelProperty("资产编号")
  private String assetCode;

  @ExcelProperty("设备编号")
  private String deviceCode;

  @ExcelProperty("资产类型")
  private String type;

  @ExcelProperty("资产名称")
  private String name;

  @ExcelProperty("资产类别")
  private String category;

  @ExcelProperty("存放地点")
  private String location;

  @ExcelProperty("使用部门")
  private String useDepartmentName;

  @ExcelProperty("使用人")
  private String usePersonName;

  @ExcelProperty("使用状态")
  private String status;

  @ExcelProperty("采购时间")
  private String purchaseDate;

  @ExcelProperty("开始使用日期")
  private String startUseDate;

  @ExcelProperty("原值")
  private BigDecimal originalValue;

  @ExcelProperty("净值")
  private BigDecimal netValue;

  @ExcelProperty("折旧方法")
  private String depreciationMethod;

  @ExcelProperty("使用年限(月)")
  private Integer usefulLifeMonths;

  @ExcelProperty("残值率")
  private BigDecimal residualRate;

  @ExcelProperty("备注")
  private String remark;

  @ExcelProperty("处理器")
  private String cpu;

  @ExcelProperty("内存")
  private String memory;

  @ExcelProperty("硬盘容量")
  private String storage;

  @ExcelProperty("硬盘类型")
  private String diskType;

  @ExcelProperty("硬盘序列号")
  private String diskSerialNumber;

  @ExcelProperty("显卡类型")
  private String graphics;

  @ExcelProperty("显示器尺寸")
  private String monitorSize;

  @ExcelProperty("操作系统")
  private String os;

  @ExcelProperty("系统安装日期")
  private String osInstallDate;

  @ExcelProperty("IP地址")
  private String ipAddress;

  @ExcelProperty("MAC地址")
  private String macAddress;

  @ExcelProperty("U口是否封禁")
  private String usbBlocked;

  @ExcelProperty("质保截止日期")
  private String warrantyEndDate;

  @ExcelProperty("材质")
  private String material;

  @ExcelProperty("尺寸")
  private String size;

  @ExcelProperty("颜色")
  private String color;

  @ExcelProperty("重量")
  private String weight;

  @ExcelProperty("制造商")
  private String manufacturer;

  public String getAssetCode() {
    return assetCode;
  }

  public void setAssetCode(String assetCode) {
    this.assetCode = assetCode;
  }

  public String getDeviceCode() {
    return deviceCode;
  }

  public void setDeviceCode(String deviceCode) {
    this.deviceCode = deviceCode;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public String getUseDepartmentName() {
    return useDepartmentName;
  }

  public void setUseDepartmentName(String useDepartmentName) {
    this.useDepartmentName = useDepartmentName;
  }

  public String getUsePersonName() {
    return usePersonName;
  }

  public void setUsePersonName(String usePersonName) {
    this.usePersonName = usePersonName;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getPurchaseDate() {
    return purchaseDate;
  }

  public void setPurchaseDate(String purchaseDate) {
    this.purchaseDate = purchaseDate;
  }

  public String getStartUseDate() {
    return startUseDate;
  }

  public void setStartUseDate(String startUseDate) {
    this.startUseDate = startUseDate;
  }

  public BigDecimal getOriginalValue() {
    return originalValue;
  }

  public void setOriginalValue(BigDecimal originalValue) {
    this.originalValue = originalValue;
  }

  public BigDecimal getNetValue() {
    return netValue;
  }

  public void setNetValue(BigDecimal netValue) {
    this.netValue = netValue;
  }

  public String getDepreciationMethod() {
    return depreciationMethod;
  }

  public void setDepreciationMethod(String depreciationMethod) {
    this.depreciationMethod = depreciationMethod;
  }

  public Integer getUsefulLifeMonths() {
    return usefulLifeMonths;
  }

  public void setUsefulLifeMonths(Integer usefulLifeMonths) {
    this.usefulLifeMonths = usefulLifeMonths;
  }

  public BigDecimal getResidualRate() {
    return residualRate;
  }

  public void setResidualRate(BigDecimal residualRate) {
    this.residualRate = residualRate;
  }

  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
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

  public String getOsInstallDate() {
    return osInstallDate;
  }

  public void setOsInstallDate(String osInstallDate) {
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

  public String getUsbBlocked() {
    return usbBlocked;
  }

  public void setUsbBlocked(String usbBlocked) {
    this.usbBlocked = usbBlocked;
  }

  public String getWarrantyEndDate() {
    return warrantyEndDate;
  }

  public void setWarrantyEndDate(String warrantyEndDate) {
    this.warrantyEndDate = warrantyEndDate;
  }

  public String getMaterial() {
    return material;
  }

  public void setMaterial(String material) {
    this.material = material;
  }

  public String getSize() {
    return size;
  }

  public void setSize(String size) {
    this.size = size;
  }

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }

  public String getWeight() {
    return weight;
  }

  public void setWeight(String weight) {
    this.weight = weight;
  }

  public String getManufacturer() {
    return manufacturer;
  }

  public void setManufacturer(String manufacturer) {
    this.manufacturer = manufacturer;
  }
}
