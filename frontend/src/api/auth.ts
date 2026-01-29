import { http, ApiResponse } from "./http";

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresInMinutes: number;
}

export const authApi = {
  login(username: string, password: string) {
    return http.post<ApiResponse<LoginResponse>>("/auth/login", { username, password });
  }
};
