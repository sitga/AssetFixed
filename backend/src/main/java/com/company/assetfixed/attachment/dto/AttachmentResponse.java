package com.company.assetfixed.attachment.dto;

public record AttachmentResponse(
  Long id,
  Long assetId,
  String filename,
  String contentType,
  Long size,
  String url
) {}
