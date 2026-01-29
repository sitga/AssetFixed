package com.company.assetfixed.approval;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "approval_task")
public class ApprovalTask extends BaseEntity {
  public enum Status {
    PENDING,
    APPROVED,
    REJECTED
  }

  @Column(nullable = false)
  private Long approvalInstanceId;

  private Long approverId;

  private Long nodeId;

  private Integer nodeOrder;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status = Status.PENDING;

  @Column(length = 1024)
  private String comment;

  public Long getApprovalInstanceId() {
    return approvalInstanceId;
  }

  public void setApprovalInstanceId(Long approvalInstanceId) {
    this.approvalInstanceId = approvalInstanceId;
  }

  public Long getApproverId() {
    return approverId;
  }

  public void setApproverId(Long approverId) {
    this.approverId = approverId;
  }

  public Long getNodeId() {
    return nodeId;
  }

  public void setNodeId(Long nodeId) {
    this.nodeId = nodeId;
  }

  public Integer getNodeOrder() {
    return nodeOrder;
  }

  public void setNodeOrder(Integer nodeOrder) {
    this.nodeOrder = nodeOrder;
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    this.status = status;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }
}
