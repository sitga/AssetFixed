package com.company.assetfixed.asset;

import com.company.assetfixed.asset.dto.AssetCodeRuleRequest;
import com.company.assetfixed.asset.dto.AssetCreateRequest;
import com.company.assetfixed.asset.dto.AssetDetailResponse;
import com.company.assetfixed.asset.dto.AssetEventRequest;
import com.company.assetfixed.asset.dto.AssetListItem;
import com.company.assetfixed.asset.dto.AssetUpdateRequest;
import com.company.assetfixed.asset.dto.AssetImportResult;
import com.company.assetfixed.common.ApiResponse;
import com.company.assetfixed.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/assets")
@Tag(name = "资产管理", description = "固定资产台账、编号规则与导入导出接口")
public class AssetController {
  private final AssetService assetService;

  public AssetController(AssetService assetService) {
    this.assetService = assetService;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "分页查询资产列表")
  public ApiResponse<PageResponse<AssetListItem>> listAssets(
    @RequestParam(name = "type", required = false) AssetType type,
    @RequestParam(name = "status", required = false) AssetStatus status,
    @RequestParam(name = "departmentId", required = false) Long departmentId,
    @RequestParam(name = "category", required = false) String category,
    @RequestParam(name = "keyword", required = false) String keyword,
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(assetService.listAssets(type, status, departmentId, category, keyword, page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "查询资产详情")
  public ApiResponse<AssetDetailResponse> getAsset(@PathVariable("id") Long id) {
    return ApiResponse.ok(assetService.getAsset(id));
  }

  @PostMapping
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "新增资产")
  public ApiResponse<AssetDetailResponse> createAsset(@Valid @RequestBody AssetCreateRequest request) {
    return ApiResponse.ok(assetService.createAsset(request));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "修改资产")
  public ApiResponse<AssetDetailResponse> updateAsset(
    @PathVariable("id") Long id,
    @Valid @RequestBody AssetUpdateRequest request
  ) {
    return ApiResponse.ok(assetService.updateAsset(id, request));
  }

  @PostMapping("/{id}/delete")
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "删除资产")
  public ApiResponse<Void> deleteAsset(@PathVariable("id") Long id) {
    assetService.deleteAsset(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/{id}/events")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "查询资产事件记录")
  public ApiResponse<List<AssetEvent>> listEvents(@PathVariable("id") Long id) {
    return ApiResponse.ok(assetService.listAssetEvents(id));
  }

  @PostMapping("/{id}/events")
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "新增资产事件")
  public ApiResponse<AssetEvent> createEvent(
    @PathVariable("id") Long id,
    @Valid @RequestBody AssetEventRequest request
  ) {
    return ApiResponse.ok(assetService.createAssetEvent(id, request));
  }

  @GetMapping("/code-rules")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "分页查询资产编号规则")
  public ApiResponse<PageResponse<AssetCodeRule>> listCodeRules(
    @RequestParam(name = "page", defaultValue = "0") int page,
    @RequestParam(name = "size", defaultValue = "20") int size
  ) {
    return ApiResponse.ok(assetService.listCodeRules(page, size));
  }

  @PostMapping("/code-rules")
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "新增资产编号规则")
  public ApiResponse<AssetCodeRule> createCodeRule(@Valid @RequestBody AssetCodeRuleRequest request) {
    return ApiResponse.ok(assetService.createCodeRule(request));
  }

  @PutMapping("/code-rules/{id}")
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "修改资产编号规则")
  public ApiResponse<AssetCodeRule> updateCodeRule(
    @PathVariable("id") Long id,
    @Valid @RequestBody AssetCodeRuleRequest request
  ) {
    return ApiResponse.ok(assetService.updateCodeRule(id, request));
  }

  @PostMapping("/code-rules/{id}/delete")
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "删除资产编号规则")
  public ApiResponse<Void> deleteCodeRule(@PathVariable("id") Long id) {
    assetService.deleteCodeRule(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/export")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "导出资产 Excel")
  public ResponseEntity<byte[]> exportAssets(
    @RequestParam(name = "type", required = false) AssetType type,
    @RequestParam(name = "status", required = false) AssetStatus status,
    @RequestParam(name = "departmentId", required = false) Long departmentId,
    @RequestParam(name = "category", required = false) String category,
    @RequestParam(name = "keyword", required = false) String keyword
  ) {
    byte[] data = assetService.exportAssets(type, status, departmentId, category, keyword);
    return ResponseEntity.ok()
      .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=assets.xlsx")
      .contentType(MediaType.APPLICATION_OCTET_STREAM)
      .body(data);
  }

  @GetMapping("/template")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "下载资产导入模板")
  public ResponseEntity<byte[]> exportTemplate() {
    byte[] data = assetService.exportTemplate();
    return ResponseEntity.ok()
      .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=asset_template.xlsx")
      .contentType(MediaType.APPLICATION_OCTET_STREAM)
      .body(data);
  }

  @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @PreAuthorize("hasAuthority('asset:write') or hasAuthority('admin:all')")
  @Operation(summary = "导入资产 Excel")
  public ApiResponse<AssetImportResult> importAssets(@RequestParam(name = "file") MultipartFile file) {
    return ApiResponse.ok(assetService.importAssets(file));
  }

  @GetMapping("/{id}/barcode")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "获取资产条形码")
  public ResponseEntity<byte[]> barcode(@PathVariable("id") Long id) {
    byte[] data = assetService.generateBarcode(id);
    return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(data);
  }

  @GetMapping("/{id}/qrcode")
  @PreAuthorize("hasAuthority('asset:read') or hasAuthority('admin:all')")
  @Operation(summary = "获取资产二维码")
  public ResponseEntity<byte[]> qrcode(@PathVariable("id") Long id) {
    byte[] data = assetService.generateQrCode(id);
    return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(data);
  }
}
