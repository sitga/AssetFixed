export interface PermissionItem {
  code: string;
  label: string;
}

export interface PermissionGroup {
  label: string;
  items: PermissionItem[];
}

export const permissionGroups: PermissionGroup[] = [
  {
    label: "系统管理",
    items: [
      { code: "admin:all", label: "系统管理员" },
      { code: "org:read", label: "组织查询" },
      { code: "org:manage", label: "组织管理" }
    ]
  },
  {
    label: "资产管理",
    items: [
      { code: "asset:read", label: "资产查看" },
      { code: "asset:write", label: "资产维护" },
      { code: "attachment:read", label: "附件查看" },
      { code: "attachment:write", label: "附件维护" }
    ]
  },
  {
    label: "审批管理",
    items: [
      { code: "approval:read", label: "审批查看" },
      { code: "approval:submit", label: "审批提交" },
      { code: "approval:write", label: "审批处理" }
    ]
  },
  {
    label: "折旧管理",
    items: [
      { code: "depreciation:read", label: "折旧查看" },
      { code: "depreciation:write", label: "折旧计算" }
    ]
  },
  {
    label: "审计日志",
    items: [{ code: "audit:read", label: "审计查看" }]
  }
];

export const permissionOptions = permissionGroups.flatMap((group) => group.items);
