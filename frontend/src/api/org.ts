import { http, ApiResponse } from "./http";

export interface Department {
  id: number;
  name: string;
  code: string;
  parentId?: number;
  path: string;
  active: boolean;
}

export interface UserAccount {
  id: number;
  username: string;
  displayName: string;
  departmentId?: number;
  email?: string;
  phone?: string;
  active: boolean;
}

export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

export interface Role {
  id: number;
  code: string;
  name: string;
  type: string;
}

export const orgApi = {
  listDepartments(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<Department>>>("/org/departments", { params });
  },
  getDepartment(id: number) {
    return http.get<ApiResponse<Department>>(`/org/departments/${id}`);
  },
  createDepartment(payload: Record<string, unknown>) {
    return http.post<ApiResponse<Department>>("/org/departments", payload);
  },
  updateDepartment(id: number, payload: Record<string, unknown>) {
    return http.put<ApiResponse<Department>>(`/org/departments/${id}`, payload);
  },
  deleteDepartment(id: number) {
    return http.post<ApiResponse<void>>(`/org/departments/${id}/delete`);
  },
  listUsers(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<UserAccount>>>("/org/users", { params });
  },
  createUser(payload: Record<string, unknown>) {
    return http.post<ApiResponse<UserAccount>>("/org/users", payload);
  },
  updateUser(id: number, payload: Record<string, unknown>) {
    return http.put<ApiResponse<UserAccount>>(`/org/users/${id}`, payload);
  },
  deactivateUser(id: number) {
    return http.post<ApiResponse<void>>(`/org/users/${id}/deactivate`);
  },
  listUserRoles(id: number) {
    return http.get<ApiResponse<number[]>>(`/org/users/${id}/roles`);
  },
  assignRoles(id: number, roleIds: number[]) {
    return http.post<ApiResponse<void>>(`/org/users/${id}/roles`, roleIds);
  },
  listRoles(params: Record<string, unknown>) {
    return http.get<ApiResponse<PageResponse<Role>>>("/org/roles", { params });
  },
  createRole(payload: Record<string, unknown>) {
    return http.post<ApiResponse<Role>>("/org/roles", payload);
  },
  updateRole(id: number, payload: Record<string, unknown>) {
    return http.put<ApiResponse<Role>>(`/org/roles/${id}`, payload);
  },
  deleteRole(id: number) {
    return http.post<ApiResponse<void>>(`/org/roles/${id}/delete`);
  },
  listRolePermissions(id: number) {
    return http.get<ApiResponse<string[]>>(`/org/roles/${id}/permissions`);
  },
  updateRolePermissions(id: number, permissions: string[]) {
    return http.post<ApiResponse<void>>(`/org/roles/${id}/permissions`, permissions);
  }
};
