package com.company.assetfixed.dashboard;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
  long total,
  Map<String, Long> byType,
  Map<String, Long> byStatus,
  List<CategoryCount> byCategory,
  List<DailyCount> dailyNew
) {
  public static DashboardResponse empty() {
    return new DashboardResponse(0L, Map.of(), Map.of(), List.of(), List.of());
  }

  public record CategoryCount(String category, long count) {}

  public record DailyCount(String date, long count) {}
}
