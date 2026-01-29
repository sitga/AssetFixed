package com.company.assetfixed.asset;

import com.company.assetfixed.asset.dto.AssetCodeRuleRequest;
import com.company.assetfixed.asset.dto.AssetCreateRequest;
import com.company.assetfixed.asset.dto.AssetDetailResponse;
import com.company.assetfixed.asset.dto.AssetEventRequest;
import com.company.assetfixed.asset.dto.AssetListItem;
import com.company.assetfixed.asset.dto.AssetUpdateRequest;
import com.company.assetfixed.asset.dto.AssetImportResult;
import com.company.assetfixed.common.PageResponse;
import java.util.List;

public interface AssetService {
  PageResponse<AssetListItem> listAssets(
    AssetType type,
    AssetStatus status,
    Long departmentId,
    String category,
    String keyword,
    int page,
    int size
  );

  AssetDetailResponse getAsset(Long id);

  AssetDetailResponse createAsset(AssetCreateRequest request);

  AssetDetailResponse updateAsset(Long id, AssetUpdateRequest request);

  void deleteAsset(Long id);

  AssetEvent createAssetEvent(Long assetId, AssetEventRequest request);

  List<AssetEvent> listAssetEvents(Long assetId);

  AssetCodeRule createCodeRule(AssetCodeRuleRequest request);

  AssetCodeRule updateCodeRule(Long id, AssetCodeRuleRequest request);

  PageResponse<AssetCodeRule> listCodeRules(int page, int size);

  void deleteCodeRule(Long id);

  byte[] exportAssets(AssetType type, AssetStatus status, Long departmentId, String category, String keyword);

  byte[] exportTemplate();

  AssetImportResult importAssets(org.springframework.web.multipart.MultipartFile file);

  byte[] generateBarcode(Long assetId);

  byte[] generateQrCode(Long assetId);
}
