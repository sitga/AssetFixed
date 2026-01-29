package com.company.assetfixed.asset;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "asset_main")
public class Asset extends BaseEntity {
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AssetType type;

  @Column(nullable = false, unique = true)
  private String assetCode;

  private String deviceCode;

  @Column(nullable = false)
  private String name;

  private String category;
  private String brand;
  private String model;
  private String location;
  private String useDepartmentName;
  private String usePersonName;
  private Long departmentId;
  private Long assignedUserId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AssetStatus status = AssetStatus.IN_STOCK;

  private LocalDate purchaseDate;
  private LocalDate startUseDate;

  private BigDecimal originalValue;
  private BigDecimal netValue;

  private String depreciationMethod;
  private Integer usefulLifeMonths;
  private BigDecimal residualRate;

  @Column(length = 1024)
  private String remark;

  public AssetType getType() {
    return type;
  }

  public void setType(AssetType type) {
    this.type = type;
  }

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

  public String getBrand() {
    return brand;
  }

  public void setBrand(String brand) {
    this.brand = brand;
  }

  public String getModel() {
    return model;
  }

  public void setModel(String model) {
    this.model = model;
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

  public Long getDepartmentId() {
    return departmentId;
  }

  public void setDepartmentId(Long departmentId) {
    this.departmentId = departmentId;
  }

  public Long getAssignedUserId() {
    return assignedUserId;
  }

  public void setAssignedUserId(Long assignedUserId) {
    this.assignedUserId = assignedUserId;
  }

  public AssetStatus getStatus() {
    return status;
  }

  public void setStatus(AssetStatus status) {
    this.status = status;
  }

  public LocalDate getPurchaseDate() {
    return purchaseDate;
  }

  public void setPurchaseDate(LocalDate purchaseDate) {
    this.purchaseDate = purchaseDate;
  }

  public LocalDate getStartUseDate() {
    return startUseDate;
  }

  public void setStartUseDate(LocalDate startUseDate) {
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
}
