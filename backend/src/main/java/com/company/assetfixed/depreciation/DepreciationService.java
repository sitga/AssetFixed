package com.company.assetfixed.depreciation;

import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.depreciation.dto.CalculationRequest;
import com.company.assetfixed.depreciation.dto.PolicyCreateRequest;
import com.company.assetfixed.depreciation.dto.PolicyUpdateRequest;
import java.util.List;

public interface DepreciationService {
  DepreciationPolicy createPolicy(PolicyCreateRequest request);

  DepreciationPolicy updatePolicy(Long id, PolicyUpdateRequest request);

  PageResponse<DepreciationPolicy> listPolicies(int page, int size);

  void deletePolicy(Long id);

  List<DepreciationRecord> calculateDepreciation(CalculationRequest request);

  List<DepreciationRecord> listRecords(Long assetId);
}
