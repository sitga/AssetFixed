package com.company.assetfixed.asset;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "asset_code_sequence")
public class AssetCodeSequence extends BaseEntity {
  @Column(nullable = false)
  private Long ruleId;

  @Column(nullable = false)
  private String periodKey;

  @Column(nullable = false)
  private Long currentValue = 0L;

  public Long getRuleId() {
    return ruleId;
  }

  public void setRuleId(Long ruleId) {
    this.ruleId = ruleId;
  }

  public String getPeriodKey() {
    return periodKey;
  }

  public void setPeriodKey(String periodKey) {
    this.periodKey = periodKey;
  }

  public Long getCurrentValue() {
    return currentValue;
  }

  public void setCurrentValue(Long currentValue) {
    this.currentValue = currentValue;
  }
}
