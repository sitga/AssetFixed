import { http } from "./http";
import type { ApiResponse } from "./types";

export interface DashboardCategoryCount {
  category: string;
  count: number;
}

export interface DashboardDailyCount {
  date: string;
  count: number;
}

export interface DashboardSummary {
  total: number;
  byType: Record<string, number>;
  byStatus: Record<string, number>;
  byCategory: DashboardCategoryCount[];
  dailyNew: DashboardDailyCount[];
}

export const dashboardApi = {
  summary() {
    return http.get<ApiResponse<DashboardSummary>>("/dashboard/summary");
  }
};
