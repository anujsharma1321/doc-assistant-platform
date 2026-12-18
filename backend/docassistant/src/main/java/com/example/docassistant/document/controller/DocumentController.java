package com.example.docassistant.document.controller;

import com.example.docassistant.document.dto.DocumentResponse;
import com.example.docassistant.document.dto.DocumentUploadResponse;
import com.example.docassistant.document.service.DocumentProcessingService;
import com.example.docassistant.document.service.DocumentQueryService;
import com.example.docassistant.document.service.DocumentService;
import com.example.docassistant.user.security.UserPrincipal;

import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Validated
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentProcessingService processingService;
    private final DocumentQueryService queryService;

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DocumentUploadResponse> uploadDocument(
            @RequestPart("file") @NotNull MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal) {

        DocumentUploadResponse response =
                documentService.upload(file, principal);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{documentId}/process")
    public ResponseEntity<Void> processDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        processingService.processDocument(
                documentId,
                principal.getCompanyId()
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<DocumentResponse> getDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(
                queryService.getDocument(
                        documentId,
                        principal.getCompanyId()
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getDocuments(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(
                queryService.getDocuments(principal.getCompanyId())
        );
    }
}