package com.company.assetfixed.security;

public final class PermissionConstants {
  private PermissionConstants() {}

  public static final String ADMIN_ALL = "admin:all";
  public static final String ORG_MANAGE = "org:manage";
  public static final String ORG_READ = "org:read";
  public static final String ASSET_READ = "asset:read";
  public static final String ASSET_WRITE = "asset:write";
  public static final String APPROVAL_READ = "approval:read";
  public static final String APPROVAL_SUBMIT = "approval:submit";
  public static final String APPROVAL_WRITE = "approval:write";
  public static final String DEPRECIATION_READ = "depreciation:read";
  public static final String DEPRECIATION_WRITE = "depreciation:write";
  public static final String ATTACHMENT_READ = "attachment:read";
  public static final String ATTACHMENT_WRITE = "attachment:write";
  public static final String AUDIT_READ = "audit:read";
}
