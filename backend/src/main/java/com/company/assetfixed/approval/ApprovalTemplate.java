package com.company.assetfixed.approval;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "approval_template")
public class ApprovalTemplate extends BaseEntity {
  @Column(nullable = false)
  private String businessType;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private boolean active = false;

  public String getBusinessType() {
    return businessType;
  }

  public void setBusinessType(String businessType) {
    this.businessType = businessType;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
