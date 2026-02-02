package com.company.assetfixed.depreciation;

import com.company.assetfixed.common.ApiResponse;
import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.depreciation.dto.CalculationRequest;
import com.company.assetfixed.depreciation.dto.PolicyCreateRequest;
import com.company.assetfixed.depreciation.dto.PolicyUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/depreciation")
@Tag(name = "折旧管理", description = "折旧策略与折旧计算接口")
public class DepreciationController {
  private final DepreciationService depreciationService;

  public DepreciationController(DepreciationService depreciationService) {
    this.depreciationService = depreciationService;
  }

  @GetMapping("/policies")
  @PreAuthorize("hasAuthority('depreciation:read') or hasAuthority('admin:all')")
  @Operation(summary = "分页查询折旧策略")
  public ApiResponse<PageResponse<DepreciationPolicy>> listPolicies(
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(depreciationService.listPolicies(page, size));
  }

  @PostMapping("/policies")
  @PreAuthorize("hasAuthority('depreciation:write') or hasAuthority('admin:all')")
  @Operation(summary = "新增折旧策略")
  public ApiResponse<DepreciationPolicy> createPolicy(@Valid @RequestBody PolicyCreateRequest request) {
    return ApiResponse.ok(depreciationService.createPolicy(request));
  }

  @PutMapping("/policies/{id}")
  @PreAuthorize("hasAuthority('depreciation:write') or hasAuthority('admin:all')")
  @Operation(summary = "修改折旧策略")
  public ApiResponse<DepreciationPolicy> updatePolicy(
    @PathVariable("id") Long id,
    @Valid @RequestBody PolicyUpdateRequest request
  ) {
    return ApiResponse.ok(depreciationService.updatePolicy(id, request));
  }

  @PostMapping("/policies/{id}/delete")
  @PreAuthorize("hasAuthority('depreciation:write') or hasAuthority('admin:all')")
  @Operation(summary = "删除折旧策略")
  public ApiResponse<Void> deletePolicy(@PathVariable("id") Long id) {
    depreciationService.deletePolicy(id);
    return ApiResponse.ok(null);
  }

  @PostMapping("/calculate")
  @PreAuthorize("hasAuthority('depreciation:write') or hasAuthority('admin:all')")
  @Operation(summary = "执行折旧计算")
  public ApiResponse<List<DepreciationRecord>> calculate(@Valid @RequestBody CalculationRequest request) {
    return ApiResponse.ok(depreciationService.calculateDepreciation(request));
  }

  @GetMapping("/records/{assetId}")
  @PreAuthorize("hasAuthority('depreciation:read') or hasAuthority('admin:all')")
  @Operation(summary = "查询资产折旧记录")
  public ApiResponse<List<DepreciationRecord>> listRecords(@PathVariable("assetId") Long assetId) {
    return ApiResponse.ok(depreciationService.listRecords(assetId));
  }
}
