package com.company.assetfixed.depreciation;

import com.company.assetfixed.asset.Asset;
import com.company.assetfixed.asset.AssetRepository;
import com.company.assetfixed.audit.AuditAction;
import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.depreciation.dto.CalculationRequest;
import com.company.assetfixed.depreciation.dto.PolicyCreateRequest;
import com.company.assetfixed.depreciation.dto.PolicyUpdateRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepreciationServiceImpl implements DepreciationService {
  private final DepreciationPolicyRepository policyRepository;
  private final DepreciationRecordRepository recordRepository;
  private final AssetRepository assetRepository;

  public DepreciationServiceImpl(
    DepreciationPolicyRepository policyRepository,
    DepreciationRecordRepository recordRepository,
    AssetRepository assetRepository
  ) {
    this.policyRepository = policyRepository;
    this.recordRepository = recordRepository;
    this.assetRepository = assetRepository;
  }

  @Override
  @Transactional
  @AuditAction(action = "DEPRECIATION_POLICY_CREATE", resourceType = "DEPRECIATION_POLICY")
  public DepreciationPolicy createPolicy(PolicyCreateRequest request) {
    DepreciationPolicy policy = new DepreciationPolicy();
    policy.setName(request.name());
    policy.setMethod(request.method());
    policy.setUsefulLifeMonths(request.usefulLifeMonths());
    policy.setResidualRate(request.residualRate());
    policy.setActive(request.active());
    return policyRepository.save(policy);
  }

  @Override
  @Transactional
  @AuditAction(action = "DEPRECIATION_POLICY_UPDATE", resourceType = "DEPRECIATION_POLICY")
  public DepreciationPolicy updatePolicy(Long id, PolicyUpdateRequest request) {
    DepreciationPolicy policy = policyRepository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException("折旧政策不存在"));
    policy.setName(request.name());
    policy.setMethod(request.method());
    policy.setUsefulLifeMonths(request.usefulLifeMonths());
    policy.setResidualRate(request.residualRate());
    policy.setActive(request.active());
    return policyRepository.save(policy);
  }

  @Override
  public PageResponse<DepreciationPolicy> listPolicies(int page, int size) {
    var result = policyRepository.findAll(PageRequest.of(page, size));
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  @Transactional
  @AuditAction(action = "DEPRECIATION_POLICY_DELETE", resourceType = "DEPRECIATION_POLICY")
  public void deletePolicy(Long id) {
    policyRepository.deleteById(id);
  }

  @Override
  @Transactional
  @AuditAction(action = "DEPRECIATION_CALCULATE", resourceType = "DEPRECIATION_RECORD")
  public List<DepreciationRecord> calculateDepreciation(CalculationRequest request) {
    Asset asset = assetRepository.findById(request.assetId())
      .orElseThrow(() -> new IllegalArgumentException("资产不存在"));
    if (asset.getOriginalValue() == null || asset.getUsefulLifeMonths() == null) {
      throw new IllegalArgumentException("资产缺少折旧基础数据");
    }
    LocalDate start = asset.getStartUseDate() == null ? asset.getPurchaseDate() : asset.getStartUseDate();
    if (start == null) {
      throw new IllegalArgumentException("资产缺少启用/采购日期");
    }
    LocalDate asOfDate = LocalDate.parse(request.asOfDate());
    int lifeMonths = asset.getUsefulLifeMonths();
    BigDecimal original = asset.getOriginalValue();
    BigDecimal residualRate = asset.getResidualRate() == null ? BigDecimal.ZERO : asset.getResidualRate();
    BigDecimal residualValue = original.multiply(residualRate).setScale(2, RoundingMode.HALF_UP);

    DepreciationMethod method = DepreciationMethod.STRAIGHT_LINE;
    if (asset.getDepreciationMethod() != null) {
      try {
        method = DepreciationMethod.valueOf(asset.getDepreciationMethod());
      } catch (IllegalArgumentException ignored) {
        method = DepreciationMethod.STRAIGHT_LINE;
      }
    }

    List<DepreciationRecord> records = new ArrayList<>();
    recordRepository.deleteByAssetId(asset.getId());

    BigDecimal accumulated = BigDecimal.ZERO;
    LocalDate period = start.withDayOfMonth(1);
    int monthIndex = 1;
    while (!period.isAfter(asOfDate) && monthIndex <= lifeMonths) {
      BigDecimal amount = calculateMonthlyAmount(method, original, residualValue, lifeMonths, monthIndex, original.subtract(accumulated));
      accumulated = accumulated.add(amount).min(original.subtract(residualValue));
      BigDecimal netValue = original.subtract(accumulated).max(residualValue);
      DepreciationRecord record = new DepreciationRecord();
      record.setAssetId(asset.getId());
      record.setPeriodDate(period);
      record.setAmount(amount);
      record.setAccumulated(accumulated);
      record.setNetValue(netValue);
      records.add(recordRepository.save(record));
      period = period.plusMonths(1);
      monthIndex++;
    }
    asset.setNetValue(original.subtract(accumulated).max(residualValue));
    assetRepository.save(asset);
    return records;
  }

  @Override
  public List<DepreciationRecord> listRecords(Long assetId) {
    return recordRepository.findByAssetIdOrderByPeriodDateAsc(assetId);
  }

  private BigDecimal calculateMonthlyAmount(
    DepreciationMethod method,
    BigDecimal original,
    BigDecimal residual,
    int lifeMonths,
    int monthIndex,
    BigDecimal currentNet
  ) {
    BigDecimal base = original.subtract(residual);
    switch (method) {
      case DOUBLE_DECLINING -> {
        BigDecimal rate = new BigDecimal("2").divide(new BigDecimal(lifeMonths), 10, RoundingMode.HALF_UP);
        return currentNet.multiply(rate).setScale(2, RoundingMode.HALF_UP);
      }
      case SUM_OF_YEARS -> {
        int n = lifeMonths;
        int remaining = n - monthIndex + 1;
        int sum = n * (n + 1) / 2;
        BigDecimal fraction = new BigDecimal(remaining).divide(new BigDecimal(sum), 10, RoundingMode.HALF_UP);
        return base.multiply(fraction).setScale(2, RoundingMode.HALF_UP);
      }
      default -> {
        return base.divide(new BigDecimal(lifeMonths), 2, RoundingMode.HALF_UP);
      }
    }
  }
}
