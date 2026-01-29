package com.company.assetfixed.asset;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetCodeRuleRepository extends JpaRepository<AssetCodeRule, Long> {
  Optional<AssetCodeRule> findFirstByActiveTrueOrderByIdAsc();
}
