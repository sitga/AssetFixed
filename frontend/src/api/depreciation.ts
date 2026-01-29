import { http, ApiResponse } from "./http";

export interface DepreciationPolicy {
  id: number;
  name: string;
  method: string;
  usefulLifeMonths: number;
  residualRate: number;
  active: boolean;
}

export interface DepreciationRecord {
  id: number;
  assetId: number;
  periodDate: string;
  amount: number;
  accumulated: number;
  netValue: number;
}

export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

export const depreciationApi = {
  listPolicies(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<DepreciationPolicy>>>("/depreciation/policies", { params });
  },
  createPolicy(payload: Record<string, unknown>) {
    return http.post<ApiResponse<DepreciationPolicy>>("/depreciation/policies", payload);
  },
  updatePolicy(id: number, payload: Record<string, unknown>) {
    return http.put<ApiResponse<DepreciationPolicy>>(`/depreciation/policies/${id}`, payload);
  },
  deletePolicy(id: number) {
    return http.post<ApiResponse<void>>(`/depreciation/policies/${id}/delete`);
  },
  calculate(payload: Record<string, unknown>) {
    return http.post<ApiResponse<DepreciationRecord[]>>("/depreciation/calculate", payload);
  },
  listRecords(assetId: number) {
    return http.get<ApiResponse<DepreciationRecord[]>>(`/depreciation/records/${assetId}`);
  }
};
