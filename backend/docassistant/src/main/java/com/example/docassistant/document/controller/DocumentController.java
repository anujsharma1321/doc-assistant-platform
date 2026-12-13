package com.example.docassistant.document.controller;

import com.example.docassistant.document.dto.DocumentUploadResponse;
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

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Validated
public class DocumentController {

    private final DocumentService documentService;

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
}