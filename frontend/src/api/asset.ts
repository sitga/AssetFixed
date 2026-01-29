import { http, ApiResponse } from "./http";

export interface AssetListItem {
  id: number;
  type: string;
  assetCode: string;
  deviceCode?: string;
  name: string;
  category?: string;
  brand?: string;
  model?: string;
  location?: string;
  useDepartmentName?: string;
  usePersonName?: string;
  departmentId?: number;
  assignedUserId?: number;
  status?: string;
}

export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

export interface AssetDetail {
  id: number;
  type: string;
  assetCode: string;
  deviceCode?: string;
  name: string;
  category?: string;
  brand?: string;
  model?: string;
  location?: string;
  useDepartmentName?: string;
  usePersonName?: string;
  departmentId?: number;
  assignedUserId?: number;
  status?: string;
  purchaseDate?: string;
  startUseDate?: string;
  originalValue?: number;
  netValue?: number;
  depreciationMethod?: string;
  usefulLifeMonths?: number;
  residualRate?: number;
  remark?: string;
  computerDetail?: ComputerDetail;
  physicalDetail?: Record<string, string>;
  attachments?: { id: number; filename: string; url: string }[];
}

export interface ComputerDetail {
  cpu?: string;
  memory?: string;
  storage?: string;
  diskType?: string;
  diskSerialNumber?: string;
  graphics?: string;
  monitorSize?: string;
  os?: string;
  osInstallDate?: string;
  ipAddress?: string;
  macAddress?: string;
  usbBlocked?: boolean;
  serialNumber?: string;
  warrantyEndDate?: string;
}

export const assetApi = {
  list(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<AssetListItem>>>("/assets", { params });
  },
  get(id: number) {
    return http.get<ApiResponse<AssetDetail>>(`/assets/${id}`);
  },
  create(payload: Record<string, unknown>) {
    return http.post<ApiResponse<AssetDetail>>("/assets", payload);
  },
  update(id: number, payload: Record<string, unknown>) {
    return http.put<ApiResponse<AssetDetail>>(`/assets/${id}`, payload);
  },
  remove(id: number) {
    return http.post<ApiResponse<void>>(`/assets/${id}/delete`);
  },
  export(params: Record<string, unknown>) {
    return http.get<Blob>("/assets/export", { params, responseType: "blob" });
  },
  import(file: File) {
    const form = new FormData();
    form.append("file", file);
    return http.post<ApiResponse<Record<string, unknown>>>("/assets/import", form, {
      headers: { "Content-Type": "multipart/form-data" }
    });
  },
  barcode(id: number) {
    return http.get<Blob>(`/assets/${id}/barcode`, { responseType: "blob" });
  },
  qrcode(id: number) {
    return http.get<Blob>(`/assets/${id}/qrcode`, { responseType: "blob" });
  },
  downloadTemplate() {
    return http.get<Blob>("/assets/template", { responseType: "blob" });
  }
};
