package com.company.assetfixed.asset;

import com.company.assetfixed.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "asset_event")
public class AssetEvent extends BaseEntity {
  public enum EventType {
    INBOUND,
    ASSIGN,
    RETURN,
    TRANSFER,
    REPAIR,
    SCRAP,
    INVENTORY,
    CHANGE,
    DISPOSE
  }

  @Column(nullable = false)
  private Long assetId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EventType eventType;

  private Long fromDepartmentId;
  private Long toDepartmentId;
  private Long fromUserId;
  private Long toUserId;

  @Column(length = 1024)
  private String note;

  private String approvalInstanceId;

  private Instant eventTime = Instant.now();

  public Long getAssetId() {
    return assetId;
  }

  public void setAssetId(Long assetId) {
    this.assetId = assetId;
  }

  public EventType getEventType() {
    return eventType;
  }

  public void setEventType(EventType eventType) {
    this.eventType = eventType;
  }

  public Long getFromDepartmentId() {
    return fromDepartmentId;
  }

  public void setFromDepartmentId(Long fromDepartmentId) {
    this.fromDepartmentId = fromDepartmentId;
  }

  public Long getToDepartmentId() {
    return toDepartmentId;
  }

  public void setToDepartmentId(Long toDepartmentId) {
    this.toDepartmentId = toDepartmentId;
  }

  public Long getFromUserId() {
    return fromUserId;
  }

  public void setFromUserId(Long fromUserId) {
    this.fromUserId = fromUserId;
  }

  public Long getToUserId() {
    return toUserId;
  }

  public void setToUserId(Long toUserId) {
    this.toUserId = toUserId;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }

  public String getApprovalInstanceId() {
    return approvalInstanceId;
  }

  public void setApprovalInstanceId(String approvalInstanceId) {
    this.approvalInstanceId = approvalInstanceId;
  }

  public Instant getEventTime() {
    return eventTime;
  }

  public void setEventTime(Instant eventTime) {
    this.eventTime = eventTime;
  }
}
