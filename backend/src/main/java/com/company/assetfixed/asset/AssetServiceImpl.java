package com.company.assetfixed.asset;

import com.alibaba.excel.EasyExcel;
import com.company.assetfixed.asset.dto.AssetCodeRuleRequest;
import com.company.assetfixed.asset.dto.AssetCreateRequest;
import com.company.assetfixed.asset.dto.AssetDetailResponse;
import com.company.assetfixed.asset.dto.AssetEventRequest;
import com.company.assetfixed.asset.dto.AssetExcelRow;
import com.company.assetfixed.asset.dto.AssetImportResult;
import com.company.assetfixed.asset.dto.AssetListItem;
import com.company.assetfixed.asset.dto.AssetUpdateRequest;
import com.company.assetfixed.asset.dto.ComputerDetailInput;
import com.company.assetfixed.asset.dto.PhysicalDetailInput;
import com.company.assetfixed.approval.ApprovalInstance;
import com.company.assetfixed.approval.ApprovalInstanceRepository;
import com.company.assetfixed.approval.ApprovalService;
import com.company.assetfixed.approval.ApprovalTaskRepository;
import com.company.assetfixed.attachment.AttachmentRepository;
import com.company.assetfixed.audit.AuditAction;
import com.company.assetfixed.common.PageResponse;
import com.company.assetfixed.org.DataScopeService;
import com.company.assetfixed.security.SecurityUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AssetServiceImpl implements AssetService {
  private final AssetRepository assetRepository;
  private final AssetComputerDetailRepository computerDetailRepository;
  private final AssetPhysicalDetailRepository physicalDetailRepository;
  private final AssetEventRepository assetEventRepository;
  private final AssetCodeRuleRepository codeRuleRepository;
  private final AssetCodeGenerator codeGenerator;
  private final AttachmentRepository attachmentRepository;
  private final DataScopeService dataScopeService;
  private final ApprovalService approvalService;
  private final ApprovalInstanceRepository approvalInstanceRepository;
  private final ApprovalTaskRepository approvalTaskRepository;

  public AssetServiceImpl(
    AssetRepository assetRepository,
    AssetComputerDetailRepository computerDetailRepository,
    AssetPhysicalDetailRepository physicalDetailRepository,
    AssetEventRepository assetEventRepository,
    AssetCodeRuleRepository codeRuleRepository,
    AssetCodeGenerator codeGenerator,
    AttachmentRepository attachmentRepository,
    DataScopeService dataScopeService,
    ApprovalService approvalService,
    ApprovalInstanceRepository approvalInstanceRepository,
    ApprovalTaskRepository approvalTaskRepository
  ) {
    this.assetRepository = assetRepository;
    this.computerDetailRepository = computerDetailRepository;
    this.physicalDetailRepository = physicalDetailRepository;
    this.assetEventRepository = assetEventRepository;
    this.codeRuleRepository = codeRuleRepository;
    this.codeGenerator = codeGenerator;
    this.attachmentRepository = attachmentRepository;
    this.dataScopeService = dataScopeService;
    this.approvalService = approvalService;
    this.approvalInstanceRepository = approvalInstanceRepository;
    this.approvalTaskRepository = approvalTaskRepository;
  }

  @Override
  public PageResponse<AssetListItem> listAssets(
    AssetType type,
    AssetStatus status,
    Long departmentId,
    String category,
    String keyword,
    int page,
    int size
  ) {
    Specification<Asset> spec = buildSpecification(type, status, departmentId, category, keyword);
    var result = assetRepository.findAll(spec, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    List<AssetListItem> items = result.getContent().stream()
      .map(asset -> new AssetListItem(
        asset.getId(),
        asset.getType(),
        asset.getAssetCode(),
        asset.getDeviceCode(),
        asset.getName(),
        asset.getCategory(),
        asset.getBrand(),
        asset.getModel(),
        asset.getLocation(),
        asset.getUseDepartmentName(),
        asset.getUsePersonName(),
        asset.getDepartmentId(),
        asset.getAssignedUserId(),
        asset.getStatus()
      ))
      .toList();
    return PageResponse.of(items, result.getTotalElements(), page, size);
  }

  @Override
  public AssetDetailResponse getAsset(Long id) {
    Asset asset = assetRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("资产不存在"));
    assertAccessible(asset);
    ComputerDetailInput computerDetail = computerDetailRepository.findByAssetId(id)
      .map(detail -> new ComputerDetailInput(
        detail.getCpu(),
        detail.getMemory(),
        detail.getStorage(),
        detail.getDiskType(),
        detail.getDiskSerialNumber(),
        detail.getGraphics(),
        detail.getMonitorSize(),
        detail.getOs(),
        detail.getOsInstallDate() == null ? null : detail.getOsInstallDate().toString(),
        detail.getIpAddress(),
        detail.getMacAddress(),
        detail.getUsbBlocked(),
        detail.getSerialNumber(),
        detail.getWarrantyEndDate() == null ? null : detail.getWarrantyEndDate().toString()
      )).orElse(null);
    PhysicalDetailInput physicalDetail = physicalDetailRepository.findByAssetId(id)
      .map(detail -> new PhysicalDetailInput(
        detail.getMaterial(),
        detail.getSize(),
        detail.getColor(),
        detail.getWeight(),
        detail.getManufacturer(),
        detail.getSerialNumber()
      )).orElse(null);
    var attachments = attachmentRepository.findByAssetId(id).stream()
      .map(attachment -> new AssetDetailResponse.AttachmentSummary(
        attachment.getId(),
        attachment.getFilename(),
        "/api/attachments/" + attachment.getId() + "/download"
      ))
      .toList();
    return new AssetDetailResponse(
      asset.getId(),
      asset.getType(),
      asset.getAssetCode(),
      asset.getDeviceCode(),
      asset.getName(),
      asset.getCategory(),
      asset.getBrand(),
      asset.getModel(),
      asset.getLocation(),
      asset.getUseDepartmentName(),
      asset.getUsePersonName(),
      asset.getDepartmentId(),
      asset.getAssignedUserId(),
      asset.getStatus(),
      asset.getPurchaseDate() == null ? null : asset.getPurchaseDate().toString(),
      asset.getStartUseDate() == null ? null : asset.getStartUseDate().toString(),
      asset.getOriginalValue(),
      asset.getNetValue(),
      asset.getDepreciationMethod(),
      asset.getUsefulLifeMonths(),
      asset.getResidualRate(),
      asset.getRemark(),
      computerDetail,
      physicalDetail,
      attachments
    );
  }

  @Override
  @Transactional
  @AuditAction(action = "ASSET_CREATE", resourceType = "ASSET")
  public AssetDetailResponse createAsset(AssetCreateRequest request) {
    Asset asset = new Asset();
    asset.setType(request.type());
    String code = request.assetCode();
    if (code == null || code.isBlank()) {
      code = codeGenerator.generateCode(request.departmentId());
    }
    asset.setAssetCode(code);
    asset.setDeviceCode(request.deviceCode());
    asset.setName(request.name());
    asset.setCategory(request.category());
    asset.setBrand(request.brand());
    asset.setModel(request.model());
    asset.setLocation(request.location());
    asset.setUseDepartmentName(request.useDepartmentName());
    asset.setUsePersonName(request.usePersonName());
    Long deptId = request.departmentId() == null ? SecurityUtils.currentDepartmentId() : request.departmentId();
    asset.setDepartmentId(deptId);
    asset.setAssignedUserId(request.assignedUserId());
    asset.setStatus(request.status() == null ? AssetStatus.IN_STOCK : request.status());
    asset.setPurchaseDate(parseDate(request.purchaseDate()));
    asset.setStartUseDate(parseDate(request.startUseDate()));
    asset.setOriginalValue(request.originalValue());
    asset.setNetValue(request.netValue());
    asset.setDepreciationMethod(request.depreciationMethod());
    asset.setUsefulLifeMonths(request.usefulLifeMonths());
    asset.setResidualRate(request.residualRate());
    asset.setRemark(request.remark());
    Asset saved = assetRepository.save(asset);

    if (request.type() == AssetType.COMPUTER && request.computerDetail() != null) {
      saveComputerDetail(saved.getId(), request.computerDetail());
    }
    if (request.type() == AssetType.PHYSICAL && request.physicalDetail() != null) {
      savePhysicalDetail(saved.getId(), request.physicalDetail());
    }
    return getAsset(saved.getId());
  }

  @Override
  @Transactional
  @AuditAction(action = "ASSET_UPDATE", resourceType = "ASSET")
  public AssetDetailResponse updateAsset(Long id, AssetUpdateRequest request) {
    Asset asset = assetRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("资产不存在"));
    assertAccessible(asset);
    if (request.name() != null) {
      asset.setName(request.name());
    }
    asset.setDeviceCode(request.deviceCode());
    asset.setCategory(request.category());
    asset.setBrand(request.brand());
    asset.setModel(request.model());
    asset.setLocation(request.location());
    asset.setUseDepartmentName(request.useDepartmentName());
    asset.setUsePersonName(request.usePersonName());
    if (request.departmentId() != null) {
      asset.setDepartmentId(request.departmentId());
    }
    asset.setAssignedUserId(request.assignedUserId());
    if (request.status() != null) {
      asset.setStatus(request.status());
    }
    asset.setPurchaseDate(parseDate(request.purchaseDate()));
    asset.setStartUseDate(parseDate(request.startUseDate()));
    asset.setOriginalValue(request.originalValue());
    asset.setNetValue(request.netValue());
    asset.setDepreciationMethod(request.depreciationMethod());
    asset.setUsefulLifeMonths(request.usefulLifeMonths());
    asset.setResidualRate(request.residualRate());
    asset.setRemark(request.remark());
    assetRepository.save(asset);

    if (request.computerDetail() != null) {
      saveComputerDetail(id, request.computerDetail());
    }
    if (request.physicalDetail() != null) {
      savePhysicalDetail(id, request.physicalDetail());
    }
    return getAsset(id);
  }

  @Override
  @Transactional
  @AuditAction(action = "ASSET_DELETE", resourceType = "ASSET")
  public void deleteAsset(Long id) {
    Asset asset = assetRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("资产不存在"));
    assertAccessible(asset);
    List<ApprovalInstance> approvals = approvalInstanceRepository.findByBusinessTypeAndBusinessId("ASSET_EVENT", id);
    if (!approvals.isEmpty()) {
      List<Long> approvalIds = approvals.stream().map(ApprovalInstance::getId).toList();
      approvalTaskRepository.deleteByApprovalInstanceIdIn(approvalIds);
      approvalInstanceRepository.deleteAll(approvals);
    }
    computerDetailRepository.deleteByAssetId(id);
    physicalDetailRepository.deleteByAssetId(id);
    attachmentRepository.findByAssetId(id).forEach(attachmentRepository::delete);
    assetEventRepository.findByAssetIdOrderByEventTimeDesc(id).forEach(assetEventRepository::delete);
    assetRepository.deleteById(id);
  }

  @Override
  @Transactional
  @AuditAction(action = "ASSET_EVENT", resourceType = "ASSET_EVENT")
  public AssetEvent createAssetEvent(Long assetId, AssetEventRequest request) {
    Asset asset = assetRepository.findById(assetId).orElseThrow(() -> new IllegalArgumentException("资产不存在"));
    assertAccessible(asset);
    AssetEvent event = new AssetEvent();
    event.setAssetId(assetId);
    event.setEventType(request.eventType());
    event.setFromDepartmentId(request.fromDepartmentId());
    event.setToDepartmentId(request.toDepartmentId());
    event.setFromUserId(request.fromUserId());
    event.setToUserId(request.toUserId());
    event.setNote(request.note());

    if (requiresApproval(request.eventType())) {
      var approval = approvalService.startApproval(
        new com.company.assetfixed.approval.dto.StartApprovalRequest(
          "ASSET_EVENT",
          assetId,
          "资产事件：" + eventTypeLabel(request.eventType()),
          null,
          null,
          "{}"
        )
      );
      event.setApprovalInstanceId(String.valueOf(approval.getId()));
    } else {
      applyEvent(asset, event);
    }
    return assetEventRepository.save(event);
  }

  @Override
  public List<AssetEvent> listAssetEvents(Long assetId) {
    return assetEventRepository.findByAssetIdOrderByEventTimeDesc(assetId);
  }

  @Override
  @Transactional
  @AuditAction(action = "ASSET_CODE_RULE_CREATE", resourceType = "ASSET_CODE_RULE")
  @CacheEvict(cacheNames = "asset_code_rule_active", allEntries = true)
  public AssetCodeRule createCodeRule(AssetCodeRuleRequest request) {
    AssetCodeRule rule = new AssetCodeRule();
    rule.setName(request.name());
    rule.setPattern(request.pattern());
    rule.setPrefix(request.prefix());
    rule.setSequenceLength(request.sequenceLength() == null ? 4 : request.sequenceLength());
    rule.setResetCycle(request.resetCycle());
    rule.setActive(request.active());
    AssetCodeRule saved = codeRuleRepository.save(rule);
    if (request.active()) {
      disableOtherRules(saved.getId());
    }
    return saved;
  }

  @Override
  @Transactional
  @AuditAction(action = "ASSET_CODE_RULE_UPDATE", resourceType = "ASSET_CODE_RULE")
  @CacheEvict(cacheNames = "asset_code_rule_active", allEntries = true)
  public AssetCodeRule updateCodeRule(Long id, AssetCodeRuleRequest request) {
    AssetCodeRule rule = codeRuleRepository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException("规则不存在"));
    rule.setName(request.name());
    rule.setPattern(request.pattern());
    rule.setPrefix(request.prefix());
    rule.setSequenceLength(request.sequenceLength() == null ? 4 : request.sequenceLength());
    rule.setResetCycle(request.resetCycle());
    rule.setActive(request.active());
    AssetCodeRule saved = codeRuleRepository.save(rule);
    if (request.active()) {
      disableOtherRules(saved.getId());
    }
    return saved;
  }

  @Override
  public PageResponse<AssetCodeRule> listCodeRules(int page, int size) {
    var result = codeRuleRepository.findAll(PageRequest.of(page, size));
    return PageResponse.of(result.getContent(), result.getTotalElements(), page, size);
  }

  @Override
  @Transactional
  @AuditAction(action = "ASSET_CODE_RULE_DELETE", resourceType = "ASSET_CODE_RULE")
  @CacheEvict(cacheNames = "asset_code_rule_active", allEntries = true)
  public void deleteCodeRule(Long id) {
    codeRuleRepository.deleteById(id);
  }

  @Override
  public byte[] exportAssets(AssetType type, AssetStatus status, Long departmentId, String category, String keyword) {
    Specification<Asset> spec = buildSpecification(type, status, departmentId, category, keyword);
    List<Asset> assets = assetRepository.findAll(spec);
    List<AssetExcelRow> rows = new ArrayList<>();
    for (Asset asset : assets) {
      AssetExcelRow row = new AssetExcelRow();
      row.setAssetCode(asset.getAssetCode());
      row.setDeviceCode(asset.getDeviceCode());
      row.setType(typeLabel(asset.getType()));
      row.setName(asset.getName());
      row.setCategory(asset.getCategory());
      row.setLocation(asset.getLocation());
      row.setUseDepartmentName(asset.getUseDepartmentName());
      row.setUsePersonName(asset.getUsePersonName());
      row.setStatus(statusLabel(asset.getStatus()));
      row.setPurchaseDate(asset.getPurchaseDate() == null ? null : asset.getPurchaseDate().toString());
      row.setStartUseDate(asset.getStartUseDate() == null ? null : asset.getStartUseDate().toString());
      row.setOriginalValue(asset.getOriginalValue());
      row.setNetValue(asset.getNetValue());
      row.setDepreciationMethod(depreciationMethodLabel(asset.getDepreciationMethod()));
      row.setUsefulLifeMonths(asset.getUsefulLifeMonths());
      row.setResidualRate(asset.getResidualRate());
      row.setRemark(asset.getRemark());
      if (asset.getType() == AssetType.COMPUTER) {
        computerDetailRepository.findByAssetId(asset.getId()).ifPresent(detail -> {
          row.setCpu(detail.getCpu());
          row.setMemory(detail.getMemory());
          row.setStorage(detail.getStorage());
          row.setDiskType(detail.getDiskType());
          row.setDiskSerialNumber(detail.getDiskSerialNumber());
          row.setGraphics(detail.getGraphics());
          row.setMonitorSize(detail.getMonitorSize());
          row.setOs(detail.getOs());
          row.setOsInstallDate(detail.getOsInstallDate() == null ? null : detail.getOsInstallDate().toString());
          row.setIpAddress(detail.getIpAddress());
          row.setMacAddress(detail.getMacAddress());
          row.setUsbBlocked(detail.getUsbBlocked() == null ? null : (detail.getUsbBlocked() ? "是" : "否"));
          row.setWarrantyEndDate(detail.getWarrantyEndDate() == null ? null : detail.getWarrantyEndDate().toString());
        });
      } else {
        physicalDetailRepository.findByAssetId(asset.getId()).ifPresent(detail -> {
          row.setMaterial(detail.getMaterial());
          row.setSize(detail.getSize());
          row.setColor(detail.getColor());
          row.setWeight(detail.getWeight());
          row.setManufacturer(detail.getManufacturer());
        });
      }
      rows.add(row);
    }
    try {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      EasyExcel.write(out, AssetExcelRow.class).sheet("资产台账").doWrite(rows);
      return out.toByteArray();
    } catch (Exception ex) {
      throw new IllegalStateException("导出失败", ex);
    }
  }

  @Override
  @Transactional
  public AssetImportResult importAssets(MultipartFile file) {
    try {
      List<AssetExcelRow> rows = EasyExcel.read(file.getInputStream()).head(AssetExcelRow.class).sheet().doReadSync();
      int created = 0;
      int updated = 0;
      int skipped = 0;
      for (int i = 0; i < rows.size(); i++) {
        AssetExcelRow row = rows.get(i);
        try {
          if (isEmptyRow(row)) {
            skipped++;
            continue;
          }
          if (row.getName() == null || row.getName().isBlank()) {
            throw new IllegalArgumentException("资产名称不能为空");
          }
          AssetType type = parseType(row.getType());
          if (type == null) {
            throw new IllegalArgumentException("资产类型不正确");
          }
          AssetStatus status = parseStatus(row.getStatus());
          if (status == null) {
            throw new IllegalArgumentException("资产状态不正确");
          }
          Optional<Asset> existing = row.getAssetCode() == null || row.getAssetCode().isBlank()
            ? Optional.empty()
            : assetRepository.findByAssetCode(row.getAssetCode());
          Asset asset = existing.orElseGet(Asset::new);
          if (asset.getId() == null) {
            asset.setType(type);
            String code = row.getAssetCode();
            if (code == null || code.isBlank()) {
              code = codeGenerator.generateCode(SecurityUtils.currentDepartmentId());
            }
            asset.setAssetCode(code);
          }
          asset.setDeviceCode(row.getDeviceCode());
          asset.setName(row.getName());
          asset.setCategory(row.getCategory());
          asset.setLocation(row.getLocation());
          asset.setUseDepartmentName(row.getUseDepartmentName());
          asset.setUsePersonName(row.getUsePersonName());
          Long deptId = SecurityUtils.currentDepartmentId();
          if (deptId != null) {
            asset.setDepartmentId(deptId);
          }
          asset.setStatus(status);
          asset.setPurchaseDate(parseDate(row.getPurchaseDate()));
          asset.setStartUseDate(parseDate(row.getStartUseDate()));
          asset.setOriginalValue(row.getOriginalValue());
          asset.setNetValue(row.getNetValue());
          asset.setDepreciationMethod(parseDepreciationMethod(row.getDepreciationMethod()));
          asset.setUsefulLifeMonths(row.getUsefulLifeMonths());
          asset.setResidualRate(row.getResidualRate());
          asset.setRemark(row.getRemark());
          Asset saved = assetRepository.save(asset);

          if (type == AssetType.COMPUTER) {
            ComputerDetailInput input = new ComputerDetailInput(
              row.getCpu(),
              row.getMemory(),
              row.getStorage(),
              row.getDiskType(),
              row.getDiskSerialNumber(),
              row.getGraphics(),
              row.getMonitorSize(),
              row.getOs(),
              row.getOsInstallDate(),
              row.getIpAddress(),
              row.getMacAddress(),
              parseBoolean(row.getUsbBlocked()),
              null,
              row.getWarrantyEndDate()
            );
            saveComputerDetail(saved.getId(), input);
          } else {
            PhysicalDetailInput input = new PhysicalDetailInput(
              row.getMaterial(),
              row.getSize(),
              row.getColor(),
              row.getWeight(),
              row.getManufacturer(),
              null
            );
            savePhysicalDetail(saved.getId(), input);
          }

          if (existing.isPresent()) {
            updated++;
          } else {
            created++;
          }
        } catch (Exception ex) {
          throw new IllegalArgumentException(
            "第" + (i + 2) + "行数据有误：" + ex.getMessage() + "；内容：" + summarizeRow(row)
          );
        }
      }
      return new AssetImportResult(rows.size(), created, updated, skipped, List.of());
    } catch (IOException ex) {
      throw new IllegalStateException("导入失败", ex);
    }
  }

  @Override
  public byte[] exportTemplate() {
    try {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      EasyExcel.write(out, AssetExcelRow.class).sheet("资产导入模板").doWrite(List.of());
      return out.toByteArray();
    } catch (Exception ex) {
      throw new IllegalStateException("导出模板失败", ex);
    }
  }

  @Override
  public byte[] generateBarcode(Long assetId) {
    Asset asset = assetRepository.findById(assetId).orElseThrow(() -> new IllegalArgumentException("资产不存在"));
    assertAccessible(asset);
    return BarcodeUtils.generateBarcode(asset.getAssetCode(), 400, 120);
  }

  @Override
  public byte[] generateQrCode(Long assetId) {
    Asset asset = assetRepository.findById(assetId).orElseThrow(() -> new IllegalArgumentException("资产不存在"));
    assertAccessible(asset);
    return BarcodeUtils.generateQrCode(asset.getAssetCode(), 240);
  }

  private boolean isEmptyRow(AssetExcelRow row) {
    return (row.getAssetCode() == null || row.getAssetCode().isBlank())
      && (row.getDeviceCode() == null || row.getDeviceCode().isBlank())
      && (row.getName() == null || row.getName().isBlank())
      && (row.getCategory() == null || row.getCategory().isBlank());
  }

  private String summarizeRow(AssetExcelRow row) {
    return "资产编号=" + safeText(row.getAssetCode())
      + "，设备编号=" + safeText(row.getDeviceCode())
      + "，名称=" + safeText(row.getName())
      + "，类别=" + safeText(row.getCategory());
  }

  private String safeText(String value) {
    if (value == null || value.isBlank()) {
      return "-";
    }
    return value.trim();
  }

  private void saveComputerDetail(Long assetId, ComputerDetailInput input) {
    AssetComputerDetail detail = computerDetailRepository.findByAssetId(assetId).orElseGet(AssetComputerDetail::new);
    detail.setAssetId(assetId);
    detail.setCpu(input.cpu());
    detail.setMemory(input.memory());
    detail.setStorage(input.storage());
    detail.setDiskType(input.diskType());
    detail.setDiskSerialNumber(input.diskSerialNumber());
    detail.setGraphics(input.graphics());
    detail.setMonitorSize(input.monitorSize());
    detail.setOs(input.os());
    detail.setOsInstallDate(parseDate(input.osInstallDate()));
    detail.setIpAddress(input.ipAddress());
    detail.setMacAddress(input.macAddress());
    detail.setUsbBlocked(input.usbBlocked());
    detail.setSerialNumber(input.serialNumber());
    detail.setWarrantyEndDate(parseDate(input.warrantyEndDate()));
    computerDetailRepository.save(detail);
  }

  private void savePhysicalDetail(Long assetId, PhysicalDetailInput input) {
    AssetPhysicalDetail detail = physicalDetailRepository.findByAssetId(assetId).orElseGet(AssetPhysicalDetail::new);
    detail.setAssetId(assetId);
    detail.setMaterial(input.material());
    detail.setSize(input.size());
    detail.setColor(input.color());
    detail.setWeight(input.weight());
    detail.setManufacturer(input.manufacturer());
    detail.setSerialNumber(input.serialNumber());
    physicalDetailRepository.save(detail);
  }

  private LocalDate parseDate(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    return LocalDate.parse(value);
  }

  private String typeLabel(AssetType type) {
    if (type == null) {
      return "";
    }
    return switch (type) {
      case COMPUTER -> "电脑";
      case PHYSICAL -> "办公设备";
    };
  }

  private String statusLabel(AssetStatus status) {
    if (status == null) {
      return "";
    }
    return switch (status) {
      case IN_STOCK -> "在库";
      case IN_USE -> "在用";
      case IDLE -> "闲置";
      case MAINTENANCE -> "维修";
      case SCRAPPED -> "报废";
      case DISPOSED -> "处置";
    };
  }

  private String depreciationMethodLabel(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    String trimmed = value.trim();
    return switch (trimmed) {
      case "STRAIGHT_LINE" -> "直线法";
      case "DOUBLE_DECLINING" -> "双倍余额递减法";
      case "SUM_OF_YEARS" -> "年数总和法";
      default -> trimmed;
    };
  }

  private String parseDepreciationMethod(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    String trimmed = value.trim();
    if ("直线法".equals(trimmed)) {
      return "STRAIGHT_LINE";
    }
    if ("双倍余额递减法".equals(trimmed)) {
      return "DOUBLE_DECLINING";
    }
    if ("年数总和法".equals(trimmed)) {
      return "SUM_OF_YEARS";
    }
    return trimmed.toUpperCase();
  }

  private AssetType parseType(String value) {
    if (value == null || value.isBlank()) {
      return AssetType.COMPUTER;
    }
    String trimmed = value.trim();
    if ("电脑".equals(trimmed)) {
      return AssetType.COMPUTER;
    }
    if ("实物".equals(trimmed) || "办公设备".equals(trimmed)) {
      return AssetType.PHYSICAL;
    }
    try {
      return AssetType.valueOf(trimmed.toUpperCase());
    } catch (Exception ex) {
      return null;
    }
  }

  private AssetStatus parseStatus(String value) {
    if (value == null || value.isBlank()) {
      return AssetStatus.IN_STOCK;
    }
    String trimmed = value.trim();
    return switch (trimmed) {
      case "在库" -> AssetStatus.IN_STOCK;
      case "在用" -> AssetStatus.IN_USE;
      case "闲置" -> AssetStatus.IDLE;
      case "维修" -> AssetStatus.MAINTENANCE;
      case "报废" -> AssetStatus.SCRAPPED;
      case "处置" -> AssetStatus.DISPOSED;
      default -> {
        try {
          yield AssetStatus.valueOf(trimmed.toUpperCase());
        } catch (Exception ex) {
          yield null;
        }
      }
    };
  }

  private Boolean parseBoolean(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    String trimmed = value.trim();
    String normalized = trimmed.toLowerCase();
    if (normalized.equals("true")
      || normalized.equals("yes")
      || normalized.equals("y")
      || normalized.equals("1")
      || trimmed.equals("是")
      || trimmed.equals("已封禁")
      || trimmed.equals("封禁")
      || trimmed.equals("禁用")
      || trimmed.equals("禁止")) {
      return true;
    }
    if (normalized.equals("false")
      || normalized.equals("no")
      || normalized.equals("n")
      || normalized.equals("0")
      || trimmed.equals("否")
      || trimmed.equals("未封禁")
      || trimmed.equals("启用")
      || trimmed.equals("允许")
      || trimmed.equals("不封禁")) {
      return false;
    }
    return null;
  }

  private String eventTypeLabel(AssetEvent.EventType eventType) {
    if (eventType == null) {
      return "";
    }
    return switch (eventType) {
      case CHANGE -> "资产变更";
      case TRANSFER -> "资产调拨";
      case ASSIGN -> "资产领用";
      case RETURN -> "资产归还";
      case REPAIR -> "资产维修";
      case SCRAP -> "资产报废";
      case DISPOSE -> "资产处置";
      case INVENTORY -> "资产盘点";
      case INBOUND -> "资产入库";
    };
  }

  private boolean requiresApproval(AssetEvent.EventType eventType) {
    return eventType == AssetEvent.EventType.ASSIGN
      || eventType == AssetEvent.EventType.TRANSFER
      || eventType == AssetEvent.EventType.SCRAP;
  }

  private void applyEvent(Asset asset, AssetEvent event) {
    switch (event.getEventType()) {
      case ASSIGN -> {
        asset.setAssignedUserId(event.getToUserId());
        asset.setDepartmentId(event.getToDepartmentId());
        asset.setStatus(AssetStatus.IN_USE);
      }
      case RETURN -> {
        asset.setAssignedUserId(null);
        asset.setStatus(AssetStatus.IN_STOCK);
      }
      case TRANSFER -> {
        asset.setDepartmentId(event.getToDepartmentId());
        if (event.getToUserId() != null) {
          asset.setAssignedUserId(event.getToUserId());
          asset.setStatus(AssetStatus.IN_USE);
        }
      }
      case REPAIR -> asset.setStatus(AssetStatus.MAINTENANCE);
      case SCRAP -> asset.setStatus(AssetStatus.SCRAPPED);
      case DISPOSE -> asset.setStatus(AssetStatus.DISPOSED);
      case INBOUND -> asset.setStatus(AssetStatus.IN_STOCK);
      case INVENTORY, CHANGE -> asset.setStatus(asset.getStatus());
    }
    assetRepository.save(asset);
  }

  private void disableOtherRules(Long activeId) {
    codeRuleRepository.findAll().forEach(rule -> {
      if (!rule.getId().equals(activeId) && rule.isActive()) {
        rule.setActive(false);
        codeRuleRepository.save(rule);
      }
    });
  }

  private void assertAccessible(Asset asset) {
    DataScopeService.DataScope scope = dataScopeService.resolveDepartmentScope();
    if (!scope.unrestricted()) {
      if (scope.departmentIds().isEmpty()) {
        throw new IllegalArgumentException("当前部门无权限访问该资产");
      }
      if (asset.getDepartmentId() != null && !scope.departmentIds().contains(asset.getDepartmentId())) {
        throw new IllegalArgumentException("当前部门无权限访问该资产");
      }
    }
  }

  private Specification<Asset> buildSpecification(
    AssetType type,
    AssetStatus status,
    Long departmentId,
    String category,
    String keyword
  ) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (type != null) {
        predicates.add(cb.equal(root.get("type"), type));
      }
      if (status != null) {
        predicates.add(cb.equal(root.get("status"), status));
      }
      if (departmentId != null) {
        predicates.add(cb.equal(root.get("departmentId"), departmentId));
      }
      if (category != null && !category.isBlank()) {
        predicates.add(cb.equal(root.get("category"), category.trim()));
      }
      if (keyword != null && !keyword.isBlank()) {
        String like = "%" + keyword.trim() + "%";
        predicates.add(cb.or(
          cb.like(root.get("name"), like),
          cb.like(root.get("assetCode"), like),
          cb.like(root.get("deviceCode"), like),
          cb.like(root.get("brand"), like),
          cb.like(root.get("model"), like),
          cb.like(root.get("useDepartmentName"), like),
          cb.like(root.get("usePersonName"), like)
        ));
      }
      DataScopeService.DataScope scope = dataScopeService.resolveDepartmentScope();
      if (!scope.unrestricted()) {
        if (scope.departmentIds().isEmpty()) {
          predicates.add(cb.disjunction());
        } else {
          predicates.add(root.get("departmentId").in(scope.departmentIds()));
        }
      }
      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }
}
