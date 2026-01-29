package com.company.assetfixed.attachment;

import com.company.assetfixed.attachment.dto.AttachmentResponse;
import com.company.assetfixed.common.ApiResponse;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/attachments")
public class AttachmentController {
  private final AttachmentService attachmentService;
  private final AttachmentRepository attachmentRepository;
  private final Path rootPath;

  public AttachmentController(
    AttachmentService attachmentService,
    AttachmentRepository attachmentRepository,
    @Value("${app.storage.local-root}") String rootPath
  ) {
    this.attachmentService = attachmentService;
    this.attachmentRepository = attachmentRepository;
    this.rootPath = Paths.get(rootPath);
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @PreAuthorize("hasAuthority('attachment:write') or hasAuthority('admin:all')")
  public ApiResponse<AttachmentResponse> upload(
    @RequestParam(name = "assetId") Long assetId,
    @RequestParam(name = "file") MultipartFile file
  ) {
    return ApiResponse.ok(attachmentService.upload(assetId, file));
  }

  @GetMapping
  @PreAuthorize("hasAuthority('attachment:read') or hasAuthority('admin:all')")
  public ApiResponse<List<AttachmentResponse>> list(@RequestParam(name = "assetId") Long assetId) {
    return ApiResponse.ok(attachmentService.list(assetId));
  }

  @GetMapping("/{id}/download")
  @PreAuthorize("hasAuthority('attachment:read') or hasAuthority('admin:all')")
  public ResponseEntity<Resource> download(@PathVariable("id") Long id) throws Exception {
    Attachment attachment = attachmentRepository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException("附件不存在"));
    Path target = rootPath.resolve(attachment.getStoragePath());
    Resource resource = new UrlResource(target.toUri());
    return ResponseEntity.ok()
      .contentType(MediaType.parseMediaType(attachment.getContentType()))
      .header("Content-Disposition", "attachment; filename=\"" + attachment.getFilename() + "\"")
      .body(resource);
  }

  @PostMapping("/{id}/delete")
  @PreAuthorize("hasAuthority('attachment:write') or hasAuthority('admin:all')")
  public ApiResponse<Void> delete(@PathVariable("id") Long id) {
    attachmentService.delete(id);
    return ApiResponse.ok(null);
  }
}
