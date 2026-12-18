package com.example.docassistant.document.dto;


import com.example.docassistant.document.enums.DocumentStatus;

import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String originalFilename,
        String contentType,
        long fileSizeBytes,
        DocumentStatus status,
        String failureReason,
        Instant createdAt
) {
}