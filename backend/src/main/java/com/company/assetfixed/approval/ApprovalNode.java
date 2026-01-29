package com.company.assetfixed.approval;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "approval_node")
public class ApprovalNode extends BaseEntity {
  public enum ApproverType {
    ROLE,
    USER
  }

  @Column(nullable = false)
  private Long templateId;

  @Column(nullable = false)
  private Integer nodeOrder;

  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ApproverType approverType = ApproverType.ROLE;

  private String roleCode;

  private Long userId;

  @Column(nullable = false)
  private boolean autoAssign = true;

  public Long getTemplateId() {
    return templateId;
  }

  public void setTemplateId(Long templateId) {
    this.templateId = templateId;
  }

  public Integer getNodeOrder() {
    return nodeOrder;
  }

  public void setNodeOrder(Integer nodeOrder) {
    this.nodeOrder = nodeOrder;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public ApproverType getApproverType() {
    return approverType;
  }

  public void setApproverType(ApproverType approverType) {
    this.approverType = approverType;
  }

  public String getRoleCode() {
    return roleCode;
  }

  public void setRoleCode(String roleCode) {
    this.roleCode = roleCode;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public boolean isAutoAssign() {
    return autoAssign;
  }

  public void setAutoAssign(boolean autoAssign) {
    this.autoAssign = autoAssign;
  }
}
