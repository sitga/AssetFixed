package com.company.assetfixed.dashboard;

import com.company.assetfixed.common.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  public ApiResponse<DashboardResponse> summary() {
    return ApiResponse.ok(dashboardService.summary());
  }
}
