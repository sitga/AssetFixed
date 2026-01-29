package com.company.assetfixed.attachment;

import com.company.assetfixed.attachment.dto.AttachmentResponse;
import com.company.assetfixed.audit.AuditAction;
import com.company.assetfixed.security.SecurityUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AttachmentServiceImpl implements AttachmentService {
  private final AttachmentRepository attachmentRepository;
  private final Path rootPath;

  public AttachmentServiceImpl(
    AttachmentRepository attachmentRepository,
    @Value("${app.storage.local-root}") String rootPath
  ) {
    this.attachmentRepository = attachmentRepository;
    this.rootPath = Paths.get(rootPath);
  }

  @Override
  @Transactional
  @AuditAction(action = "ATTACHMENT_UPLOAD", resourceType = "ATTACHMENT")
  public AttachmentResponse upload(Long assetId, MultipartFile file) {
    if (file.isEmpty()) {
      throw new IllegalArgumentException("文件为空");
    }
    try {
      String originalName = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
      String filename = UUID.randomUUID() + "_" + originalName;
      Path assetDir = rootPath.resolve(String.valueOf(assetId));
      Files.createDirectories(assetDir);
      Path target = assetDir.resolve(filename);
      Files.copy(file.getInputStream(), target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

      Attachment attachment = new Attachment();
      attachment.setAssetId(assetId);
      attachment.setFilename(originalName);
      attachment.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
      attachment.setSize(file.getSize());
      attachment.setStoragePath(rootPath.relativize(target).toString());
      attachment.setUploaderId(SecurityUtils.currentUserId());
      Attachment saved = attachmentRepository.save(attachment);
      return new AttachmentResponse(saved.getId(), saved.getAssetId(), saved.getFilename(), saved.getContentType(), saved.getSize(),
        "/api/attachments/" + saved.getId() + "/download");
    } catch (IOException ex) {
      throw new IllegalStateException("上传失败", ex);
    }
  }

  @Override
  public List<AttachmentResponse> list(Long assetId) {
    return attachmentRepository.findByAssetId(assetId).stream()
      .map(attachment -> new AttachmentResponse(
        attachment.getId(),
        attachment.getAssetId(),
        attachment.getFilename(),
        attachment.getContentType(),
        attachment.getSize(),
        "/api/attachments/" + attachment.getId() + "/download"
      ))
      .toList();
  }

  @Override
  @Transactional
  @AuditAction(action = "ATTACHMENT_DELETE", resourceType = "ATTACHMENT")
  public void delete(Long id) {
    Attachment attachment = attachmentRepository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException("附件不存在"));
    try {
      Path target = rootPath.resolve(attachment.getStoragePath());
      Files.deleteIfExists(target);
    } catch (IOException ignored) {
      // ignore delete failures
    }
    attachmentRepository.deleteById(id);
  }
}
