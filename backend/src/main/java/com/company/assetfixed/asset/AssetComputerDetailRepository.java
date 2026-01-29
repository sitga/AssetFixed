package com.company.assetfixed.asset;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetComputerDetailRepository extends JpaRepository<AssetComputerDetail, Long> {
  Optional<AssetComputerDetail> findByAssetId(Long assetId);

  void deleteByAssetId(Long assetId);
}
