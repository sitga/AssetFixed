package com.company.assetfixed.attachment;

import com.company.assetfixed.attachment.dto.AttachmentResponse;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface AttachmentService {
  AttachmentResponse upload(Long assetId, MultipartFile file);

  List<AttachmentResponse> list(Long assetId);

  void delete(Long id);
}
