package com.company.assetfixed.asset;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetPhysicalDetailRepository extends JpaRepository<AssetPhysicalDetail, Long> {
  Optional<AssetPhysicalDetail> findByAssetId(Long assetId);

  void deleteByAssetId(Long assetId);
}
