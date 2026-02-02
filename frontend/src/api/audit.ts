import { http, ApiResponse } from "./http";

export interface AuditLogItem {
  id: number;
  userId?: number | null;
  username?: string | null;
  action: string;
  resourceType?: string | null;
  resourceId?: number | null;
  detail?: string | null;
  ip?: string | null;
  createdAt: string;
}

export interface AuditQueryParams {
  action?: string;
  resourceType?: string;
  resourceId?: number;
  page: number;
  size: number;
}

export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

export const auditApi = {
  list(params: AuditQueryParams) {
    return http.get<ApiResponse<PageResponse<AuditLogItem>>>("/audit", { params });
  }
};
