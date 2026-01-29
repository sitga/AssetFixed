package com.company.assetfixed.asset;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetEventRepository extends JpaRepository<AssetEvent, Long> {
  List<AssetEvent> findByAssetIdOrderByEventTimeDesc(Long assetId);

  Optional<AssetEvent> findByApprovalInstanceId(String approvalInstanceId);
}
