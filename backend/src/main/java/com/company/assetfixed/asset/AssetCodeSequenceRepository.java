package com.company.assetfixed.asset;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface AssetCodeSequenceRepository extends JpaRepository<AssetCodeSequence, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from AssetCodeSequence s where s.ruleId = :ruleId and s.periodKey = :periodKey")
  Optional<AssetCodeSequence> findForUpdate(@Param("ruleId") Long ruleId, @Param("periodKey") String periodKey);
}
