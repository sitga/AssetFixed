import { http, ApiResponse } from "./http";

export interface ApprovalInstance {
  id: number;
  businessType: string;
  businessId: number;
  title: string;
  status: string;
  requesterId?: number;
  payload?: string;
  externalInstanceId?: string;
}

export interface ApprovalTask {
  id: number;
  approvalInstanceId: number;
  approverId?: number;
  status: string;
  comment?: string;
  nodeId?: number;
  nodeOrder?: number;
}

export interface AssetApprovalRequest {
  assetId: number;
  eventType: string;
  title?: string;
  requesterId?: number;
  fromDepartmentId?: number;
  toDepartmentId?: number;
  fromUserId?: number;
  toUserId?: number;
  reason?: string;
  note?: string;
  eventTime?: string;
  extra?: Record<string, unknown>;
}

export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

export const approvalApi = {
  list(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<ApprovalInstance>>>("/approvals", { params });
  },
  listTasks(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<ApprovalTask>>>("/approvals/tasks", { params });
  },
  assignTask(taskId: number, approverId: number) {
    return http.post<ApiResponse<ApprovalTask>>(`/approvals/tasks/${taskId}/assign`, null, {
      params: { approverId }
    });
  },
  action(taskId: number, approved: boolean, comment?: string) {
    return http.post<ApiResponse<void>>("/approvals/action", { taskId, approved, comment });
  },
  startAssetEvent(payload: AssetApprovalRequest) {
    return http.post<ApiResponse<ApprovalInstance>>("/approvals/asset-events", payload);
  },
  listTemplates(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<ApprovalTemplate>>>("/approvals/templates", { params });
  },
  createTemplate(payload: ApprovalTemplateRequest) {
    return http.post<ApiResponse<ApprovalTemplate>>("/approvals/templates", payload);
  },
  updateTemplate(id: number, payload: ApprovalTemplateRequest) {
    return http.put<ApiResponse<ApprovalTemplate>>(`/approvals/templates/${id}`, payload);
  },
  activateTemplate(id: number) {
    return http.post<ApiResponse<ApprovalTemplate>>(`/approvals/templates/${id}/activate`);
  },
  deleteTemplate(id: number) {
    return http.post<ApiResponse<void>>(`/approvals/templates/${id}/delete`);
  },
  listNodes(templateId: number) {
    return http.get<ApiResponse<ApprovalNode[]>>(`/approvals/templates/${templateId}/nodes`);
  },
  createNode(templateId: number, payload: ApprovalNodeRequest) {
    return http.post<ApiResponse<ApprovalNode>>(`/approvals/templates/${templateId}/nodes`, payload);
  },
  updateNode(templateId: number, nodeId: number, payload: ApprovalNodeRequest) {
    return http.put<ApiResponse<ApprovalNode>>(`/approvals/templates/${templateId}/nodes/${nodeId}`, payload);
  },
  deleteNode(templateId: number, nodeId: number) {
    return http.post<ApiResponse<void>>(`/approvals/templates/${templateId}/nodes/${nodeId}/delete`);
  }
};

export interface ApprovalTemplate {
  id: number;
  businessType: string;
  name: string;
  active: boolean;
}

export interface ApprovalTemplateRequest {
  businessType: string;
  name: string;
  active: boolean;
}

export interface ApprovalNode {
  id: number;
  templateId: number;
  nodeOrder: number;
  name: string;
  approverType: string;
  roleCode?: string;
  userId?: number;
  autoAssign: boolean;
}

export interface ApprovalNodeRequest {
  nodeOrder: number;
  name: string;
  approverType: string;
  roleCode?: string;
  userId?: number;
  autoAssign: boolean;
}
