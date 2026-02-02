package com.company.assetfixed.dashboard;

import com.company.assetfixed.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "仪表盘", description = "仪表盘统计接口")
public class DashboardController {
  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "获取仪表盘统计概览")
  public ApiResponse<DashboardResponse> summary() {
    return ApiResponse.ok(dashboardService.summary());
  }
}
