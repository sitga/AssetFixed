package com.company.assetfixed.depreciation;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "depreciation_record")
public class DepreciationRecord extends BaseEntity {
  @Column(nullable = false)
  private Long assetId;

  @Column(nullable = false)
  private LocalDate periodDate;

  @Column(nullable = false)
  private BigDecimal amount;

  @Column(nullable = false)
  private BigDecimal accumulated;

  @Column(nullable = false)
  private BigDecimal netValue;

  public Long getAssetId() {
    return assetId;
  }

  public void setAssetId(Long assetId) {
    this.assetId = assetId;
  }

  public LocalDate getPeriodDate() {
    return periodDate;
  }

  public void setPeriodDate(LocalDate periodDate) {
    this.periodDate = periodDate;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public BigDecimal getAccumulated() {
    return accumulated;
  }

  public void setAccumulated(BigDecimal accumulated) {
    this.accumulated = accumulated;
  }

  public BigDecimal getNetValue() {
    return netValue;
  }

  public void setNetValue(BigDecimal netValue) {
    this.netValue = netValue;
  }
}
