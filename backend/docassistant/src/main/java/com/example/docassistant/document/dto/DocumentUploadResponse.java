package com.example.docassistant.document.dto;


import com.example.docassistant.document.enums.DocumentStatus;

import java.time.Instant;
import java.util.UUID;

public record DocumentUploadResponse(

        UUID documentId,

        String originalFilename,

        String contentType,

        Long fileSizeBytes,

        DocumentStatus status,

        Instant uploadedAt

) {}
