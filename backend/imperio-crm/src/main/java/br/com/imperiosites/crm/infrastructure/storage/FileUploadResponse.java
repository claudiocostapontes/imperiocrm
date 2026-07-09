package br.com.imperiosites.crm.infrastructure.storage;

import java.time.LocalDateTime;

public record FileUploadResponse(
        String url,
        String originalName,
        long size,
        String mimeType,
        LocalDateTime uploadedAt
) {
    public FileUploadResponse {
        if (originalName == null || originalName.isBlank()) throw new IllegalArgumentException("originalName cannot be blank");
        if (url == null || url.isBlank()) throw new IllegalArgumentException("url cannot be blank");
        if (uploadedAt == null) uploadedAt = LocalDateTime.now();
    }
}
