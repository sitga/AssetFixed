package com.company.assetfixed.depreciation;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepreciationRecordRepository extends JpaRepository<DepreciationRecord, Long> {
  List<DepreciationRecord> findByAssetIdOrderByPeriodDateAsc(Long assetId);

  void deleteByAssetId(Long assetId);
}
