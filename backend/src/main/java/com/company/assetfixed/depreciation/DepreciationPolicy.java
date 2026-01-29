package com.company.assetfixed.depreciation;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "depreciation_policy")
public class DepreciationPolicy extends BaseEntity {
  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private DepreciationMethod method = DepreciationMethod.STRAIGHT_LINE;

  @Column(nullable = false)
  private Integer usefulLifeMonths;

  @Column(nullable = false)
  private BigDecimal residualRate = BigDecimal.ZERO;

  @Column(nullable = false)
  private boolean active = true;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public DepreciationMethod getMethod() {
    return method;
  }

  public void setMethod(DepreciationMethod method) {
    this.method = method;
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

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
