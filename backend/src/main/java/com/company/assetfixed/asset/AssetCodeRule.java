package com.company.assetfixed.asset;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "asset_code_rule")
public class AssetCodeRule extends BaseEntity {
  public enum ResetCycle {
    NONE,
    YEAR,
    MONTH
  }

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String pattern;

  private String prefix;

  private Integer sequenceLength = 4;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ResetCycle resetCycle = ResetCycle.YEAR;

  private boolean active = true;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getPattern() {
    return pattern;
  }

  public void setPattern(String pattern) {
    this.pattern = pattern;
  }

  public String getPrefix() {
    return prefix;
  }

  public void setPrefix(String prefix) {
    this.prefix = prefix;
  }

  public Integer getSequenceLength() {
    return sequenceLength;
  }

  public void setSequenceLength(Integer sequenceLength) {
    this.sequenceLength = sequenceLength;
  }

  public ResetCycle getResetCycle() {
    return resetCycle;
  }

  public void setResetCycle(ResetCycle resetCycle) {
    this.resetCycle = resetCycle;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
