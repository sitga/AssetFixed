package com.company.assetfixed.asset;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetCodeGenerator {
  private final AssetCodeRuleRepository ruleRepository;
  private final AssetCodeSequenceRepository sequenceRepository;

  public AssetCodeGenerator(AssetCodeRuleRepository ruleRepository, AssetCodeSequenceRepository sequenceRepository) {
    this.ruleRepository = ruleRepository;
    this.sequenceRepository = sequenceRepository;
  }

  @Transactional
  public String generateCode(Long departmentId) {
    AssetCodeRule rule = getActiveRule();
    if (rule == null) {
      return "AST" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + System.currentTimeMillis() % 100000;
    }
    String periodKey = resolvePeriodKey(rule.getResetCycle());
    AssetCodeSequence sequence = sequenceRepository.findForUpdate(rule.getId(), periodKey)
      .orElseGet(() -> {
        AssetCodeSequence created = new AssetCodeSequence();
        created.setRuleId(rule.getId());
        created.setPeriodKey(periodKey);
        created.setCurrentValue(0L);
        return created;
      });
    sequence.setCurrentValue(sequence.getCurrentValue() + 1);
    sequenceRepository.save(sequence);

    String seq = String.format("%0" + rule.getSequenceLength() + "d", sequence.getCurrentValue());
    String result = rule.getPattern();
    LocalDate now = LocalDate.now();
    result = result.replace("{YYYY}", String.valueOf(now.getYear()));
    result = result.replace("{YY}", String.format("%02d", now.getYear() % 100));
    result = result.replace("{MM}", String.format("%02d", now.getMonthValue()));
    result = result.replace("{DD}", String.format("%02d", now.getDayOfMonth()));
    result = result.replace("{SEQ}", seq);
    result = result.replace("{DEPT}", departmentId == null ? "GEN" : String.valueOf(departmentId));

    if (rule.getPrefix() != null && !rule.getPrefix().isBlank()) {
      result = rule.getPrefix() + result;
    }
    return result;
  }

  @Cacheable(cacheNames = "asset_code_rule_active")
  public AssetCodeRule getActiveRule() {
    return ruleRepository.findFirstByActiveTrueOrderByIdAsc().orElse(null);
  }

  private String resolvePeriodKey(AssetCodeRule.ResetCycle resetCycle) {
    LocalDate now = LocalDate.now();
    return switch (resetCycle) {
      case MONTH -> now.format(DateTimeFormatter.ofPattern("yyyyMM"));
      case YEAR -> String.valueOf(now.getYear());
      default -> "ALL";
    };
  }
}
